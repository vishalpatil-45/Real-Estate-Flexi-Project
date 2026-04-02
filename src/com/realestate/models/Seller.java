package com.realestate.models;

// Inheritance: Seller extends User.
public class Seller extends User {
    public Seller(int userId, String name, String surname, int age, String phone, String email, Boolean verify) {
        super(userId, name, surname, age, phone, email, verify);
    }

    @Override
    // Polymorphism: method overriding.
    public String toString() {
        return "Seller => " + super.toString();
    }
}
