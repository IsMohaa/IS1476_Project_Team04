import registration.*;
import java.util.*;
import java.time.LocalDate;

// AI-generated diagnostic suite; not independently designed by a student.
public class AI_R1_R6 {
    static void check(String id,String req,String condition,String technique,String input,Object expected,Object actual,String defect) {
        boolean pass = Objects.equals(expected,actual);
        System.out.println(String.join("\t",id,req,condition,technique,input,String.valueOf(expected),String.valueOf(actual),pass?"PASS":"FAIL",pass?"-":defect));
    }
    static Student student(double gpa,int completed,String grade) {
        return new Student("AI-TEST","Synthetic test student",gpa,completed,grade==null?Map.of():Map.of("TEST",grade));
    }
    static Registry registry(int current, int add, String grade) {
        Registry r=new Registry(); r.today=LocalDate.of(2026,9,10);
        r.term=new Term("Test term",r.today,r.today.plusDays(7),r.today.plusDays(14));
        r.students.put("AI-TEST",student(3.0,80,grade));
        r.courses.put("OLD",new Course("OLD","Existing load",current,List.of()));
        r.courses.put("TEST",new Course("TEST","Candidate",add,List.of()));
        r.sections.put("OLD-1",new Section("OLD-1","OLD",10,List.of(),1));
        r.sections.put("TEST-1",new Section("TEST-1","TEST",10,List.of(),0));
        r.sectionIdsFor("AI-TEST").add("OLD-1"); return r;
    }
    public static void main(String[] args) {
        System.out.println("Case ID\tRequirement\tCondition\tTechnique\tInput / precondition\tExpected\tActual\tResult\tDefect ID");
        int i=0;
        for(int limit:new int[]{18,12,21}) for(int delta:new int[]{-1,0,1}) {
            String req=limit==18?"R1.1":limit==12?"R1.2":"R1.3";
            check("AI-R1-"+(++i),req,"Credit ceiling "+limit,"BVA","current="+(limit+delta-3)+", add=3, max="+limit,delta>0,RegistrationRules.exceedsCreditLimit(limit+delta-3,3,limit),"AI-D01");
        }
        for(double gpa:new double[]{1.99,2.00,2.01}) check("AI-R1-"+(++i),"R1.2","Warning GPA cutoff","BVA","GPA="+gpa+", completed=80",gpa<2?12:18,RegistrationRules.maxCreditsFor(student(gpa,80,null)),"AI-D02");
        for(int remaining:new int[]{20,21,22}) check("AI-R1-"+(++i),"R1.3","Graduating cutoff (client 1.2)","BVA","GPA=3.0, remaining="+remaining,remaining<=21,student(3,134-remaining,null).isGraduating(),"AI-D03");
        for(int completed:new int[]{0,113,133,134}) check("AI-R1-"+(++i),"R1.4","Degree total and remaining credits","EP/BVA","completed="+completed,134-completed,student(3,completed,null).creditsRemaining(),"AI-D04");
        for(double gpa:new double[]{1.85,3.0}) for(int completed:new int[]{80,119}) check("AI-R1-"+(++i),"R1.1/R1.2/R1.3; Section 5","Standing and graduation precedence (client 1.1)","Decision table","GPA="+gpa+", completed="+completed,gpa<2?12:134-completed<=21?21:18,RegistrationRules.maxCreditsFor(student(gpa,completed,null)),"AI-D05");
        i=0; for(String grade:new String[]{"A","B+","B","C+","C","D+","D"}) check("AI-R6-"+(++i),grade.startsWith("D")?"R6.2":"R6.1","Repeat policy","EP / ordered grade boundary","prior grade="+grade,!grade.startsWith("D"),RegistrationRules.isRepeatBlocked(student(3,80,grade),"TEST"),"AI-D06");
        Registry a=registry(15,3,null); check("AI-INT-1","R1.1","Accept exactly 18 credits","Integration","open term; normal student; 15+3; free seat; no prereqs/clashes","OK",a.register("AI-TEST","TEST-1").ruleCode,"AI-D01");
        Registry b=registry(16,3,"C"); check("AI-INT-2","Section 5; R1.1/R6.1","First rejecting rule","Decision table / integration","open term; 16+3 credits; prior C; free seat; no prereqs/clashes","R1-CREDIT-LIMIT",b.register("AI-TEST","TEST-1").ruleCode,"AI-D07");
        Registry c=registry(9,3,"C+"); check("AI-INT-3","R6.1","Repeat C+ below credit limit","Integration","open term; 9+3 credits; prior C+; free seat; no prereqs/clashes","R6-REPEAT",c.register("AI-TEST","TEST-1").ruleCode,"AI-D06");
        Registry d=registry(9,3,"D+"); check("AI-INT-4","R6.2","Repeat D+ below credit limit","Integration","open term; 9+3 credits; prior D+; free seat; no prereqs/clashes","OK",d.register("AI-TEST","TEST-1").ruleCode,"AI-D08");
    }
}
