package qa;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import registration.RegistrationResult;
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
 * R3 - Section capacity. Member 3 (Yasser Alquraishi, 445007809).
 *
 * Sources: REQUIREMENTS.md R3.1, R3.2, R3.3 and Section 5.
 *
 * Equivalence classes for the number of students already registered (n) in a section of
 * capacity c: n < c (seats left, valid), n = c (full, invalid), n > c (over-full, invalid).
 * The boundary is n = c; it is tested at c - 1, c and c + 1, and at the two smallest
 * capacities (1 and 0). Seat bookkeeping is checked after every accepted, refused and
 * dropped attempt, because R3.2 counts registered students, not attempts.
 *
 * Expected results come from the requirements, never from the code.
 */
@DisplayName("R3 Section capacity")
class R3CapacityTest {

    // ------------------------------------------------------------------ the rule on a section

    @Nested
    @DisplayName("Rule function: when is a section full (Section.isFull / seatsAvailable)")
    class FullOrNot {

        @ParameterizedTest(name = "{0} [{1}] capacity {2}, {3} registered -> full = {4}")
        @CsvSource({
                "R3-01, BVA, 30, 29, false, 1",
                "R3-02, BVA, 30, 30, true,  0",
                "R3-03, BVA, 30, 31, true,  -1",
                "R3-04, EP,  30, 0,  false, 30",
                "R3-05, BVA, 1,  0,  false, 1",
                "R3-06, BVA, 1,  1,  true,  0",
                "R3-07, BVA, 0,  0,  true,  0"
        })
        @DisplayName("R3-01..07 [R3.2] a section is full exactly when registered students reach capacity")
        void fullExactlyAtCapacity(String id, String technique, int capacity, int registered,
                                   boolean expectedFull, int expectedFree) {
            Section s = new Section("T-01", "T", capacity, slots("SUN 08:00-08:50"), registered);

            assertAll(id,
                    () -> assertEquals(expectedFull, s.isFull(), id + ": isFull"),
                    () -> assertEquals(expectedFree, s.seatsAvailable(), id + ": free seats"));
        }
    }

    // ------------------------------------------------------------------ through the registry

    @Nested
    @DisplayName("Registration attempts (Registry.register / drop)")
    class ThroughTheRegistry {

        @Test
        @DisplayName("R3-08 [R3.1, R3.2, BVA, seed] Sara takes the last seat of IS1476-02 (29 of 30) - registered, section now full")
        void lastSeatCanBeTaken() {
            Registry registry = Fixtures.seed();
            Section is1476_02 = registry.sections.get("IS1476-02");

            RegistrationResult result = registry.register(Fixtures.SARA, "IS1476-02");

            assertAll(
                    () -> assertTrue(result.success, result.toString()),
                    () -> assertEquals(0, is1476_02.seatsAvailable(), "free seats after the last one is taken"),
                    () -> assertTrue(is1476_02.isFull(), "30 of 30 is full (R3.2)"));
        }

        @Test
        @DisplayName("R3-09 [R3.1, BVA, seed] IS1476-02 is full; Reem is refused under R3 and nothing changes")
        void fullSectionIsRefused() {
            Registry registry = Fixtures.seed();
            registry.register(Fixtures.SARA, "IS1476-02");          // 30 of 30
            Section is1476_02 = registry.sections.get("IS1476-02");

            RegistrationResult result = registry.register(Fixtures.REEM, "IS1476-02");

            assertAll(
                    () -> assertFalse(result.success, result.toString()),
                    () -> assertTrue(result.ruleCode.startsWith("R3"), "refused by R3; got " + result.ruleCode),
                    () -> assertEquals(30, is1476_02.enrolled(), "registered count unchanged"),
                    () -> assertFalse(registry.sectionIdsFor(Fixtures.REEM).contains("IS1476-02"), "not on Reem's schedule"));
        }

        @Test
        @DisplayName("R3-10 [R3.1, BVA, added data] section of capacity 1: the first student is registered, the second refused")
        void capacityOneSection() {
            Registry registry = Fixtures.openTerm();
            course(registry, "QA301", 3);
            section(registry, "QA301-01", "QA301", 1, 0, "SUN 08:00-08:50");
            student(registry, "930001", 3.0, 60);
            student(registry, "930002", 3.0, 60);

            RegistrationResult first = registry.register("930001", "QA301-01");
            RegistrationResult second = registry.register("930002", "QA301-01");

            assertAll(
                    () -> assertTrue(first.success, "first: " + first),
                    () -> assertFalse(second.success, "second: " + second),
                    () -> assertTrue(second.ruleCode.startsWith("R3"), "refused by R3; got " + second.ruleCode));
        }

        @Test
        @DisplayName("R3-11 [R3.3, seed] Sara drops IS1476-02 - the seat is free at once and Reem can take it")
        void droppedSeatIsReturnedImmediately() {
            Registry registry = Fixtures.seed();
            registry.register(Fixtures.SARA, "IS1476-02");          // 30 of 30
            Section is1476_02 = registry.sections.get("IS1476-02");

            RegistrationResult drop = registry.drop(Fixtures.SARA, "IS1476-02");
            int freeRightAfterDrop = is1476_02.seatsAvailable();
            RegistrationResult reem = registry.register(Fixtures.REEM, "IS1476-02");

            assertAll(
                    () -> assertTrue(drop.success, "drop: " + drop),
                    () -> assertEquals(1, freeRightAfterDrop, "R3.3 - one seat back immediately"),
                    () -> assertTrue(reem.success, "Reem takes the returned seat: " + reem));
        }

        @Test
        @DisplayName("R3-12 [R3.3, EP, seed] a refused drop (not registered) does not add a seat")
        void refusedDropReturnsNoSeat() {
            Registry registry = Fixtures.seed();
            int before = registry.sections.get("IS1476-01").seatsAvailable();

            RegistrationResult drop = registry.drop(Fixtures.REEM, "IS1476-01");

            assertAll(
                    () -> assertFalse(drop.success, drop.toString()),
                    () -> assertEquals(before, registry.sections.get("IS1476-01").seatsAvailable(),
                            "nobody left the section, so no seat may be added"));
        }

        @Test
        @DisplayName("R3-13 [R3.2, R1, added data] an attempt refused for the credit limit does not take a seat")
        void attemptRefusedByCreditLimitTakesNoSeat() {
            Registry registry = Fixtures.openTerm();
            student(registry, "930003", 1.50, 60);                 // academic warning: limit 12 (R1.2)
            String[] times = {"SUN 08:00-08:50", "MON 08:00-08:50", "TUE 08:00-08:50", "WED 08:00-08:50"};
            for (int i = 0; i < 4; i++) {                           // already on 4 x 3 = 12 hours
                course(registry, "QA31" + i, 3);
                section(registry, "QA31" + i + "-01", "QA31" + i, 30, 1, times[i]);
                registry.sectionIdsFor("930003").add("QA31" + i + "-01");
            }
            course(registry, "QA399", 3);
            Section target = section(registry, "QA399-01", "QA399", 30, 10, "THU 08:00-08:50");

            RegistrationResult result = registry.register("930003", "QA399-01");   // 12 + 3 = 15 > 12

            assertAll(
                    () -> assertFalse(result.success, "precondition - refused: " + result),
                    () -> assertEquals(20, target.seatsAvailable(),
                            "R3.2 counts registered students; the refused attempt must not take a seat"));
        }

        @Test
        @DisplayName("R3-14 [R3.2, EP, seed] an accepted registration takes exactly one seat; seats elsewhere are unchanged")
        void acceptedRegistrationTakesOneSeat() {
            Registry registry = Fixtures.seed();
            int before = registry.sections.get("IS1476-01").seatsAvailable();
            int otherBefore = registry.sections.get("IS1476-02").seatsAvailable();

            registry.register(Fixtures.SARA, "IS1476-01");

            assertAll(
                    () -> assertEquals(before - 1, registry.sections.get("IS1476-01").seatsAvailable()),
                    () -> assertEquals(otherBefore, registry.sections.get("IS1476-02").seatsAvailable()),
                    () -> assertEquals(List.of("IS1476-01"), registry.sectionIdsFor(Fixtures.SARA)));
        }
    }
}
