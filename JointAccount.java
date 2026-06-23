/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package domain;

/**
 *
 * @author HP
 */
public class JointAccount extends Account {
    private final String secondaryNin;

    public JointAccount(String fName, String lName, String nin, String secondaryNin, String email, String phone, String dob, String branch, double deposit) {
        super(fName, lName, nin, email, phone, dob, branch, deposit);
        this.secondaryNin = secondaryNin.trim().toUpperCase();
    }

    public String getSecondaryNin() { return secondaryNin; }
    @Override public double getMinimumDeposit() { return 100000; }
    @Override public String getAccountTypeName() { return "Joint"; }
}