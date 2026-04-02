package com.realestate.models;

// Demonstrating Inheritance
public class Buyer extends User {
    public Buyer(int userId, String name, String surname, int age, String phone, String email, Boolean verify) {
        super(userId, name, surname, age, phone, email, verify);
    }

    @Override
    public String toString() {
        return "Buyer => " + super.toString();
    }
}
