package gui;

import csp.Scheduler;
import model.Event;
import model.ScheduledSession;
import model.Task;

import javax.swing.*;
import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Locale;

/** Custom Swing panel that draws a 7-day weekly calendar with events and task sessions. */
public class WeeklyCalendarPanel extends JPanel {

    // Layout constants
    private static final int TIME_W   = 65;
    private static final int DAY_W    = 148;
    private static final int HEADER_H = 52;
    private static final int HOUR_H   = 64;   // pixels per hour
    private static final int TOTAL_HOURS = 14; // 08:00 – 22:00

    // Block colours
    private static final Color EVENT_BG    = new Color( 99, 149, 237);
    private static final Color HIGH_BG     = new Color(218,  68,  68);
    private static final Color MEDIUM_BG   = new Color(245, 158,  11);
    private static final Color LOW_BG      = new Color( 72, 187,  90);
    private static final Color GRID_LINE   = new Color(210, 214, 220);
    private static final Color HALF_LINE   = new Color(232, 234, 237);
    private static final Color TODAY_HDR   = new Color(219, 234, 254);
    private static final Color NORMAL_HDR  = new Color(245, 246, 248);
    private static final Color TIME_COL    = new Color(250, 251, 252);

    private LocalDate weekStart;
    private final DataStore store;

    public WeeklyCalendarPanel(DataStore store) {
        this.store     = store;
        this.weekStart = mondayOf(LocalDate.now());
        setPreferredSize(new Dimension(TIME_W + 7 * DAY_W, HEADER_H + TOTAL_HOURS * HOUR_H));
        setBackground(Color.WHITE);
    }

    // ── Navigation ──────────────────────────────────────────────────────────
    public void goToPrevWeek() { weekStart = weekStart.minusWeeks(1); repaint(); }
    public void goToNextWeek() { weekStart = weekStart.plusWeeks(1);  repaint(); }
    public void goToToday()    { weekStart = mondayOf(LocalDate.now()); repaint(); }
    public LocalDate getWeekStart() { return weekStart; }

    private static LocalDate mondayOf(LocalDate d) {
        return d.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    // ── Painting ─────────────────────────────────────────────────────────────
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        drawGrid(g2);
        drawEvents(g2);
        drawTaskSessions(g2);
        drawCurrentTimeLine(g2);
    }

    private void drawGrid(Graphics2D g2) {
        LocalDate today = LocalDate.now();
        String[] DAY_NAMES = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

        // Time-column background
        g2.setColor(TIME_COL);
        g2.fillRect(0, HEADER_H, TIME_W, TOTAL_HOURS * HOUR_H);

        // Day header columns
        for (int d = 0; d < 7; d++) {
            LocalDate day = weekStart.plusDays(d);
            int x = TIME_W + d * DAY_W;
            boolean isToday = day.equals(today);

            g2.setColor(isToday ? TODAY_HDR : NORMAL_HDR);
            g2.fillRect(x, 0, DAY_W, HEADER_H);

            // Day name
            g2.setColor(isToday ? new Color(37, 99, 235) : Color.DARK_GRAY);
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 12f));
            g2.drawString(DAY_NAMES[d] + " " + day.getDayOfMonth(), x + 7, 22);

            // Month/year sub-label
            g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 10f));
            g2.setColor(Color.GRAY);
            String sub = day.getMonth().getDisplayName(TextStyle.SHORT, Locale.getDefault())
                       + " " + day.getYear();
            g2.drawString(sub, x + 7, 38);
        }

        // Hour rows and time labels
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("H:mm");
        for (int h = 0; h <= TOTAL_HOURS; h++) {
            int y = HEADER_H + h * HOUR_H;
            g2.setColor(GRID_LINE);
            g2.drawLine(0, y, TIME_W + 7 * DAY_W, y);

            if (h < TOTAL_HOURS) {
                LocalTime t = Scheduler.WORK_START.plusHours(h);
                g2.setColor(Color.GRAY);
                g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 10f));
                g2.drawString(t.format(timeFmt), 5, y + 14);

                // Half-hour dashed line
                int hy = y + HOUR_H / 2;
                g2.setColor(HALF_LINE);
                Stroke old = g2.getStroke();
                g2.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                        10, new float[]{3, 3}, 0));
                g2.drawLine(TIME_W, hy, TIME_W + 7 * DAY_W, hy);
                g2.setStroke(old);
            }
        }

        // Vertical day dividers
        g2.setColor(GRID_LINE);
        for (int d = 0; d <= 7; d++) {
            int x = TIME_W + d * DAY_W;
            g2.drawLine(x, 0, x, HEADER_H + TOTAL_HOURS * HOUR_H);
        }

        // Bold header bottom border
        g2.setColor(new Color(180, 182, 188));
        g2.drawLine(0, HEADER_H, TIME_W + 7 * DAY_W, HEADER_H);
    }

    private void drawEvents(Graphics2D g2) {
        for (Event event : store.getEvents()) {
            drawBlock(g2, event.getDate(), event.getStartTime(), event.getEndTime(),
                    event.getName(), EVENT_BG, 3);
        }
    }

    private void drawTaskSessions(Graphics2D g2) {
        for (Task task : store.getTasks()) {
            if (task.isCompleted()) continue;
            Color bg = taskColor(task);
            for (ScheduledSession s : task.getSessions()) {
                drawBlock(g2, s.getDate(), s.getStartTime(), s.getEndTime(),
                        task.getName(), bg, 3);
            }
        }
    }

    private void drawCurrentTimeLine(Graphics2D g2) {
        LocalDate today = LocalDate.now();
        if (!isInWeek(today)) return;

        LocalTime now = LocalTime.now();
        if (now.isBefore(Scheduler.WORK_START) || !now.isBefore(Scheduler.WORK_END)) return;

        int dayIdx = today.getDayOfWeek().getValue() - 1;
        int x0 = TIME_W + dayIdx * DAY_W;
        int y  = toY(now);

        g2.setColor(new Color(239, 68, 68));
        g2.setStroke(new BasicStroke(2));
        g2.drawLine(x0, y, x0 + DAY_W, y);
        g2.fillOval(x0 - 4, y - 4, 8, 8);
        g2.setStroke(new BasicStroke(1));
    }

    /** Draws a colored block on the grid, clamped to work hours. */
    private void drawBlock(Graphics2D g2, LocalDate date, LocalTime start, LocalTime end,
                           String label, Color bg, int xPad) {
        if (!isInWeek(date)) return;
        if (!end.isAfter(Scheduler.WORK_START) || !start.isBefore(Scheduler.WORK_END)) return;

        LocalTime cStart = start.isBefore(Scheduler.WORK_START) ? Scheduler.WORK_START : start;
        LocalTime cEnd   = end.isAfter(Scheduler.WORK_END)      ? Scheduler.WORK_END   : end;

        int dayIdx = date.getDayOfWeek().getValue() - 1;
        int x  = TIME_W + dayIdx * DAY_W + xPad;
        int y  = toY(cStart);
        int h  = Math.max(2, toY(cEnd) - y);
        int w  = DAY_W - xPad * 2;

        // Fill
        g2.setColor(bg);
        g2.fillRoundRect(x, y, w, h, 6, 6);

        // Border (slightly darker)
        g2.setColor(bg.darker());
        g2.drawRoundRect(x, y, w, h, 6, 6);

        // Label (only if tall enough)
        if (h >= 14) {
            g2.setColor(Color.WHITE);
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 10f));
            FontMetrics fm = g2.getFontMetrics();
            String text = label;
            while (text.length() > 2 && fm.stringWidth(text) > w - 6) {
                text = text.substring(0, text.length() - 1);
            }
            if (text.length() < label.length()) text = text.trim() + "…";
            g2.drawString(text, x + 4, y + 12);

            // Time sub-label if block is tall enough
            if (h >= 28) {
                g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 9f));
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("H:mm");
                g2.drawString(start.format(fmt) + "–" + end.format(fmt), x + 4, y + 23);
            }
        }
    }

    private int toY(LocalTime t) {
        long mins = Duration.between(Scheduler.WORK_START, t).toMinutes();
        return HEADER_H + (int)(mins * HOUR_H / 60.0);
    }

    private boolean isInWeek(LocalDate date) {
        return !date.isBefore(weekStart) && !date.isAfter(weekStart.plusDays(6));
    }

    private static Color taskColor(Task task) {
        switch (task.getPriority()) {
            case HIGH:   return HIGH_BG;
            case MEDIUM: return MEDIUM_BG;
            default:     return LOW_BG;
        }
    }
}
