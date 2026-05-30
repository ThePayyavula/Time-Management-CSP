package gui;

import model.Task;
import model.Task.Priority;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;

public class AddTaskDialog extends JDialog {
    private boolean confirmed = false;
    private Task    result;

    private final JTextField          nameField   = new JTextField(20);
    private final JSpinner            dateSpin    = new JSpinner(new SpinnerDateModel());
    private final JComboBox<Priority> priorityBox = new JComboBox<>(Priority.values());
    private final JSpinner            hoursSpin   = new JSpinner(
            new SpinnerNumberModel(1.0, 0.5, 200.0, 0.5));

    public AddTaskDialog(JFrame parent) {
        super(parent, "Add Task", true);
        setLayout(new BorderLayout(10, 10));

        dateSpin.setEditor(new JSpinner.DateEditor(dateSpin, "MM/dd/yyyy"));
        priorityBox.setSelectedItem(Priority.MEDIUM);
        hoursSpin.setEditor(new JSpinner.NumberEditor(hoursSpin, "0.0"));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 14, 4, 14));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 4, 5, 4);
        c.anchor = GridBagConstraints.WEST;

        addRow(form, c, 0, "Task Name:",      nameField);
        addRow(form, c, 1, "Due Date:",        dateSpin);
        addRow(form, c, 2, "Priority:",        priorityBox);
        addRow(form, c, 3, "Hours Required:",  hoursSpin);

        // Priority legend
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        legend.add(colorChip(new Color(220, 80, 80)));  legend.add(new JLabel("High"));
        legend.add(colorChip(new Color(255, 165, 0)));  legend.add(new JLabel("Medium"));
        legend.add(colorChip(new Color(80, 180, 80)));  legend.add(new JLabel("Low"));
        c.gridx = 0; c.gridy = 4; c.gridwidth = 2; c.fill = GridBagConstraints.NONE;
        form.add(legend, c);
        c.gridwidth = 1;

        JButton ok     = new JButton("Add Task");
        JButton cancel = new JButton("Cancel");
        ok.addActionListener(e -> onOk());
        cancel.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        buttons.add(cancel);
        buttons.add(ok);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    private JPanel colorChip(Color color) {
        JPanel chip = new JPanel();
        chip.setBackground(color);
        chip.setPreferredSize(new Dimension(12, 12));
        chip.setBorder(BorderFactory.createLineBorder(color.darker()));
        return chip;
    }

    private void addRow(JPanel p, GridBagConstraints c, int row, String label, JComponent field) {
        c.gridx = 0; c.gridy = row; c.fill = GridBagConstraints.NONE;
        p.add(new JLabel(label), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
        p.add(field, c);
        c.weightx = 0;
    }

    private void onOk() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a task name.");
            return;
        }
        LocalDate due = ((SpinnerDateModel) dateSpin.getModel()).getDate()
                .toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        if (due.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(this, "Due date must be today or in the future.");
            return;
        }
        Priority priority = (Priority) priorityBox.getSelectedItem();
        double hours = ((Number) hoursSpin.getValue()).doubleValue();
        result    = new Task(name, due, priority, hours);
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() { return confirmed; }
    public Task    getResult()   { return result; }
}
