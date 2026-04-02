package com.realestate.models;

// Demonstrating Inheritance
public class Broker extends User {
    public Broker(int userId, String name, String surname, int age, String phone, String email, Boolean verify) {
        super(userId, name, surname, age, phone, email, verify);
    }

    @Override
    public String toString() {
        return "Broker => " + super.toString();
    }
}
