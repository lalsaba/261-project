import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class JavaFx extends Application {

    private Student student;
    private Schedule schedule;

    private ArrayList<Course> availableCourses;

    private VBox dashboardBox;
    private VBox scheduleBox;

    @Override
    public void start(Stage stage) {

        student = new Student("Leen", "123");
        schedule = new Schedule();

        // Courses prepared by the programmer
        availableCourses = new ArrayList<>();

        Course javaCourse = new Course(
                "Java",
                "ICS 108",
                "Eman",
                LocalDateTime.of(2026, 12, 1, 9, 0),
                LocalDateTime.of(2026, 12, 1, 10, 0),
                "mw",
                "6-1002"
        );

        Course mathCourse = new Course(
                "Math",
                "CALC 101",
                "Instructor",
                LocalDateTime.of(2026, 12, 1, 11, 0),
                LocalDateTime.of(2026, 12, 1, 12, 0),
                "utr",
                "5-204"
        );

        availableCourses.add(javaCourse);
        availableCourses.add(mathCourse);

        try {
            FileManager.loadCourses(student, schedule);
            FileManager.loadActivities(schedule, student);
        } catch (Exception e) {
            showMessage("Could not load saved data.");
        }

        dashboardBox = new VBox();
        scheduleBox = new VBox();

        buildDashboard();
        buildSchedule();

        SplitPane splitPane = new SplitPane();

        splitPane.getItems().addAll(
                dashboardBox,
                scheduleBox
        );

        splitPane.setDividerPositions(0.4);

        Scene scene = new Scene(splitPane, 1200, 750);

        stage.setTitle("Student Planner");
        stage.setScene(scene);
        stage.show();
    }
    @Override
    public void stop() throws Exception {
        FileManager.saveCourses(student.getCourseList());
        FileManager.saveActivities(schedule.getScheduleList());
    }

    private void buildDashboard() {

        dashboardBox.getChildren().clear();
        dashboardBox.setPadding(new Insets(20));
        dashboardBox.setSpacing(20);

        Label title = new Label("Dashboard");

        title.setStyle(
                "-fx-font-size: 25px;" +
                        "-fx-font-weight: bold;"
        );

        MenuButton menuButton = new MenuButton("+");
        menuButton.setStyle("-fx-font-size: 20px;");

        MenuItem addCourseButton =
                new MenuItem("Add Course");

        MenuItem removeCourseButton =
                new MenuItem("Remove Course");

        MenuItem addActivityButton =
                new MenuItem("Add Activity");

        MenuItem removeActivityButton =
                new MenuItem("Remove Activity");

        menuButton.getItems().addAll(
                addCourseButton,
                removeCourseButton,
                addActivityButton,
                removeActivityButton
        );

        HBox topRow = new HBox();

        topRow.setAlignment(Pos.CENTER_LEFT);
        topRow.setSpacing(250);

        topRow.getChildren().addAll(
                title,
                menuButton
        );

        addCourseButton.setOnAction(event -> {
            showAddCourseWindow();
        });

        removeCourseButton.setOnAction(event -> {
            showRemoveCourseWindow();
        });

        addActivityButton.setOnAction(event -> {
            addActivity();
        });

        removeActivityButton.setOnAction(event -> {
            showRemoveActivityWindow();
        });

        VBox highBox = createPriorityBox("High");
        VBox normalBox = createPriorityBox("Normal");
        VBox lowBox = createPriorityBox("Low");

        Dashboard dashboard = new Dashboard(schedule);

        for (Activity activity : dashboard.getUpcomingAct()) {

            CheckBox checkBox =
                    new CheckBox(activity.getActivityTitle());

            checkBox.setOnAction(e -> {
                activity.setCompleted();
                buildDashboard();
                buildSchedule();
            });

            if (activity.getPriority().equalsIgnoreCase("high")) {
                highBox.getChildren().add(checkBox);
            } else if (activity.getPriority().equalsIgnoreCase("normal")) {
                normalBox.getChildren().add(checkBox);
            } else {
                lowBox.getChildren().add(checkBox);
            }
        }

        dashboardBox.getChildren().addAll(
                topRow,
                new Separator(),
                highBox,
                normalBox,
                lowBox
        );
    }

    private VBox createPriorityBox(String priority) {

        Label title =
                new Label(priority + " Priority");

        title.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;"
        );

        VBox box = new VBox();
        box.setSpacing(8);
        box.getChildren().add(title);

        return box;
    }

    private void buildSchedule() {

        scheduleBox.getChildren().clear();
        scheduleBox.setPadding(new Insets(20));
        scheduleBox.setSpacing(15);

        Label title = new Label("December 2026");

        title.setStyle(
                "-fx-font-size: 25px;" +
                        "-fx-font-weight: bold;"
        );

        GridPane calendar = new GridPane();

        calendar.setHgap(10);
        calendar.setVgap(10);
        calendar.setPadding(new Insets(10));

        String[] days = {
                "Sun", "Mon", "Tue", "Wed",
                "Thu", "Fri", "Sat"
        };

        for (int i = 0; i < days.length; i++) {

            Label dayLabel =
                    new Label(days[i]);

            dayLabel.setStyle("-fx-font-weight: bold;");
            dayLabel.setMinWidth(100);
            dayLabel.setAlignment(Pos.CENTER);

            calendar.add(dayLabel, i, 0);
        }

        LocalDate currentDate =
                LocalDate.of(2026, 12, 1);

        LocalDate lastDate =
                LocalDate.of(2026, 12, 31);

        int firstDayOffset = 2;

        while (!currentDate.isAfter(lastDate)) {

            int dayNumber =
                    currentDate.getDayOfMonth();

            int column =
                    (firstDayOffset + dayNumber - 1) % 7;

            int row =
                    ((firstDayOffset + dayNumber - 1) / 7) + 1;

            VBox dayBox = new VBox();

            dayBox.setSpacing(5);
            dayBox.setPadding(new Insets(8));
            dayBox.setPrefSize(100, 100);

            dayBox.setStyle(
                    "-fx-border-color: lightgray;" +
                            "-fx-border-radius: 5;"
            );

            Label dateLabel =
                    new Label(String.valueOf(dayNumber));

            dayBox.getChildren().add(dateLabel);

            for (Activity activity : schedule.getScheduleList()) {

                if (activity.getStartTime()
                        .toLocalDate()
                        .equals(currentDate)) {

                    Label activityLabel =
                            new Label(activity.getActivityTitle());

                    activityLabel.setStyle(
                            "-fx-background-color: lightblue;" +
                                    "-fx-padding: 4;"
                    );

                    dayBox.getChildren().add(activityLabel);
                }
            }

            calendar.add(dayBox, column, row);

            currentDate =
                    currentDate.plusDays(1);
        }

        scheduleBox.getChildren().addAll(
                title,
                calendar
        );
    }

    private void showAddCourseWindow() {

        ArrayList<String> courseCodes =
                new ArrayList<>();

        for (Course course : availableCourses) {

            boolean alreadyAdded = false;

            for (Course addedCourse : student.getCourseList()) {
                if (addedCourse.getCourseCode()
                        .equals(course.getCourseCode())) {

                    alreadyAdded = true;
                }
            }

            if (!alreadyAdded) {
                courseCodes.add(course.getCourseCode());
            }
        }

        if (courseCodes.isEmpty()) {
            showMessage("There are no courses available to add.");
            return;
        }

        ChoiceDialog<String> dialog =
                new ChoiceDialog<>(
                        courseCodes.get(0),
                        courseCodes
                );

        dialog.setTitle("Add Course");
        dialog.setHeaderText("Choose a course");

        dialog.showAndWait().ifPresent(selectedCode -> {

            for (Course course : availableCourses) {

                if (course.getCourseCode()
                        .equals(selectedCode)) {

                    student.addCourse(course);
                    schedule.addCourse(course);

                    buildDashboard();
                    buildSchedule();
                    break;
                }
            }
        });
    }

    private void showRemoveCourseWindow() {

        if (student.getCourseList().isEmpty()) {
            showMessage("There are no added courses.");
            return;
        }

        ArrayList<String> courseCodes =
                new ArrayList<>();

        for (Course course : student.getCourseList()) {
            courseCodes.add(course.getCourseCode());
        }

        ChoiceDialog<String> dialog =
                new ChoiceDialog<>(
                        courseCodes.get(0),
                        courseCodes
                );

        dialog.setTitle("Remove Course");
        dialog.setHeaderText("Choose a course to remove");

        dialog.showAndWait().ifPresent(selectedCode -> {

            for (Course course : student.getCourseList()) {

                if (course.getCourseCode()
                        .equals(selectedCode)) {

                    schedule.removeCourse(course);
                    student.removeCourse(course);

                    buildDashboard();
                    buildSchedule();
                    break;
                }
            }
        });
    }

    private void addActivity() {

        TextInputDialog dialog =
                new TextInputDialog();

        dialog.setTitle("Add Activity");
        dialog.setHeaderText("Enter activity title");

        dialog.showAndWait().ifPresent(title -> {

            Event newEvent = new Event(
                    title,
                    LocalDateTime.of(2026, 12, 10, 10, 0),
                    LocalDateTime.of(2026, 12, 10, 11, 0),
                    "normal",
                    "Personal"
            );

            schedule.addActivity(newEvent);

            buildDashboard();
            buildSchedule();
        });
    }

    private void showRemoveActivityWindow() {

        ArrayList<Activity> removableActivities =
                new ArrayList<>();

        ArrayList<String> activityNames =
                new ArrayList<>();

        for (Activity activity : schedule.getScheduleList()) {

            if (!(activity instanceof ClassSession)) {

                removableActivities.add(activity);

                String name =
                        activity.getTypeName()
                                + ": "
                                + activity.getActivityTitle()
                                + " - "
                                + activity.getStartTime()
                                .toLocalDate();

                activityNames.add(name);
            }
        }

        if (activityNames.isEmpty()) {
            showMessage("There are no activities to remove.");
            return;
        }

        ChoiceDialog<String> dialog =
                new ChoiceDialog<>(
                        activityNames.get(0),
                        activityNames
                );

        dialog.setTitle("Remove Activity");
        dialog.setHeaderText("Choose an activity to remove");

        dialog.showAndWait().ifPresent(selectedName -> {

            int selectedIndex =
                    activityNames.indexOf(selectedName);

            Activity selectedActivity =
                    removableActivities.get(selectedIndex);

            schedule.getScheduleList()
                    .remove(selectedActivity);

            buildDashboard();
            buildSchedule();
        });
    }

    private void showMessage(String message) {

        Alert alert =
                new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Student Planner");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}