import registration.*;
import java.time.LocalDate;
import java.util.*;

/** Supplemental test design prepared with AI; all fixtures are synthetic. */
public class R1R6Supplement {
    static int failures = 0;
    static Registry fixture(double gpa, int completed, int current, String grade, boolean late) {
        Registry r = new Registry();
        LocalDate start = LocalDate.of(2026, 9, 1);
        r.term = new Term("Synthetic term", start, start.plusDays(7), start.plusDays(30));
        r.today = late ? start.plusDays(8) : start.plusDays(1);
        r.students.put("S", new Student("S", "Synthetic student", gpa, completed,
            grade == null ? Map.of() : Map.of("NEW", grade)));
        r.courses.put("OLD", new Course("OLD", "Existing load", current, List.of()));
        r.courses.put("NEW", new Course("NEW", "Candidate", 3, List.of()));
        r.sections.put("OLD-1", new Section("OLD-1", "OLD", 10, List.of(), 1));
        r.sections.put("NEW-1", new Section("NEW-1", "NEW", 10, List.of(), 0));
        r.sectionIdsFor("S").add("OLD-1");
        return r;
    }
    static void test(String id, String req, String method, String condition,
                     double gpa, int completed, int current, String grade, boolean late,
                     String expected, String defect) {
        Registry r = fixture(gpa, completed, current, grade, late);
        String actual = r.register("S", "NEW-1").ruleCode;
        boolean pass = expected.equals(actual);
        if (!pass) failures++;
        String input = "GPA=" + gpa + "; completed=" + completed + "; load=" + current + "+3; prior=" + grade + "; late=" + late;
        System.out.println(String.join("\t", id, req, method, condition, input, expected, actual,
            pass ? "PASS" : "FAIL", pass ? "-" : defect));
    }
    public static void main(String[] args) {
        System.out.println("ID\tRequirement\tTechnique\tCondition\tInput (synthetic)\tExpected\tActual\tResult\tDefect");
        test("SUP-01", "R1.1 / 1.4", "BVA", "Repeat below limit", 3,80,14,"D",false,"OK","DEF-07");
        test("SUP-02", "R1.1 / 1.4", "BVA", "Repeat exactly at limit", 3,80,15,"D",false,"OK","DEF-07");
        test("SUP-03", "R1.1 / 1.4", "BVA", "Repeat above limit", 3,80,16,"D",false,"R1-CREDIT-LIMIT","DEF-07");
        test("SUP-04", "R1.2 / 1.1", "Decision table / BVA", "Warning and graduating below 12", 1.85,119,8,null,false,"OK","DEF-07");
        test("SUP-05", "R1.2 / 1.1", "Decision table / BVA", "Warning and graduating at 12", 1.85,119,9,null,false,"OK","DEF-07");
        test("SUP-06", "R1.2 / 1.1", "Decision table / BVA", "Warning and graduating above 12", 1.85,119,10,null,false,"R1-CREDIT-LIMIT","DEF-07");
        test("SUP-07", "R6.1 / 2.2", "EP", "A-minus blocks repeat", 3,80,6,"A-",false,"R6-REPEAT","DEF-08");
        test("SUP-08", "R6.1 / 5.2", "EP", "Failed course can be repeated (F synthetic)", 3,80,6,"F",false,"OK","REVIEW");
        test("SUP-09", "R1 / R5 / R6 / 6.1", "Decision table", "Late repeat with excessive credits: R1 first", 3,80,16,"D",true,"R1-CREDIT-LIMIT","DEF-04");
        test("SUP-10", "R5 / R6 / 6.1", "Decision table", "Late repeat at allowed load with prior C: R5 first", 3,80,6,"C",true,"R5-ADD-WINDOW","DEF-04");
        test("SUP-11", "R1.3 / R6 / 1.4", "BVA", "Graduating repeat exactly at 21", 3,119,18,"D",false,"OK","DEF-07");
        test("SUP-12", "R6.1 / 5.2", "EP", "No prior grade: first attempt", 3,80,6,null,false,"OK","REVIEW");
        System.err.println("Supplement: " + (12-failures) + "/12 passed, " + failures + " failed.");
        if (failures > 0) System.exit(1);
    }
}
