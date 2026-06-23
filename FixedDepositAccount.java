/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package domain;

/**
 *
 * @author HP
 */
public class FixedDepositAccount extends Account {
    public FixedDepositAccount(String fName, String lName, String nin, String email, String phone, String dob, String branch, double deposit) {
        super(fName, lName, nin, email, phone, dob, branch, deposit);
    }
    @Override public double getMinimumDeposit() { return 1000000; }
    @Override public String getAccountTypeName() { return "Fixed Deposit"; }
}
