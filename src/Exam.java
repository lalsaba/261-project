import java.time.*;

public class Exam extends Activity{
    private String examType;
    private Course course;
    private int scorePercentage;


    public Exam(String activityName, LocalDateTime start , LocalDateTime end , String priority, Course course){
        super(activityName ,start ,end ,priority);
        this.course = course;
    }
    public Course getCourse() { return course; }
    public String getExamType() { return examType; }
    public int getScorePercentage() { return scorePercentage; }
    public void setExamScore(int score){
        this.scorePercentage = score;
    }

    public void setExamType(String examType) {
        this.examType = examType;
    }

    @Override
    public String toFileString() {
        return "EXAM|" + super.toFileString() + "|"
                + examType + "|" + course.getCourseCode()
                + "|" + scorePercentage;
    }

    @Override
    public String getTypeName() {
        return "Exam";
    }
}
