package gui;

import model.Event;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;

public class AddEventDialog extends JDialog {
    private boolean confirmed = false;
    private Event   result;

    private final JTextField nameField  = new JTextField(20);
    private final JSpinner   dateSpin   = new JSpinner(new SpinnerDateModel());
    private final JSpinner   startSpin  = new JSpinner(new SpinnerDateModel());
    private final JSpinner   endSpin    = new JSpinner(new SpinnerDateModel());

    public AddEventDialog(JFrame parent) {
        super(parent, "Add Event", true);
        setLayout(new BorderLayout(10, 10));

        dateSpin .setEditor(new JSpinner.DateEditor(dateSpin,  "MM/dd/yyyy"));
        startSpin.setEditor(new JSpinner.DateEditor(startSpin, "HH:mm"));
        endSpin  .setEditor(new JSpinner.DateEditor(endSpin,   "HH:mm"));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 14, 4, 14));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 4, 5, 4);
        c.anchor = GridBagConstraints.WEST;

        addRow(form, c, 0, "Event Name:", nameField);
        addRow(form, c, 1, "Date:",       dateSpin);
        addRow(form, c, 2, "Start Time:", startSpin);
        addRow(form, c, 3, "End Time:",   endSpin);

        JButton ok     = new JButton("Add Event");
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
            JOptionPane.showMessageDialog(this, "Please enter an event name.");
            return;
        }
        LocalDate date  = toLocalDate(((SpinnerDateModel) dateSpin.getModel()).getDate());
        LocalTime start = toLocalTime(((SpinnerDateModel) startSpin.getModel()).getDate());
        LocalTime end   = toLocalTime(((SpinnerDateModel) endSpin.getModel()).getDate());
        if (!end.isAfter(start)) {
            JOptionPane.showMessageDialog(this, "End time must be after start time.");
            return;
        }
        result    = new Event(name, date, start, end);
        confirmed = true;
        dispose();
    }

    private LocalDate toLocalDate(Date d) {
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private LocalTime toLocalTime(Date d) {
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalTime()
                .withSecond(0).withNano(0);
    }

    public boolean isConfirmed() { return confirmed; }
    public Event   getResult()   { return result; }
}
