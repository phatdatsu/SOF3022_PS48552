package poly.edu.lab2.model;

public class Product {
    private String id;
    private String name;
    private double price;
    private int quantity;
    private String categoryId;
    private boolean active;

    public Product() {
    }

    public Product(String id, String name, double price, int quantity,
                   String categoryId, boolean active) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.categoryId = categoryId;
        this.active = active;
    }

    public double getTotal() {
        return price * quantity;
    }

    public String getStatus() {
        return active ? "Còn bán" : "Ngừng bán";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
