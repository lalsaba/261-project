import java.util.*;
import java.time.*;
public class Dashboard {

    private Schedule schedule;

    public Dashboard(Schedule schedule){
        this.schedule = schedule;
    }
    public ArrayList<Activity> getUpcomingAct() {
        ArrayList<Activity> upcoming = new ArrayList<>();

    for(Activity a : schedule.getScheduleList()){
        if(!a.isCompleted()
                && !( a instanceof ClassSession)
                && a.getEndTime().isAfter(LocalDateTime.now())){
            upcoming.add(a);
        }
     } for(int i =0; i< upcoming.size();i++){
        for(int j= 1; j < upcoming.size(); j++){
            if(upcoming.get(i).getStartTime().compareTo(upcoming.get(j).getStartTime())>0){
                Activity act =upcoming.get(i);
                upcoming.set(i,upcoming.get(j));
                upcoming.set(j,act);
            }
        }
        }
    return upcoming;
    }
}
