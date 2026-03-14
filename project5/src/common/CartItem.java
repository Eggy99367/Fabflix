package common;

public class CartItem {
    private String title;
    private int qty;
    private double price;

    public CartItem(String title, int qty, double price) {
        this.title = title;
        this.qty = qty;
        this.price = price;
    }

    public String getTitle() { return title; }
    public int getQty() { return qty; }
    public double getPrice() { return price; }

    public void setQty(int qty) { this.qty = qty; }
}