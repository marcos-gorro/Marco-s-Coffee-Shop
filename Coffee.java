import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Coffee {
    private String name;
    private double price;
    private String description;
    private int calories;

    public Coffee (String name,  double price, String description, int calories){
        this.name=name;
        this.price=price;
        this.description=description;
        this.calories=calories;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return this.price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getCalories() {
        return this.calories;
    }

    public void setCalories(int calories) {
        this.calories = calories;
    }

    public void prepare(){
        // Replaced console sleeps with a GUI progress bar.
        // AI-assisted: displays a modal JDialog with a JProgressBar while preparing.
        // You can change the total preparation time below (in milliseconds):
        int totalDurationMs = 4000; // <-- AI: set this value to control total prepare time

        final int steps = 100; // progress steps (percent)
        final int delay = Math.max(1, totalDurationMs / steps);

        final JDialog dialog = new JDialog((Frame) null, "Preparing: " + getName(), true);
        JProgressBar bar = new JProgressBar(0, steps);
        bar.setStringPainted(true);
        bar.setValue(0);

        JPanel panel = new JPanel(new BorderLayout(10,10));
        panel.add(new JLabel("Preparing your " + getName() + "..."), BorderLayout.NORTH);
        panel.add(bar, BorderLayout.CENTER);
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        dialog.getContentPane().add(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(null);

        // Timer updates the progress bar on the EDT. When complete, dialog.dispose() is called.
        Timer timer = new Timer(delay, new ActionListener(){
            public void actionPerformed(ActionEvent e){
                int v = bar.getValue() + 1;
                bar.setValue(v);
                bar.setString((v * 100 / steps) + "%");
                if (v >= steps) {
                    ((Timer)e.getSource()).stop();
                    dialog.dispose();
                }
            }
        });

        // Start timer and show modal dialog. This call will block until dialog is disposed.
        timer.start();
        dialog.setVisible(true);

        // After dialog closes, notify user (keeps behavior similar to previous console output)
        JOptionPane.showMessageDialog(null, "The " + getName() + " has been made!");
    }

    @Override
    public String toString(){
        return getName();
    }
}
