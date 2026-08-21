import java.util.ArrayList;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Espresso extends Coffee{
    private int numOfShots;
    private String milkType;
    private ArrayList<String> additionalIngredients;


    //For just shots of coffee (Espresso, Americano)
    public Espresso (String name,  double price, String description, int calories, int numOfShots){
        super(name,price, description, calories);
        this.numOfShots = numOfShots;
        this.milkType = null;
        this.additionalIngredients = null;
    }

    //For Expresso Based drinks (Latte, Mocha, etc)
    public Espresso (String name,  double price, String description, int calories, int numOfShots, String milkType, ArrayList<String> additionalIngredients){
        super(name,price, description, calories);
        this.numOfShots = numOfShots;
        this.milkType = milkType;
        this.additionalIngredients = additionalIngredients;
    }
    
    public int getNumOfShots() {
        return numOfShots;
    }

    public void setNumOfShots(int numOfShots) {
        this.numOfShots = numOfShots;
    }

    public String getMilkType() {
        return milkType;
    }

    public void setMilkType(String milkType) {
        this.milkType = milkType;
    }

    public ArrayList<String> getAdditionalIngredients() {
        return additionalIngredients;
    }

    public void setAdditionalIngredients(ArrayList<String> additionalIngredients) {
        this.additionalIngredients = additionalIngredients;
    }

    @Override
    public void prepare(){
        // AI-assisted: show a modal progress dialog (JProgressBar).
        // You can change the total preparation time (in milliseconds) here:
        int totalDurationMs = 3000; // <-- set duration for espresso preparation

        final int steps = 100;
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

        // After progress completes, show a summary message including shots/milk/ingredients
        StringBuilder msg = new StringBuilder();
        msg.append("Your " + getName() + " has been made!\n");
        msg.append("Shots: " + getNumOfShots());
        if (getMilkType() != null) msg.append("\nMilk: " + getMilkType());
        if (getAdditionalIngredients() != null && getAdditionalIngredients().size() > 0){
            msg.append("\nAdded: ");
            for (int i=0;i<getAdditionalIngredients().size();i++){
                if (i>0) msg.append(", ");
                msg.append(getAdditionalIngredients().get(i));
            }
        }
        JOptionPane.showMessageDialog(null, msg.toString());
    }
    @Override
    public String toString(){
        //Default message
        String message = super.toString() + " with " + getNumOfShots() + " shots";
            switch(getName()){
                case "Espreso":
                case "Americano":
                return  message;
                case "Latte":
                case "Mocha":
                    if (getMilkType() != null) {
                        message += " and " + getMilkType().toLowerCase();
                    }
                    //different string returns based on amount of additional ingredients
                    if (getAdditionalIngredients() != null && getAdditionalIngredients().size() >= 1){
                        message += "\n    With ";
                        for (int i=0;i<getAdditionalIngredients().size();i++){
                            if (i>0) {
                                message += ", ";
                            }
                            message += getAdditionalIngredients().get(i);
                        }
                    }
                default:
                    return message;
            }
    }

}