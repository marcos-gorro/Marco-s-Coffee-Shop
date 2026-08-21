/*
 * Modifications made with assistance of an AI tool.
 * Prompts used:
 * - "need help with order menu frame. I want it to open when you click Start order button and then hide main menu screen."
 * - "Help make the order frame buttons look more organized"
 * - "For create receipt message, i want to make it be on the left of the frame without any issue and have a new line for each item"
 * - "I want to also be able to read from the input.txt and to create receipts from it."
 */
import java.util.ArrayList;
import java.util.Arrays;
import java.util.InputMismatchException;
import java.util.Scanner;
import java.util.jar.Attributes.Name;
// AI-assisted: imports added to support reading/parsing receipt files on startup
import java.io.*;
import java.util.regex.*;
import java.util.Comparator;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.*;

import javax.print.attribute.standard.MediaSize.NA;
import javax.swing.*;
import javax.swing.border.Border;


public class CoffeeShopGUI implements ActionListener {
    //Order ID starts at 0 then increments every time an order is placed
    private static int orderID = 0;
    //Creates Order array list
    //TODO: Save array list and store as text in Receipts folder and add to order history

    //Current customer Order 
    private static ArrayList<Coffee> customerOrder = new ArrayList<Coffee>();

    //Saves orders
    private static ArrayList<ArrayList<Coffee>> orderHistory = new ArrayList<ArrayList<Coffee>>();
    //saves customer info 
    private static ArrayList<Customer> customerHistory = new ArrayList<Customer>();
    //tracks whether each order is active (true) or passive (false)
    // AI-assisted: this list was added to track order active/passive status
    private static ArrayList<Boolean> orderActive = new ArrayList<Boolean>();
    private String customerName;
    //0 for yes, 1 for no
    private int isPremiumCustomer; 


    //Used Claude AI to come up with better solution of storing data
    private static final String[] NAMES = {"Coffee", "Filtered Coffee", "Espresso", "Americano", "Latte", "Mocha"};
    private static final double[] PRICES  = {3.00, 4.00, 1.00, 3.00, 4.50, 4.50};
    private static final int[] CALORIES  = {5, 4, 2, 15, 150, 200};
    private static final String[] DESCRIPTIONS = {
        "Simply made.",
        "Made using coffee grounds dripped with hot water.",
        "Made with concentrated shots of intense coffee.",
        "Made with 2 shots of espresso and diluting with hot water.",
        "Made with 1-2 shots of espresso with roughly 3× milk.",
        "Normal coffee combined with cocoa powder."
    };
    private static final String[] BREWTYPES = {"Dark", "Medium", "Light"};
    private static final String[] SHOTS = {"Single", "Double", "Triple"};
    private static final String[] MILKTYPES = {"Whole Milk", "Almond Milk", "Skim Milk", "Oat Milk"};
    private static final String[] ADDITIONALINGREDIENTS = {"Whipped Cream", "Caramel", "Cinnamon", "Vanilla", "Lavender", "Chocolate"};

    




    //GUI components
    //Frames (Welcome Frame, Order Frame, Payment Frame)
    private JFrame mainFrame;
    private JFrame orderFrame;
    private JFrame paymentFrame;
    //History frame and display area
    // AI-assisted: history UI components (frame + text area) were added
    private JFrame historyFrame;
    private JTextArea historyArea;

    //Labels (Welcome Message, Order message, Pay message) and receipt area
    private JLabel welcomeMessageLabel;
    private JLabel orderMessageLabel;
    private JLabel payMessagLabel;
    // Used Copilot: replaced single-line JLabel receipt with a multiline
    // JTextArea wrapped in a JScrollPane so the receipt shows left-aligned
    // multiline text (one line per item) and remains scrollable when long.
    private JTextArea receiptArea;


    //Button panels (Options for Frame, Ordering button panel, pay/cancel panel, cancel/confirm payment panel)
    private JPanel mainMenuOptionsPanel;
    private JPanel orderPanel;
    private JPanel payCancelPanel;
    private JPanel cancelConfirmPanel;




    //GUI's
    private void createAndShowGUIMain(){
        //For Welcome Frame
        createWelcomeFrame();
        createWelcomeMessage();
        createMainMenuPanel();
        
        //Main Menu Screen
        mainFrame.pack();
        mainFrame.setLocationRelativeTo(null); // Used Google AI to figure out how to center screen when running
        mainFrame.setVisible(true);
        mainFrame.setResizable(false);
        mainFrame.getContentPane().setBackground(Color.decode("#6e563d"));


    }

    //Used copilot for help with showing the order frame
    private void createAndShowGUIOrder(){
        //For Order Frame
        createOrderFrame();
        createOrderMessage();
        createOrderMenuPanel();
        createCancelPayPanel();

        //Order Menu
        orderFrame.pack();
        orderFrame.setLocationRelativeTo(null);
        orderFrame.setVisible(true);
        orderFrame.setResizable(false);
        orderFrame.getContentPane().setBackground(Color.WHITE);
    }

    private void createAndShowGUIPayment(){
        createPaymentFrame();
        createPayMessage();
        createCustomerObject();
        createReceiptMessage();
        createCancelOrConfirmPaymentPanel();
        
        paymentFrame.pack();
        paymentFrame.setLocationRelativeTo(null);
        paymentFrame.setVisible(true);
        paymentFrame.setResizable(false);
        paymentFrame.getContentPane().setBackground(Color.WHITE);
    }

    // Creates and shows Order History frame with a JTextArea listing orders
    // AI-assisted: new method to render order history and statuses
    private void createAndShowHistoryFrame(){
        if (historyFrame == null) {
            historyFrame = new JFrame("Order History");
            historyFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            historyFrame.setPreferredSize(new Dimension(700,600));
            historyArea = new JTextArea();
            historyArea.setEditable(false);
            historyArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
            JScrollPane scroll = new JScrollPane(historyArea);
            scroll.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
            historyFrame.getContentPane().add(scroll, BorderLayout.CENTER);
        }
        updateOrderHistoryMessage();
        historyFrame.pack();
        historyFrame.setLocationRelativeTo(null);
        historyFrame.setVisible(true);
    }





    //Should be called only after
    private void createCustomerObject() {
        if (customerOrder == null) return;
        // store a defensive copy of the current order so later modifications
        // to `customerOrder` do not change the saved history entry (AI-assisted)
        ArrayList<Coffee> orderCopy = new ArrayList<Coffee>(customerOrder);
        if(isPremiumCustomer == JOptionPane.YES_OPTION){
            orderHistory.add(orderCopy);
            customerHistory.add(new PremiumCustomer(customerName, orderID, orderCopy));
        } else{
            orderHistory.add(orderCopy);
            customerHistory.add(new RegularCustomer(customerName, orderID, orderCopy));
        }
        // mark newly created order as active (AI-assisted addition)
        orderActive.add(true);
        // increment orderID for next order
        orderID++;
    }

    //Frames
    private void createWelcomeFrame(){
        mainFrame = new JFrame("Marco's Coffee Shop");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setPreferredSize(new Dimension(750,750));
    }

    private void createOrderFrame(){
        orderFrame = new JFrame("Order Menu");
        orderFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        orderFrame.setPreferredSize(new Dimension(750,750));
        // use BorderLayout so order components can be placed predictably
        orderFrame.setLayout(new BorderLayout());
    }

    private void createPaymentFrame(){
        paymentFrame = new JFrame("Payment");
        paymentFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        paymentFrame.setPreferredSize(new Dimension(750,750));
    }

    


    //Messages
    private void createWelcomeMessage(){
        welcomeMessageLabel = new JLabel();
        welcomeMessageLabel.setText("Welcome to Marco's Coffee Shop");
        welcomeMessageLabel.setFont(new Font("SansSerif", Font.BOLD, 30));
        welcomeMessageLabel.setForeground(Color.BLACK);
        welcomeMessageLabel.setVerticalAlignment(JLabel.CENTER);
        welcomeMessageLabel.setHorizontalAlignment(JLabel.CENTER);
        
        mainFrame.add(welcomeMessageLabel);
    }

    private void createOrderMessage(){
        orderMessageLabel = new JLabel();
        orderMessageLabel.setText("Please select some Coffee!");
        orderMessageLabel.setFont(new Font("SansSerif", Font.BOLD, 30));
        orderMessageLabel.setForeground(Color.BLACK);
        orderMessageLabel.setVerticalAlignment(JLabel.TOP);
        orderMessageLabel.setHorizontalAlignment(JLabel.CENTER);
        // place message at the top of the order frame
        orderFrame.add(orderMessageLabel, BorderLayout.NORTH);
    }

    private void createPayMessage(){
        payMessagLabel = new JLabel();
        payMessagLabel.setText("Payment");
        payMessagLabel.setFont(new Font("SansSerif", Font.BOLD, 30));
        payMessagLabel.setForeground(Color.BLACK);
        payMessagLabel.setVerticalAlignment(JLabel.TOP);
        payMessagLabel.setHorizontalAlignment(JLabel.CENTER);
        paymentFrame.add(payMessagLabel, BorderLayout.NORTH);
    }

     // Used Copilot : createReceiptMessage now uses `receiptArea` (a JTextArea)
    // wrapped in a JScrollPane and added to the WEST side to appear on the left.
    private void createReceiptMessage(){
        receiptArea = new JTextArea();
        receiptArea.setText(createReceiptString());
        receiptArea.setFont(new Font("SansSerif", Font.PLAIN, 30));
        receiptArea.setForeground(Color.BLACK);
        receiptArea.setEditable(false);
        receiptArea.setOpaque(true);
        receiptArea.setBackground(Color.WHITE);
        receiptArea.setLineWrap(false);
        receiptArea.setWrapStyleWord(false);

        JScrollPane scroll = new JScrollPane(receiptArea);
        scroll.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        // Place the receipt on the left side of the payment frame
        paymentFrame.add(scroll, BorderLayout.CENTER);
    }
    

    // Rebuilds the history text from orderHistory and customerHistory
    // AI-assisted: new method that formats and updates the history display
    private void updateOrderHistoryMessage(){
        StringBuilder sb = new StringBuilder();
        if (orderHistory == null || orderHistory.size() == 0) {
            sb.append("No orders yet.\n");
            historyArea.setText(sb.toString());
            return;
        }
        for (int i = 0; i < orderHistory.size(); i++){
            ArrayList<Coffee> order = orderHistory.get(i);
            Customer cust = null;
            if (i < customerHistory.size()) cust = customerHistory.get(i);
            boolean active = true;
            if (i < orderActive.size()) active = orderActive.get(i);

            sb.append(formatOrderString(order, cust, active));
        }
        historyArea.setText(sb.toString());
        historyArea.setCaretPosition(0);
    }

   

    




    //Buttons Panels
    private void createMainMenuPanel(){
        String[] buttons = {"Check Menu", "Start Order", "Order History"};
        mainMenuOptionsPanel = new JPanel(new GridLayout(1,3,5,5));
        mainMenuOptionsPanel.setBorder(BorderFactory.createLineBorder(Color.WHITE, 5, false));
        for(String btn :buttons){
            mainMenuOptionsPanel.add(createButton(btn));
        }
        mainFrame.add(mainMenuOptionsPanel, BorderLayout.SOUTH);
    }

    private void createOrderMenuPanel(){
        String[] buttons = NAMES;
        // increase gaps and add padding so buttons look organized
        orderPanel = new JPanel(new GridLayout(2,3, 10,10));
        orderPanel.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        for(String btn: buttons){
            orderPanel.add(createButton(btn));
        }
        // show order buttons in the center of the order frame
        orderPanel.setVisible(true);
        orderFrame.add(orderPanel, BorderLayout.CENTER);
        
    }

     private void createCancelPayPanel(){

        String[] buttons = {"Cancel Order", "Pay"};
        // create a small panel with Cancel and Pay buttons
        payCancelPanel = new JPanel(new GridLayout(1,2,10,10));
        payCancelPanel.setBorder(BorderFactory.createEmptyBorder(10,20,20,20));

        for(String btn: buttons){
            payCancelPanel.add(createButton(btn));
        }

        orderFrame.add(payCancelPanel, BorderLayout.SOUTH);
        payCancelPanel.setVisible(true);
    }

    private void createCancelOrConfirmPaymentPanel(){
        String[] buttons = {"Cancel Payment", "Confirm Payment"};

        cancelConfirmPanel = new JPanel(new GridLayout(1,2,10,10));
        cancelConfirmPanel.setBorder(BorderFactory.createEmptyBorder(10,20,20,20));

        for(String btn: buttons){
            cancelConfirmPanel.add(createButton(btn));
        }

        paymentFrame.add(cancelConfirmPanel, BorderLayout.SOUTH);
        cancelConfirmPanel.setVisible(true);
    }


    //Buttons
    private JButton createButton(String text){
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 18));
        btn.addActionListener(this);
        //(Copilot AI) give buttons a consistent comfortable size and padding
        btn.setPreferredSize(new Dimension(140,70));
        btn.setMargin(new Insets(8,12,8,12));
        btn.setFocusPainted(false);
        btn.setBackground(Color.WHITE);
        btn.setForeground(Color.BLACK);
        return btn;
    }




    //Popups
    private void createMenuPopup(){
        String message = createMenuString();
        JOptionPane.showMessageDialog(null,
        message,
        "Menu",
        JOptionPane.PLAIN_MESSAGE);
    }

    //For Customer info to make an object
    private void createCustomerInfoPopup(){
        while (true) {
            //Gets customer name
            String name = JOptionPane.showInputDialog("Please enter your name before ordering ");
            // user pressed Cancel
            if (name == null) {
                // user canceled the popup; ensure no stale name remains
                customerName = null;
                break;
            }

            // reject empty or whitespace-only names
            if (name.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please input a valid name.", "Invalid Name", JOptionPane.WARNING_MESSAGE);
                continue; // prompt again
            }
            customerName = name.trim();
            
            //Gets if premium customer, 0 yes, 1 no, -1 cancel
            isPremiumCustomer = JOptionPane.showConfirmDialog(null, "Are you a premium member?", "Premium Membership", 
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            //Canceled menu
            if (isPremiumCustomer == JOptionPane.CLOSED_OPTION) {
                customerName = null;
                break;
            }
            //Not a premium customer
            if(isPremiumCustomer == JOptionPane.NO_OPTION){
                //For if they want to join the membership
                int wantsToBePremium = JOptionPane.showConfirmDialog(null, "Would you like to start a membership for a 10% discount?\n$4.99/month", "Premium Membership", 
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (wantsToBePremium == JOptionPane.CLOSED_OPTION) {
                    customerName = null;
                    break;
                }
                
                if(wantsToBePremium ==  JOptionPane.YES_OPTION){
                    JOptionPane.showMessageDialog(null, "Thank you so much for joining!\nA 10% discount will be added to your order." +
                    "\nYour order ID: " + orderID); 
                    break;
                } else{
                    JOptionPane.showMessageDialog(null, "Welcome " + customerName + "!!!\nYour order ID: " + orderID);
                }
            //Is a premium customer
            } else{
                JOptionPane.showMessageDialog(null, "Welcome Back " + customerName + "!\nYour order ID: " + orderID);
                break;
            }
            break;
        }
    }
    
    //For Filtered Coffee brew type selection
    private int createBrewTypeSelectPopup(){
        int choice  = JOptionPane.showOptionDialog(null, "Select a brew type:", "Filtered Coffee",
             JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, 
             null, BREWTYPES, BREWTYPES[0]);

        return choice;
    }

    //For expresso shot amount and milk type selection
    private int createNumShotsSelectPopup(){
        int choice  = JOptionPane.showOptionDialog(null, "Select how many shots you want:", "Espresso",
             JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, 
             null, SHOTS, SHOTS[0]);

        return choice;
    }
    private int createMilkTypeSelectPopup(String coffeeName){
        int choice  = JOptionPane.showOptionDialog(null, "Select a Milk type:", coffeeName,
             JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, 
             null, MILKTYPES, MILKTYPES[0]);

        return choice;
    }

    private ArrayList<String> createAdditionalIngredientsSelectPopup(ArrayList<String> additionalIngredientsChosen){
        int choice1  = JOptionPane.showOptionDialog(null, "Select any additional ingredients:", "Extra Ingredients",
             JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, 
             null, ADDITIONALINGREDIENTS, ADDITIONALINGREDIENTS[0]);

             //if menu isnt closed
            if (choice1 != JOptionPane.CLOSED_OPTION){

                //If an ingredient has already been added
                 if(additionalIngredientsChosen.contains(ADDITIONALINGREDIENTS[choice1])){
                JOptionPane.showMessageDialog(null, "You already added " + ADDITIONALINGREDIENTS[choice1] + " to your drink.");
                 }else{
                    additionalIngredientsChosen.add(ADDITIONALINGREDIENTS[choice1]);
                 }

            int choice2 = JOptionPane.showConfirmDialog(null, "Would you like to add any more ingredients?", "Confirmation", JOptionPane.YES_NO_OPTION);
            if (choice2 == JOptionPane.YES_OPTION) {
                return createAdditionalIngredientsSelectPopup(additionalIngredientsChosen);
            } else {
                JOptionPane.showMessageDialog(null, "No more extra ingredients will be added.");
                return additionalIngredientsChosen;
            }
        } else{
            JOptionPane.showMessageDialog(null, "No additional ingredients will be added.");
            return additionalIngredientsChosen;
        }
    }




    
    //Final step before adding item to order
    //TODO:  stop order when user x outs of any additional info screen
    private void createConfirmationPopup(String coffeeName, int coffeeIndex){
        //default message
        String message = "Are you sure you want to order a " + coffeeName +" for $" + PRICES[coffeeIndex] + "?";

        //Special message for Espresso and americano
        if(coffeeName.equals("Espresso")){
            //up until order
            message = message.substring(0,30) + " an Espresso for $" + PRICES[coffeeIndex] + " per shot?";
        } else if (coffeeName.equals("Americano")){
            message = message.substring(0,30) + " an Americano for $" + PRICES[coffeeIndex] + "?";
        }
        int choice = JOptionPane.showConfirmDialog(null, message, "Confirmation", JOptionPane.YES_NO_OPTION);
        
        // Check the user's choice and display a corresponding message
        if (choice == JOptionPane.YES_OPTION) {
            //default cases
            String specificCoffeeName = "Coffee";
            int brewChoice = 0;
            int shotChoice = 0;
            int milkChoice= 0;
            ArrayList<String> additionalIngredientsChosen = new ArrayList<String>();
            switch(coffeeName){
                    case "Coffee": 
                        customerOrder.add(new Coffee(NAMES[coffeeIndex], PRICES[coffeeIndex], 
                                    DESCRIPTIONS[coffeeIndex], CALORIES[coffeeIndex]));
                        break;
                    case "Filtered Coffee": //Accepts brew type
                           brewChoice = createBrewTypeSelectPopup();
                            //If canceled, does nothing
                            if (brewChoice == -1){
                                JOptionPane.showMessageDialog(null, "Item canceled");
                                break;
                            }else{
                                customerOrder.add(new FilteredCoffee(NAMES[coffeeIndex], PRICES[coffeeIndex], 
                                    DESCRIPTIONS[coffeeIndex], CALORIES[coffeeIndex], BREWTYPES[brewChoice]));
                                specificCoffeeName = BREWTYPES[brewChoice] + " brewed coffee";
                            }
                            break;
                    case "Espresso": //Accepts only shot selection
                            shotChoice = createNumShotsSelectPopup();

                            if (shotChoice==JOptionPane.CLOSED_OPTION){
                                JOptionPane.showMessageDialog(null, "Item canceled");
                            }else{
                                //adding 1 to shotChoice because method returns 0,1,2 for 1,2,3 shots
                                //multiplying price per shot 
                                customerOrder.add(new Espresso(NAMES[coffeeIndex], PRICES[coffeeIndex] * (shotChoice+1), 
                                    DESCRIPTIONS[coffeeIndex], CALORIES[coffeeIndex], shotChoice  + 1));
                                specificCoffeeName = SHOTS[shotChoice] + " shot of expresso";
                            }
                                break;
                    case "Americano": //Accepts no extra parameters, sets number of shots to 2
                            customerOrder.add(new Espresso(NAMES[coffeeIndex], PRICES[coffeeIndex], 
                                DESCRIPTIONS[coffeeIndex], CALORIES[coffeeIndex], 2));
                            specificCoffeeName = "Classic Americano";
                            break;
                    case "Latte": //Accepts shot, milk, and additional ingredient selection
                    case "Mocha": 
                            shotChoice = createNumShotsSelectPopup();
                            milkChoice =createMilkTypeSelectPopup(coffeeName);
                            additionalIngredientsChosen = createAdditionalIngredientsSelectPopup(additionalIngredientsChosen);

                            if (shotChoice==JOptionPane.CLOSED_OPTION || milkChoice==JOptionPane.CLOSED_OPTION){
                                JOptionPane.showMessageDialog(null, "Item canceled");
                            }else{
                                //adding 1 to shotChoice because method returns 0,1,2 for 1,2,3 shots
                                customerOrder.add(new Espresso(NAMES[coffeeIndex], PRICES[coffeeIndex], 
                                    DESCRIPTIONS[coffeeIndex], CALORIES[coffeeIndex], shotChoice  + 1, MILKTYPES[milkChoice], additionalIngredientsChosen));
                                    //Adds extra ingredients if chosen any
                                if(additionalIngredientsChosen != null && additionalIngredientsChosen.size() >0){
                                    specificCoffeeName = NAMES[coffeeIndex] + " with " + SHOTS[shotChoice].toLowerCase() + " shot of espresso, " + MILKTYPES[milkChoice].toLowerCase() + ", and ";
                                for(int i =0; i < additionalIngredientsChosen.size() ;i++){
                                    specificCoffeeName += additionalIngredientsChosen.get(i).toLowerCase() + ", ";
                                }

                                //Removes the last ", "
                                specificCoffeeName = specificCoffeeName.substring(0, specificCoffeeName.length() - 2);
                                } else{
                                    specificCoffeeName = NAMES[coffeeIndex] + " with " + SHOTS[shotChoice].toLowerCase() + " shot of espresso and " + MILKTYPES[milkChoice].toLowerCase();
                                }
                            }
                            break;
                }
           if(brewChoice != JOptionPane.CLOSED_OPTION && shotChoice != JOptionPane.CLOSED_OPTION && milkChoice != JOptionPane.CLOSED_OPTION){
             JOptionPane.showMessageDialog(null, specificCoffeeName + " added to your order.");
           }
        } else if (choice == JOptionPane.NO_OPTION) {
            JOptionPane.showMessageDialog(null, coffeeName + " not added to your order.");
        } else {
            JOptionPane.showMessageDialog(null, "Operation canceled.");
        }
        
    }


    @Override
    public void actionPerformed(ActionEvent e){
        String cmd = e.getActionCommand();

        if(cmd.equals("Check Menu")){
            createMenuPopup();
            return;
        }

        if(cmd.equals("Start Order")){
            createCustomerInfoPopup();
            if (customerName != null ){
            // initialize a fresh customer order (fixes NPE when previous order was canceled)
            customerOrder = new ArrayList<Coffee>();
            // open the order frame and hide the main menu
            createAndShowGUIOrder();
            mainFrame.setVisible(false);
            }
            return;
        }

        if(cmd.equals("Order History") || cmd.equals("Check History")){
            loadInputFile();
            createAndShowHistoryFrame();
            return;
        }

        if (cmd.equals("Pay")){
            // open payment frame and hide order frame
            createAndShowGUIPayment();
            if (orderFrame != null) orderFrame.setVisible(false);
            return;
        }

        if(cmd.equals("Cancel Order")){
            //Sets order and customer name to null if canceled
            customerOrder = null;
            customerName = "";

            // return to main menu (Used Copilot for help)
            if (orderFrame != null) orderFrame.setVisible(false);
            if (mainFrame != null) mainFrame.setVisible(true);
            return;
        }

        if(cmd.equals("Cancel Payment")){
            //Payment cancel popup
            JOptionPane.showMessageDialog(null, "Payment Canceled. Your info has been removed from the system");

            //Removes last Order and Customer from history (arraylist and object constructed when payment frame opens)
            //If no items were added, then the history will be null as well
            if(orderHistory != null && customerHistory !=null){
                if (!orderHistory.isEmpty()) orderHistory.remove(orderHistory.size()-1);
                if (!customerHistory.isEmpty()) customerHistory.remove(customerHistory.size()-1);
                if (!orderActive.isEmpty()) orderActive.remove(orderActive.size()-1);
            }
            //Sets order and customer name to null if canceled
            customerOrder = null;
            customerName = "";


            if (paymentFrame != null) paymentFrame.setVisible(false);
            if (mainFrame != null) mainFrame.setVisible(true);
            return;
        }

        if(cmd.equals("Confirm Payment")){
            //Calls payCoffee method and asked 
            if(customerOrder==null ||customerOrder.isEmpty()){
                JOptionPane.showMessageDialog(null, "You need to add items to your order before paying.");
                return;
            } else {
                int lastIdx = customerHistory.size() - 1;
                if (lastIdx < 0) {
                    JOptionPane.showMessageDialog(null, "No customer found for this order.");
                    return;
                }
                customerHistory.get(lastIdx).payCoffee();

                if (lastIdx < orderHistory.size()){
                    for(Coffee coffee: orderHistory.get(lastIdx)){
                        coffee.prepare();
                    }
                }
                // mark order as passive after successful payment
                if (lastIdx < orderActive.size() && lastIdx >= 0){
                    orderActive.set(lastIdx, false);
                }
                // AI-assisted: write the finalized, formatted receipt to file after payment
                try {
                    if (lastIdx < orderHistory.size()) {
                        String finalReceipt = formatOrderString(orderHistory.get(lastIdx), customerHistory.get(lastIdx), false);
                        writeReceiptToFile(finalReceipt, customerHistory.get(lastIdx).getOrderID());
                    }
                } catch (Exception ex) {
                    System.err.println("Failed to save receipt after payment: " + ex.getMessage());
                }
                JOptionPane.showMessageDialog(null, "Your Order is Complete!!\nPlease Come Again!!");
                JOptionPane.showMessageDialog(null, "You will be returened to the main menu to order again");
                if (paymentFrame != null) paymentFrame.setVisible(false);
                if (mainFrame != null) mainFrame.setVisible(true);
                return;
            }
        }

        //Used google Ai for help with contains method but for String array
        //When an item is clicked to order
        if (Arrays.asList(NAMES).contains(cmd)){
            int coffeeIndex = Arrays.asList(NAMES).indexOf(cmd);
            createConfirmationPopup(cmd, coffeeIndex);
        }
        

        
    }

    //String methods for creating menu and receipt
    private String createMenuString(){
        String menuString = "";
        for(int i = 0; i < NAMES.length;i++){
            menuString += "-" + NAMES[i] + ": " + CALORIES[i] + " calories" + " ($" + PRICES[i] + ")" + "\n" + DESCRIPTIONS[i] + "\n\n";

        }
        return menuString;
    }

    private String createReceiptString(){
        // Use the shared history-formatting so receipts and history match
        // Prefer the last stored order in history (snapshot) — more reliable
        int lastIdx = customerHistory.size() - 1;
        if (lastIdx >= 0 && lastIdx < orderHistory.size()){
            Customer cust = customerHistory.get(lastIdx);
            ArrayList<Coffee> order = orderHistory.get(lastIdx);
            return formatOrderString(order, cust, true);
        }
        if (customerOrder == null || customerOrder.size() == 0) {
            return "No items in order.\nTotal: $0.00";
        }
        Customer cust = (lastIdx >= 0) ? customerHistory.get(lastIdx) : null;
        return formatOrderString(customerOrder, cust, true);
    }

    // Shared formatter used by both history and receipt generation
    private String formatOrderString(ArrayList<Coffee> order, Customer cust, boolean active) {
        StringBuilder sb = new StringBuilder();
        int id = (cust != null) ? cust.getOrderID() : 0;
        sb.append("Order ID: " + id + "    Status: " + (active ? "Active" : "Passive") + "\n");
        if (cust != null) sb.append("Customer: " + cust.getName() + " (" + cust.getClass().getSimpleName() + ")\n");
        sb.append("Items:\n");
        double subtotal = 0.0;
        if (order != null){
            for (Coffee c : order){
                sb.append("  - " + c.toString() + "    $");
                sb.append(String.format("%.2f", c.getPrice()) + "\n");
                subtotal += c.getPrice();
            }
        }
        sb.append(String.format("Subtotal: $%.2f\n", subtotal));
        if (cust != null && cust.getClass().getSimpleName().contains("Premium")){
            double discount = subtotal * 0.10;
            sb.append(String.format("Discount (10%%): -$%.2f\n", discount));
            subtotal -= discount;
        }
        double tax = subtotal * 0.02;
        sb.append(String.format("Tax (2%%): $%.2f\n", tax));
        sb.append(String.format("Total: $%.2f\n", subtotal + tax));
        sb.append("--------------------------------------------------\n");
        return sb.toString();
    }

    // AI-assisted: writes a formatted order/receipt string to Receipts/receipt_<orderId>.txt
    // Uses PrintWriter to create/overwrite the receipt file.
    private void writeReceiptToFile(String content, int orderId) {
        try {
            java.io.File dir = new java.io.File("Receipts");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            String filename = "Receipts" + java.io.File.separator + "receipt_" + orderId + ".txt";
            try (java.io.PrintWriter pw = new java.io.PrintWriter(filename)) {
                pw.print(content);
            }
        } catch (Exception e) {
            // Log to stderr but do not interrupt GUI flow
            System.err.println("Failed to write receipt file: " + e.getMessage());
        }
    }


    public static void main(String[] args) {
        CoffeeShopGUI gui = new CoffeeShopGUI();
        // AI-assisted: load any existing receipts into memory before showing the GUI
        gui.loadReceiptsFromFolder();
        gui.loadInputFile();

        // AI-assisted: receipts are loaded on startup (no debug CLI mode retained)
        SwingUtilities.invokeLater(new Runnable() {
            public void run(){
                gui.createAndShowGUIMain();
            }
        });
    }

    // AI-assisted: Load receipt files from the Receipts folder and rebuild order/customer history
    // This method was added with AI help to restore previous orders on startup.
    private void loadReceiptsFromFolder(){
        File dir = new File("Receipts");
        if (!dir.exists() || !dir.isDirectory()) return;

        File[] files = dir.listFiles(new FilenameFilter(){
            public boolean accept(File d, String name){
                return name.startsWith("receipt_") && name.endsWith(".txt");
            }
        });
        if (files == null || files.length == 0) return;

        // sort by name so older receipts load first
        Arrays.sort(files, new Comparator<File>(){
            public int compare(File a, File b){ return a.getName().compareTo(b.getName()); }
        });

        int nextOrderId = orderID;

        for (File f : files){
            try (BufferedReader br = new BufferedReader(new FileReader(f))){
                String line;
                int id = -1;
                boolean active = true;
                String custName = null;
                String custClassName = null;
                ArrayList<Coffee> order = new ArrayList<Coffee>();

                while ((line = br.readLine()) != null){
                    if (line.startsWith("Order ID:")){
                        Pattern p = Pattern.compile("Order ID:\\s*(\\d+)\\s+Status:\\s*(\\w+)");
                        Matcher m = p.matcher(line);
                        if (m.find()){
                            id = Integer.parseInt(m.group(1));
                            active = m.group(2).equalsIgnoreCase("Active");
                            if (id >= nextOrderId) nextOrderId = id + 1;
                        }
                    } else if (line.startsWith("Customer:")){
                        Pattern p = Pattern.compile("Customer:\\s*(.*)\\s+\\((\\w+)\\)");
                        Matcher m = p.matcher(line);
                        if (m.find()){
                            custName = m.group(1).trim();
                            custClassName = m.group(2).trim();
                        }
                    } else if (line.startsWith("  - ")){
                        // item may span multiple lines. Gather lines until we find a '$' price.
                        String descPart = line.substring(4).trim();
                        String priceLine = null;
                        int dollarIdx = descPart.lastIndexOf('$');
                        if (dollarIdx == -1) {
                            // read following lines until one contains the price
                            br.mark(1024);
                            String next;
                            while ((next = br.readLine()) != null){
                                if (next.trim().isEmpty()) continue;
                                if (next.indexOf('$') != -1){
                                    priceLine = next;
                                    break;
                                } else {
                                    // append continuation to description (e.g., "With Vanilla...")
                                    descPart += " " + next.trim();
                                }
                            }
                        } else {
                            priceLine = descPart;
                        }

                        if (priceLine != null){
                            int pIdx = priceLine.lastIndexOf('$');
                            String pricePart = priceLine.substring(pIdx+1).trim();
                            String namePart;
                            if (priceLine == descPart){
                                namePart = descPart.substring(0, pIdx).trim();
                            } else {
                                // remove trailing price portion from priceLine and append to desc
                                String beforePrice = priceLine.substring(0, pIdx).trim();
                                namePart = (descPart + " " + beforePrice).trim();
                            }
                            double price = 0.0;
                            try { price = Double.parseDouble(pricePart); } catch (Exception ex) {}
                            Coffee c = createCoffeeFromItemLine(namePart, price);
                            order.add(c);
                        }
                    }
                }

                if (id == -1) continue;

                orderHistory.add(order);
                if (custClassName != null && custClassName.toLowerCase().contains("premium")){
                    customerHistory.add(new PremiumCustomer(custName, id, order));
                } else {
                    customerHistory.add(new RegularCustomer(custName, id, order));
                }
                orderActive.add(active);

            } catch (Exception e){
                System.err.println("Failed to load receipt " + f.getName() + ": " + e.getMessage());
            }
        }

        // ensure next orderID continues after loaded receipts
        orderID = Math.max(orderID, nextOrderId);
    }

    // AI-assisted: Load orders from input.txt file with simplified format and populate order history
    // Similar structure to loadReceiptsFromFolder but reads from a single input file
    private void loadInputFile(){
        File inputFile = new File("input.txt");
        if (!inputFile.exists()) {
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(inputFile))){
            String line;
            int currentOrderId = -1;
            boolean currentActive = true;
            String currentCustomer = null;
            String currentCustomerType = null;
            ArrayList<Coffee> currentOrder = new ArrayList<Coffee>();
            String lastItemLine = null;

            while ((line = br.readLine()) != null){
                line = line.trim();
                
                // Skip empty lines between orders
                if (line.isEmpty()) {
                    // If we have accumulated order data, process it
                    if (currentOrderId >= 0 && currentCustomer != null && !currentOrder.isEmpty()) {
                        addOrderToHistory(currentOrderId, currentActive, currentCustomer, currentCustomerType, currentOrder);
                    }
                    // Reset for next order
                    currentOrderId = -1;
                    currentActive = true;
                    currentCustomer = null;
                    currentCustomerType = null;
                    currentOrder.clear();
                    lastItemLine = null;
                    continue;
                }

                // Parse Order ID (line with only digits)
                if (line.matches("^\\d+$")) {
                    currentOrderId = Integer.parseInt(line);
                    lastItemLine = null;
                    continue;
                }

                // Parse Status (Active/Passive)
                if (line.equals("Active") || line.equals("Passive")) {
                    currentActive = line.equals("Active");
                    lastItemLine = null;
                    continue;
                }

                // Parse Customer name and type
                if (line.contains("(") && line.contains(")")) {
                    Pattern p = Pattern.compile("(.*)\\s+\\((\\w+Customer)\\)");
                    Matcher m = p.matcher(line);
                    if (m.find()) {
                        currentCustomer = m.group(1).trim();
                        currentCustomerType = m.group(2).trim();
                    }
                    lastItemLine = null;
                    continue;
                }

                // Parse items (lines with $ price) or additional ingredients (lines without $)
                if (line.contains("$")) {
                    // This is an item with price - extract price and description
                    int lastDollar = line.lastIndexOf('$');
                    String priceStr = line.substring(lastDollar + 1).trim();
                    String itemDesc = line.substring(0, lastDollar).trim();
                    
                    try {
                        double price = Double.parseDouble(priceStr);
                        Coffee c = createCoffeeFromItemLine(itemDesc, price);
                        currentOrder.add(c);
                        lastItemLine = itemDesc;
                    } catch (NumberFormatException e) {
                        System.err.println("Failed to parse price from line: " + line);
                    }
                } else if (lastItemLine != null && !line.isEmpty()) {
                    // This line doesn't have $, so it's additional ingredients for the last item
                    // Update the last coffee object with additional ingredients
                    if (!currentOrder.isEmpty()) {
                        Coffee lastCoffee = currentOrder.get(currentOrder.size() - 1);
                        String updatedDesc = lastItemLine + " with " + line;
                        double price = lastCoffee.getPrice();
                        Coffee updatedCoffee = createCoffeeFromItemLine(updatedDesc, price);
                        currentOrder.set(currentOrder.size() - 1, updatedCoffee);
                    }
                }
            }

            // Process the last order if file doesn't end with blank line
            if (currentOrderId >= 0 && currentCustomer != null && !currentOrder.isEmpty()) {
                addOrderToHistory(currentOrderId, currentActive, currentCustomer, currentCustomerType, currentOrder);
            }

        } catch (Exception e) {
            System.err.println("Failed to load orders from input.txt: " + e.getMessage());
        }
    }

    // AI-assisted: Helper method to add an order to the history data structures
    // Creates receipt files for loaded orders and prevents duplicate entries
    private void addOrderToHistory(int orderId, boolean active, String customerName, String customerType, ArrayList<Coffee> order){
        // Check if order already exists to avoid duplicates
        for (int i = 0; i < orderHistory.size(); i++) {
            Customer cust = customerHistory.get(i);
            if (cust.getOrderID() == orderId) {
                // Order already exists, skip it
                return;
            }
        }

        // Add new order to history
        ArrayList<Coffee> orderCopy = new ArrayList<Coffee>(order);
        orderHistory.add(orderCopy);
        
        Customer customer;
        if (customerType != null && customerType.contains("Premium")) {
            customer = new PremiumCustomer(customerName, orderId, new ArrayList<Coffee>(order));
            customerHistory.add(customer);
        } else {
            customer = new RegularCustomer(customerName, orderId, new ArrayList<Coffee>(order));
            customerHistory.add(customer);
        }
        orderActive.add(active);

        // Update orderID tracking
        if (orderId >= orderID) {
            orderID = orderId + 1;
        }

        // Create and write receipt file for this order
        try {
            String receipt = formatOrderString(orderCopy, customer, active);
            writeReceiptToFile(receipt, orderId);
        } catch (Exception e) {
            System.err.println("Failed to create receipt for order " + orderId + ": " + e.getMessage());
        }

        System.out.println("Loaded order ID: " + orderId);
    }

    // AI-assisted: Create a Coffee/Espresso/FilteredCoffee instance from a receipt item line description
    // Heuristic parser added with AI help to reconstruct objects from saved receipts.
    private Coffee createCoffeeFromItemLine(String desc, double price){
        String lower = desc.toLowerCase();
        // Filtered coffee detection ("brew coffee")
        if (lower.endsWith("brew coffee") || lower.contains("brew")){
            // assume brew type is the first word (e.g., "Dark brew coffee")
            String[] parts = desc.split(" ");
            String brewType = parts.length > 0 ? parts[0] : BREWTYPES[0];
            int index = Arrays.asList(NAMES).indexOf("Filtered Coffee");
            return new FilteredCoffee("Filtered Coffee", price, DESCRIPTIONS[index], CALORIES[index], brewType);
        }

        // Espresso-based detection (shots, latte, mocha, americano)
        if (lower.contains("shot") || lower.contains("espresso") || lower.contains("latte") || lower.contains("mocha") || lower.contains("americano")){
            // find base name in NAMES
            String base = null;
            for (String n : NAMES){ if (lower.contains(n.toLowerCase())){ base = n; break; } }
            if (base == null) base = "Espresso";
            int index = Arrays.asList(NAMES).indexOf(base);
            int shots = 1;
            Pattern p = Pattern.compile("(\\d+)\\s*shot");
            Matcher m = p.matcher(lower);
            if (m.find()){
                try { shots = Integer.parseInt(m.group(1)); } catch (Exception ex) {}
            } else if (base.equals("Americano")) {
                shots = 2;
            }
            // If latte/mocha, try to parse milk type and additional ingredients
            if (base.equals("Latte") || base.equals("Mocha")){
                String milk = null;
                for (String mt : MILKTYPES){
                    if (lower.contains(mt.toLowerCase())){ milk = mt; break; }
                }
                ArrayList<String> extras = new ArrayList<String>();
                // Look for ingredients that match ADDITIONALINGREDIENTS array
                for (String ingredient : ADDITIONALINGREDIENTS) {
                    if (lower.contains(ingredient.toLowerCase())) {
                        // Check if not already added (avoid duplicates)
                        boolean found = false;
                        for (String e : extras) {
                            if (e.equalsIgnoreCase(ingredient)) {
                                found = true;
                                break;
                            }
                        }
                        if (!found) {
                            extras.add(ingredient);
                        }
                    }
                }
                return new Espresso(base, price, DESCRIPTIONS[index], CALORIES[index], shots, milk, extras);
            }
            return new Espresso(base, price, DESCRIPTIONS[index], CALORIES[index], shots);
        }

        // Default: try to match one of the known names, otherwise fallback to plain Coffee
        int index = -1;
        for (int i=0;i<NAMES.length;i++){
            if (desc.toLowerCase().contains(NAMES[i].toLowerCase())){ index = i; break; }
        }
        if (index == -1) index = 0;
        return new Coffee(NAMES[index], price, DESCRIPTIONS[index], CALORIES[index]);
    }
}
    

    