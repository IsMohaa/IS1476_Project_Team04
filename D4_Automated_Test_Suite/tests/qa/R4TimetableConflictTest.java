package qa;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import registration.MeetingTime;
import registration.RegistrationResult;
import registration.RegistrationRules;
import registration.Registry;
import registration.Section;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static qa.Fixtures.course;
import static qa.Fixtures.section;
import static qa.Fixtures.slots;
import static qa.Fixtures.student;

/**
 * R4 - Timetable conflicts.
 *
 * Sources: REQUIREMENTS.md R4.1, R4.2 and Section 5; the client's rulings 6.1 and 7.1.
 *
 * R4.2 has two boundaries for every pair of slots on the same day: where the new slot
 * starts against the end of the booked one, and where it ends against the start of the
 * booked one. Each is tested one minute inside, exactly on it, and one minute outside
 * (R4-02..R4-07). "A session that ends at the moment another begins does not conflict."
 */
@DisplayName("R4 Timetable conflicts")
class R4TimetableConflictTest {

    private static final MeetingTime BOOKED = MeetingTime.parse("SUN 10:00-10:50");

    // ------------------------------------------------------------------ one slot against one slot

    @Nested
    @DisplayName("Rule function: two slots (MeetingTime.overlaps), booked slot SUN 10:00-10:50")
    class TwoSlots {

        @ParameterizedTest(name = "{0} [R4.2, {1}] {2}: {3} -> conflict = {4}")
        @CsvSource({
                "R4-01, EP,  different day and the same time, MON 10:00-10:50, false",
                "R4-02, BVA, starts 1 minute before the booked slot ends, SUN 10:49-11:40, true",
                "R4-03, BVA, starts exactly when the booked slot ends, SUN 10:50-11:40, false",
                "R4-04, BVA, starts 1 minute after the booked slot ends, SUN 10:51-11:40, false",
                "R4-05, BVA, ends 1 minute after the booked slot starts, SUN 09:10-10:01, true",
                "R4-06, BVA, ends exactly when the booked slot starts, SUN 09:10-10:00, false",
                "R4-07, BVA, ends 1 minute before the booked slot starts, SUN 09:10-09:59, false",
                "R4-08, EP,  lies wholly inside the booked slot, SUN 10:10-10:40, true",
                "R4-09, EP,  wholly encloses the booked slot, SUN 09:00-12:00, true",
                "R4-10, EP,  is identical to the booked slot, SUN 10:00-10:50, true"
        })
        @DisplayName("R4-01..10 one proposed slot against one booked slot")
        void oneSlotAgainstAnother(String id, String technique, String situation, String proposed, boolean conflict) {
            MeetingTime candidate = MeetingTime.parse(proposed);

            assertEquals(conflict, BOOKED.overlaps(candidate),
                    id + ": " + situation + " (" + proposed + " against " + BOOKED + ")");
        }
    }

    // ------------------------------------------------------------------ whole timetables

    @Nested
    @DisplayName("Rule function: whole timetables (RegistrationRules.hasTimeConflict)")
    class WholeTimetables {

        @Test
        @DisplayName("R4-11 [R4.1, EP] nothing on the schedule yet - no conflict")
        void emptyScheduleHasNoConflict() {
            assertFalse(RegistrationRules.hasTimeConflict(List.of(), slots("SUN 08:00-09:20", "TUE 08:00-09:20")));
        }

        @Test
        @DisplayName("R4-12 [R4.1, EP] three-day section clashes on Thursday only - conflict")
        void clashOnOneDayOfSeveralIsAConflict() {
            List<MeetingTime> scheduled = slots("SUN 10:00-10:50", "TUE 10:00-10:50", "THU 10:00-10:50");
            List<MeetingTime> proposed = slots("MON 10:00-11:20", "THU 10:30-11:20");

            assertTrue(RegistrationRules.hasTimeConflict(scheduled, proposed));
        }

        @Test
        @DisplayName("R4-13 [R4.2, BVA] sections that touch on all three shared days (IS1382-01 / IS1341-01) - no conflict")
        void sectionsTouchingOnEveryDayDoNotConflict() {
            List<MeetingTime> is1382 = slots("SUN 10:00-10:50", "TUE 10:00-10:50", "THU 10:00-10:50");
            List<MeetingTime> is1341 = slots("SUN 10:50-11:40", "TUE 10:50-11:40", "THU 10:50-11:40");

            assertFalse(RegistrationRules.hasTimeConflict(is1382, is1341));
        }
    }

    // ------------------------------------------------------------------ through the registry

    @Nested
    @DisplayName("Registration attempts (Registry.register)")
    class ThroughTheRegistry {

        @Test
        @DisplayName("R4-14 [R4.2, BVA, seed] Sara adds IS1382-01 then IS1341-01, which starts as it ends - both registered")
        void touchingSeedSectionsAreBothRegistered() {
            Registry registry = Fixtures.seed();
            RegistrationResult first = registry.register(Fixtures.SARA, "IS1382-01");

            RegistrationResult second = registry.register(Fixtures.SARA, "IS1341-01");

            assertAll(
                    () -> assertTrue(first.success, "precondition: " + first),
                    () -> assertTrue(second.success, "R4.2 - touching sessions do not conflict: " + second));
        }

        @Test
        @DisplayName("R4-15 [R4.1, EP, seed] Sara adds IS1476-01 then IS1474-01, ten minutes apart - both registered")
        void sectionsWithAGapAreBothRegistered() {
            Registry registry = Fixtures.seed();
            RegistrationResult first = registry.register(Fixtures.SARA, "IS1476-01");

            RegistrationResult second = registry.register(Fixtures.SARA, "IS1474-01");

            assertAll(
                    () -> assertTrue(first.success, "precondition: " + first),
                    () -> assertTrue(second.success, second.toString()));
        }

        @Test
        @DisplayName("R4-16 [R4.1, EP, seed] Nawaf has IS1480-01; IS1478-02 meets at the same times - refused under R4")
        void identicalTimetableIsRefused() {
            Registry registry = Fixtures.seed();
            registry.register(Fixtures.NAWAF, "IS1480-01");

            RegistrationResult result = registry.register(Fixtures.NAWAF, "IS1478-02");

            assertAll(
                    () -> assertFalse(result.success, result.toString()),
                    () -> assertTrue(result.ruleCode.startsWith("R4"), "refused by R4, not " + result.ruleCode),
                    () -> assertEquals(List.of("IS1480-01"), registry.sectionIdsFor(Fixtures.NAWAF),
                            "the schedule is unchanged"));
        }

        @Test
        @DisplayName("R4-17 [R4.1, R3.2, seed] a refused clashing attempt does not take a seat in the section")
        void refusedClashDoesNotTakeASeat() {
            Registry registry = Fixtures.seed();
            registry.register(Fixtures.NAWAF, "IS1480-01");
            Section is1478 = registry.sections.get("IS1478-02");
            int seatsBefore = is1478.seatsAvailable();

            registry.register(Fixtures.NAWAF, "IS1478-02");

            assertEquals(seatsBefore, is1478.seatsAvailable(),
                    "the student was refused, so no seat may be counted as taken");
        }

        @Test
        @DisplayName("R4-18 [R4.1, seed] a dropped section is no longer on the schedule, so it cannot clash")
        void droppedSectionNoLongerClashes() {
            Registry registry = Fixtures.seed();
            registry.register(Fixtures.NAWAF, "IS1480-01");
            RegistrationResult drop = registry.drop(Fixtures.NAWAF, "IS1480-01");

            RegistrationResult result = registry.register(Fixtures.NAWAF, "IS1478-02");

            assertAll(
                    () -> assertTrue(drop.success, "precondition: " + drop),
                    () -> assertTrue(result.success, result.toString()));
        }

        @Test
        @DisplayName("R4-19 [R4.1, N1, seed] the refusal tells the student the section clashes with their timetable")
        void refusalSaysItIsAClash() {
            Registry registry = Fixtures.seed();
            registry.register(Fixtures.NAWAF, "IS1480-01");

            RegistrationResult result = registry.register(Fixtures.NAWAF, "IS1478-02");

            String message = result.message.toLowerCase();
            assertTrue(message.contains("clash") || message.contains("conflict"),
                    "the message must say it is a timetable clash: " + result.message);
        }
    }

    // ------------------------------------------------------------------ position in the rule order

    @Nested
    @DisplayName("Position of R4 in the rule order (Section 5)")
    class RuleOrder {

        @Test
        @DisplayName("R4-20 [Section 5, ruling 6.1, added data] when R1 and R4 are both broken, R1 rejects")
        void creditLimitIsCheckedBeforeConflicts() {
            Registry registry = Fixtures.openTerm();
            course(registry, "XA1000", 4);
            course(registry, "XB1000", 4);
            course(registry, "XC1000", 6);
            section(registry, "XA1000-01", "XA1000", 30, 0, "SUN 08:00-09:00");
            section(registry, "XB1000-01", "XB1000", 30, 0, "MON 08:00-09:00");
            section(registry, "XC1000-01", "XC1000", 30, 0, "SUN 08:30-09:30");   // clashes with XA1000-01
            student(registry, "900020", 1.50, 40);      // academic warning: limit 12 (R1.2)
            registry.register("900020", "XA1000-01");
            registry.register("900020", "XB1000-01");   // 8 hours registered

            // 8 + 6 = 14 > 12 breaks R1, and the Sunday clash breaks R4.
            RegistrationResult result = registry.register("900020", "XC1000-01");

            assertAll(
                    () -> assertFalse(result.success, result.toString()),
                    () -> assertTrue(result.ruleCode.startsWith("R1"),
                            "rules apply from R1 to R7, so R1 must reject first; got " + result.ruleCode));
        }
    }
}
