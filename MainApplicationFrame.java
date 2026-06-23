/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

// MainApplicationFrame.java
package ui;

import domain.*;
import database.DatabaseManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.Period;
import java.util.regex.Pattern;

public class MainApplicationFrame extends JFrame {

    private JTextField txtFirstName, txtLastName, txtNIn, txtSecondaryNin, txtEmail, txtConfirmEmail, txtPhone, txtDeposit;
    private JPasswordField txtPin, txtConfirmPin;
    private JComboBox<Integer> cmbYear, cmbDay;
    private JComboBox<String> cmbMonth, cmbAccountType, cmbBranch;
    private JTextArea txtSummaryArea;
    
    // Inline explicit error reference tracking labels
    private JLabel errFName, errLName, errNin, errSecNin, errEmail, errConfirmEmail, errPhone, errPin, errConfirmPin, errDob, errDeposit;
    private JPanel panelSecondaryNin;

    private final String[] MONTHS = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};

    public MainApplicationFrame() {
        setTitle("First Bank Uganda - New Account Opening Portal");
        setSize(1000, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        DatabaseManager.initializeDatabase();
        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Header Panel
        JPanel headerPanel = new JPanel(new GridLayout(2, 1));
        JLabel lblTitle = new JLabel("FIRST BANK UGANDA", JLabel.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        JLabel lblSubtitle = new JLabel("Account Application Form", JLabel.CENTER);
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        headerPanel.add(lblTitle);
        headerPanel.add(lblSubtitle);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Grid-Form Layout Area
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Form Inputs Mapping Logic
        int r = 0;
        
        txtFirstName = addFormRow(formPanel, gbc, r++, "First Name:", errFName = createErrLabel());
        txtLastName = addFormRow(formPanel, gbc, r++, "Last Name:", errLName = createErrLabel());
        txtNIn = addFormRow(formPanel, gbc, r++, "National ID (NIN):", errNin = createErrLabel());
        
        // Secondary NIN Logic Setup for Joint Account Profiles
        gbc.gridx = 0; gbc.gridy = r;
        formPanel.add(new JLabel("Secondary NIN (Joint Only):"), gbc);
        gbc.gridx = 1;
        panelSecondaryNin = new JPanel(new BorderLayout());
        txtSecondaryNin = new JTextField();
        txtSecondaryNin.setEnabled(false);
        panelSecondaryNin.add(txtSecondaryNin, BorderLayout.CENTER);
        formPanel.add(panelSecondaryNin, gbc);
        gbc.gridx = 2;
        errSecNin = createErrLabel();
        formPanel.add(errSecNin, gbc);
        r++;

        txtEmail = addFormRow(formPanel, gbc, r++, "Email Address:", errEmail = createErrLabel());
        txtConfirmEmail = addFormRow(formPanel, gbc, r++, "Confirm Email:", errConfirmEmail = createErrLabel());
        txtPhone = addFormRow(formPanel, gbc, r++, "Phone Number (+256...):", errPhone = createErrLabel());
        
        // Passwords fields setup mapping
        gbc.gridx = 0; gbc.gridy = r;
        formPanel.add(new JLabel("Account Security PIN:"), gbc);
        gbc.gridx = 1; txtPin = new JPasswordField(); formPanel.add(txtPin, gbc);
        gbc.gridx = 2; errPin = createErrLabel(); formPanel.add(errPin, gbc);
        r++;

        gbc.gridx = 0; gbc.gridy = r;
        formPanel.add(new JLabel("Confirm Security PIN:"), gbc);
        gbc.gridx = 1; txtConfirmPin = new JPasswordField(); formPanel.add(txtConfirmPin, gbc);
        gbc.gridx = 2; errConfirmPin = createErrLabel(); formPanel.add(errConfirmPin, gbc);
        r++;

        // Date Of Birth Combo Box Setup 
        gbc.gridx = 0; gbc.gridy = r;
        formPanel.add(new JLabel("Date of Birth:"), gbc);
        gbc.gridx = 1;
        JPanel dobPanel = new JPanel(new GridLayout(1, 3, 5, 0));
        cmbYear = new JComboBox<>();
        int currentYear = LocalDate.now().getYear();
        for (int y = currentYear - 90; y <= currentYear; y++) cmbYear.addItem(y);
        cmbMonth = new JComboBox<>(MONTHS);
        cmbDay = new JComboBox<>();
        
        dobPanel.add(cmbYear); dobPanel.add(cmbMonth); dobPanel.add(cmbDay);
        formPanel.add(dobPanel, gbc);
        gbc.gridx = 2; errDob = createErrLabel(); formPanel.add(errDob, gbc);
        r++;

        // Account Selection System Configurations
        gbc.gridx = 0; gbc.gridy = r;
        formPanel.add(new JLabel("Account Type:"), gbc);
        gbc.gridx = 1;
        cmbAccountType = new JComboBox<>(new String[]{"Savings", "Current", "Fixed Deposit", "Student", "Joint"});
        formPanel.add(cmbAccountType, gbc);
        r++;

        gbc.gridx = 0; gbc.gridy = r;
        formPanel.add(new JLabel("Branch:"), gbc);
        gbc.gridx = 1;
        cmbBranch = new JComboBox<>(new String[]{"Kampala", "Gulu", "Mbarara", "Jinja", "Mbale"});
        formPanel.add(cmbBranch, gbc);
        r++;

        txtDeposit = addFormRow(formPanel, gbc, r++, "Opening Deposit (UGX):", errDeposit = createErrLabel());

        // Dynamic State Adjustments Listeners
        cmbYear.addItemListener(e -> updateDaysEngine());
        cmbMonth.addItemListener(e -> updateDaysEngine());
        cmbAccountType.addActionListener(e -> {
            boolean isJoint = "Joint".equals(cmbAccountType.getSelectedItem());
            txtSecondaryNin.setEnabled(isJoint);
            if(!isJoint) { txtSecondaryNin.setText(""); errSecNin.setText(""); }
        });

        updateDaysEngine(); // Initialize Days model

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Footer Section: Controls Buttons and Layout Outputs Elements
        JPanel southPanel = new JPanel(new BorderLayout(10, 10));
        JPanel actionButtonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton btnSubmit = new JButton("Submit Application");
        JButton btnReset = new JButton("Reset Form");
        actionButtonsPanel.add(btnSubmit);
        actionButtonsPanel.add(btnReset);
        southPanel.add(actionButtonsPanel, BorderLayout.NORTH);

        JPanel summaryPanel = new JPanel(new BorderLayout());
        summaryPanel.add(new JLabel("Account Summary is Below:"), BorderLayout.NORTH);
        txtSummaryArea = new JTextArea(4, 50);
        txtSummaryArea.setEditable(false);
        txtSummaryArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtSummaryArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        summaryPanel.add(new JScrollPane(txtSummaryArea), BorderLayout.CENTER);
        
        southPanel.add(summaryPanel, BorderLayout.SOUTH);
        mainPanel.add(southPanel, BorderLayout.SOUTH);

        add(new JScrollPane(mainPanel));

        // Application Execution Buttons Interactivity Routing
        btnReset.addActionListener(e -> resetFormToDefault());
        btnSubmit.addActionListener(e -> executeFormSubmissionPipeline());
    }

    private JTextField addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JLabel errorLabel) {
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        JTextField txt = new JTextField(25);
        panel.add(txt, gbc);
        gbc.gridx = 2;
        panel.add(errorLabel, gbc);
        return txt;
    }

    private JLabel createErrLabel() {
        JLabel lbl = new JLabel("");
        lbl.setForeground(Color.RED);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        return lbl;
    }

    private void updateDaysEngine() {
        if (cmbYear.getSelectedItem() == null || cmbMonth.getSelectedItem() == null) return;
        int year = (int) cmbYear.getSelectedItem();
        int monthIndex = cmbMonth.getSelectedIndex() + 1;

        int daysInMonth = switch (monthIndex) {
            case 2 -> (((year % 4 == 0) && (year % 100 != 0)) || (year % 400 == 0)) ? 29 : 28;
            case 4, 6, 9, 11 -> 30;
            default -> 31;
        };

        int selectedDayIndex = cmbDay.getSelectedIndex();
        cmbDay.removeAllItems();
        for (int d = 1; d <= daysInMonth; d++) {
            cmbDay.addItem(d);
        }
        if (selectedDayIndex >= 0 && selectedDayIndex < daysInMonth) {
            cmbDay.setSelectedIndex(selectedDayIndex);
        } else if (cmbDay.getItemCount() > 0) {
            cmbDay.setSelectedIndex(cmbDay.getItemCount() - 1);
        }
    }

    private void resetFormToDefault() {
        txtFirstName.setText(""); txtLastName.setText(""); txtNIn.setText(""); txtSecondaryNin.setText("");
        txtEmail.setText(""); txtConfirmEmail.setText(""); txtPhone.setText(""); txtPin.setText("");
        txtConfirmPin.setText(""); txtDeposit.setText(""); txtSummaryArea.setText("");
        cmbAccountType.setSelectedIndex(0); cmbBranch.setSelectedIndex(0);
        cmbYear.setSelectedIndex(0); cmbMonth.setSelectedIndex(0); updateDaysEngine();
        
        // Clear warning overlays
        errFName.setText(""); errLName.setText(""); errNin.setText(""); errSecNin.setText("");
        errEmail.setText(""); errConfirmEmail.setText(""); errPhone.setText(""); errPin.setText("");
        errConfirmPin.setText(""); errDob.setText(""); errDeposit.setText("");
    }

    private void executeFormSubmissionPipeline() {
        // Clear errors before computing state variations
        errFName.setText(""); errLName.setText(""); errNin.setText(""); errSecNin.setText("");
        errEmail.setText(""); errConfirmEmail.setText(""); errPhone.setText(""); errPin.setText("");
        errConfirmPin.setText(""); errDob.setText(""); errDeposit.setText("");

        boolean isValid = true;
        StringBuilder errorSummary = new StringBuilder("Please resolve the following runtime issues:\n");

        // Validate Names
        String fName = txtFirstName.getText().trim();
        if (!Pattern.matches("^[A-Za-z]{2,30}$", fName)) {
            errFName.setText("Letters only (2-30 characters)");
            errorSummary.append("- Invalid First Name format.\n"); isValid = false;
        }
        String lName = txtLastName.getText().trim();
        if (!Pattern.matches("^[A-Za-z]{2,30}$", lName)) {
            errLName.setText("Letters only (2-30 characters)");
            errorSummary.append("- Invalid Last Name format.\n"); isValid = false;
        }

        // Validate Primary NIN
        String nin = txtNIn.getText().trim().toUpperCase();
        if (!Pattern.matches("^[A-Z0-9]{14}$", nin)) {
            errNin.setText("Must be 14 uppercase alphanumeric chars");
            errorSummary.append("- Invalid Primary National ID (NIN).\n"); isValid = false;
        }

        // Conditional Validation for Joint Accounts
        String selectedType = (String) cmbAccountType.getSelectedItem();
        String secNin = txtSecondaryNin.getText().trim().toUpperCase();
        if ("Joint".equals(selectedType)) {
            if (!Pattern.matches("^[A-Z0-9]{14}$", secNin)) {
                errSecNin.setText("Required 14 alphanumeric chars");
                errorSummary.append("- Invalid Secondary National ID (NIN) for Joint Account.\n"); isValid = false;
            }
        }

        // Validate Email Fields
        String email = txtEmail.getText().trim();
        String confirmEmail = txtConfirmEmail.getText().trim();
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        if (!Pattern.matches(emailRegex, email)) {
            errEmail.setText("Invalid email format");
            errorSummary.append("- Primary Email format invalid.\n"); isValid = false;
        }
        if (!email.equalsIgnoreCase(confirmEmail)) {
            errConfirmEmail.setText("Emails do not match");
            errorSummary.append("- Confirmation email address mismatch.\n"); isValid = false;
        }

        // Validate Phone Number
        String phone = txtPhone.getText().trim();
        if (!Pattern.matches("^\\+256\\d{9}$", phone)) {
            errPhone.setText("Format must match +256XXXXXXXXX (12 digits total after +)");
            errorSummary.append("- Phone number must follow strict +256 format.\n"); isValid = false;
        }

        // Validate Pin Security Architecture
        String pin = new String(txtPin.getPassword());
        String confirmPin = new String(txtConfirmPin.getPassword());
        if (!Pattern.matches("^\\d{4,6}$", pin) || Pattern.matches("^(\\d)\\1+$", pin)) {
            errPin.setText("4-6 non-identical digits");
            errorSummary.append("- PIN must be 4-6 digits and not completely identical sequences.\n"); isValid = false;
        }
        if (!pin.equals(confirmPin)) {
            errConfirmPin.setText("PIN entries do not match");
            errorSummary.append("- Security PIN inputs matching mismatch.\n"); isValid = false;
        }

        // Derive Age & Validate Constraints
        int dobY = (int) cmbYear.getSelectedItem();
        int dobM = cmbMonth.getSelectedIndex() + 1;
        int dobD = (int) cmbDay.getSelectedItem();
        LocalDate birthDate = LocalDate.of(dobY, dobM, dobD);
        LocalDate rightNow = LocalDate.now();
        int clientAge = Period.between(birthDate, rightNow).getYears();

        if (clientAge < 18 || clientAge > 75) {
            errDob.setText("Age must be 18 to 75 years");
            errorSummary.append("- General applicant age bounds limitation violated.\n"); isValid = false;
        }
        if ("Student".equals(selectedType) && (clientAge < 18 || clientAge > 25)) {
            errDob.setText("Student age must be 18-25 years");
            errorSummary.append("- Student banking category eligibility restriction applies (18-25).\n"); isValid = false;
        }

        // Parse and Validate Deposit Amount against Polymorphic Targets
        double depositAmount = 0.0;
        try {
            depositAmount = Double.parseDouble(txtDeposit.getText().trim());
        } catch (NumberFormatException nfe) {
            errDeposit.setText("Numeric deposit value required");
            errorSummary.append("- Opening deposit missing or structurally unparseable.\n"); isValid = false;
        }

        // Polymorphic Object Allocation Setup
        Account clientAccount = null;
        String branch = (String) cmbBranch.getSelectedItem();
        String dobString = birthDate.toString();

        if (isValid) {
            clientAccount = switch (selectedType) {
                case "Savings" -> new SavingsAccount(fName, lName, nin, email, phone, dobString, branch, depositAmount);
                case "Current" -> new CurrentAccount(fName, lName, nin, email, phone, dobString, branch, depositAmount);
                case "Fixed Deposit" -> new FixedDepositAccount(fName, lName, nin, email, phone, dobString, branch, depositAmount);
                case "Student" -> new StudentAccount(fName, lName, nin, email, phone, dobString, branch, depositAmount);
                case "Joint" -> new JointAccount(fName, lName, nin, secNin, email, phone, dobString, branch, depositAmount);
                default -> null;
            };

            if (clientAccount != null && depositAmount < clientAccount.getMinimumDeposit()) {
                errDeposit.setText("Minimum required: " + String.format("%,.0f", clientAccount.getMinimumDeposit()) + " UGX");
                errorSummary.append("- Selected account category requires higher opening capital.\n");
                isValid = false;
            }
        }

        // Finalize Form Actions
        if (!isValid) {
            JOptionPane.showMessageDialog(this, errorSummary.toString(), "Validation Errors Detected", JOptionPane.ERROR_MESSAGE);
        } else {
            // Generate Account ID via DB Sequence Rules
            String uniqueAccountId = DatabaseManager.generateNextAccountNumber(branch);
            clientAccount.setAccountNumber(uniqueAccountId);

            // Persist Record to MS Access DB File
            boolean databaseSaveSuccess = DatabaseManager.saveAccount(clientAccount);

            if (databaseSaveSuccess) {
                // Generate Formatted Presentation Record Output
                String formattedOutput = String.format(
                        "ACC: %s | %s %s | %s | %s | DOB %s | %s | Deposit %,.0f | %s",
                        clientAccount.getAccountNumber(),
                        clientAccount.getFirstName(),
                        clientAccount.getLastName(),
                        clientAccount.getAccountTypeName(),
                        clientAccount.getBranch(),
                        clientAccount.getDob(),
                        clientAccount.getPhoneNumber(),
                        clientAccount.getOpeningDeposit(),
                        clientAccount.getEmail()
                );
                txtSummaryArea.setText(formattedOutput);
                JOptionPane.showMessageDialog(this, "Application processed successfully and saved to Database!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "System Error: Failed to save record to MS Access Database File.", "Database Write Failure", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainApplicationFrame().setVisible(true));
    }
}
