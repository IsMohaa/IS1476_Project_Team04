package qa;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import registration.RegistrationResult;
import registration.Registry;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * R7 - Duplicate registration. Member 3 (Yasser Alquraishi, 445007809).
 *
 * Sources: REQUIREMENTS.md R7.1, R7.2, N1 and Section 5.
 *
 * Equivalence classes for a new attempt, compared with the student's schedule:
 *   same section (invalid, R7.2); another section of the same course (invalid, R7.1);
 *   a section of a different course (valid); a section that was on the schedule but has
 *   been dropped (valid); a section on ANOTHER student's schedule (valid).
 * R7 has no numeric boundary, so decision-table cases cover its interaction with R3 and R5.
 */
@DisplayName("R7 Duplicate registration")
class R7DuplicateRegistrationTest {

    @Nested
    @DisplayName("Registration attempts (Registry.register)")
    class ThroughTheRegistry {

        @Test
        @DisplayName("R7-01 [R7.2, EP, seed] Sara adds IS1476-01 twice - second refused, one entry, one seat, 3 hours")
        void sameSectionTwice() {
            Registry registry = Fixtures.seed();
            int before = registry.sections.get("IS1476-01").seatsAvailable();
            RegistrationResult first = registry.register(Fixtures.SARA, "IS1476-01");

            RegistrationResult second = registry.register(Fixtures.SARA, "IS1476-01");

            assertAll(
                    () -> assertTrue(first.success, "precondition: " + first),
                    () -> assertFalse(second.success, second.toString()),
                    () -> assertEquals(List.of("IS1476-01"), registry.sectionIdsFor(Fixtures.SARA)),
                    () -> assertEquals(3, registry.currentCredits(Fixtures.SARA)),
                    () -> assertEquals(before - 1, registry.sections.get("IS1476-01").seatsAvailable()));
        }

        @Test
        @DisplayName("R7-02 [R7.1, EP, seed] Sara has IS1478-01 and adds IS1478-02 - refused, no seat taken in IS1478-02")
        void secondSectionOfTheSameCourse() {
            Registry registry = Fixtures.seed();
            registry.register(Fixtures.SARA, "IS1478-01");
            int before = registry.sections.get("IS1478-02").seatsAvailable();

            RegistrationResult result = registry.register(Fixtures.SARA, "IS1478-02");

            assertAll(
                    () -> assertFalse(result.success, result.toString()),
                    () -> assertEquals(List.of("IS1478-01"), registry.sectionIdsFor(Fixtures.SARA)),
                    () -> assertEquals(before, registry.sections.get("IS1478-02").seatsAvailable()));
        }

        @Test
        @DisplayName("R7-03 [R7.1, EP, seed] sections of two different courses (IS1476-01, IS1478-01) - both registered")
        void differentCourses() {
            Registry registry = Fixtures.seed();

            RegistrationResult first = registry.register(Fixtures.SARA, "IS1476-01");
            RegistrationResult second = registry.register(Fixtures.SARA, "IS1478-01");

            assertAll(
                    () -> assertTrue(first.success, first.toString()),
                    () -> assertTrue(second.success, second.toString()));
        }

        @Test
        @DisplayName("R7-04 [R7.2, R3.3, EP, seed] add IS1476-01, drop it, add it again - registered")
        void sameSectionAfterDrop() {
            Registry registry = Fixtures.seed();
            registry.register(Fixtures.SARA, "IS1476-01");
            registry.drop(Fixtures.SARA, "IS1476-01");

            RegistrationResult again = registry.register(Fixtures.SARA, "IS1476-01");

            assertAll(
                    () -> assertTrue(again.success, again.toString()),
                    () -> assertEquals(List.of("IS1476-01"), registry.sectionIdsFor(Fixtures.SARA)));
        }

        @Test
        @DisplayName("R7-05 [R7.1, EP, seed] add IS1478-01, drop it, add IS1478-02 - registered")
        void otherSectionAfterDrop() {
            Registry registry = Fixtures.seed();
            registry.register(Fixtures.SARA, "IS1478-01");
            registry.drop(Fixtures.SARA, "IS1478-01");

            RegistrationResult result = registry.register(Fixtures.SARA, "IS1478-02");

            assertTrue(result.success, result.toString());
        }

        @Test
        @DisplayName("R7-06 [R7.2, EP, seed] Sara and Reem each add IS1476-01 - both registered (duplicates are per student)")
        void twoStudentsSameSection() {
            Registry registry = Fixtures.seed();

            RegistrationResult sara = registry.register(Fixtures.SARA, "IS1476-01");
            RegistrationResult reem = registry.register(Fixtures.REEM, "IS1476-01");

            assertAll(
                    () -> assertTrue(sara.success, sara.toString()),
                    () -> assertTrue(reem.success, reem.toString()));
        }

        @Test
        @DisplayName("R7-07 [R7.1, R7.2, N1, seed] the rule engine's refusal says the student is already registered")
        void refusalMessagesSayWhy() {
            Registry registry = Fixtures.seed();
            registry.register(Fixtures.SARA, "IS1476-01");
            registry.register(Fixtures.SARA, "IS1478-01");

            RegistrationResult sameSection = registry.register(Fixtures.SARA, "IS1476-01");
            RegistrationResult sameCourse = registry.register(Fixtures.SARA, "IS1478-02");

            assertAll(
                    () -> assertTrue(sameSection.message.toLowerCase().contains("already registered")
                            && sameSection.message.contains("IS1476-01"), sameSection.message),
                    () -> assertTrue(sameCourse.message.toLowerCase().contains("already registered")
                            && sameCourse.message.contains("IS1478"), sameCourse.message));
        }
    }

    // ------------------------------------------------------------------ rule order

    @Nested
    @DisplayName("Position of R7 in the rule order (Section 5)")
    class RuleOrder {

        @Test
        @DisplayName("R7-08 [Section 5, seed] Sara has IS1476-01 and tries the full IS1476-02 - R3 rejects before R7")
        void capacityIsCheckedBeforeDuplicates() {
            Registry registry = Fixtures.seed();
            registry.register(Fixtures.SARA, "IS1476-01");
            registry.register(Fixtures.REEM, "IS1476-02");          // 30 of 30

            RegistrationResult result = registry.register(Fixtures.SARA, "IS1476-02");

            assertAll(
                    () -> assertFalse(result.success, result.toString()),
                    () -> assertTrue(result.ruleCode.startsWith("R3"),
                            "R3 comes before R7 in Section 5; got " + result.ruleCode));
        }

        @Test
        @DisplayName("R7-09 [Section 5, seed] after the add deadline Sara repeats IS1476-01 - R5 rejects before R7")
        void windowIsCheckedBeforeDuplicates() {
            Registry registry = Fixtures.seed();
            registry.register(Fixtures.SARA, "IS1476-01");
            registry.today = LocalDate.of(2026, 9, 4);

            RegistrationResult result = registry.register(Fixtures.SARA, "IS1476-01");

            assertAll(
                    () -> assertFalse(result.success, result.toString()),
                    () -> assertTrue(result.ruleCode.startsWith("R5"),
                            "R5 comes before R7 in Section 5; got " + result.ruleCode));
        }
    }
}
