import java.util.ArrayList;

public abstract class Customer {
    private String name;
    private int orderID;
    private ArrayList<Coffee> order;

    public Customer(String name, int orderID, ArrayList<Coffee> order) {
        this.name = name;
        this.orderID = orderID;
        this.order = order;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getOrderID() {
        return orderID;
    }

    public void setOrderID(int orderID) {
        this.orderID = orderID;
    }

    public ArrayList<Coffee> getOrder() {
        return order;
    }

    public void setOrder(ArrayList<Coffee> order) {
        this.order = order;
    }

    public abstract void payCoffee();

}