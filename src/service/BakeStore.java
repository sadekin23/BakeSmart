package service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import model.BakeryOrder;
import model.Customer;

public class BakeStore {

    private final List<Customer> customers = new ArrayList<>();
    private final List<BakeryOrder> orders = new ArrayList<>();

    private int nextOrderId = 1001;

    public List<Customer> getCustomers() {
        return customers;
    }

    public List<BakeryOrder> getOrders() {
        return orders;
    }

    public Customer findOrCreateCustomer(String name, String phone) {

        for (Customer c : customers) {

            if (c.getPhone().equals(phone)) {
                return c;
            }
        }

        Customer c = new Customer(name, phone);
        customers.add(c);

        return c;
    }

    public BakeryOrder placeOrder(
            String name,
            String phone,
            String cake,
            String cakeMessage,
            LocalDateTime deliveryDateTime,
            double cakePrice,
            double standardDelivery) {

        Customer customer = findOrCreateCustomer(name, phone);

        boolean freeDelivery = customer.canRedeem();

        if (freeDelivery) {
            customer.redeemFreeDelivery();
        }

        double delivery = freeDelivery ? 0 : standardDelivery;

        BakeryOrder order = new BakeryOrder(
                nextOrderId++,
                name,
                phone,
                cake,
                cakeMessage,
                deliveryDateTime,
                cakePrice,
                delivery,
                freeDelivery
        );

        orders.add(order);

        customer.addPoints(20);

        return order;
    }

    public int getPendingCount() {

        int count = 0;

        for (BakeryOrder o : orders) {

            if (!"Delivered".equals(o.getStatus())) {
                count++;
            }
        }

        return count;
    }

    public double getTotalRevenue() {

        double total = 0;

        for (BakeryOrder o : orders) {
            total += o.getTotal();
        }

        return total;
    }
}