import java.util.ArrayList;

import javax.swing.JOptionPane;

public class PremiumCustomer extends Customer {

    public static final double DISCOUNT = 0.10;
    public PremiumCustomer (String name, int orderID, ArrayList<Coffee> order) {
        super(name,orderID,order);
    }

    @Override
    public void payCoffee(){
        String[] paymentOptions = {"Cash", "Credit Card", "Bitcoin"};
        // showOptionDialog returns the index of the chosen option or -1 if closed
        int choice = JOptionPane.showOptionDialog(null, "Please select one of the following payment methods", "Premium Payment Methods",
        JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, 
             null, paymentOptions, paymentOptions[0]);

        // The following if/else block was added with AI assistance: it handles
        // each payment option, shows a thank-you message on successful payment,
        // and warns the user if they close/cancel the dialog.
        if (choice == JOptionPane.CLOSED_OPTION || choice == -1) {
            JOptionPane.showMessageDialog(null, "Payment canceled: you must select a payment option.");
            payCoffee();
        } else if (choice == 0) { // Cash
            JOptionPane.showMessageDialog(null, "Payment complete using Cash. Thank you for your purchase!");
        } else if (choice == 1) { // Credit Card
            JOptionPane.showMessageDialog(null, "Payment complete using Credit Card. Thank you for your purchase!");
        } else if (choice == 2) { // Bitcoin
            JOptionPane.showMessageDialog(null, "Payment complete using Bitcoin. Thank you for your purchase!");
        } 

    }
}
