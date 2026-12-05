package aigen;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import registration.Course;
import registration.DataLoader;
import registration.MeetingTime;
import registration.RegistrationResult;
import registration.RegistrationRules;
import registration.Registry;
import registration.Section;
import registration.Student;

/**
 * JUnit 5 tests for requirements R2 (Prerequisites) and R4 (Timetable conflicts)
 * of the Al-Manara University Student Registration System.
 *
 * Test design
 * R2 - equivalence classes:
 *   grades: better than D / exactly D / just below D (F) / not a grade at all (W, DN, IP);
 *   record: prerequisite passed / failed / not on record / only registered this term;
 *   course: zero, one or several prerequisites, one missing in each position.
 *   Boundary D|F is tested on both sides, on the rule functions and through Registry.register.
 * R4 - equivalence classes of slot pairs:
 *   different day / same day apart / same day touching / same day overlapping / identical / containment.
 *   The touching boundary of R4.2 is tested on both sides of a slot (end-to-start and start-to-end),
 *   together with a one-minute overlap and a one-minute gap on each side, on the rule functions
 *   and through Registry.register.
 *
 * Seed data: today is 2026-08-30, inside the add and drop windows, so R5 never interferes,
 * and every credit load used here is far below every R1 limit.
 */
@DisplayName("R2 Prerequisites and R4 Timetable conflicts - Al-Manara Student Registration System")
public class AiGeneratedR2R4Test {

    private Registry registry;

    @BeforeEach
    void loadSeedData() throws IOException {
        registry = DataLoader.load(Paths.get("data"));
        assertNotNull(registry, "DataLoader.load(data) returned null");
    }

    // =====================================================================
    // Helpers
    // =====================================================================

    private static int minutes(String hhmm) {
        String[] parts = hhmm.trim().split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }

    private static MeetingTime slot(String day, String start, String end) {
        return new MeetingTime(day, minutes(start), minutes(end));
    }

    private static List<MeetingTime> slots(MeetingTime... meetings) {
        return new ArrayList<>(Arrays.asList(meetings));
    }

    /** Builds a course-code to grade map from alternating code/grade arguments. */
    private static Map<String, String> record(String... codeGradePairs) {
        if (codeGradePairs.length % 2 != 0) {
            throw new IllegalArgumentException("record() needs code/grade pairs");
        }
        Map<String, String> completed = new LinkedHashMap<>();
        for (int i = 0; i < codeGradePairs.length; i += 2) {
            completed.put(codeGradePairs[i], codeGradePairs[i + 1]);
        }
        return completed;
    }

    private static Student studentWith(Map<String, String> completed) {
        return new Student("449900", "Test Student", 3.00, 60, completed);
    }

    private static Course courseWith(String code, String... prerequisites) {
        return new Course(code, "Test course " + code, 3, new ArrayList<>(Arrays.asList(prerequisites)));
    }

    /** Replaces a seed student's academic record, keeping id, name, GPA and credits. */
    private void replaceRecordOf(String studentId, Map<String, String> completed) {
        Student original = registry.students.get(studentId);
        assertNotNull(original, "Seed student " + studentId + " was not loaded");
        registry.students.put(studentId,
                new Student(original.id, original.name, original.gpa, original.creditsCompleted, completed));
    }

    /** Replaces a seed section's timetable, keeping id, course, capacity and seats taken. */
    private void replaceTimetableOf(String sectionId, MeetingTime... meetings) {
        Section original = registry.sections.get(sectionId);
        assertNotNull(original, "Seed section " + sectionId + " was not loaded");
        registry.sections.put(sectionId,
                new Section(original.id, original.courseCode, original.capacity, slots(meetings), original.enrolled()));
    }

    private void givenRegistered(String studentId, String sectionId) {
        RegistrationResult r = registry.register(studentId, sectionId);
        assertNotNull(r, "Precondition: register(" + studentId + ", " + sectionId + ") returned null");
        assertTrue(r.success, () -> "Precondition failed: " + studentId + " should be registered in " + sectionId
                + " but was rejected with " + r.ruleCode + " - " + r.message);
    }

    private static void assertAccepted(RegistrationResult r, String attempt) {
        assertNotNull(r, attempt + ": register returned null");
        assertTrue(r.success, () -> attempt + ": expected success but was rejected with "
                + r.ruleCode + " - " + r.message);
        assertEquals("OK", r.ruleCode, attempt + ": rule code on success");
    }

    private static void assertRejectedBy(String rule, RegistrationResult r, String attempt) {
        assertNotNull(r, attempt + ": register returned null");
        assertFalse(r.success, () -> attempt + ": expected rejection by " + rule + " but the registration succeeded");
        assertNotNull(r.ruleCode, attempt + ": rule code is null");
        assertTrue(r.ruleCode.startsWith(rule), () -> attempt + ": expected a rule code beginning with " + rule
                + " but got " + r.ruleCode + " - " + r.message);
        assertNotNull(r.message, attempt + ": rejection message is null");
        assertFalse(r.message.trim().isEmpty(), attempt + ": rejection message is empty");
    }

    private void assertNothingChanged(String studentId, String sectionId, int enrolledBefore) {
        assertFalse(registry.sectionIdsFor(studentId).contains(sectionId),
                sectionId + " must not be on the schedule of " + studentId + " after a rejection");
        assertEquals(enrolledBefore, registry.sections.get(sectionId).enrolled(),
                "a rejected attempt must not take a seat in " + sectionId);
    }

    // =====================================================================
    // R2.2 - isPassingGrade
    // =====================================================================

    @ParameterizedTest(name = "[{index}] grade {0} satisfies a prerequisite")
    @ValueSource(strings = {"A+", "A", "A-", "B+", "B", "C+", "C", "D+"})
    @DisplayName("R2.2 - grades better than D satisfy a prerequisite (valid partition)")
    void r2_2_gradesBetterThanD_arePassing(String grade) {
        assertTrue(RegistrationRules.isPassingGrade(grade), grade + " is better than D and must satisfy a prerequisite");
    }

    @Test
    @DisplayName("R2.2 - grade D, the lowest passing grade, satisfies a prerequisite (boundary, valid side)")
    void r2_2_gradeD_isPassing() {
        assertTrue(RegistrationRules.isPassingGrade("D"), "D is the lowest grade that satisfies a prerequisite");
    }

    @Test
    @DisplayName("R2.2 - grade F, the grade just below D, does not satisfy a prerequisite (boundary, invalid side)")
    void r2_2_gradeF_isNotPassing() {
        assertFalse(RegistrationRules.isPassingGrade("F"), "F is below D and must not satisfy a prerequisite");
    }

    @ParameterizedTest(name = "[{index}] record entry {0} does not satisfy a prerequisite")
    @ValueSource(strings = {"W", "DN", "IP"})
    @DisplayName("R2.1/R2.2 - record entries that are not a grade of D or better (withdrawn, denied, in progress) do not satisfy a prerequisite (invalid partition)")
    void r2_2_nonGradeEntries_areNotPassing(String entry) {
        assertFalse(RegistrationRules.isPassingGrade(entry), entry + " is not a grade of D or better");
    }

    // =====================================================================
    // R2.1 / R2.2 - hasSatisfiedPrerequisites
    // =====================================================================

    @Test
    @DisplayName("R2.1 - course with no prerequisites is open to a student with an empty record (valid partition: zero prerequisites)")
    void r2_1_noPrerequisites_satisfiedByEmptyRecord() {
        Student s = studentWith(record());
        Course c = courseWith("CS1111");
        assertTrue(RegistrationRules.hasSatisfiedPrerequisites(s, c));
    }

    @ParameterizedTest(name = "[{index}] IS1241 graded {0} -> satisfied = {1}")
    @CsvSource({
        "A,  true",
        "C,  true",
        "D+, true",
        "D,  true",
        "F,  false"
    })
    @DisplayName("R2.1/R2.2 - single prerequisite completed with a given grade is satisfied only for D or better (D/F boundary on both sides)")
    void r2_singlePrerequisite_byGrade(String grade, boolean expected) {
        Student s = studentWith(record("IS1130", "A", "IS1235", "A", "IS1241", grade));
        Course c = courseWith("IS1476", "IS1241");
        assertEquals(expected, RegistrationRules.hasSatisfiedPrerequisites(s, c),
                "IS1476 requires IS1241; student has IS1241:" + grade);
    }

    @Test
    @DisplayName("R2.1 - single prerequisite not on the record is not satisfied (invalid partition: not completed)")
    void r2_1_prerequisiteNotOnRecord_notSatisfied() {
        Student s = studentWith(record("IS1130", "A", "IS1235", "A"));
        Course c = courseWith("IS1476", "IS1241");
        assertFalse(RegistrationRules.hasSatisfiedPrerequisites(s, c));
    }

    @Test
    @DisplayName("R2.1/R2.2 - all three prerequisites completed with exactly D are satisfied (boundary, valid side, several prerequisites)")
    void r2_allThreePrerequisitesAtD_satisfied() {
        Student s = studentWith(record("IS1241", "D", "IS1290", "D", "IS1337", "D"));
        Course c = courseWith("IS1480", "IS1241", "IS1290", "IS1337");
        assertTrue(RegistrationRules.hasSatisfiedPrerequisites(s, c));
    }

    @ParameterizedTest(name = "[{index}] {0} not on record -> not satisfied")
    @ValueSource(strings = {"IS1241", "IS1290", "IS1337"})
    @DisplayName("R2.1 - every prerequisite must be completed: one of three missing (first, middle and last position) is not satisfied")
    void r2_1_oneOfThreeMissing_notSatisfied(String missing) {
        Map<String, String> rec = record("IS1241", "A", "IS1290", "A", "IS1337", "A");
        rec.remove(missing);
        Student s = studentWith(rec);
        Course c = courseWith("IS1480", "IS1241", "IS1290", "IS1337");
        assertFalse(RegistrationRules.hasSatisfiedPrerequisites(s, c), missing + " is missing");
    }

    @ParameterizedTest(name = "[{index}] {0} graded F -> not satisfied")
    @ValueSource(strings = {"IS1241", "IS1290", "IS1337"})
    @DisplayName("R2.1/R2.2 - one of three prerequisites failed with F while the others are passed is not satisfied")
    void r2_oneOfThreeFailed_notSatisfied(String failed) {
        Map<String, String> rec = record("IS1241", "A", "IS1290", "A", "IS1337", "A");
        rec.put(failed, "F");
        Student s = studentWith(rec);
        Course c = courseWith("IS1480", "IS1241", "IS1290", "IS1337");
        assertFalse(RegistrationRules.hasSatisfiedPrerequisites(s, c), failed + " was failed with F");
    }

    @Test
    @DisplayName("R2.1 - none of several prerequisites completed is not satisfied")
    void r2_1_noneOfSeveralCompleted_notSatisfied() {
        Student s = studentWith(record("CS1111", "A"));
        Course c = courseWith("IS1220", "IS1130", "CS1242");
        assertFalse(RegistrationRules.hasSatisfiedPrerequisites(s, c));
    }

    @Test
    @DisplayName("R2.1 - only the course's own prerequisites are required: IS1241 passed (its own prerequisites not on record) satisfies IS1476")
    void r2_1_onlyDirectPrerequisitesRequired() {
        Student s = studentWith(record("IS1241", "B"));
        Course c = courseWith("IS1476", "IS1241");
        assertTrue(RegistrationRules.hasSatisfiedPrerequisites(s, c));
    }

    // =====================================================================
    // R2.1 / R2.2 - missingPrerequisites
    // =====================================================================

    @Test
    @DisplayName("R2.1 - missingPrerequisites names the prerequisite that is not on record and not the one that is completed")
    void r2_1_missingPrerequisites_namesOnlyTheMissingOne() {
        Student s = studentWith(record("IS1130", "B"));
        Course c = courseWith("IS1220", "IS1130", "CS1242");
        String missing = RegistrationRules.missingPrerequisites(s, c);
        assertNotNull(missing);
        assertTrue(missing.contains("CS1242"), "should name CS1242 but was: " + missing);
        assertFalse(missing.contains("IS1130"), "should not name the completed IS1130 but was: " + missing);
    }

    @Test
    @DisplayName("R2.2 - missingPrerequisites names a prerequisite failed with F (boundary, invalid side)")
    void r2_2_missingPrerequisites_namesFailedPrerequisite() {
        Student s = studentWith(record("IS1130", "A", "CS1242", "F"));
        Course c = courseWith("IS1220", "IS1130", "CS1242");
        String missing = RegistrationRules.missingPrerequisites(s, c);
        assertNotNull(missing);
        assertTrue(missing.contains("CS1242"), "should name CS1242 (graded F) but was: " + missing);
        assertFalse(missing.contains("IS1130"), "should not name IS1130 (graded A) but was: " + missing);
    }

    @Test
    @DisplayName("R2.2 - missingPrerequisites does not name prerequisites passed with exactly D (boundary, valid side)")
    void r2_2_missingPrerequisites_doesNotNamePrerequisitesAtD() {
        Student s = studentWith(record("IS1130", "D", "CS1242", "D"));
        Course c = courseWith("IS1220", "IS1130", "CS1242");
        String missing = RegistrationRules.missingPrerequisites(s, c);
        if (missing != null) {
            assertFalse(missing.contains("IS1130"), "IS1130 passed with D must not be listed: " + missing);
            assertFalse(missing.contains("CS1242"), "CS1242 passed with D must not be listed: " + missing);
        }
    }

    @Test
    @DisplayName("R2.1 - missingPrerequisites names every missing prerequisite when several are missing")
    void r2_1_missingPrerequisites_namesEveryMissingOne() {
        Student s = studentWith(record("IS1241", "B"));
        Course c = courseWith("IS1480", "IS1241", "IS1290", "IS1337");
        String missing = RegistrationRules.missingPrerequisites(s, c);
        assertNotNull(missing);
        assertAll(
            () -> assertTrue(missing.contains("IS1290"), "should name IS1290: " + missing),
            () -> assertTrue(missing.contains("IS1337"), "should name IS1337: " + missing),
            () -> assertFalse(missing.contains("IS1241"), "should not name the completed IS1241: " + missing));
    }

    // =====================================================================
    // R2 - rule function on seed students and catalogue courses
    // =====================================================================

    @ParameterizedTest(name = "[{index}] student {0} and course {1} -> satisfied = {2} ({3})")
    @CsvSource({
        "440103, IS1476, true,  IS1241 passed with D",
        "440103, IS1341, true,  CS1322 passed with D",
        "440103, IS1310, true,  IS1241 passed with D",
        "440103, IS1220, true,  IS1130 and CS1242 both passed with C",
        "440103, IS1474, false, IS1220 not on record",
        "440105, IS1220, false, IS1130 passed but CS1242 not on record",
        "440105, IS1341, false, CS1322 not on record",
        "440105, IS1476, true,  IS1241 passed with C",
        "440102, IS1480, false, IS1241 and IS1290 passed but IS1337 not on record",
        "440102, IS1337, true,  IS1321 passed with A",
        "440101, IS1480, true,  all three prerequisites passed",
        "440106, IS1489, true,  IS1330 passed with C",
        "440104, IS1382, false, IS1310 not on record",
        "440104, CS1111, true,  course has no prerequisites"
    })
    @DisplayName("R2.1/R2.2 - hasSatisfiedPrerequisites on seed students and catalogue courses (partitions found in the seed data)")
    void r2_seedData_hasSatisfiedPrerequisites(String studentId, String courseCode, boolean expected, String reason) {
        Student s = registry.students.get(studentId);
        Course c = registry.courses.get(courseCode);
        assertNotNull(s, "seed student " + studentId + " not loaded");
        assertNotNull(c, "catalogue course " + courseCode + " not loaded");
        assertEquals(expected, RegistrationRules.hasSatisfiedPrerequisites(s, c), reason);
    }

    // =====================================================================
    // R2 - through Registry.register
    // =====================================================================

    @ParameterizedTest(name = "[{index}] 440103 registers in {0} - {1}")
    @CsvSource({
        "IS1476-01, prerequisite IS1241 passed with D",
        "IS1341-01, prerequisite CS1322 passed with D",
        "IS1330-01, prerequisite CS1322 passed with D"
    })
    @DisplayName("R2.2 via Registry.register - seed student 440103 whose prerequisite grade is exactly D is registered (boundary, valid side)")
    void r2_register_seedStudentWithD_isAccepted(String sectionId, String reason) {
        RegistrationResult r = registry.register("440103", sectionId);
        assertAccepted(r, "440103 -> " + sectionId + " (" + reason + ")");
        assertTrue(registry.sectionIdsFor("440103").contains(sectionId), sectionId + " should be on the schedule");
    }

    @Test
    @DisplayName("R2.1 via Registry.register - 440103 is rejected from IS1474-01 with R2 because prerequisite IS1220 is not on the record; no seat is taken")
    void r2_register_prerequisiteNotOnRecord_isRejected() {
        int before = registry.sections.get("IS1474-01").enrolled();
        RegistrationResult r = registry.register("440103", "IS1474-01");
        assertRejectedBy("R2", r, "440103 -> IS1474-01");
        assertNothingChanged("440103", "IS1474-01", before);
    }

    @Test
    @DisplayName("R2.1 via Registry.register - 440105 is rejected from IS1220-01 with R2: IS1130 passed but the second prerequisite CS1242 is missing")
    void r2_register_oneOfTwoMissing_isRejected() {
        int before = registry.sections.get("IS1220-01").enrolled();
        RegistrationResult r = registry.register("440105", "IS1220-01");
        assertRejectedBy("R2", r, "440105 -> IS1220-01");
        assertNothingChanged("440105", "IS1220-01", before);
    }

    @Test
    @DisplayName("R2.1 via Registry.register - 440102 is rejected from IS1480-01 with R2: IS1241 and IS1290 passed but the third prerequisite IS1337 is missing")
    void r2_register_oneOfThreeMissing_isRejected() {
        int before = registry.sections.get("IS1480-01").enrolled();
        RegistrationResult r = registry.register("440102", "IS1480-01");
        assertRejectedBy("R2", r, "440102 -> IS1480-01");
        assertNothingChanged("440102", "IS1480-01", before);
    }

    @Test
    @DisplayName("R2.1 via Registry.register - prerequisite IS1337 registered this term is not completed, so 440102 is rejected from IS1460-01 with R2")
    void r2_register_prerequisiteOnlyRegisteredThisTerm_isRejected() {
        givenRegistered("440102", "IS1337-01");
        int before = registry.sections.get("IS1460-01").enrolled();
        RegistrationResult r = registry.register("440102", "IS1460-01");
        assertRejectedBy("R2", r, "440102 -> IS1460-01 while IS1337-01 is only on the current schedule");
        assertNothingChanged("440102", "IS1460-01", before);
    }

    @ParameterizedTest(name = "[{index}] IS1241 graded {0} -> registered in IS1476-01")
    @ValueSource(strings = {"C", "D+", "D"})
    @DisplayName("R2.2 via Registry.register - prerequisite IS1241 graded D or better: registration in IS1476-01 is accepted (valid partition and boundary D)")
    void r2_register_prerequisiteDOrBetter_isAccepted(String grade) {
        replaceRecordOf("440105", record("CS1111", "B", "IS1130", "B", "IS1235", "C+", "IS1241", grade));
        RegistrationResult r = registry.register("440105", "IS1476-01");
        assertAccepted(r, "440105 with IS1241:" + grade + " -> IS1476-01");
    }

    @Test
    @DisplayName("R2.2 via Registry.register - prerequisite IS1241 graded F: registration in IS1476-01 is rejected with R2 (boundary, invalid side)")
    void r2_register_prerequisiteF_isRejected() {
        replaceRecordOf("440105", record("CS1111", "B", "IS1130", "B", "IS1235", "C+", "IS1241", "F"));
        int before = registry.sections.get("IS1476-01").enrolled();
        RegistrationResult r = registry.register("440105", "IS1476-01");
        assertRejectedBy("R2", r, "440105 with IS1241:F -> IS1476-01");
        assertNothingChanged("440105", "IS1476-01", before);
    }

    @Test
    @DisplayName("R2.1/R2.2 via Registry.register - both prerequisites of IS1220 passed with exactly D: registration in IS1220-01 is accepted (boundary, valid side)")
    void r2_register_twoPrerequisitesAtD_isAccepted() {
        replaceRecordOf("440105", record("IS1130", "D", "CS1242", "D"));
        RegistrationResult r = registry.register("440105", "IS1220-01");
        assertAccepted(r, "440105 with IS1130:D and CS1242:D -> IS1220-01");
    }

    @Test
    @DisplayName("R2.1/R2.2 via Registry.register - IS1130 passed but CS1242 graded F: registration in IS1220-01 is rejected with R2 (boundary, invalid side)")
    void r2_register_secondPrerequisiteF_isRejected() {
        replaceRecordOf("440105", record("IS1130", "A", "CS1242", "F"));
        int before = registry.sections.get("IS1220-01").enrolled();
        RegistrationResult r = registry.register("440105", "IS1220-01");
        assertRejectedBy("R2", r, "440105 with IS1130:A and CS1242:F -> IS1220-01");
        assertNothingChanged("440105", "IS1220-01", before);
    }

    @Test
    @DisplayName("R2.1 + N1 - the R2 rejection of 440102 from IS1480-01 names the missing prerequisite IS1337 so the student can act on it")
    void r2_register_messageNamesMissingPrerequisite() {
        RegistrationResult r = registry.register("440102", "IS1480-01");
        assertRejectedBy("R2", r, "440102 -> IS1480-01");
        assertTrue(r.message.contains("IS1337"), () -> "message should name IS1337 but was: " + r.message);
    }

    @Test
    @DisplayName("Section 5 rule order - R2 is applied before R4: 440103 is rejected from IS1382-01 for the missing prerequisite IS1310 although it also clashes with IS1330-01")
    void r2_register_appliedBeforeR4() {
        givenRegistered("440103", "IS1330-01");
        RegistrationResult r = registry.register("440103", "IS1382-01");
        assertRejectedBy("R2", r, "440103 -> IS1382-01 (missing IS1310 and THU clash with IS1330-01)");
    }

    // =====================================================================
    // R4.2 - MeetingTime.overlaps and hasTimeConflict on single slots
    // =====================================================================

    static Stream<Arguments> proposedSlotsAgainstMon1000To1120() {
        return Stream.of(
            Arguments.of("MON", "08:40", "10:00", false, "ends at the exact minute the scheduled slot begins - touching is not a conflict"),
            Arguments.of("MON", "08:41", "10:01", true,  "overlaps the start of the scheduled slot by one minute"),
            Arguments.of("MON", "08:39", "09:59", false, "ends one minute before the scheduled slot begins"),
            Arguments.of("MON", "11:20", "12:40", false, "begins at the exact minute the scheduled slot ends - touching is not a conflict"),
            Arguments.of("MON", "11:19", "12:39", true,  "overlaps the end of the scheduled slot by one minute"),
            Arguments.of("MON", "11:21", "12:41", false, "begins one minute after the scheduled slot ends"),
            Arguments.of("MON", "10:00", "11:20", true,  "identical times on the same day"),
            Arguments.of("MON", "10:30", "11:00", true,  "lies wholly inside the scheduled slot"),
            Arguments.of("MON", "09:00", "12:00", true,  "wholly contains the scheduled slot"),
            Arguments.of("MON", "10:00", "10:30", true,  "same start time and ends earlier"),
            Arguments.of("MON", "10:50", "11:20", true,  "same end time and starts later"),
            Arguments.of("TUE", "10:00", "11:20", false, "identical times on a different day"),
            Arguments.of("WED", "10:30", "11:00", false, "would lie inside the slot but is on a different day")
        );
    }

    @ParameterizedTest(name = "[{index}] {0} {1}-{2} vs MON 10:00-11:20 -> overlaps = {3} ({4})")
    @MethodSource("proposedSlotsAgainstMon1000To1120")
    @DisplayName("R4.2 - MeetingTime.overlaps: same day and overlapping time, touching endpoints and one-minute boundaries on both sides, checked in both directions")
    void r4_2_meetingTimeOverlaps(String day, String start, String end, boolean expected, String description) {
        MeetingTime scheduled = slot("MON", "10:00", "11:20");
        MeetingTime proposed = slot(day, start, end);
        assertAll(description,
            () -> assertEquals(expected, proposed.overlaps(scheduled), "proposed.overlaps(scheduled)"),
            () -> assertEquals(expected, scheduled.overlaps(proposed), "scheduled.overlaps(proposed)"));
    }

    @ParameterizedTest(name = "[{index}] {0} {1}-{2} vs MON 10:00-11:20 -> conflict = {3} ({4})")
    @MethodSource("proposedSlotsAgainstMon1000To1120")
    @DisplayName("R4.1/R4.2 - RegistrationRules.hasTimeConflict on one scheduled and one proposed slot: same partitions and boundaries as R4.2")
    void r4_hasTimeConflict_singleSlots(String day, String start, String end, boolean expected, String description) {
        List<MeetingTime> scheduled = slots(slot("MON", "10:00", "11:20"));
        List<MeetingTime> proposed = slots(slot(day, start, end));
        assertEquals(expected, RegistrationRules.hasTimeConflict(scheduled, proposed), description);
    }

    @Test
    @DisplayName("R4.2 (support) - MeetingTime.parse reads SUN 10:50-11:40 as day SUN, minute 650 to minute 700, so seed-data boundaries are exact")
    void r4_2_parseGivesExactMinutes() {
        MeetingTime t = MeetingTime.parse("SUN 10:50-11:40");
        assertAll(
            () -> assertEquals("SUN", t.day),
            () -> assertEquals(650, t.startMinute),
            () -> assertEquals(700, t.endMinute));
    }

    // =====================================================================
    // R4.1 / R4.2 - hasTimeConflict on several slots
    // =====================================================================

    @Test
    @DisplayName("R4.1 - empty schedule: a proposed section cannot conflict with anything (valid partition)")
    void r4_1_emptySchedule_noConflict() {
        List<MeetingTime> proposed = slots(slot("SUN", "08:00", "09:20"), slot("TUE", "08:00", "09:20"));
        assertFalse(RegistrationRules.hasTimeConflict(new ArrayList<MeetingTime>(), proposed));
    }

    @Test
    @DisplayName("R4.1/R4.2 - several scheduled and proposed slots with a clash on one day only (second proposed slot vs last scheduled slot) is a conflict")
    void r4_severalSlots_clashOnOneDayOnly_isConflict() {
        List<MeetingTime> scheduled = slots(
                slot("SUN", "08:00", "09:20"), slot("TUE", "08:00", "09:20"),
                slot("MON", "10:00", "11:20"), slot("WED", "10:00", "11:20"));
        List<MeetingTime> proposed = slots(slot("SUN", "13:00", "14:20"), slot("WED", "11:00", "12:20"));
        assertTrue(RegistrationRules.hasTimeConflict(scheduled, proposed));
    }

    @Test
    @DisplayName("R4.2 - several slots that only touch end-to-start or meet on other days are not a conflict")
    void r4_2_severalSlots_onlyTouchingOrOtherDays_noConflict() {
        List<MeetingTime> scheduled = slots(
                slot("SUN", "10:00", "10:50"), slot("TUE", "10:00", "10:50"), slot("THU", "10:00", "10:50"));
        List<MeetingTime> proposed = slots(
                slot("SUN", "10:50", "11:40"), slot("TUE", "09:10", "10:00"), slot("MON", "10:00", "10:50"));
        assertFalse(RegistrationRules.hasTimeConflict(scheduled, proposed));
    }

    @ParameterizedTest(name = "[{index}] {0} vs {1} -> conflict = {2} ({3})")
    @CsvSource({
        "IS1382-01, IS1341-01, false, IS1382 ends at 10:50 and IS1341 starts at 10:50 on SUN TUE THU (touching)",
        "IS1474-01, IS1341-01, false, IS1474 ends at 10:50 and IS1341 starts at 10:50 on SUN TUE (touching)",
        "IS1476-01, IS1474-01, false, 10-minute gap between 09:20 and 09:30 on SUN TUE",
        "IS1372-01, IS1489-01, false, 10-minute gap between 09:20 and 09:30 on MON WED",
        "IS1480-01, IS1460-01, false, identical times 13:00-14:20 on different days",
        "IS1476-01, IS1372-01, false, identical times 08:00-09:20 on different days",
        "IS1474-01, IS1382-01, true,  IS1382 10:00-10:50 lies inside IS1474 09:30-10:50 on SUN TUE",
        "IS1330-01, IS1341-01, true,  THU 08:00-11:20 overlaps THU 10:50-11:40 (clash on one day only)",
        "IS1330-01, IS1382-01, true,  THU 10:00-10:50 lies inside THU 08:00-11:20",
        "IS1480-01, IS1478-02, true,  identical times on MON WED 13:00-14:20",
        "IS1341-01, IS1478-01, true,  SUN TUE 10:50-11:40 overlaps 11:00-12:20",
        "IS1489-01, IS1476-02, true,  MON WED 09:30-10:50 overlaps 10:00-11:20",
        "IS1476-02, IS1337-01, true,  MON WED 10:00-11:20 overlaps 11:00-12:20"
    })
    @DisplayName("R4.1/R4.2 - hasTimeConflict on seed-data section timetables, each pair checked in both orders")
    void r4_seedSections_hasTimeConflict(String a, String b, boolean expected, String description) {
        Section sa = registry.sections.get(a);
        Section sb = registry.sections.get(b);
        assertNotNull(sa, "seed section " + a + " not loaded");
        assertNotNull(sb, "seed section " + b + " not loaded");
        assertAll(description,
            () -> assertEquals(expected, RegistrationRules.hasTimeConflict(sa.meetings, sb.meetings),
                    a + " scheduled, " + b + " proposed"),
            () -> assertEquals(expected, RegistrationRules.hasTimeConflict(sb.meetings, sa.meetings),
                    b + " scheduled, " + a + " proposed"));
    }

    // =====================================================================
    // R4 - through Registry.register
    // =====================================================================

    @ParameterizedTest(name = "[{index}] {0}: {1} then {2} -> accepted ({3})")
    @CsvSource({
        "440102, IS1382-01, IS1341-01, IS1341 starts at 10:50 exactly when IS1382 ends on SUN TUE THU",
        "440102, IS1341-01, IS1382-01, IS1382 ends at 10:50 exactly when IS1341 begins on SUN TUE THU",
        "440102, IS1474-01, IS1341-01, IS1341 starts at 10:50 exactly when IS1474 ends on SUN TUE",
        "440106, IS1476-01, IS1474-01, 10-minute gap between 09:20 and 09:30 on SUN TUE",
        "440106, IS1372-01, IS1489-01, 10-minute gap between 09:20 and 09:30 on MON WED",
        "440101, IS1480-01, IS1460-01, identical times 13:00-14:20 on different days"
    })
    @DisplayName("R4.2 via Registry.register - a section that only touches end-to-start, leaves a gap or meets on other days is accepted")
    void r4_register_noConflict_isAccepted(String studentId, String first, String second, String description) {
        givenRegistered(studentId, first);
        RegistrationResult r = registry.register(studentId, second);
        assertAccepted(r, studentId + " -> " + second + " after " + first + " (" + description + ")");
        List<String> ids = registry.sectionIdsFor(studentId);
        assertTrue(ids.contains(first) && ids.contains(second),
                "both " + first + " and " + second + " should be on the schedule but was " + ids);
    }

    @ParameterizedTest(name = "[{index}] {0}: {1} then {2} -> rejected with R4 ({3})")
    @CsvSource({
        "440102, IS1382-01, IS1474-01, IS1474 09:30-10:50 contains IS1382 10:00-10:50 on SUN TUE",
        "440104, IS1330-01, IS1341-01, THU 10:50-11:40 overlaps THU 08:00-11:20 - clash on one day only",
        "440104, IS1341-01, IS1478-01, SUN TUE 11:00-12:20 overlaps 10:50-11:40",
        "440101, IS1480-01, IS1478-02, identical times on MON WED 13:00-14:20"
    })
    @DisplayName("R4.1 via Registry.register - a section clashing with one already on the schedule is rejected with R4; schedule and seats unchanged")
    void r4_register_conflict_isRejected(String studentId, String first, String second, String description) {
        givenRegistered(studentId, first);
        int before = registry.sections.get(second).enrolled();
        RegistrationResult r = registry.register(studentId, second);
        assertRejectedBy("R4", r, studentId + " -> " + second + " after " + first + " (" + description + ")");
        assertNothingChanged(studentId, second, before);
        assertTrue(registry.sectionIdsFor(studentId).contains(first),
                first + " must stay on the schedule after the rejected attempt");
    }

    @ParameterizedTest(name = "[{index}] IS1382-01 on schedule, IS1474-01 retimed to SUN {0}-{1} -> accepted ({2})")
    @CsvSource({
        "08:40, 10:00, ends at the exact minute IS1382-01 begins",
        "10:50, 12:10, begins at the exact minute IS1382-01 ends"
    })
    @DisplayName("R4.2 via Registry.register - a session that ends when another begins (on either side of a scheduled slot) does not conflict and is accepted (boundary, valid side)")
    void r4_register_touchingBoundary_isAccepted(String start, String end, String description) {
        givenRegistered("440102", "IS1382-01");
        replaceTimetableOf("IS1474-01", slot("SUN", start, end));
        RegistrationResult r = registry.register("440102", "IS1474-01");
        assertAccepted(r, "440102 -> IS1474-01 at SUN " + start + "-" + end + " (" + description + ")");
    }

    @ParameterizedTest(name = "[{index}] IS1382-01 on schedule, IS1474-01 retimed to SUN {0}-{1} -> rejected with R4 ({2})")
    @CsvSource({
        "08:41, 10:01, overlaps the start of IS1382-01 by one minute",
        "10:49, 12:09, overlaps the end of IS1382-01 by one minute"
    })
    @DisplayName("R4.2 via Registry.register - a one-minute overlap on either side of a scheduled slot is a conflict and is rejected with R4 (boundary, invalid side)")
    void r4_register_oneMinuteOverlap_isRejected(String start, String end, String description) {
        givenRegistered("440102", "IS1382-01");
        replaceTimetableOf("IS1474-01", slot("SUN", start, end));
        int before = registry.sections.get("IS1474-01").enrolled();
        RegistrationResult r = registry.register("440102", "IS1474-01");
        assertRejectedBy("R4", r, "440102 -> IS1474-01 at SUN " + start + "-" + end + " (" + description + ")");
        assertNothingChanged("440102", "IS1474-01", before);
    }

    @Test
    @DisplayName("R4.1 via Registry.register - the clash is checked against every section on the schedule: IS1474-01 clashes with the second section IS1382-01, not the first, and is rejected")
    void r4_register_conflictWithSecondScheduledSection_isRejected() {
        givenRegistered("440102", "IS1476-01");
        givenRegistered("440102", "IS1382-01");
        int before = registry.sections.get("IS1474-01").enrolled();
        RegistrationResult r = registry.register("440102", "IS1474-01");
        assertRejectedBy("R4", r, "440102 -> IS1474-01 with IS1476-01 and IS1382-01 on the schedule");
        assertNothingChanged("440102", "IS1474-01", before);
    }

    @Test
    @DisplayName("R4.1 via Registry.register - once the clashing section IS1382-01 is dropped it is no longer on the schedule, so IS1474-01 is accepted")
    void r4_register_afterDroppingClashingSection_isAccepted() {
        givenRegistered("440102", "IS1382-01");
        RegistrationResult d = registry.drop("440102", "IS1382-01");
        assertNotNull(d, "Precondition: drop returned null");
        assertTrue(d.success, () -> "Precondition failed: drop of IS1382-01 rejected with " + d.ruleCode + " - " + d.message);
        RegistrationResult r = registry.register("440102", "IS1474-01");
        assertAccepted(r, "440102 -> IS1474-01 after dropping IS1382-01");
    }

    @Test
    @DisplayName("R4.1 via Registry.register - only the student's own schedule counts: IS1478-01 clashes with IS1341-01 on another student's schedule and is still accepted")
    void r4_register_otherStudentsScheduleIgnored_isAccepted() {
        givenRegistered("440104", "IS1341-01");
        RegistrationResult r = registry.register("440102", "IS1478-01");
        assertAccepted(r, "440102 -> IS1478-01 while 440104 holds IS1341-01");
    }
}
