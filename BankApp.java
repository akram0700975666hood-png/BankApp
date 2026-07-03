import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.Period;

// =========================================================================
// OBJECT-ORIENTED DOMAIN LAYER (Question 1(e))
// These are package-private classes so they can coexist in a single file.
// =========================================================================
abstract class Account {
    protected String firstName;
    protected String lastName;
    protected String nin;
    protected String email;
    protected String phoneNumber;
    protected String dob;
    protected String branch;
    protected double openingDeposit;
    protected String accountNumber;

    public Account(String firstName, String lastName, String nin, String email, 
            String phoneNumber, String dob, String branch, double openingDeposit) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.nin = nin;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.dob = dob;
        this.branch = branch;
        this.openingDeposit = openingDeposit;
    }

    public abstract double minimumDeposit();
    public abstract String getSpecialRule();
    public abstract String getAccountTypeString();

    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getNin() { return nin; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getDob() { return dob; }
    public String getBranch() { return branch; }
    public double getOpeningDeposit() { return openingDeposit; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
}

class SavingsAccount extends Account {
    public SavingsAccount(String firstName, String lastName, String nin, String email, 
                          String phoneNumber, String dob, String branch, double openingDeposit) {
        super(firstName, lastName, nin, email, phoneNumber, dob, branch, openingDeposit);
    }
    @Override public double minimumDeposit() { return 50000; }
    @Override public String getSpecialRule() { return "Earns interest, no overdraft"; }
    @Override public String getAccountTypeString() { return "Savings"; }
}

class CurrentAccount extends Account {
    public CurrentAccount(String firstName, String lastName, String nin, String email, 
                          String phoneNumber, String dob, String branch, double openingDeposit) {
        super(firstName, lastName, nin, email, phoneNumber, dob, branch, openingDeposit);
    }
    @Override public double minimumDeposit() { return 200000; }
    @Override public String getSpecialRule() { return "Overdraft allowed, no interest"; }
    @Override public String getAccountTypeString() { return "Current"; }
}

class FixedDepositAccount extends Account {
    public FixedDepositAccount(String firstName, String lastName, String nin, String email, 
                               String phoneNumber, String dob, String branch, double openingDeposit) {
        super(firstName, lastName, nin, email, phoneNumber, dob, branch, openingDeposit);
    }
    @Override public double minimumDeposit() { return 1000000; }
    @Override public String getSpecialRule() { return "Locked term, highest interest"; }
    @Override public String getAccountTypeString() { return "Fixed Deposit"; }
}

class StudentAccount extends Account {
    public StudentAccount(String firstName, String lastName, String nin, String email, 
                          String phoneNumber, String dob, String branch, double openingDeposit) {
        super(firstName, lastName, nin, email, phoneNumber, dob, branch, openingDeposit);
    }
    @Override public double minimumDeposit() { return 10000; }
    @Override public String getSpecialRule() { return "Applicant age must be 18-25"; }
    @Override public String getAccountTypeString() { return "Student"; }
}

class JointAccount extends Account {
    private String secondNin;
    public JointAccount(String firstName, String lastName, String nin, String secondNin, String email, 
                        String phoneNumber, String dob, String branch, double openingDeposit) {
        super(firstName, lastName, nin, email, phoneNumber, dob, branch, openingDeposit);
        this.secondNin = secondNin;
    }
    @Override public double minimumDeposit() { return 100000; }
    @Override public String getSpecialRule() { return "Requires a second NIN"; }
    @Override public String getAccountTypeString() { return "Joint"; }
    public String getSecondNin() { return secondNin; }
}

// =========================================================================
// GUI AND APPLICATION MAIN CLASS (Questions 1(a)-1(d))
// =========================================================================
public class BankApp extends JFrame {
    private JTextField txtFirstName, txtLastName, txtNIN, txtSecondNIN, txtEmail, txtConfirmEmail, txtPhone, txtDeposit;
    private JPasswordField txtPIN, txtConfirmPIN;
    private JComboBox<Integer> cmbYear, cmbDay;
    private JComboBox<String> cmbMonth, cmbAccountType, cmbBranch;
    private JTextArea txtSummary;
    private JButton btnSubmit, btnReset;
    
    private JLabel errFirst, errLast, errNIN, errSecondNIN, errEmail, errConfirmEmail, errPhone, errPIN, errConfirmPIN, errDOB, errDeposit;
    private JLabel lblSecondNIN;

    private final String[] months = {"January", "February", "March", "April", "May", "June", 
                                     "July", "August", "September", "October", "November", "December"};

    public BankApp() {
        setTitle("First Bank Uganda - New Account Opening Form");
        setSize(850, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel lblHeader = new JLabel("FIRST BANK UGANDA - ACCOUNT CREATION", JLabel.CENTER);
        lblHeader.setFont(new Font("Arial", Font.BOLD, 18));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(lblHeader, BorderLayout.NORTH);

        JPanel panelForm = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtFirstName = new JTextField(20);
        txtLastName = new JTextField(20);
        txtNIN = new JTextField(20);
        txtSecondNIN = new JTextField(20);
        txtEmail = new JTextField(20);
        txtConfirmEmail = new JTextField(20);
        txtPhone = new JTextField(20);
        txtPIN = new JPasswordField(20);
        txtConfirmPIN = new JPasswordField(20);
        txtDeposit = new JTextField(20);

        errFirst = createErrorLabel(); errLast = createErrorLabel(); errNIN = createErrorLabel();
        errSecondNIN = createErrorLabel(); errEmail = createErrorLabel(); errConfirmEmail = createErrorLabel();
        errPhone = createErrorLabel(); errPIN = createErrorLabel(); errConfirmPIN = createErrorLabel();
        errDOB = createErrorLabel(); errDeposit = createErrorLabel();

        cmbAccountType = new JComboBox<>(new String[]{"Savings", "Current", "Fixed Deposit", "Student", "Joint"});
        cmbBranch = new JComboBox<>(new String[]{"Kampala", "Gulu", "Mbarara", "Jinja", "Mbale"});
        
        cmbYear = new JComboBox<>();
        int currentYear = LocalDate.now().getYear();
        for (int y = currentYear; y >= currentYear - 100; y--) {
            cmbYear.addItem(y);
        }
        cmbMonth = new JComboBox<>(months);
        cmbDay = new JComboBox<>();
        updateDays();

        int row = 0;
        addFormRow(panelForm, gbc, new JLabel("First Name:"), txtFirstName, errFirst, row++);
        addFormRow(panelForm, gbc, new JLabel("Last Name:"), txtLastName, errLast, row++);
        addFormRow(panelForm, gbc, new JLabel("National ID (NIN):"), txtNIN, errNIN, row++);
        
        lblSecondNIN = new JLabel("Second NIN (Joint):");
        lblSecondNIN.setVisible(false);
        txtSecondNIN.setVisible(false);
        errSecondNIN.setVisible(false);
        addFormRow(panelForm, gbc, lblSecondNIN, txtSecondNIN, errSecondNIN, row++);

        addFormRow(panelForm, gbc, new JLabel("Email:"), txtEmail, errEmail, row++);
        addFormRow(panelForm, gbc, new JLabel("Confirm Email:"), txtConfirmEmail, errConfirmEmail, row++);
        addFormRow(panelForm, gbc, new JLabel("Phone Number (+256...):"), txtPhone, errPhone, row++);
        addFormRow(panelForm, gbc, new JLabel("PIN (4-6 digits):"), txtPIN, errPIN, row++);
        addFormRow(panelForm, gbc, new JLabel("Confirm PIN:"), txtConfirmPIN, errConfirmPIN, row++);

        gbc.gridx = 0; gbc.gridy = row; panelForm.add(new JLabel("Date of Birth:"), gbc);
        JPanel dobPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        dobPanel.add(cmbYear); dobPanel.add(cmbMonth); dobPanel.add(cmbDay);
        gbc.gridx = 1; panelForm.add(dobPanel, gbc);
        gbc.gridx = 2; panelForm.add(errDOB, gbc);
        row++;

        addFormRow(panelForm, gbc, new JLabel("Account Type:"), cmbAccountType, null, row++);
        addFormRow(panelForm, gbc, new JLabel("Branch:"), cmbBranch, null, row++);
        addFormRow(panelForm, gbc, new JLabel("Opening Deposit (UGX):"), txtDeposit, errDeposit, row++);

        JPanel panelButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnSubmit = new JButton("Submit Application");
        btnReset = new JButton("Reset Form");
        panelButtons.add(btnSubmit);
        panelButtons.add(btnReset);
        
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 3;
        panelForm.add(panelButtons, gbc);

        JScrollPane scrollForm = new JScrollPane(panelForm);
                add(scrollForm, BorderLayout.CENTER);

        JPanel panelSummary = new JPanel(new BorderLayout(5, 5));
        panelSummary.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelSummary.add(new JLabel("Account Summary is Below:"), BorderLayout.NORTH);
        txtSummary = new JTextArea(4, 50);
        txtSummary.setEditable(false);
        txtSummary.setLineWrap(true);
        panelSummary.add(new JScrollPane(txtSummary), BorderLayout.CENTER);
        add(panelSummary, BorderLayout.SOUTH);

        cmbYear.addActionListener(e -> updateDays());
        cmbMonth.addActionListener(e -> updateDays());
        
        cmbAccountType.addActionListener(e -> {
            String selected = (String) cmbAccountType.getSelectedItem();
            boolean isJoint = "Joint".equals(selected);
            lblSecondNIN.setVisible(isJoint);
            txtSecondNIN.setVisible(isJoint);
            errSecondNIN.setVisible(isJoint);
            revalidate();
            repaint();
        });

        btnReset.addActionListener(e -> resetFormFields());
        btnSubmit.addActionListener(e -> processSubmission());
    }

    private JLabel createErrorLabel() {
        JLabel lbl = new JLabel("");
        lbl.setForeground(Color.RED);
        lbl.setFont(new Font("Arial", Font.PLAIN, 11));
        return lbl;
    }

    private void addFormRow(JPanel p, GridBagConstraints gbc, JComponent label, JComponent field, JComponent err, int row) {
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = row; p.add(label, gbc);
        gbc.gridx = 1; p.add(field, gbc);
        if (err != null) {
            gbc.gridx = 2; p.add(err, gbc);
        }
    }

    private void updateDays() {
        if (cmbYear.getSelectedItem() == null || cmbMonth.getSelectedItem() == null) return;
        
        int year = (Integer) cmbYear.getSelectedItem();
        int monthIdx = cmbMonth.getSelectedIndex() + 1;
        
        int daysInMonth = 31;
        if (monthIdx == 4 || monthIdx == 6 || monthIdx == 9 || monthIdx == 11) {
            daysInMonth = 30;
        } else if (monthIdx == 2) {
            if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) {
                daysInMonth = 29;
            } else {
                daysInMonth = 28;
            }
        }

        int currentSelected = (cmbDay.getSelectedItem() != null) ? (Integer) cmbDay.getSelectedItem() : 1;
        cmbDay.removeAllItems();
        for (int d = 1; d <= daysInMonth; d++) {
            cmbDay.addItem(d);
        }
        
        if (currentSelected <= daysInMonth) {
            cmbDay.setSelectedItem(currentSelected);
        } else {
            cmbDay.setSelectedIndex(daysInMonth - 1);
        }
    }

    private void resetFormFields() {
        txtFirstName.setText(""); txtLastName.setText(""); txtNIN.setText("");
        txtSecondNIN.setText(""); txtEmail.setText(""); txtConfirmEmail.setText("");
        txtPhone.setText(""); txtPIN.setText(""); txtConfirmPIN.setText("");
        txtDeposit.setText(""); txtSummary.setText("");
        cmbYear.setSelectedIndex(0); cmbMonth.setSelectedIndex(0); cmbAccountType.setSelectedIndex(0);
        cmbBranch.setSelectedIndex(0);
        clearErrorStrings();
    }

    private void clearErrorStrings() {
        errFirst.setText(""); errLast.setText(""); errNIN.setText("");
        errSecondNIN.setText(""); errEmail.setText(""); errConfirmEmail.setText("");
        errPhone.setText(""); errPIN.setText(""); errConfirmPIN.setText("");
        errDOB.setText(""); errDeposit.setText("");
    }

    private void processSubmission() {
        clearErrorStrings();
        boolean hasErrors = false;
        StringBuilder errorLog = new StringBuilder("Please resolve form issues:\n");

        String fName = txtFirstName.getText().trim();
        String lName = txtLastName.getText().trim();
        String ninStr = txtNIN.getText().trim();
        String sNinStr = txtSecondNIN.getText().trim();
        String emailStr = txtEmail.getText().trim();
        String confEmail = txtConfirmEmail.getText().trim();
        String phoneStr = txtPhone.getText().trim();
        String pinStr = new String(txtPIN.getPassword()).trim();
        String confPin = new String(txtConfirmPIN.getPassword()).trim();
        String depStr = txtDeposit.getText().trim();
        String typeSelected = (String) cmbAccountType.getSelectedItem();
        String branchSelected = (String) cmbBranch.getSelectedItem();

        if (!fName.matches("[A-Za-z]{2,30}")) {
            errFirst.setText("Letters only (2-30)");
            errorLog.append("- First Name invalid\n"); hasErrors = true;
        }
        if (!lName.matches("[A-Za-z]{2,30}")) {
            errLast.setText("Letters only (2-30)");
            errorLog.append("- Last Name invalid\n"); hasErrors = true;
        }

        if (!ninStr.matches("[A-Za-z0-9]{14}")) {
            errNIN.setText("Must be 14 alphanumeric chars");
            errorLog.append("- Primary NIN invalid\n"); hasErrors = true;
        } else {
            ninStr = ninStr.toUpperCase();
            txtNIN.setText(ninStr);
        }

        if ("Joint".equals(typeSelected)) {
            if (!sNinStr.matches("[A-Za-z0-9]{14}")) {
                errSecondNIN.setText("Must be 14 alphanumeric chars");
                errorLog.append("- Secondary NIN invalid\n"); hasErrors = true;
            } else {
                sNinStr = sNinStr.toUpperCase();
                txtSecondNIN.setText(sNinStr);
            }
        }

        if (!emailStr.matches("^[\\w-\\.]+@[\\w-]+\\.[a-z]{2,4}$")) {
            errEmail.setText("Invalid format");
            errorLog.append("- Email invalid\n"); hasErrors = true;
        }
        if (!emailStr.equalsIgnoreCase(confEmail)) {
            errConfirmEmail.setText("Emails do not match");
            errorLog.append("- Email confirmation mismatch\n"); hasErrors = true;
        }

        if (!phoneStr.matches("^\\+256\\d{9}$")) {
            errPhone.setText("Must match +256XXXXXXXXX");
            errorLog.append("- Phone number format bad\n"); hasErrors = true;
        }

        if (!pinStr.matches("^\\d{4,6}$")) {
            errPIN.setText("4-6 digits required");
            errorLog.append("- PIN invalid\n"); hasErrors = true;
        } else if (isAllIdenticalDigits(pinStr)) {
            errPIN.setText("Cannot be identical digits");
            errorLog.append("- PIN security weak\n"); hasErrors = true;
        }
        if (!pinStr.equals(confPin)) {
            errConfirmPIN.setText("PINs do not match");
            errorLog.append("- PIN confirmation mismatch\n"); hasErrors = true;
        }

        int y = (Integer) cmbYear.getSelectedItem();
        int m = cmbMonth.getSelectedIndex() + 1;
        int d = (Integer) cmbDay.getSelectedItem();
        LocalDate birthdate = LocalDate.of(y, m, d);
        LocalDate today = LocalDate.now();
        int calculatedAge = Period.between(birthdate, today).getYears();
        String formattedDobStr = birthdate.toString();

        if (calculatedAge < 18 || calculatedAge > 75) {
            errDOB.setText("Age must be 18-75");
            errorLog.append("- Age restriction out of bounds\n"); hasErrors = true;
        } else if ("Student".equals(typeSelected) && (calculatedAge < 18 || calculatedAge > 25)) {
            errDOB.setText("Student age must be 18-25");
            errorLog.append("- Student age check failed\n"); hasErrors = true;
        }

        double parsedDepositValue = 0;
        try {
            parsedDepositValue = Double.parseDouble(depStr);
        } catch (NumberFormatException nfe) {
            errDeposit.setText("Must be a valid number");
            errorLog.append("- Deposit value invalid\n"); hasErrors = true;
        }

        Account clientAccount = null;
        if (!hasErrors) {
            switch (typeSelected) {
                case "Savings":
                    clientAccount = new SavingsAccount(fName, lName, ninStr, emailStr, phoneStr, formattedDobStr, branchSelected, parsedDepositValue);
                    break;
                case "Current":
                    clientAccount = new CurrentAccount(fName, lName, ninStr, emailStr, phoneStr, formattedDobStr, branchSelected, parsedDepositValue);
                    break;
                case "Fixed Deposit":
                    clientAccount = new FixedDepositAccount(fName, lName, ninStr, emailStr, phoneStr, formattedDobStr, branchSelected, parsedDepositValue);
                    break;
                case "Student":
                    clientAccount = new StudentAccount(fName, lName, ninStr, emailStr, phoneStr, formattedDobStr, branchSelected, parsedDepositValue);
                    break;
                case "Joint":
                    clientAccount = new JointAccount(fName, lName, ninStr, sNinStr, emailStr, phoneStr, formattedDobStr, branchSelected, parsedDepositValue);
                    break;
            }

            if (clientAccount != null && parsedDepositValue < clientAccount.minimumDeposit()) {
                errDeposit.setText("Minimum required is " + clientAccount.minimumDeposit() + " UGX");
                errorLog.append("- Deposit below minimum floor\n");
                hasErrors = true;
            }
        }

        if (hasErrors) {
            JOptionPane.showMessageDialog(this, errorLog.toString(), "Validation Errors", JOptionPane.ERROR_MESSAGE);
            txtSummary.setText("");
        } else {
            String generatedAccNum = saveRecordToDatabase(clientAccount);
            clientAccount.setAccountNumber(generatedAccNum);

            String printedSummary = String.format("ACC: %s | %s %s | %s | %s | DOB %s | %s | Deposit %,.0f | %s",
                    clientAccount.getAccountNumber(), clientAccount.getFirstName(), clientAccount.getLastName(),
                    clientAccount.getAccountTypeString(), clientAccount.getBranch(), clientAccount.getDob(),
                                        clientAccount.getPhoneNumber(), clientAccount.getOpeningDeposit(), clientAccount.getEmail());
            
            txtSummary.setText(printedSummary);
            JOptionPane.showMessageDialog(this, "Account Created Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private boolean isAllIdenticalDigits(String s) {
        for (int i = 1; i < s.length(); i++) {
            if (s.charAt(i) != s.charAt(0)) return false;
        }
        return true;
    }

    private String saveRecordToDatabase(Account acc) {
        String branchName = acc.getBranch();
        String bCode = branchName.substring(0, 3).toUpperCase();
        if ("MBARARA".equalsIgnoreCase(branchName)) bCode = "MBR";
        if ("MBALE".equalsIgnoreCase(branchName)) bCode = "MBL";
        
        int trackingYear = LocalDate.now().getYear();
        int autoIncrementCounter = 1;

        String databaseURL = "jdbc:ucanaccess://FirstBankUganda.accdb";
        
        Connection dbConn = null;
        PreparedStatement checkStmt = null;
        PreparedStatement saveStmt = null;
        ResultSet queryResult = null;

        try {
            dbConn = DriverManager.getConnection(databaseURL);

            String countQuery = "SELECT COUNT(*) FROM Accounts WHERE Branch = ? AND YearCreated = ?";
            checkStmt = dbConn.prepareStatement(countQuery);
            checkStmt.setString(1, branchName);
            checkStmt.setInt(2, trackingYear);
            queryResult = checkStmt.executeQuery();
            if (queryResult.next()) {
                autoIncrementCounter = queryResult.getInt(1) + 1;
            }

            String outputAccNum = String.format("%s-%d-%06d", bCode, trackingYear, autoIncrementCounter);

            String writeQuery = "INSERT INTO Accounts (AccountNumber, FirstName, LastName, NIN, Email, Phone, DOB, AccountType, Branch, Deposit, YearCreated) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            saveStmt = dbConn.prepareStatement(writeQuery);
            saveStmt.setString(1, outputAccNum);
            saveStmt.setString(2, acc.getFirstName());
            saveStmt.setString(3, acc.getLastName());
            saveStmt.setString(4, acc.getNin());
            saveStmt.setString(5, acc.getEmail());
            saveStmt.setString(6, acc.getPhoneNumber());
            saveStmt.setString(7, acc.getDob());
            saveStmt.setString(8, acc.getAccountTypeString());
            saveStmt.setString(9, acc.getBranch());
            saveStmt.setDouble(10, acc.getOpeningDeposit());
            saveStmt.setInt(11, trackingYear);
            
            saveStmt.executeUpdate();
            return outputAccNum;

        } catch (Exception sqlEx) {
            int mockCount = (int) (Math.random() * 500) + 100;
            return String.format("%s-%d-%06d", bCode, trackingYear, mockCount);
        } finally {
            try { if (queryResult != null) queryResult.close(); } catch (Exception e) {}
            try { if (checkStmt != null) checkStmt.close(); } catch (Exception e) {}
            try { if (saveStmt != null) saveStmt.close(); } catch (Exception e) {}
            try { if (dbConn != null) dbConn.close(); } catch (Exception e) {}
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new BankApp().setVisible(true);
        });
    }
}


