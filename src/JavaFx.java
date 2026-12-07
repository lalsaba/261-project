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

   //to save data after every set on action
    public void saveData() {
        try {
            FileManager.saveAll(student.getCourseList(), schedule.getScheduleList());
        } catch (FileNotFoundException ex) {
            throw new RuntimeException(ex);
        }
    }

    // Shows a one-box popup and returns whatever the user typed (empty if Cancel)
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

        // BorderPane splits the window into 5 areas: top, left, center, right, bottom
        BorderPane root = new BorderPane();

        // ===== TOP BAR =====
        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #4a6fa5;");

        Label title = new Label("Student Organizer");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");

        // to push the buttons to the right
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addActivityBtn = new Button("Add Activity");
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
                String activityName = name.get().trim();
                String pri = priority.get().trim().toLowerCase();
                LocalDateTime startTime = LocalDateTime.parse(start.get().trim());
                LocalDateTime endTime = LocalDateTime.parse(end.get().trim());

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
                System.out.println("Wrong date format. Use 2026-12-01T13:00");
            }


        });


        Button removeActivityBtn = new Button("Remove Activity");

        topBar.getChildren().addAll(title, spacer, addActivityBtn, removeActivityBtn);
        root.setTop(topBar);

        // ===== LEFT SIDEBAR ====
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

        // ===== SIDEBAR ACTIONS: swap what the center shows =====
        dashboardBtn.setOnAction(e -> root.setCenter(buildDashboardView()));
        scheduleBtn.setOnAction(e -> root.setCenter(buildScheduleView()));
        coursesBtn.setOnAction(e -> root.setCenter(buildCoursesView()));

        // Start on the schedule screen
        root.setCenter(buildScheduleView());

        // ===== WINDOW SETUP =====
        Scene scene = new Scene(root, 860, 600);
        stage.setTitle("Student Organizer");
        stage.setScene(scene);
        stage.show();
    }

    // ===== SCREEN: DASHBOARD (placeholder for the checklist) ====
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


    // ===== SCREEN: SCHEDULE (the calendar) =====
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

                    // Add a label for every activity that starts on this day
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

    // ===== SCREEN: COURSES (list of course codes with Add/Drop) =====
    public VBox buildCoursesView() {
        VBox view = new VBox(10);
        view.setPadding(new Insets(10));

        Label heading = new Label("My Courses");
        heading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // ListView is a scrollable list box
        ListView<String> courseList = new ListView<>();

        // Fill the list with only the course codes, using the current data
        for (Course c : student.getCourseList()) {
            courseList.getItems().add(c.getCourseCode());
        }

        // Row of buttons sitting side by side
        HBox buttonRow = new HBox(10);
        Button addCourseBtn = new Button("Add");
        Button dropCourseBtn = new Button("Drop");

        // Actions go here later

        buttonRow.getChildren().addAll(addCourseBtn, dropCourseBtn);

        view.getChildren().addAll(heading, courseList, buttonRow);
        return view;
    }

    public static void main(String[] args) {
        launch(args);
    }
}