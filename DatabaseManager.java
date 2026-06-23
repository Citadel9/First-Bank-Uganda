/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package database;

import domain.*;
import java.sql.*;
import java.time.LocalDate;

public class DatabaseManager {
    
    // Uses the UCanAccess driver to connect directly to an MS Access .accdb file
    private static final String DB_URL = "jdbc:ucanaccess://C:\\Users\\HP\\OneDrive\\Documents\\FirstBankDB.accdb; showSchema=true";

    static {
        try {
            Class.forName("net.ucanaccess.jdbc.UcanaccessDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("UCanAccess Driver missing. Include it in your classpath.");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    /**
     *
     */
    public static void initializeDatabase() {
        String createTableSQL = "CREATE TABLE Accounts (" +
                "account_number VARCHAR(30) PRIMARY KEY, " +
                "first_name VARCHAR(50), " +
                "last_name VARCHAR(50), " +
                "primary_nin VARCHAR(14), " +
                "secondary_nin VARCHAR(14), " +
                "email VARCHAR(100), " +
                "phone_number VARCHAR(15), " +
                "dob VARCHAR(10), " +
                "account_type VARCHAR(20), " +
                "branch VARCHAR(20), " +
                "opening_deposit DOUBLE, " +
                "creation_year INT" +
                ")";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            DatabaseMetaData dbm = conn.getMetaData();
            ResultSet tables = dbm.getTables(null, null, "Accounts", null);
            if (!tables.next()) {
                stmt.execute(createTableSQL);
                System.out.println("Accounts table initialized successfully.");
            }
        } catch (SQLException e) {
            System.err.println("Database initialization skip/error: " + e.getMessage());
        }
    }

    public static synchronized String generateNextAccountNumber(String branchName) {
        String branchCode = switch (branchName) {
            case "Kampala" -> "KLA";
            case "Gulu" -> "GUL";
            case "Mbarara" -> "MBR";
            case "Jinja" -> "JNJ";
            case "Mbale" -> "MBL";
            default -> "GEN";
        };

        int currentYear = LocalDate.now().getYear();
        String prefix = branchCode + "-" + currentYear + "-";
        int nextSequence = 1;

        String query = "SELECT account_number FROM Accounts WHERE account_number LIKE ? ORDER BY account_number DESC";
        
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, prefix + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String lastAcc = rs.getString("account_number");
                    String parts[] = lastAcc.split("-");
                    if (parts.length == 3) {
                        nextSequence = Integer.parseInt(parts[2]) + 1;
                    }
                }
            }
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
        }

        return String.format("%s%06d", prefix, nextSequence);
    }

    public static boolean saveAccount(Account account) {
        String insertSQL = "INSERT INTO Accounts (account_number, first_name, last_name, primary_nin, " +
                "secondary_nin, email, phone_number, dob, account_type, branch, opening_deposit, creation_year) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
            pstmt.setString(1, account.getAccountNumber());
            pstmt.setString(2, account.getFirstName());
            pstmt.setString(3, account.getLastName());
            pstmt.setString(4, account.getNin());
            
            if (account instanceof JointAccount) {
                pstmt.setString(5, ((JointAccount) account).getSecondaryNin());
            } else {
                pstmt.setNull(5, Types.VARCHAR);
            }
            
            pstmt.setString(6, account.getEmail());
            pstmt.setString(7, account.getPhoneNumber());
            pstmt.setString(8, account.getDob());
            pstmt.setString(9, account.getAccountTypeName());
            pstmt.setString(10, account.getBranch());
            pstmt.setDouble(11, account.getOpeningDeposit());
            pstmt.setInt(12, LocalDate.now().getYear());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }
}
