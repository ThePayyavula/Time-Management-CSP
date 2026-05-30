package gui;

import csp.Scheduler;
import model.Task;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Sidebar panel listing all tasks with their schedule status. */
public class TaskListPanel extends JPanel {
    private static final Color HIGH_COLOR   = new Color(220, 80,  80);
    private static final Color MEDIUM_COLOR = new Color(255, 165,  0);
    private static final Color LOW_COLOR    = new Color( 80, 180, 80);

    private final DataStore store;
    private final Runnable  onRefresh;
    private final JPanel    listContainer;

    public TaskListPanel(DataStore store, Runnable onRefresh) {
        this.store     = store;
        this.onRefresh = onRefresh;
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(230, 0));
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(210, 210, 210)));

        JLabel header = new JLabel("Tasks", SwingConstants.CENTER);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 14f));
        header.setBorder(new EmptyBorder(10, 0, 8, 0));
        header.setOpaque(true);
        header.setBackground(new Color(248, 249, 250));
        add(header, BorderLayout.NORTH);

        listContainer = new JPanel();
        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        listContainer.setBackground(new Color(248, 249, 250));
        listContainer.setBorder(new EmptyBorder(4, 4, 4, 4));

        JScrollPane scroll = new JScrollPane(listContainer);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        listContainer.removeAll();

        if (store.getTasks().isEmpty()) {
            JLabel empty = new JLabel("<html><center>No tasks yet.<br>Click '+ Task' to add one.</center></html>",
                    SwingConstants.CENTER);
            empty.setForeground(Color.GRAY);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            listContainer.add(Box.createVerticalStrut(20));
            listContainer.add(empty);
        } else {
            for (Task task : store.getTasks()) {
                listContainer.add(buildCard(task));
                listContainer.add(Box.createRigidArea(new Dimension(0, 5)));
            }
        }

        listContainer.revalidate();
        listContainer.repaint();
    }

    private JPanel buildCard(Task task) {
        JPanel card = new JPanel(new BorderLayout(4, 0));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 95));
        card.setBackground(task.isCompleted() ? new Color(245, 245, 245) : Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(6, 0, 6, 6)));

        // Priority color stripe on the left
        JPanel stripe = new JPanel();
        stripe.setPreferredSize(new Dimension(7, 0));
        stripe.setBackground(priorityColor(task));
        card.add(stripe, BorderLayout.WEST);

        // Info section
        JPanel info = new JPanel(new GridLayout(3, 1, 0, 2));
        info.setOpaque(false);
        info.setBorder(new EmptyBorder(0, 6, 0, 4));

        JLabel nameLabel = new JLabel(task.getName());
        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, 11f));
        if (task.isCompleted()) {
            nameLabel.setForeground(Color.GRAY);
        }

        JLabel dueLabel = new JLabel("Due: " + task.getDueDate() + "  [" + task.getPriority() + "]");
        dueLabel.setFont(dueLabel.getFont().deriveFont(10f));
        dueLabel.setForeground(Color.DARK_GRAY);

        String schedText = String.format("%.1fh / %.1fh scheduled",
                task.scheduledHours(), task.getHoursRequired());
        JLabel schedLabel = new JLabel(schedText);
        schedLabel.setFont(schedLabel.getFont().deriveFont(10f));
        if (!task.isFullyScheduled() && !task.isCompleted()) {
            schedLabel.setForeground(new Color(180, 60, 60));
            schedLabel.setText(schedText + "  (!)");
        } else {
            schedLabel.setForeground(new Color(60, 140, 60));
        }

        info.add(nameLabel);
        info.add(dueLabel);
        info.add(schedLabel);
        card.add(info, BorderLayout.CENTER);

        // Action buttons
        JPanel btns = new JPanel(new GridLayout(2, 1, 2, 2));
        btns.setOpaque(false);

        JButton doneBtn = new JButton(task.isCompleted() ? "Undo" : "Done");
        doneBtn.setFont(doneBtn.getFont().deriveFont(9f));
        doneBtn.setMargin(new Insets(1, 3, 1, 3));
        doneBtn.addActionListener(e -> {
            task.setCompleted(!task.isCompleted());
            new Scheduler(store.getEvents(), store.getTasks()).schedule();
            store.save();
            onRefresh.run();
        });

        JButton delBtn = new JButton("Delete");
        delBtn.setFont(delBtn.getFont().deriveFont(9f));
        delBtn.setMargin(new Insets(1, 3, 1, 3));
        delBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete task \"" + task.getName() + "\"?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                store.removeTask(task);
                new Scheduler(store.getEvents(), store.getTasks()).schedule();
                store.save();
                onRefresh.run();
            }
        });

        btns.add(doneBtn);
        btns.add(delBtn);
        card.add(btns, BorderLayout.EAST);

        return card;
    }

    private Color priorityColor(Task task) {
        switch (task.getPriority()) {
            case HIGH:   return HIGH_COLOR;
            case MEDIUM: return MEDIUM_COLOR;
            default:     return LOW_COLOR;
        }
    }
}
