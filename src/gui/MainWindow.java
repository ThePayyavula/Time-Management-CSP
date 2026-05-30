package gui;

import csp.Scheduler;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MainWindow extends JFrame {

    private final DataStore           store;
    private final WeeklyCalendarPanel calendar;
    private final TaskListPanel       taskList;
    private final JLabel              weekLabel = new JLabel();

    public MainWindow() {
        super("Time Manager – CSP Scheduler");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        store = DataStore.getInstance();
        new Scheduler(store.getEvents(), store.getTasks()).schedule();

        calendar = new WeeklyCalendarPanel(store);
        taskList = new TaskListPanel(store, this::refresh);

        // Calendar in a scroll pane
        JScrollPane calScroll = new JScrollPane(calendar);
        calScroll.getVerticalScrollBar().setUnitIncrement(20);
        calScroll.setBorder(null);

        // Split: task list | calendar
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, taskList, calScroll);
        split.setDividerLocation(234);
        split.setDividerSize(4);
        split.setBorder(null);

        setLayout(new BorderLayout());
        add(buildToolbar(), BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        add(buildLegend(), BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { store.save(); }
        });

        updateWeekLabel();
        setSize(1230, 820);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setVisible(true);

        // Scroll calendar to 8 AM area
        SwingUtilities.invokeLater(() ->
            calScroll.getVerticalScrollBar().setValue(0)
        );
    }

    // ── Toolbar ──────────────────────────────────────────────────────────────
    private JToolBar buildToolbar() {
        JToolBar tb = new JToolBar();
        tb.setFloatable(false);
        tb.setBackground(new Color(30, 41, 59));
        tb.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        JButton addEventBtn = styledButton("+ Event", new Color(59, 130, 246));
        JButton addTaskBtn  = styledButton("+ Task",  new Color(16, 185, 129));
        JButton reschedBtn  = styledButton("Reschedule", new Color(107, 114, 128));

        addEventBtn.addActionListener(e -> addEvent());
        addTaskBtn .addActionListener(e -> addTask());
        reschedBtn .addActionListener(e -> {
            new Scheduler(store.getEvents(), store.getTasks()).schedule();
            store.save();
            refresh();
        });

        // App title
        JLabel title = new JLabel("  CSP Scheduler");
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));

        tb.add(title);
        tb.addSeparator(new Dimension(20, 1));
        tb.add(addEventBtn);
        tb.addSeparator(new Dimension(6, 1));
        tb.add(addTaskBtn);
        tb.addSeparator(new Dimension(6, 1));
        tb.add(reschedBtn);

        tb.add(Box.createHorizontalGlue());

        // Week navigation
        JButton prev  = navButton("◀ Prev");
        JButton next  = navButton("Next ▶");
        JButton today = navButton("Today");

        prev .addActionListener(e -> { calendar.goToPrevWeek(); updateWeekLabel(); });
        next .addActionListener(e -> { calendar.goToNextWeek(); updateWeekLabel(); });
        today.addActionListener(e -> { calendar.goToToday();    updateWeekLabel(); });

        weekLabel.setForeground(Color.WHITE);
        weekLabel.setFont(weekLabel.getFont().deriveFont(Font.BOLD, 12f));

        tb.add(prev);
        tb.addSeparator(new Dimension(6, 1));
        tb.add(weekLabel);
        tb.addSeparator(new Dimension(6, 1));
        tb.add(next);
        tb.addSeparator(new Dimension(6, 1));
        tb.add(today);
        tb.add(Box.createRigidArea(new Dimension(4, 0)));

        return tb;
    }

    private JButton styledButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 11f));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton navButton(String text) {
        JButton b = new JButton(text);
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(51, 65, 85));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setFont(b.getFont().deriveFont(11f));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ── Legend bar ───────────────────────────────────────────────────────────
    private JPanel buildLegend() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 4));
        legend.setBackground(new Color(248, 249, 250));
        legend.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(210, 210, 210)));
        legend.add(legendItem(new Color(99, 149, 237), "Event"));
        legend.add(legendItem(new Color(218, 68, 68),  "High Priority Task"));
        legend.add(legendItem(new Color(245, 158, 11), "Medium Priority Task"));
        legend.add(legendItem(new Color(72, 187, 90),  "Low Priority Task"));
        return legend;
    }

    private JPanel legendItem(Color color, String label) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);
        JPanel chip = new JPanel();
        chip.setBackground(color);
        chip.setPreferredSize(new Dimension(14, 14));
        chip.setBorder(BorderFactory.createLineBorder(color.darker()));
        p.add(chip);
        JLabel lbl = new JLabel(label);
        lbl.setFont(lbl.getFont().deriveFont(11f));
        p.add(lbl);
        return p;
    }

    // ── Actions ──────────────────────────────────────────────────────────────
    private void addEvent() {
        AddEventDialog dlg = new AddEventDialog(this);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            store.addEvent(dlg.getResult());
            new Scheduler(store.getEvents(), store.getTasks()).schedule();
            store.save();
            refresh();
        }
    }

    private void addTask() {
        AddTaskDialog dlg = new AddTaskDialog(this);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            store.addTask(dlg.getResult());
            new Scheduler(store.getEvents(), store.getTasks()).schedule();
            store.save();
            refresh();
        }
    }

    private void updateWeekLabel() {
        LocalDate start = calendar.getWeekStart();
        LocalDate end   = start.plusDays(6);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM d");
        weekLabel.setText("  " + start.format(fmt) + " – " + end.format(fmt)
                + ", " + start.getYear() + "  ");
    }

    void refresh() {
        taskList.refresh();
        calendar.repaint();
    }
}
