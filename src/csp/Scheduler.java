package csp;

import model.Event;
import model.ScheduledSession;
import model.Task;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

/**
 * CSP-based scheduler for tasks around fixed events.
 *
 * CSP formulation
 * ---------------
 * Variables  : Each Task (needs a set of 30-min time slots assigned to it)
 * Domains    : 30-min slots within work hours (08:00–22:00), from today through
 *              each task's due date, excluding slots already occupied.
 * Constraints:
 *   C1 – No two tasks share a slot            (mutual exclusion)
 *   C2 – No task slot overlaps an event slot  (event avoidance)
 *   C3 – Every slot for task T is on or before T.dueDate   (deadline)
 *   C4 – Sum of assigned slot durations >= T.hoursRequired * 60  (completeness)
 *   C5 – Every slot is within 08:00–22:00     (work-hours constraint)
 *
 * Search strategy
 * ---------------
 * Variable ordering: most constrained first — highest priority, then earliest
 * due date (smallest domain first approximation).
 * Value selection : chronological (earliest available slot).
 * Propagation     : forward-checking — each assignment removes the slot from
 *                   all subsequent tasks' domains via the shared occupied map.
 *
 * When a new task is added, schedule() clears and replays all assignments so
 * higher-priority tasks always get first pick; lower-priority tasks are
 * effectively rescheduled around them.
 */
public class Scheduler {

    public static final LocalTime WORK_START = LocalTime.of(8, 0);
    public static final LocalTime WORK_END   = LocalTime.of(22, 0);
    static final int SLOT_MIN = 30;

    private final List<Event> events;
    private final List<Task>  tasks;

    public Scheduler(List<Event> events, List<Task> tasks) {
        this.events = events;
        this.tasks  = tasks;
    }

    /**
     * Re-schedules all non-completed tasks from scratch.
     * Clears existing sessions, then assigns slots in priority order.
     */
    public void schedule() {
        for (Task t : tasks) t.clearSessions();

        // Variable ordering: highest priority first, then earliest due date
        List<Task> ordered = new ArrayList<>(tasks);
        ordered.sort(new Comparator<Task>() {
            @Override
            public int compare(Task a, Task b) {
                int cmp = Integer.compare(b.priorityValue(), a.priorityValue());
                return cmp != 0 ? cmp : a.getDueDate().compareTo(b.getDueDate());
            }
        });

        // Build initial occupied map from events (arc consistency with event constraints)
        Map<LocalDate, Set<LocalTime>> occupied = buildEventOccupied();

        LocalDate today = LocalDate.now();

        for (Task task : ordered) {
            if (task.isCompleted()) continue;

            double remainMin = task.getHoursRequired() * 60.0;
            LocalDate day    = today;
            LocalDate limit  = task.getDueDate();

            // Assign slots day by day until fully scheduled or deadline passed
            while (remainMin > SLOT_MIN / 2.0 && !day.isAfter(limit)) {
                List<LocalTime> free = freeSlots(day, occupied);

                for (LocalTime slot : free) {
                    if (remainMin <= SLOT_MIN / 2.0) break;

                    double sessionMin = Math.min(remainMin, SLOT_MIN);
                    LocalTime end = slot.plusMinutes((long) sessionMin);

                    task.addSession(new ScheduledSession(task, day, slot, end));

                    // Forward-checking: propagate this assignment to remove slot from future domains
                    occupied.computeIfAbsent(day, k -> new LinkedHashSet<>()).add(slot);

                    remainMin -= sessionMin;
                }
                day = day.plusDays(1);
            }
            // If remainMin > 0 here, no feasible complete assignment exists before the deadline
        }
    }

    /** Pre-fills the occupied map with every 30-min slot blocked by an event. */
    private Map<LocalDate, Set<LocalTime>> buildEventOccupied() {
        Map<LocalDate, Set<LocalTime>> occ = new HashMap<>();
        for (Event e : events) {
            Set<LocalTime> daySlots = occ.computeIfAbsent(e.getDate(), k -> new LinkedHashSet<>());
            LocalTime t = WORK_START;
            while (t.isBefore(WORK_END)) {
                LocalTime slotEnd = t.plusMinutes(SLOT_MIN);
                if (e.getStartTime().isBefore(slotEnd) && e.getEndTime().isAfter(t)) {
                    daySlots.add(t);
                }
                t = slotEnd;
            }
        }
        return occ;
    }

    /** Returns free 30-min slots on a day within work hours, in chronological order. */
    private List<LocalTime> freeSlots(LocalDate day, Map<LocalDate, Set<LocalTime>> occupied) {
        Set<LocalTime> occ = occupied.getOrDefault(day, Collections.emptySet());
        List<LocalTime> free = new ArrayList<>();
        LocalTime t = WORK_START;
        while (t.isBefore(WORK_END)) {
            if (!occ.contains(t)) free.add(t);
            t = t.plusMinutes(SLOT_MIN);
        }
        return free;
    }
}
