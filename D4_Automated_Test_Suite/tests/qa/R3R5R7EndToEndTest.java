package qa;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import qa.WebSession.Page;
import registration.Registry;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * End-to-end cases for R3, R5 and R7 through the web interface. Member 3 (Yasser Alquraishi,
 * 445007809). Uses the same WebSession driver as EndToEndWebTest; numbering continues from E2E-11.
 * Every test starts its own server with fresh seed data.
 */
@DisplayName("End-to-end for R3, R5 and R7")
class R3R5R7EndToEndTest {

    @Test
    @DisplayName("E2E-12 [R7.2] Sara presses Add on IS1476-01 twice - listed once, 3 hours, one seat taken")
    void addingTheSameSectionTwiceOnThePage() {
        WebSession site = WebSession.start(Fixtures.seed());
        int seatsBefore = site.signIn(Fixtures.SARA).seatsAvailable("IS1476-01");
        site.add(Fixtures.SARA, "IS1476-01");

        Page second = site.add(Fixtures.SARA, "IS1476-01");

        assertAll(
                () -> assertTrue(second.noticeIsError(), "a red notice is shown: " + second.notice()),
                () -> assertEquals(List.of("IS1476-01"), second.scheduledSections()),
                () -> assertEquals(3, second.registeredCredits()),
                () -> assertEquals(seatsBefore - 1, second.seatsAvailable("IS1476-01")));
    }

    @Test
    @DisplayName("E2E-13 [N1, R7.1] Sara has IS1478-01 and adds IS1478-02 - the notice says she is already in that course")
    void duplicateCourseNoticeSaysWhy() {
        WebSession site = WebSession.start(Fixtures.seed());
        site.add(Fixtures.SARA, "IS1478-01");

        Page page = site.add(Fixtures.SARA, "IS1478-02");

        assertAll(
                () -> assertTrue(page.noticeIsError(), "refused"),
                () -> assertTrue(page.notice().toLowerCase().contains("already"),
                        "N1 - the student must be told which requirement was not met; the page says: \""
                                + page.notice() + "\""));
    }

    @Test
    @DisplayName("E2E-14 [R5.1] the day after the add deadline Sara presses Add - refused, schedule unchanged")
    void addAfterTheDeadlineOnThePage() {
        Registry registry = Fixtures.seed();
        registry.today = LocalDate.of(2026, 9, 4);
        WebSession site = WebSession.start(registry);

        Page page = site.add(Fixtures.SARA, "IS1476-01");

        assertAll(
                () -> assertTrue(page.noticeIsError(), "a red notice is shown"),
                () -> assertTrue(page.scheduledSections().isEmpty(), "nothing registered"));
    }

    @Test
    @DisplayName("E2E-15 [R5.2, Sec. 2, added term] cross-year term: Sara presses Drop on 2027-01-20 - IS1476-01 leaves her schedule")
    void dropAcrossTheYearOnThePage() {
        Registry registry = Fixtures.seed();
        registry.term = R5RegistrationWindowTest.CROSS_YEAR_TERM;     // 2026-12-27 to drop deadline 2027-03-18
        registry.today = LocalDate.of(2026, 12, 28);
        WebSession site = WebSession.start(registry);
        site.add(Fixtures.SARA, "IS1476-01");
        registry.today = LocalDate.of(2027, 1, 20);

        Page page = site.drop(Fixtures.SARA, "IS1476-01");

        assertAll(
                () -> assertFalse(page.noticeIsError(), "notice: " + page.notice()),
                () -> assertTrue(page.scheduledSections().isEmpty(),
                        "the drop window is open until 2027-03-18; schedule shows " + page.scheduledSections()));
    }
}
