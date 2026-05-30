package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

public class Event implements Serializable {
    private static final long serialVersionUID = 1L;

    private String    name;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;

    public Event(String name, LocalDate date, LocalTime startTime, LocalTime endTime) {
        this.name      = name;
        this.date      = date;
        this.startTime = startTime;
        this.endTime   = endTime;
    }

    public String    getName()      { return name; }
    public LocalDate getDate()      { return date; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime()   { return endTime; }

    public void setName(String name)          { this.name = name; }
    public void setDate(LocalDate date)       { this.date = date; }
    public void setStartTime(LocalTime t)     { this.startTime = t; }
    public void setEndTime(LocalTime t)       { this.endTime = t; }

    /** True if this event occupies any part of the given [start, end) slot on date d. */
    public boolean overlapsSlot(LocalDate d, LocalTime start, LocalTime end) {
        return date.equals(d) && startTime.isBefore(end) && endTime.isAfter(start);
    }

    @Override
    public String toString() {
        return name + " (" + date + " " + startTime + "–" + endTime + ")";
    }
}
