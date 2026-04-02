package com.realestate.models;

public class User {
    // Encapsulation: private fields exposed through getters/setters.
    private int userId;
    private String name;
    private String surname;
    private int age;
    private String phone;
    private String email;
    private Boolean verify;
    private String role = "User";

    public User(int userId, String name, String surname, int age, String phone, String email, Boolean verify) {
        this.userId = userId;
        this.name = name;
        this.surname = surname;
        this.age = age;
        this.phone = phone;
        this.email = email;
        this.verify = verify;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Boolean getVerify() { return verify; }
    public void setVerify(Boolean verify) { this.verify = verify; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    @Override
    public String toString() {
        return "User [ID=" + userId + ", Name=" + name + " " + surname + ", Email=" + email + "]";
    }
}
