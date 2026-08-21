import java.util.ArrayList;
import javax.swing.JOptionPane;
public class RegularCustomer extends Customer {

    public RegularCustomer(String name, int orderID, ArrayList<Coffee> order) {
        super(name, orderID, order);
    }

    @Override
    public void payCoffee(){
        String[] paymentOptions = {"Cash", "Credit Card", "EBT"};
        int choice = JOptionPane.showOptionDialog(null, "Please select one of the following payment methods", "Payment Methods",
            JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                 null, paymentOptions, paymentOptions[0]);

        // Handle user closing/canceling the dialog similarly to PremiumCustomer
        if (choice == JOptionPane.CLOSED_OPTION || choice == -1) {
            JOptionPane.showMessageDialog(null, "Payment canceled: you must select a payment option.");
            payCoffee();
        } else {
            JOptionPane.showMessageDialog(null, "Payment complete using " + paymentOptions[choice] + ". Thank you for your purchase!");
        }

    }
}
