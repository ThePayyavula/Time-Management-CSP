package model;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

/** A single time block assigned to a Task by the CSP scheduler. */
public class ScheduledSession implements Serializable {
    private static final long serialVersionUID = 1L;

    private Task      task;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;

    public ScheduledSession(Task task, LocalDate date, LocalTime startTime, LocalTime endTime) {
        this.task      = task;
        this.date      = date;
        this.startTime = startTime;
        this.endTime   = endTime;
    }

    public Task      getTask()      { return task; }
    public LocalDate getDate()      { return date; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime()   { return endTime; }

    public long getDurationMinutes() {
        return Duration.between(startTime, endTime).toMinutes();
    }
}
