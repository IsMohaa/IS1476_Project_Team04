package qa;

import registration.Course;
import registration.DataLoader;
import registration.MeetingTime;
import registration.Registry;
import registration.Section;
import registration.Student;
import registration.Term;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Test data shared by the whole suite.
 *
 * seed() loads the client's seed files from data/ unchanged. Everything else in this
 * class builds ADDED test data in memory, so the seed files are never edited and every
 * test starts from a clean state. Any test that uses added data says so in its name.
 */
public final class Fixtures {

    private Fixtures() {
    }

    public static final Path DATA_DIRECTORY = Paths.get("data");

    // Seed students (data/students.txt)
    public static final String NAWAF = "440101";     // GPA 3.42, 119 credits -> graduating, limit 21
    public static final String SARA = "440102";      // GPA 3.05, 92 credits  -> standard, limit 18
    public static final String TURKI = "440103";     // GPA 1.85               -> academic warning, limit 12
    public static final String REEM = "440104";      // GPA 3.71, has IS1241 and IS1290 but not IS1337
    public static final String ABDULLAH = "440105";  // GPA 2.64, has IS1130 but not CS1242 or IS1220
    public static final String LAMA = "440106";      // GPA 2.98, has IS1241, IS1290 and IS1337

    /** A fresh registry loaded from the seed files. State lives in memory, so each call starts clean. */
    public static Registry seed() {
        try {
            return DataLoader.load(DATA_DIRECTORY);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read the seed data. Run the tests from the build folder.", e);
        }
    }

    /** An empty registry for added data. Term dates match the seed term; today is inside both windows. */
    public static Registry openTerm() {
        Registry registry = new Registry();
        registry.term = new Term("Test Term",
                LocalDate.of(2026, 8, 23), LocalDate.of(2026, 9, 3), LocalDate.of(2026, 11, 12));
        registry.today = LocalDate.of(2026, 8, 30);
        return registry;
    }

    /** Adds a course to the catalogue. */
    public static Course course(Registry registry, String code, int creditHours, String... prerequisites) {
        Course course = newCourse(code, creditHours, prerequisites);
        registry.courses.put(code, course);
        return course;
    }

    /** A course that is not in any registry, for testing the rule functions directly. */
    public static Course newCourse(String code, int creditHours, String... prerequisites) {
        return new Course(code, "Test course " + code, creditHours, new ArrayList<>(List.of(prerequisites)));
    }

    /** Adds a section. Meetings are written as in sections.txt, e.g. "SUN 10:00-10:50". */
    public static Section section(Registry registry, String id, String courseCode,
                                  int capacity, int seatsTaken, String... meetings) {
        Section section = new Section(id, courseCode, capacity, slots(meetings), seatsTaken);
        registry.sections.put(id, section);
        return section;
    }

    /** Adds a student. History entries are written as in students.txt, e.g. "IS1130:B". */
    public static Student student(Registry registry, String id, double gpa, int creditsCompleted,
                                  String... history) {
        Student student = newStudent(id, gpa, creditsCompleted, history);
        registry.students.put(id, student);
        return student;
    }

    /** A student who is not in any registry, for testing the rule functions directly. */
    public static Student newStudent(String id, double gpa, int creditsCompleted, String... history) {
        Map<String, String> completed = new LinkedHashMap<>();
        for (String entry : history) {
            String[] pair = entry.split(":");
            completed.put(pair[0], pair[1]);
        }
        return new Student(id, "Test student " + id, gpa, creditsCompleted, completed);
    }

    /** Parses meeting slots written as in sections.txt. */
    public static List<MeetingTime> slots(String... meetings) {
        List<MeetingTime> out = new ArrayList<>();
        for (String meeting : meetings) {
            out.add(MeetingTime.parse(meeting));
        }
        return out;
    }
}
