import java.time.format.DateTimeFormatter;
import java.time.*;
import java.io.*;

public class Main {
    public static void main(String[] args)
            throws FileNotFoundException {

        Student s1 = new Student("leen", "123");
        Schedule schedule = new Schedule();

        Course c1 = new Course(
                "Java", "ICS108", "Eman",
                LocalDateTime.of(2026, 12, 1, 11, 0),
                LocalDateTime.of(2026, 12, 1, 13, 45),
                "mw", "22-339");

        s1.addCourse(c1);
        schedule.addCourse(c1);

        Course c2 = new Course("Calculus" , "MATH102" , "Munira" ,
                LocalDateTime.of(2026,12,1,9,0),
                LocalDateTime.of(2026,12,1,10,0),"utr","7-120");

        s1.addCourse(c2);
        schedule.addCourse(c2);

        Course c3 = new Course(
                "Physics", "PHYS102", "Ahmed",
                LocalDateTime.of(2026, 12, 1, 10, 0),
                LocalDateTime.of(2026, 12, 1, 10, 50),
                "utr", "6-125");

        s1.addCourse(c3);
        schedule.addCourse(c3);

        Course c4 = new Course(
                "English", "ENGL214", "Dawn",
                LocalDateTime.of(2026, 12, 1, 11, 0),
                LocalDateTime.of(2026, 12, 1, 11, 50),
                "utr", "7-122");

        s1.addCourse(c4);
        schedule.addCourse(c4);

        Course c5 = new Course(
                "Business", "BUS200", "Khalid",
                LocalDateTime.of(2026, 12, 1, 14, 0),
                LocalDateTime.of(2026, 12, 1, 15, 0),
                "mw", "24-1001");

        s1.addCourse(c5);
        schedule.addCourse(c5);

        Exam exam = new Exam(
                "Java Midterm",
                LocalDateTime.of(2026, 12, 2, 16, 0),
                LocalDateTime.of(2026, 12, 2, 18, 0),
                "high", c4);

        exam.setExamType("midterm");
        exam.setExamScore(95);
        exam.setCompleted();

        schedule.addActivity(exam);

        StudySession study = new StudySession(
                "Study Java",
                LocalDateTime.of(2026, 12, 3, 15, 0),
                LocalDateTime.of(2026, 12, 3, 17, 0),
                "normal");

        schedule.addActivity(study);

        Event event = new Event(
                "Workshop",
                LocalDateTime.of(2026, 12, 4, 14, 0),
                LocalDateTime.of(2026, 12, 4, 15, 0),
                "low", "academic");

        schedule.addActivity(event);
        Deadline deadline = new Deadline(
                "Java Project Submission",
                LocalDateTime.of(2026, 12, 5, 20, 0),
                LocalDateTime.of(2026, 12, 5, 23, 59),
                "high");

        schedule.addActivity(deadline);

        FileManager.saveCourses(s1.getCourseList());
        FileManager.saveActivities(schedule.getScheduleList());

        Student loadedStudent = new Student("leen", "123");
        Schedule loadedSchedule = new Schedule();

        FileManager.loadCourses(loadedStudent, loadedSchedule);
        FileManager.loadActivities(loadedSchedule, loadedStudent);

        for (Activity a : loadedSchedule.getScheduleList()) {
            if (!(a instanceof ClassSession)) {
                System.out.println(a.showCutely());
                System.out.println("Completed: " + a.isCompleted()+"\n");
            }
        }
        Dashboard dashboard = new Dashboard(loadedSchedule);

        DateTimeFormatter format =
                DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

        System.out.println("\n===== DASHBOARD =====");

        for (Activity a : dashboard.getUpcomingAct()) {

            System.out.println("Title: " + a.getActivityTitle());
            System.out.println("Type: " + a.getTypeName());
            System.out.println("Start: " + a.getStartTime().format(format));
            System.out.println("End: " + a.getEndTime().format(format));
            System.out.println("Priority: " + a.getPriority());
            System.out.println("-------------------------");


        }




    }
}