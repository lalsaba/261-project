import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Scanner;

public class FileManager {


    public static void saveAll(ArrayList<Course> courses,ArrayList<Activity> activities) throws FileNotFoundException{
        try{saveCourses(courses);} catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        try{saveActivities(activities);} catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
    public static void saveCourses(ArrayList<Course> courses) throws FileNotFoundException{
        PrintWriter writer = new PrintWriter("courses.txt");

        for(Course c : courses){
            writer.println(c.toFileString());
        }

        writer.close();
    }

    public static void saveActivities(ArrayList<Activity> activities) throws FileNotFoundException{
        PrintWriter writer = new PrintWriter("activities.txt");
        for (Activity a : activities){
            if (!(a instanceof ClassSession)) {
                writer.println(a.toFileString());
            }
        }

        writer.close();
    }


    public static void loadCourses(Student student, Schedule schedule) throws FileNotFoundException {

        File file = new File("courses.txt");

        if (!file.exists()) {
            return;
        }

        Scanner reader = new Scanner(file);

        while (reader.hasNextLine()) {
            String line = reader.nextLine();

            String[] data = line.split("\\|", -1);

            /*
            data 0 name
            data 1 code
            data 2 instructor
            data 3 start
            data 4 end
            data 5 meeting time
            data 6 location
             */
            //name code instructor start end meetingdays locations
            Course course = new Course(data[0], data[1], data[2], LocalDateTime.parse(data[3]), LocalDateTime.parse(data[4]), data[5], data[6]);

            student.addCourse(course);
            schedule.addCourse(course);
        }

        reader.close();
    }

    public static Course parseCourse(String line) {
        String[] data = line.split("\\|", -1);
        return new Course(data[0], data[1], data[2],
                LocalDateTime.parse(data[3]), LocalDateTime.parse(data[4]),
                data[5], data[6]);
    }

    public static ArrayList<Course> loadCatalog() throws FileNotFoundException {
        ArrayList<Course> catalog = new ArrayList<>();
        File file = new File("catalog.txt");
        if (!file.exists()) {
            return catalog;
        }
        Scanner reader = new Scanner(file);
        while (reader.hasNextLine()) {
            String line = reader.nextLine().trim();
            if (!line.isEmpty()) {
                catalog.add(parseCourse(line));
            }
        }
        reader.close();
        return catalog;
    }

    public static void loadActivities(Schedule schedule, Student student) throws FileNotFoundException {

        File file = new File("activities.txt");

        if (!file.exists()) {
            return;
        }

        Scanner reader = new Scanner(file);

        while (reader.hasNextLine()) {

            String line = reader.nextLine();
            String[] data = line.split("\\|", -1);
            /*
            data 0 type event study deadline exam etc
            data 1 title
            data 2 start
            data 3 end
            data 4 priority
            data 5 completed
             */

            String type = data[0];

            String title = data[1];
            LocalDateTime start = LocalDateTime.parse(data[2]);
            LocalDateTime end = LocalDateTime.parse(data[3]);
            String priority = data[4];

            Activity activity = null;

            if (type.equals("EVENT")) {

                activity = new Event(
                        title, start, end, priority, data[6]
                );

            } else if (type.equals("STUDY")) {

                activity = new StudySession(
                        title, start, end, priority
                );

            } else if (type.equals("DEADLINE")) {

                activity = new Deadline(
                        title,start,end,priority
                );

            } else if (type.equals("EXAM")) {

                Course course = null;

                for (Course c : student.getCourseList()) {
                    if (c.getCourseCode().equals(data[7])) {
                        course = c;
                        break;
                    }
                }

                if (course != null) {
                    Exam exam = new Exam(
                            title, start, end, priority,
                             course
                    );

                    exam.setExamType(data[6]);
                    exam.setExamScore(Integer.parseInt(data[8]));

                    activity = exam;
                }
            }

            if (activity != null) {
                if(Boolean.parseBoolean(data[5])){
                    activity.setCompleted();
                }
                schedule.addActivity(activity);
            }
        }

        reader.close();
    }

    public static void saveCatalog(ArrayList<Course> catalog) throws FileNotFoundException {
        PrintWriter writer = new PrintWriter("catalog.txt");
        for (Course c : catalog) {
            writer.println(c.toFileString());
        }
        writer.close();
    }

    public static void loadAll(Schedule schedule, Student student){
        try{
            loadCourses(student,schedule);
            loadActivities(schedule, student);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}

