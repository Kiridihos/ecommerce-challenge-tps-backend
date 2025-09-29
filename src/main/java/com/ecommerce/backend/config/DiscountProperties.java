package com.ecommerce.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.LocalDateTime;

@ConfigurationProperties(prefix = "app.discount")
public class DiscountProperties {
    private Window window = new Window();
    private int frequentCustomerMinOrders = 5;
    private int frequentCustomerWithinDays = 90;


    public static class Window {
        private LocalDateTime start;
        private LocalDateTime end;
        //getters and setters
        public LocalDateTime getStart() {return start;}
        public void setStart(LocalDateTime start) {this.start = start;}
        public LocalDateTime getEnd() {return end;}
        public void setEnd(LocalDateTime end) {this.end = end;}
    }

    public Window getWindow() {return window;}
    public void setWindow(Window window) {this.window = window;}

    public int getFrequentCustomerMinOrders() {return frequentCustomerMinOrders;}
    public void setFrequentCustomerMinOrders(int v) {this.frequentCustomerMinOrders = v;}

    public int getFrequentCustomerWithinDays() {return frequentCustomerWithinDays;}
    public void setFrequentCustomerWithinDays(int v) {this.frequentCustomerWithinDays = v;}

}
