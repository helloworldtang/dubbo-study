package com.example.dubbodemo.api;

import java.io.Serializable;

/**
 * 订单POJO；用于演示泛化调用和序列化
 */
public class Order implements Serializable {
    private String id;
    private String item;
    private int quantity;
    private String provider;

    public Order() {}

    public Order(String id, String item, int quantity, String provider) {
        this.id = id;
        this.item = item;
        this.quantity = quantity;
        this.provider = provider;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getItem() { return item; }
    public void setItem(String item) { this.item = item; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
}

