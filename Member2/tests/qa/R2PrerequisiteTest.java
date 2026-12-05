package qa;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import registration.Course;
import registration.RegistrationResult;
import registration.RegistrationRules;
import registration.Registry;
import registration.Student;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static qa.Fixtures.course;
import static qa.Fixtures.newCourse;
import static qa.Fixtures.newStudent;
import static qa.Fixtures.section;
import static qa.Fixtures.student;

/**
 * R2 - Prerequisites.
 *
 * Sources: REQUIREMENTS.md R2.1, R2.2 and Section 5; the client's rulings 2.1, 2.2, 2.3,
 * 6.1, 6.2 and 7.1. Expected results come from those sources, never from the code.
 *
 * Grade scale (ruling 2.2): A, A-, B+, B, C+, C, D. D is the lowest pass; there is no
 * grade below D in the seed data, so R2-09 adds a student with an F (ruling 9 allows this).
 */
@DisplayName("R2 Prerequisites")
class R2PrerequisiteTest {

    // ------------------------------------------------------------------ rule function

    @Nested
    @DisplayName("Rule function: RegistrationRules.hasSatisfiedPrerequisites")
    class RuleFunction {

        @Test
        @DisplayName("R2-01 [R2.1, EP] a course with no prerequisites is open to a student with no history")
        void courseWithoutPrerequisites() {
            Course course = newCourse("XX1000", 3);
            Student student = newStudent("900001", 3.0, 30);

            assertTrue(RegistrationRules.hasSatisfiedPrerequisites(student, course));
        }

        @Test
        @DisplayName("R2-02 [R2.1, EP] the single prerequisite has been passed")
        void singlePrerequisitePassed() {
            Course is1241 = newCourse("IS1241", 3, "IS1235");
            Student student = newStudent("900002", 3.0, 60, "IS1235:B");

            assertTrue(RegistrationRules.hasSatisfiedPrerequisites(student, is1241));
        }

        @Test
        @DisplayName("R2-03 [R2.1, EP] the single prerequisite has never been taken")
        void singlePrerequisiteMissing() {
            Course is1241 = newCourse("IS1241", 3, "IS1235");
            Student student = newStudent("900003", 3.0, 60, "IS1130:A");

            assertFalse(RegistrationRules.hasSatisfiedPrerequisites(student, is1241));
        }

        @Test
        @DisplayName("R2-04 [R2.1, EP] all three prerequisites have been passed")
        void allOfSeveralPrerequisitesPassed() {
            Course is1480 = newCourse("IS1480", 3, "IS1241", "IS1290", "IS1337");
            Student student = newStudent("900004", 3.0, 100, "IS1241:B", "IS1290:B", "IS1337:C");

            assertTrue(RegistrationRules.hasSatisfiedPrerequisites(student, is1480));
        }

        @ParameterizedTest(name = "{0} [R2.1, EP] one of three missing - the {1} one ({2})")
        @CsvSource({
                "R2-05, first,  'IS1290:B,IS1337:C'",
                "R2-06, middle, 'IS1241:B,IS1337:C'",
                "R2-07, last,   'IS1241:B,IS1290:B'"
        })
        @DisplayName("R2-05..07 one prerequisite of several is missing")
        void oneOfSeveralPrerequisitesMissing(String id, String position, String history) {
            Course is1480 = newCourse("IS1480", 3, "IS1241", "IS1290", "IS1337");
            Student student = newStudent("900005", 3.0, 100, history.split(","));

            assertFalse(RegistrationRules.hasSatisfiedPrerequisites(student, is1480),
                    "R2.1 requires EVERY prerequisite; the " + position + " one is missing");
        }

        @Test
        @DisplayName("R2-08 [R2.2, BVA] D - the lowest passing grade - satisfies the prerequisite")
        void lowestPassingGradeSatisfies() {
            Course is1241 = newCourse("IS1241", 3, "IS1235");
            Student student = newStudent("900008", 2.1, 60, "IS1235:D");

            assertTrue(RegistrationRules.hasSatisfiedPrerequisites(student, is1241));
        }

        @Test
        @DisplayName("R2-09 [R2.2, BVA, added data] a grade below D (F) does not satisfy the prerequisite")
        void gradeBelowDDoesNotSatisfy() {
            Course is1241 = newCourse("IS1241", 3, "IS1235");
            Student student = newStudent("900009", 2.1, 60, "IS1235:F");

            assertFalse(RegistrationRules.hasSatisfiedPrerequisites(student, is1241));
        }

        @ParameterizedTest(name = "R2-10 [R2.2, EP] grade {0} satisfies the prerequisite")
        @ValueSource(strings = {"A", "A-", "B+", "B", "C+", "C"})
        @DisplayName("R2-10 every grade above D on the published scale is a pass")
        void everyGradeOnTheScaleSatisfies(String grade) {
            Course is1241 = newCourse("IS1241", 3, "IS1235");
            Student student = newStudent("900010", 3.0, 60, "IS1235:" + grade);

            assertTrue(RegistrationRules.hasSatisfiedPrerequisites(student, is1241));
        }
    }

    // ------------------------------------------------------------------ through the registry

    @Nested
    @DisplayName("Registration attempts (Registry.register)")
    class ThroughTheRegistry {

        @Test
        @DisplayName("R2-11 [R2.1, N1, added data] the rejection names every missing prerequisite")
        void rejectionNamesEveryMissingPrerequisite() {
            Registry registry = Fixtures.openTerm();
            course(registry, "IS1220", 4, "IS1130", "CS1242");
            section(registry, "IS1220-01", "IS1220", 30, 0, "MON 14:30-16:20");
            student(registry, "900011", 3.0, 30, "CS1111:A");

            RegistrationResult result = registry.register("900011", "IS1220-01");

            String message = result.message.toLowerCase();
            assertAll(
                    () -> assertFalse(result.success, "the attempt must be refused"),
                    () -> assertTrue(message.contains("prerequisite"), "says the problem is a prerequisite: " + result.message),
                    () -> assertTrue(message.contains("is1130"), "names IS1130: " + result.message),
                    () -> assertTrue(message.contains("cs1242"), "names CS1242: " + result.message));
        }

        @Test
        @DisplayName("R2-12 [R2.1, seed] Lama has passed all three IS1480 prerequisites and is registered")
        void allPrerequisitesPassedIsRegistered() {
            Registry registry = Fixtures.seed();

            RegistrationResult result = registry.register(Fixtures.LAMA, "IS1480-01");

            assertTrue(result.success, result.toString());
        }

        @Test
        @DisplayName("R2-13 [R2.1, seed] Abdullah has not passed IS1220 and is refused IS1474-01 under R2")
        void missingSinglePrerequisiteIsRefused() {
            Registry registry = Fixtures.seed();

            RegistrationResult result = registry.register(Fixtures.ABDULLAH, "IS1474-01");

            assertAll(
                    () -> assertFalse(result.success, result.toString()),
                    () -> assertTrue(result.ruleCode.startsWith("R2"), "refused by R2, not " + result.ruleCode));
        }

        @Test
        @DisplayName("R2-14 [R2.1, seed] Reem lacks IS1337 (has the other two) and is refused IS1480-01 under R2")
        void missingLastOfSeveralPrerequisitesIsRefused() {
            Registry registry = Fixtures.seed();

            RegistrationResult result = registry.register(Fixtures.REEM, "IS1480-01");

            assertAll(
                    () -> assertFalse(result.success, "registered without IS1337: " + result),
                    () -> assertTrue(result.ruleCode.startsWith("R2"), "refused by R2, not " + result.ruleCode));
        }

        @Test
        @DisplayName("R2-15 [R2.2, BVA, seed] Turki passed IS1241 with D and may register in IS1476-01")
        void dGradeInSeedDataSatisfies() {
            Registry registry = Fixtures.seed();

            RegistrationResult result = registry.register(Fixtures.TURKI, "IS1476-01");

            assertTrue(result.success, result.toString());
        }

        @Test
        @DisplayName("R2-16 [ruling 2.3, added data] repeating a D course this term still satisfies it as a prerequisite")
        void repeatingADCourseStillSatisfiesThePrerequisite() {
            Registry registry = Fixtures.openTerm();
            course(registry, "CS1140", 4, "CS1111");
            course(registry, "CS1241", 4, "CS1140");
            section(registry, "CS1140-01", "CS1140", 30, 0, "SUN 08:00-09:50");
            section(registry, "CS1241-01", "CS1241", 30, 0, "MON 08:00-09:50");
            student(registry, "900016", 2.5, 40, "CS1111:B", "CS1140:D");

            RegistrationResult repeat = registry.register("900016", "CS1140-01");
            RegistrationResult next = registry.register("900016", "CS1241-01");

            assertAll(
                    () -> assertTrue(repeat.success, "precondition - the repeat is allowed (R6.2): " + repeat),
                    () -> assertTrue(next.success, "the D still counts for CS1241: " + next));
        }
    }

    // ------------------------------------------------------------------ position in the rule order

    @Nested
    @DisplayName("Position of R2 in the rule order (Section 5)")
    class RuleOrder {

        @Test
        @DisplayName("R2-17 [Section 5, ruling 6.1, added data] when R1 and R2 are both broken, R1 rejects")
        void creditLimitIsCheckedBeforePrerequisites() {
            Registry registry = Fixtures.openTerm();
            course(registry, "XA1000", 4);
            course(registry, "XB1000", 4);
            course(registry, "XC1000", 6, "XP1000");
            section(registry, "XA1000-01", "XA1000", 30, 0, "MON 08:00-09:00");
            section(registry, "XB1000-01", "XB1000", 30, 0, "TUE 08:00-09:00");
            section(registry, "XC1000-01", "XC1000", 30, 0, "WED 08:00-09:00");
            student(registry, "900017", 1.50, 40);      // academic warning: limit 12 (R1.2)
            registry.register("900017", "XA1000-01");
            registry.register("900017", "XB1000-01");   // 8 hours registered

            // 8 + 6 = 14 > 12 breaks R1, and XP1000 is missing so R2 is broken too.
            RegistrationResult result = registry.register("900017", "XC1000-01");

            assertAll(
                    () -> assertFalse(result.success, result.toString()),
                    () -> assertTrue(result.ruleCode.startsWith("R1"),
                            "rules apply from R1 to R7, so R1 must reject first; got " + result.ruleCode));
        }

        @Test
        @DisplayName("R2-18 [Section 5, ruling 6.2, added data] after the add deadline a missing prerequisite rejects under R2, not R5")
        void prerequisiteIsCheckedBeforeTheAddWindow() {
            Registry registry = Fixtures.openTerm();
            registry.today = LocalDate.of(2026, 9, 10);  // a week after the add deadline
            course(registry, "IS1241", 3, "IS1235");
            section(registry, "IS1241-01", "IS1241", 30, 0, "SUN 08:00-09:20");
            student(registry, "900018", 3.0, 40, "IS1130:A");

            RegistrationResult result = registry.register("900018", "IS1241-01");

            assertAll(
                    () -> assertFalse(result.success, result.toString()),
                    () -> assertTrue(result.ruleCode.startsWith("R2"),
                            "ruling 6.2: the prerequisite message is the correct one; got " + result.ruleCode));
        }
    }
}
