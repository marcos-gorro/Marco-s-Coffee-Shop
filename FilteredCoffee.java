import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class FilteredCoffee extends Coffee {
    private String brewType;

    public FilteredCoffee(String name,  double price, String description, int calories,String brewType){
        super(name,price, description, calories);
        this.brewType=brewType;
    }

    public String getBrewType(){
        return this.brewType;
    }
    public void setBrewType(String brewType){
        this.brewType = brewType;
    }

    @Override
    public void prepare(){
        // AI-assisted: use a modal progress bar for filtered coffee preparation.
        // Set the total preparation time (milliseconds) here:
        int totalDurationMs = 2500; // <-- change this value to control duration

        final int steps = 100;
        final int delay = Math.max(1, totalDurationMs / steps);

        final JDialog dialog = new JDialog((Frame) null, "Preparing: " + getBrewType() + " " + getName(), true);
        JProgressBar bar = new JProgressBar(0, steps);
        bar.setStringPainted(true);
        bar.setValue(0);

        JPanel panel = new JPanel(new BorderLayout(10,10));
        panel.add(new JLabel("Preparing your " + getBrewType() + " brew " + getName() + "..."), BorderLayout.NORTH);
        panel.add(bar, BorderLayout.CENTER);
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        dialog.getContentPane().add(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(null);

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

        timer.start();
        dialog.setVisible(true);

        // After preparation completes, show a short confirmation
        JOptionPane.showMessageDialog(null, "Your " + getBrewType() + " Brewed Coffee"  + " is finished!");
    }


    @Override
    public String toString(){
        return  getBrewType() + " brew coffee" ;
    }
}
