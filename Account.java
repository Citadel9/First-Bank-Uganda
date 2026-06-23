/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package domain;

// Account.java
public abstract class Account {
    private String accountNumber;
    private final String firstName;
    private final String lastName;
    private final String nin;
    private final String email;
    private final String phoneNumber;
    private final String dob; // Format: YYYY-MM-DD
    private final String branch;
    private final double openingDeposit;

    public Account(String firstName, String lastName, String nin, String email, 
                   String phoneNumber, String dob, String branch, double openingDeposit) {
        this.firstName = firstName.trim();
        this.lastName = lastName.trim();
        this.nin = nin.trim().toUpperCase();
        this.email = email.trim();
        this.phoneNumber = phoneNumber.trim();
        this.dob = dob;
        this.branch = branch;
        this.openingDeposit = openingDeposit;
    }

    public abstract double getMinimumDeposit();
    public abstract String getAccountTypeName();

    // Getters and Setters
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getNin() { return nin; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getDob() { return dob; }
    public String getBranch() { return branch; }
    public double getOpeningDeposit() { return openingDeposit; }
}