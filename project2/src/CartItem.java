public class CartItem {
    private int qty;
    private double price;

    public CartItem(int qty, double price) {
        this.qty = qty;
        this.price = price;
    }

    public int getQty() { return qty; }
    public double getPrice() { return price; }

    public void setQty(int qty) { this.qty = qty; }
}