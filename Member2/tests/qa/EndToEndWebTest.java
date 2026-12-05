package qa;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import qa.WebSession.Page;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * End-to-end tests: the real application, started from the seed data, driven through its
 * web pages exactly as a student uses it (sign in, press Add, press Drop, read the page).
 *
 * Every test starts its own server with fresh seed data, so no test depends on another.
 * Each one checks one thing the student would see; the requirement is in the name.
 */
@DisplayName("End-to-end through the web interface")
class EndToEndWebTest {

    private WebSession site;

    @BeforeEach
    void startTheApplication() {
        site = WebSession.start(Fixtures.seed());
    }

    @Test
    @DisplayName("E2E-01 [Section 1] the sign-in page lists every student in the seed data")
    void signInPageListsEveryStudent() {
        Page home = site.home();

        assertAll(
                () -> assertEquals(200, home.status),
                () -> assertTrue(home.contains("Nawaf Al-Harbi")),
                () -> assertTrue(home.contains("Sara Al-Dosari")),
                () -> assertTrue(home.contains("Turki Al-Otaibi")),
                () -> assertTrue(home.contains("Reem Al-Qahtani")),
                () -> assertTrue(home.contains("Abdullah Al-Ghamdi")),
                () -> assertTrue(home.contains("Lama Al-Shammari")));
    }

    @Test
    @DisplayName("E2E-02 [Section 1, R3] adding a section puts it on the schedule, adds its hours and takes one seat")
    void addingASectionIsShownOnThePage() {
        int seatsBefore = site.signIn(Fixtures.SARA).seatsAvailable("IS1476-01");

        Page after = site.add(Fixtures.SARA, "IS1476-01");

        assertAll(
                () -> assertFalse(after.noticeIsError(), "notice: " + after.notice()),
                () -> assertEquals(java.util.List.of("IS1476-01"), after.scheduledSections()),
                () -> assertEquals(3, after.registeredCredits()),
                () -> assertEquals(seatsBefore - 1, after.seatsAvailable("IS1476-01")));
    }

    @Test
    @DisplayName("E2E-03 [R3.1, R3.2, R3.3] the last seat is taken, the next student is refused, a drop frees it for them")
    void droppedSeatGoesToTheNextStudent() {
        site.add(Fixtures.SARA, "IS1476-02");                        // 29 of 30 taken -> full
        Page refused = site.add(Fixtures.REEM, "IS1476-02");
        site.drop(Fixtures.SARA, "IS1476-02");

        Page retry = site.add(Fixtures.REEM, "IS1476-02");

        assertAll(
                () -> assertFalse(refused.scheduledSections().contains("IS1476-02"), "refused while full"),
                () -> assertTrue(retry.scheduledSections().contains("IS1476-02"), "registered after the drop"));
    }

    @Test
    @DisplayName("E2E-04 [R2.1] Abdullah, without IS1220, presses Add on IS1474-01 - refused, schedule unchanged")
    void missingPrerequisiteIsRefusedOnThePage() {
        Page page = site.add(Fixtures.ABDULLAH, "IS1474-01");

        assertAll(
                () -> assertTrue(page.noticeIsError(), "a red notice is shown"),
                () -> assertTrue(page.scheduledSections().isEmpty(), "nothing was registered"));
    }

    @Test
    @DisplayName("E2E-05 [N1, R2.1] the refusal on the page tells Abdullah he is missing the prerequisite IS1220")
    void prerequisiteRefusalSaysWhatIsMissing() {
        Page page = site.add(Fixtures.ABDULLAH, "IS1474-01");

        String notice = page.notice();
        assertNotNull(notice, "a notice is shown");
        assertTrue(notice.toLowerCase().contains("prerequisite") && notice.contains("IS1220"),
                "N1 - the student must be told which requirement was not met; the page says: \"" + notice + "\"");
    }

    @Test
    @DisplayName("E2E-06 [R2.1] Reem, without IS1337, presses Add on IS1480-01 - refused")
    void missingOneOfSeveralPrerequisitesIsRefusedOnThePage() {
        Page page = site.add(Fixtures.REEM, "IS1480-01");

        assertFalse(page.scheduledSections().contains("IS1480-01"),
                "IS1480 needs IS1241, IS1290 and IS1337; Reem has not passed IS1337. Page notice: " + page.notice());
    }

    @Test
    @DisplayName("E2E-07 [R4.2] Sara adds IS1382-01 then IS1341-01, which starts as the first ends - both on the schedule")
    void touchingSectionsAreBothAcceptedOnThePage() {
        site.add(Fixtures.SARA, "IS1382-01");

        Page page = site.add(Fixtures.SARA, "IS1341-01");

        assertEquals(java.util.List.of("IS1382-01", "IS1341-01"), page.scheduledSections(),
                "touching sessions do not conflict. Page notice: " + page.notice());
    }

    @Test
    @DisplayName("E2E-08 [R4.1] Nawaf has IS1480-01 and presses Add on IS1478-02 (same times) - refused")
    void clashingSectionIsRefusedOnThePage() {
        site.add(Fixtures.NAWAF, "IS1480-01");

        Page page = site.add(Fixtures.NAWAF, "IS1478-02");

        assertAll(
                () -> assertTrue(page.noticeIsError(), "a red notice is shown"),
                () -> assertEquals(java.util.List.of("IS1480-01"), page.scheduledSections()));
    }

    @Test
    @DisplayName("E2E-09 [N1, R4.1] the refusal on the page tells Nawaf the section clashes with his timetable")
    void clashRefusalSaysItIsAClash() {
        site.add(Fixtures.NAWAF, "IS1480-01");

        Page page = site.add(Fixtures.NAWAF, "IS1478-02");

        String notice = page.notice();
        assertNotNull(notice, "a notice is shown");
        String lower = notice.toLowerCase();
        assertTrue(lower.contains("clash") || lower.contains("conflict"),
                "N1 - the student must be told which requirement was not met; the page says: \"" + notice + "\"");
    }

    @Test
    @DisplayName("E2E-10 [R3.2, R4.1] after the refused clash, IS1478-02 shows the same number of free seats")
    void refusedClashLeavesTheSeatCountUnchanged() {
        site.add(Fixtures.NAWAF, "IS1480-01");
        int seatsBefore = site.signIn(Fixtures.NAWAF).seatsAvailable("IS1478-02");

        Page page = site.add(Fixtures.NAWAF, "IS1478-02");

        assertEquals(seatsBefore, page.seatsAvailable("IS1478-02"),
                "nobody was registered, so the free-seat count must not fall");
    }

    @Test
    @DisplayName("E2E-11 [robustness] an unknown student id gives an error page and the system keeps serving")
    void unknownStudentDoesNotStopTheSystem() {
        Page unknown = site.signIn("999999");
        Page home = site.home();

        assertAll(
                () -> assertTrue(unknown.contains("Unknown student")),
                () -> assertEquals(200, home.status, "the system still answers afterwards"));
    }
}
