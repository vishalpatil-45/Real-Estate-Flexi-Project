package com.realestate.main;

import com.realestate.db.DatabaseConnection;
import com.realestate.db.PropertyRepository;
import com.realestate.db.ReportRepository;
import com.realestate.db.TransactionRepository;
import com.realestate.db.UserRepository;
import com.realestate.models.Property;
import com.realestate.models.Seller;
import com.realestate.models.Transaction;
import com.realestate.models.User;

import java.util.Date;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Scanner;

public class CLIApp {
    private final Scanner scanner = new Scanner(System.in);
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    private final PropertyRepository propertyRepo;
    private final UserRepository userRepo;
    private final TransactionRepository txRepo;
    private final ReportRepository reportRepo;

    public CLIApp() throws Exception {
        // CLI uses repository layer directly for robust DB operations.
        this.propertyRepo = new PropertyRepository();
        this.userRepo = new UserRepository();
        this.txRepo = new TransactionRepository();
        this.reportRepo = new ReportRepository();
    }

    public static void main(String[] args) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                DatabaseConnection.getInstance().closeConnection();
            } catch (Exception ignored) {}
        }));

        try {
            new CLIApp().run();
        } catch (Exception e) {
            System.err.println("Startup Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private void run() {
        System.out.println("=== Real Estate CLI ===");
        boolean running = true;
        while (running) {
            System.out.println("\nMain Menu");
            System.out.println("1. Users (Seller registration)");
            System.out.println("2. Properties");
            System.out.println("3. Transactions");
            System.out.println("4. Reports & SQL");
            System.out.println("0. Exit");

            int choice = readInt("Choose option: ");
            switch (choice) {
                case 1:
                    userMenu();
                    break;
                case 2:
                    propertyMenu();
                    break;
                case 3:
                    transactionMenu();
                    break;
                case 4:
                    reportMenu();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
        System.out.println("Goodbye.");
    }

    private void userMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\nUsers Menu");
            System.out.println("1. Register Seller");
            System.out.println("2. Update User");
            System.out.println("3. Delete User");
            System.out.println("4. Find User By ID");
            System.out.println("5. List All Users");
            System.out.println("0. Back");

            int choice = readInt("Choose option: ");
            try {
                switch (choice) {
                    case 1:
                        int id = readInt("User ID: ");
                        String name = readText("Name: ");
                        String surname = readText("Surname: ");
                        int age = readValidatedAge("Age: ");
                        String phone = readPhoneNumber("Phone: ");
                        String email = readText("Email: ");
                        userRepo.insertSeller(new Seller(id, name, surname, age, phone, email, true));
                        System.out.println("Seller registered.");
                        break;
                    case 2:
                        User existing = userRepo.selectById(readInt("User ID to update: "));
                        String newName = readText("Name [" + existing.getName() + "]: ");
                        String newSurname = readText("Surname [" + existing.getSurname() + "]: ");
                        int newAge = readValidatedAge("Age [" + existing.getAge() + "]: ");
                        String newPhone = readPhoneNumber("Phone [" + existing.getPhone() + "]: ");
                        String newEmail = readText("Email [" + existing.getEmail() + "]: ");
                        existing.setName(newName);
                        existing.setSurname(newSurname);
                        existing.setAge(newAge);
                        existing.setPhone(newPhone);
                        existing.setEmail(newEmail);
                        userRepo.update(existing);
                        System.out.println("User updated.");
                        break;
                    case 3:
                        userRepo.delete(readInt("User ID to delete: "));
                        System.out.println("User deleted.");
                        break;
                    case 4:
                        printUser(userRepo.selectById(readInt("User ID: ")));
                        break;
                    case 5:
                        List<User> users = userRepo.selectAll();
                        printUserHeader();
                        for (User u : users) printUser(u);
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private void propertyMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\nProperties Menu");
            System.out.println("1. Add Property");
            System.out.println("2. Update Property");
            System.out.println("3. Delete Property");
            System.out.println("4. Find Property By ID");
            System.out.println("5. List All Properties");
            System.out.println("6. List Properties Above Price");
            System.out.println("0. Back");

            int choice = readInt("Choose option: ");
            try {
                switch (choice) {
                    case 1:
                        propertyRepo.insert(new Property(
                            readInt("Property ID: "),
                            readInt("Owner User ID: "),
                            readInt("Broker User ID: "),
                            readDouble("Price: "),
                            readText("Type: ")
                        ));
                        System.out.println("Property added.");
                        break;
                    case 2:
                        int id = readInt("Property ID to update: ");
                        Property p = propertyRepo.selectById(id);
                        p.setOwnerId(readInt("Owner User ID [" + p.getOwnerId() + "]: "));
                        p.setBrokerId(readInt("Broker User ID [" + p.getBrokerId() + "]: "));
                        p.setPrice(readDouble("Price [" + p.getPrice() + "]: "));
                        p.setPropertyType(readText("Type [" + p.getPropertyType() + "]: "));
                        propertyRepo.update(p);
                        System.out.println("Property updated.");
                        break;
                    case 3:
                        propertyRepo.delete(readInt("Property ID to delete: "));
                        System.out.println("Property deleted.");
                        break;
                    case 4:
                        printProperty(propertyRepo.selectById(readInt("Property ID: ")));
                        break;
                    case 5:
                        printPropertyHeader();
                        for (Property prop : propertyRepo.selectAll()) printProperty(prop);
                        break;
                    case 6:
                        double min = readDouble("Minimum Price: ");
                        printPropertyHeader();
                        for (Property prop : propertyRepo.selectAll(min)) printProperty(prop);
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private void transactionMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\nTransactions Menu");
            System.out.println("1. Add Transaction");
            System.out.println("2. Update Transaction");
            System.out.println("3. Delete Transaction");
            System.out.println("4. Find Transaction By ID");
            System.out.println("5. List All Transactions");
            System.out.println("0. Back");

            int choice = readInt("Choose option: ");
            try {
                switch (choice) {
                    case 1:
                        txRepo.insert(new Transaction(
                            readInt("Transaction ID: "),
                            readInt("Property ID: "),
                            readInt("Buyer ID: "),
                            readDouble("Final Price: "),
                            readText("Payment Mode: "),
                            new Date()
                        ));
                        System.out.println("Transaction added.");
                        break;
                    case 2:
                        int txId = readInt("Transaction ID to update: ");
                        Transaction t = txRepo.selectById(txId);
                        txRepo.update(new Transaction(
                            txId,
                            readInt("Property ID [" + t.getPropertyId() + "]: "),
                            readInt("Buyer ID [" + t.getBuyerId() + "]: "),
                            readDouble("Final Price [" + t.getFinalPrice() + "]: "),
                            readText("Payment Mode [" + t.getPaymentMode() + "]: "),
                            new Date()
                        ));
                        System.out.println("Transaction updated.");
                        break;
                    case 3:
                        txRepo.delete(readInt("Transaction ID to delete: "));
                        System.out.println("Transaction deleted.");
                        break;
                    case 4:
                        printTransaction(txRepo.selectById(readInt("Transaction ID: ")));
                        break;
                    case 5:
                        printTransactionHeader();
                        for (Transaction tx : txRepo.selectAll()) printTransaction(tx);
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private void reportMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\nReports Menu");
            System.out.println("1. Rich Property Details");
            System.out.println("2. Run verify_users() Procedure");
            System.out.println("3. Price History Log");
            System.out.println("0. Back");

            int choice = readInt("Choose option: ");
            try {
                switch (choice) {
                    case 1:
                        for (String[] row : reportRepo.getRichPropertyDetails()) {
                            System.out.println(String.join(" | ", row));
                        }
                        break;
                    case 2:
                        System.out.println(reportRepo.callVerifyUsersProcedure());
                        break;
                    case 3:
                        for (String[] row : reportRepo.getPriceHistoryLog()) {
                            System.out.println(String.join(" | ", row));
                        }
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid integer.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number.");
            }
        }
    }

    private String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Value cannot be empty.");
        }
    }

    private int readValidatedAge(String prompt) {
        while (true) {
            int age = readInt(prompt);
            if (age >= 18 && age <= 120) {
                return age;
            }
            System.out.println("Age must be between 18 and 120.");
        }
    }

    private String readPhoneNumber(String prompt) {
        while (true) {
            String phone = readText(prompt);
            if (phone.matches("\\d{10}")) {
                return phone;
            }
            System.out.println("Phone number must contain exactly 10 digits.");
        }
    }

    private void printUser(User u) {
        System.out.printf("%-5d %-22s %-12s %-15s %-28s%n",
            u.getUserId(),
            (u.getName() + " " + u.getSurname()),
            u.getRole(),
            u.getPhone(),
            u.getEmail());
    }

    private void printProperty(Property p) {
        System.out.printf("%-10d %-16s %-10d %-10d %-12.2f%n",
            p.getPropertyId(),
            p.getPropertyType(),
            p.getOwnerId(),
            p.getBrokerId(),
            p.getPrice());
    }

    private void printTransaction(Transaction t) {
        System.out.printf("%-14d %-10d %-10d %-12.2f %-12s %-12s%n",
            t.getTransactionId(),
            t.getPropertyId(),
            t.getBuyerId(),
            t.getFinalPrice(),
            t.getPaymentMode(),
            t.getTransactionDate() == null ? "N/A" : dateFormat.format(t.getTransactionDate()));
    }

    private void printUserHeader() {
        System.out.printf("%-5s %-22s %-12s %-15s %-28s%n", "ID", "Name", "Role", "Phone", "Email");
        System.out.println("-------------------------------------------------------------------------------");
    }

    private void printPropertyHeader() {
        System.out.printf("%-10s %-16s %-10s %-10s %-12s%n", "PropertyID", "Type", "OwnerID", "BrokerID", "Price");
        System.out.println("---------------------------------------------------------------");
    }

    private void printTransactionHeader() {
        System.out.printf("%-14s %-10s %-10s %-12s %-12s %-12s%n", "TransactionID", "PropertyID", "BuyerID", "FinalPrice", "PaymentMode", "Date");
        System.out.println("-------------------------------------------------------------------------------");
    }
}
