package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BakeryOrder {

    private final int id;
    private final String customerName;
    private final String phone;
    private final String cake;
    private final String cakeMessage;
    private final LocalDateTime deliveryDateTime;
    private final double cakePrice;
    private final double deliveryCharge;
    private final boolean freeDelivery;
    private String status;

    public BakeryOrder(int id, String customerName, String phone,
                       String cake, String cakeMessage,
                       LocalDateTime deliveryDateTime,
                       double cakePrice, double deliveryCharge,
                       boolean freeDelivery) {

        this.id = id;
        this.customerName = customerName;
        this.phone = phone;
        this.cake = cake;
        this.cakeMessage = cakeMessage;
        this.deliveryDateTime = deliveryDateTime;
        this.cakePrice = cakePrice;
        this.deliveryCharge = deliveryCharge;
        this.freeDelivery = freeDelivery;
        this.status = "Order Placed";
    }

    public int getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getPhone() {
        return phone;
    }

    public String getCake() {
        return cake;
    }

    public String getCakeMessage() {
        return cakeMessage;
    }

    public LocalDateTime getDeliveryDateTime() {
        return deliveryDateTime;
    }

    public String getDeliveryDateTimeText() {
        return deliveryDateTime.format(
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")
        );
    }

    public double getCakePrice() {
        return cakePrice;
    }

    public double getDeliveryCharge() {
        return deliveryCharge;
    }

    public boolean isFreeDelivery() {
        return freeDelivery;
    }

    public double getTotal() {
        return cakePrice + deliveryCharge;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}