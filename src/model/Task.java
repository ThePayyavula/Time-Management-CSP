package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Task implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Priority { LOW, MEDIUM, HIGH }

    private String              name;
    private LocalDate           dueDate;
    private Priority            priority;
    private double              hoursRequired;
    private boolean             completed;
    private List<ScheduledSession> sessions;

    public Task(String name, LocalDate dueDate, Priority priority, double hoursRequired) {
        this.name          = name;
        this.dueDate       = dueDate;
        this.priority      = priority;
        this.hoursRequired = hoursRequired;
        this.completed     = false;
        this.sessions      = new ArrayList<>();
    }

    public String               getName()         { return name; }
    public LocalDate            getDueDate()       { return dueDate; }
    public Priority             getPriority()      { return priority; }
    public double               getHoursRequired() { return hoursRequired; }
    public boolean              isCompleted()      { return completed; }
    public List<ScheduledSession> getSessions()   { return sessions; }

    public void setName(String n)          { this.name = n; }
    public void setDueDate(LocalDate d)    { this.dueDate = d; }
    public void setPriority(Priority p)    { this.priority = p; }
    public void setHoursRequired(double h) { this.hoursRequired = h; }
    public void setCompleted(boolean c)    { this.completed = c; }

    public void clearSessions()            { sessions.clear(); }
    public void addSession(ScheduledSession s) { sessions.add(s); }

    public double scheduledHours() {
        double total = 0;
        for (ScheduledSession s : sessions) total += s.getDurationMinutes() / 60.0;
        return total;
    }

    public boolean isFullyScheduled() {
        return scheduledHours() >= hoursRequired - 0.01;
    }

    public int priorityValue() {
        switch (priority) {
            case HIGH:   return 3;
            case MEDIUM: return 2;
            default:     return 1;
        }
    }

    @Override
    public String toString() { return name; }
}
