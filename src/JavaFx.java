import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Optional;

public class JavaFx extends Application {
    private Student student;
    private Schedule schedule;
    private ArrayList<Course> catalog;
    private BorderPane root;


   //to save data after every set on action
    public void saveData() {
        try {
            FileManager.saveAll(student.getCourseList(), schedule.getScheduleList());
        } catch (FileNotFoundException ex) {
            throw new RuntimeException(ex);
        }
    }

    // to input from user
    private Optional<String> askText(String prompt) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setHeaderText(prompt);
        return dialog.showAndWait();
    }

    @Override
    public void start(Stage stage) {
        // create the data objects and load the saved data
        student = new Student("student name", "123");
        schedule = new Schedule();

        FileManager.loadAll(schedule, student);
        try { //to load course offering
            catalog = FileManager.loadCatalog();
        } catch (FileNotFoundException ex) {
            throw new RuntimeException(ex);
        }

        root = new BorderPane();

        //top bar w 10 spacing
        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(10));
        topBar.setStyle("-fx-background-color: #4a6fa5;");

        Label title = new Label("Student Organizer");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold");

        // to push the buttons to the right
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        //button add activity
        Button addActivityBtn = new Button("Add Activity");
            //popups for new activty
        addActivityBtn.setOnAction(e -> {
            Optional<String> type = askText("Enter activity type (Event, Deadline, StudySession):");
            Optional<String> name = askText("Enter activity name:");
            Optional<String> start = askText("Start time (e.g. 2026-12-01T13:00):");
            Optional<String> end = askText("End time (e.g. 2026-12-01T14:00):");
            Optional<String> priority = askText("Priority (high, normal, low):");

            if (type.isEmpty() || name.isEmpty() || start.isEmpty()
                    || end.isEmpty() || priority.isEmpty()) {
                return;
            }

            try {
                String kind = type.get().toLowerCase();
                String activityName = name.get();
                String pri = priority.get().toLowerCase();
                LocalDateTime startTime = LocalDateTime.parse(start.get());
                LocalDateTime endTime = LocalDateTime.parse(end.get());

                Activity activity;
                if (kind.equals("event")) {
                    activity = new Event(activityName, startTime, endTime, pri, "personal");
                } else if (kind.equals("deadline")) {
                    activity = new Deadline(activityName, startTime, endTime, pri);
                } else {
                    activity = new StudySession(activityName, startTime, endTime, pri);
                }

                if (schedule.addActivity(activity)) {
                    saveData();
                    root.setCenter(buildScheduleView());
                }
            } catch (DateTimeParseException ex) {
                System.out.println("Date format is wrong; ex: 2026-12-01T13:00");
            }


        });


        Button removeActivityBtn = new Button("Remove Activity");
        removeActivityBtn.setOnAction(e -> {
            Optional<String> typed = askText("Type the name of the activity to remove:");
            if (typed.isEmpty()) {
                return;
            }

            String name = typed.get();
            Activity found = null;
            //to find activity
            for (Activity a : schedule.getScheduleList()) {
                //if activity isn't a courses and the activity name = input
                if (!(a instanceof ClassSession) && a.getActivityTitle().equalsIgnoreCase(name)) {
                    found = a;
                    break;
                }
            }

            if (found == null) {
                new Alert(Alert.AlertType.INFORMATION, "No activity found").showAndWait();
                return;
            }

            schedule.removeActivity(found);
            saveData();
            root.setCenter(buildScheduleView());
        });


        topBar.getChildren().addAll(title, spacer, addActivityBtn, removeActivityBtn);
        root.setTop(topBar);

        //left updown buttons
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(10));
        sidebar.setPrefWidth(160);
        sidebar.setStyle("-fx-background-color: #eef2f7;");

        Label sectionsTitle = new Label("Sections");
        sectionsTitle.setStyle("-fx-font-weight: bold;");

        Button dashboardBtn = new Button("Dashboard");
        Button scheduleBtn = new Button("Schedule");
        Button coursesBtn = new Button("Courses");

        // make every side button the same width
        dashboardBtn.setMaxWidth(Double.MAX_VALUE);
        scheduleBtn.setMaxWidth(Double.MAX_VALUE);
        coursesBtn.setMaxWidth(Double.MAX_VALUE);

        sidebar.getChildren().addAll(sectionsTitle, dashboardBtn, scheduleBtn, coursesBtn);
        root.setLeft(sidebar);

        //buttons to show differnet screens
        dashboardBtn.setOnAction(e -> root.setCenter(buildDashboardView()));
        scheduleBtn.setOnAction(e -> root.setCenter(buildScheduleView()));
        coursesBtn.setOnAction(e -> root.setCenter(buildCoursesView()));

        //start at schedule
        root.setCenter(buildScheduleView());

        //general window
        Scene scene = new Scene(root, 860, 600);
        stage.setTitle("Student Organizer");
        stage.setScene(scene);
        stage.show();
    }

    //DASHBOARD
    public VBox buildDashboardView() {
        VBox view = new VBox(10);
        view.setPadding(new Insets(10));

        Label heading = new Label("Dashboard");
        heading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        view.getChildren().add(heading);
        Label heading2 = new Label("Upcoming Activities");
        heading2.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        view.getChildren().add(heading2);

        ArrayList<Activity> priActs = schedule.getPriAct();

        Label highL = new Label("High:");
        highL.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        view.getChildren().add(highL);
        for(Activity a: priActs){
            if(a.getPriority().equalsIgnoreCase("high")){
                Label actl = new Label(a.getActivityTitle() + "|" + a.getStartTime());
                view.getChildren().add(actl);
                CheckBox cmp = new CheckBox();
                cmp.setOnAction(e -> a.setCompleted());
                view.getChildren().add(cmp);

            }
        }
        Label normL = new Label("Normal:");
        normL.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        view.getChildren().add(normL);
        for(Activity a: priActs){
            if(a.getPriority().equalsIgnoreCase("normal")){
                Label actl = new Label(a.getActivityTitle() + "|" + a.getStartTime());
                view.getChildren().add(actl);
                CheckBox cmp = new CheckBox();
                cmp.setOnAction(e -> a.setCompleted());
                view.getChildren().add(cmp);
            }
        }
        Label lowL = new Label("Low:");
        lowL.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        view.getChildren().add(lowL);
        for(Activity a: priActs){
            if(a.getPriority().equalsIgnoreCase("low")){
                Label actl = new Label(a.getActivityTitle() + "|" + a.getStartTime());
                view.getChildren().add(actl);
                CheckBox cmp = new CheckBox();
                cmp.setOnAction(e -> a.setCompleted());
                view.getChildren().add(cmp);
            }
        }
        return view;
    }


    //SCHEDULE
    public VBox buildScheduleView() {
        VBox calendar = new VBox(5);
        calendar.setPadding(new Insets(10));

        Label monthLabel = new Label("December 2026");
        monthLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        calendar.getChildren().add(monthLabel);

        // Row of day names, Sunday first
        HBox dayNamesRow = new HBox(5);
        String[] dayNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String name : dayNames) {
            Label l = new Label(name);
            l.setPrefWidth(90);
            l.setAlignment(Pos.CENTER);
            dayNamesRow.getChildren().add(l);
        }
        calendar.getChildren().add(dayNamesRow);

        // Dec 1, 2026 is a Tuesday, which is the 3rd column (index 2) when Sunday comes first
        int firstDayOffset = 2;

        // 5 week rows, each with 7 day cells
        for (int week = 0; week < 5; week++) {
            HBox weekRow = new HBox(5);

            for (int col = 0; col < 7; col++) {
                int index = week * 7 + col;                  // 0 to 34
                int dayNumber = index - firstDayOffset + 1;  // index 2 becomes day 1

                VBox cell = new VBox(2);
                cell.setPrefSize(90, 100);
                cell.setPadding(new Insets(4));
                cell.setStyle("-fx-border-color: #bbbbbb; -fx-background-color: white;");

                // Empty VBox that will hold the activity labels for this day
                VBox activities = new VBox(2);
                String text = "";

                // Only real December days (1 to 31) get a number and activities
                if (dayNumber >= 1 && dayNumber <= 31) {
                    text = String.valueOf(dayNumber);
                    LocalDate thisDate = LocalDate.of(2026, 12, dayNumber);

                    //add each activity to the day
                    for (Activity a : schedule.getScheduleList()) {
                        if (a.getStartTime().toLocalDate().equals(thisDate)) {
                            Label activityLabel = new Label(
                                    a.getStartTime().toLocalTime() + " " + a.getActivityTitle());
                            activityLabel.setMaxWidth(Double.MAX_VALUE);
                            activityLabel.setStyle("-fx-background-color: lightblue; -fx-padding: 2;");
                            activities.getChildren().add(activityLabel);
                        }
                    }
                }

                Label dayLabel = new Label(text);
                dayLabel.setStyle("-fx-font-weight: bold;");

                cell.getChildren().addAll(dayLabel, activities);
                weekRow.getChildren().add(cell);
            }
            calendar.getChildren().add(weekRow);
        }

        return calendar;
    }

    //COURSES
    public VBox buildCoursesView() {
        VBox view = new VBox(10);
        view.setPadding(new Insets(10));

        Label heading = new Label("Courses");
        heading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");


        //catalog list on the left
        ListView<String> catalogList = new ListView<>();
        for (Course c : catalog) {
            catalogList.getItems().add(c.getCourseCode());
        }

        //added on the left
        ListView<String> myList = new ListView<>();
        for (Course c : student.getCourseList()) {
            myList.getItems().add(c.getCourseCode());
        }

        VBox catalogBox = new VBox(5, new Label("Available"), catalogList);
        VBox myBox = new VBox(5, new Label("My courses"), myList);
        HBox lists = new HBox(20, catalogBox, myBox);

        Button addBtn = new Button("Add");
        addBtn.setOnAction(e -> {
            String code = catalogList.getSelectionModel().getSelectedItem();

            for (Course offering : catalog) {
                if (offering.getCourseCode().equals(code)) {
                    student.addCourse(offering);
                    schedule.addCourse(offering);
                    saveData();
                    root.setCenter(buildCoursesView());
                    return;
                }
            }
        });

        Button dropBtn = new Button("Drop");
        dropBtn.setOnAction(e -> {
            String code = myList.getSelectionModel().getSelectedItem();
            for (Course mine : student.getCourseList()) {
                if (mine.getCourseCode().equals(code)) {
                    student.removeCourse(mine);
                    schedule.removeCourse(mine);
                    saveData();
                    root.setCenter(buildCoursesView());
                    return;
                }
            }
        });

        HBox buttonRow = new HBox(10, addBtn, dropBtn);

        view.getChildren().addAll(heading, lists, buttonRow);
        return view;
    }

    public static void main(String[] args) {
        launch(args);
    }
}