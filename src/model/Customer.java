package model;

public class Customer {
    private final String name;
    private final String phone;
    private int points;

    public Customer(String name, String phone) {
        this.name = name;
        this.phone = phone;
        this.points = 0;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public int getPoints() {
        return points;
    }

    public void addPoints(int amount) {
        points += amount;
    }

    public boolean canRedeem() {
        return points >= 100;
    }

    public void redeemFreeDelivery() {
        points -= 100;
    }
}