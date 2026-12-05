package qa;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import registration.RegistrationResult;
import registration.Registry;
import registration.Term;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * R5 - Registration windows. Member 3 (Yasser Alquraishi, 445007809).
 *
 * Sources: REQUIREMENTS.md R5.1, R5.2, R5.3, Section 2 (definition of Term: a term may run
 * from one calendar year into the next) and Section 5.
 *
 * Equivalence classes for "today": before the first day of term, inside the window, after
 * the deadline, and a date in a different year. Each window has two boundaries (first day of
 * term, deadline); each is tested on the day before, the day itself and, for the deadline,
 * the day after. Both windows are tested on the seed term (one calendar year) and on an
 * added second-semester term that crosses 31 December, because the definition says terms do.
 */
@DisplayName("R5 Registration windows")
class R5RegistrationWindowTest {

    /** The seed term: First Semester 1448, 2026-08-23 / add 2026-09-03 / drop 2026-11-12. */
    static final Term SEED_TERM = new Term("Seed term",
            LocalDate.of(2026, 8, 23), LocalDate.of(2026, 9, 3), LocalDate.of(2026, 11, 12));

    /** Added data: a term that starts in December and ends the next year (Section 2). */
    static final Term CROSS_YEAR_TERM = new Term("Cross-year term",
            LocalDate.of(2026, 12, 27), LocalDate.of(2027, 1, 7), LocalDate.of(2027, 3, 18));

    // ------------------------------------------------------------------ rule functions

    @Nested
    @DisplayName("Rule function on the seed term (Term.isAddOpen / isDropOpen)")
    class SeedTermWindows {

        @ParameterizedTest(name = "{0} [{1}] {2}: add open = {3}")
        @CsvSource({
                "R5-01, BVA, 2026-08-22, false",
                "R5-02, BVA, 2026-08-23, true",
                "R5-03, EP,  2026-08-30, true",
                "R5-04, BVA, 2026-09-03, true",
                "R5-05, BVA, 2026-09-04, false"
        })
        @DisplayName("R5-01..05 [R5.1] add window from the first day of term up to and including the add deadline")
        void addWindow(String id, String technique, String today, boolean expected) {
            assertEquals(expected, SEED_TERM.isAddOpen(LocalDate.parse(today)), id + " on " + today);
        }

        @ParameterizedTest(name = "{0} [{1}] {2}: drop open = {3}")
        @CsvSource({
                "R5-06, BVA, 2026-08-22, false",
                "R5-07, BVA, 2026-08-23, true",
                "R5-08, EP,  2026-10-01, true",
                "R5-09, BVA, 2026-11-12, true",
                "R5-10, BVA, 2026-11-13, false"
        })
        @DisplayName("R5-06..10 [R5.2] drop window from the first day of term up to and including the drop deadline")
        void dropWindow(String id, String technique, String today, boolean expected) {
            assertEquals(expected, SEED_TERM.isDropOpen(LocalDate.parse(today)), id + " on " + today);
        }

        @Test
        @DisplayName("R5-11 [R5.2, EP] a date in the following year, inside the same day-of-year range - drop closed")
        void sameDayNextYearIsNotInTheWindow() {
            assertFalse(SEED_TERM.isDropOpen(LocalDate.of(2027, 10, 1)),
                    "the seed term ended on 2026-11-12, so 2027-10-01 is outside the drop window");
        }

        @Test
        @DisplayName("R5-12 [R5.3] in the seed term the drop deadline is later than the add deadline")
        void dropDeadlineAfterAddDeadline() {
            Registry registry = Fixtures.seed();
            assertTrue(registry.term.dropDeadline.isAfter(registry.term.addDeadline),
                    "add " + registry.term.addDeadline + ", drop " + registry.term.dropDeadline);
        }
    }

    @Nested
    @DisplayName("Rule function on a term that crosses 31 December (added data)")
    class CrossYearWindows {

        @ParameterizedTest(name = "{0} [{1}] {2}: add open = {3}")
        @CsvSource({
                "R5-13, BVA, 2026-12-26, false",
                "R5-14, BVA, 2026-12-27, true",
                "R5-15, BVA, 2027-01-07, true",
                "R5-16, BVA, 2027-01-08, false"
        })
        @DisplayName("R5-13..16 [R5.1, Sec. 2] add window across the year boundary")
        void addWindowAcrossTheYear(String id, String technique, String today, boolean expected) {
            assertEquals(expected, CROSS_YEAR_TERM.isAddOpen(LocalDate.parse(today)), id + " on " + today);
        }

        @ParameterizedTest(name = "{0} [{1}] {2}: drop open = {3}")
        @CsvSource({
                "R5-17, BVA, 2026-12-26, false",
                "R5-18, BVA, 2026-12-27, true",
                "R5-19, EP,  2027-01-20, true",
                "R5-20, BVA, 2027-03-18, true",
                "R5-21, BVA, 2027-03-19, false"
        })
        @DisplayName("R5-17..21 [R5.2, Sec. 2] drop window across the year boundary")
        void dropWindowAcrossTheYear(String id, String technique, String today, boolean expected) {
            assertEquals(expected, CROSS_YEAR_TERM.isDropOpen(LocalDate.parse(today)), id + " on " + today);
        }
    }

    // ------------------------------------------------------------------ through the registry

    @Nested
    @DisplayName("Registration attempts (Registry.register / drop)")
    class ThroughTheRegistry {

        @Test
        @DisplayName("R5-22 [R5.1, BVA, seed] Sara adds IS1476-01 on the add deadline (2026-09-03) - registered")
        void addOnTheDeadline() {
            Registry registry = Fixtures.seed();
            registry.today = LocalDate.of(2026, 9, 3);

            RegistrationResult result = registry.register(Fixtures.SARA, "IS1476-01");

            assertTrue(result.success, result.toString());
        }

        @Test
        @DisplayName("R5-23 [R5.1, BVA, seed] Sara adds IS1476-01 the day after the add deadline - refused under R5, no seat taken")
        void addTheDayAfterTheDeadline() {
            Registry registry = Fixtures.seed();
            registry.today = LocalDate.of(2026, 9, 4);
            int before = registry.sections.get("IS1476-01").seatsAvailable();

            RegistrationResult result = registry.register(Fixtures.SARA, "IS1476-01");

            assertAll(
                    () -> assertFalse(result.success, result.toString()),
                    () -> assertTrue(result.ruleCode.startsWith("R5"), "refused by R5; got " + result.ruleCode),
                    () -> assertEquals(before, registry.sections.get("IS1476-01").seatsAvailable()),
                    () -> assertTrue(registry.sectionIdsFor(Fixtures.SARA).isEmpty()));
        }

        @Test
        @DisplayName("R5-24 [R5.2, BVA, seed] Sara drops IS1476-01 on the drop deadline (2026-11-12) - dropped, seat returned")
        void dropOnTheDeadline() {
            Registry registry = Fixtures.seed();
            registry.register(Fixtures.SARA, "IS1476-01");
            int before = registry.sections.get("IS1476-01").seatsAvailable();
            registry.today = LocalDate.of(2026, 11, 12);

            RegistrationResult result = registry.drop(Fixtures.SARA, "IS1476-01");

            assertAll(
                    () -> assertTrue(result.success, result.toString()),
                    () -> assertEquals(before + 1, registry.sections.get("IS1476-01").seatsAvailable()));
        }

        @Test
        @DisplayName("R5-25 [R5.2, BVA, seed] Sara drops IS1476-01 the day after the drop deadline - refused under R5, still registered")
        void dropTheDayAfterTheDeadline() {
            Registry registry = Fixtures.seed();
            registry.register(Fixtures.SARA, "IS1476-01");
            registry.today = LocalDate.of(2026, 11, 13);

            RegistrationResult result = registry.drop(Fixtures.SARA, "IS1476-01");

            assertAll(
                    () -> assertFalse(result.success, result.toString()),
                    () -> assertTrue(result.ruleCode.startsWith("R5"), "refused by R5; got " + result.ruleCode),
                    () -> assertTrue(registry.sectionIdsFor(Fixtures.SARA).contains("IS1476-01")));
        }

        @Test
        @DisplayName("R5-26 [R5.2, Sec. 2, added data] cross-year term: Sara adds on 2026-12-28 and drops on 2027-01-20 - dropped")
        void dropAcrossTheYearBoundary() {
            Registry registry = Fixtures.seed();
            registry.term = CROSS_YEAR_TERM;
            registry.today = LocalDate.of(2026, 12, 28);
            RegistrationResult add = registry.register(Fixtures.SARA, "IS1476-01");
            registry.today = LocalDate.of(2027, 1, 20);

            RegistrationResult drop = registry.drop(Fixtures.SARA, "IS1476-01");

            assertAll(
                    () -> assertTrue(add.success, "precondition: " + add),
                    () -> assertTrue(drop.success, "2027-01-20 is before the drop deadline 2027-03-18: " + drop));
        }
    }

    // ------------------------------------------------------------------ rule order

    @Nested
    @DisplayName("Position of R5 in the rule order (Section 5)")
    class RuleOrder {

        @Test
        @DisplayName("R5-27 [Section 5, seed] after the add deadline Reem tries the full IS1476-02 - R3 rejects before R5")
        void capacityIsCheckedBeforeTheWindow() {
            Registry registry = Fixtures.seed();
            registry.register(Fixtures.SARA, "IS1476-02");          // 30 of 30
            registry.today = LocalDate.of(2026, 9, 4);

            RegistrationResult result = registry.register(Fixtures.REEM, "IS1476-02");

            assertAll(
                    () -> assertFalse(result.success, result.toString()),
                    () -> assertTrue(result.ruleCode.startsWith("R3"),
                            "rules apply from R1 to R7 and the first that rejects ends the attempt; got "
                                    + result.ruleCode));
        }
    }
}
