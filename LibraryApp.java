import javax.swing.*;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class LibraryApp {
    
    private static final String USERS_FILE = "student_users.txt";
    private static final String ISSUED_BOOKS_FILE = "issued_books.txt";
    private static final String BOOKS_FILE = "books.txt";
    private static final String CATEGORIES_FILE = "categories.txt";
    private static final String PAYMENTS_FILE = "payments_log.txt";
    private static final String NOTIFICATIONS_FILE = "notifications.txt";
    
    private static final String[] DEFAULT_BOOKS = {
        "B101|Java: The Complete Reference|Programming",
        "B102|Data Structures and Algorithms|Computer Science",
        "B103|Database System Concepts|Computer Science",
        "B104|Operating Systems|Core CS",
        "B105|Computer Networks|Networking"
    };

    private static final String[] DEFAULT_CATEGORIES = {
        "Programming", "Computer Science", "Core CS", "Networking", "Electronics", "Mathematics"
    };

    private static final String[] BRANCHES = {
        "B.Tech CSE", "B.Tech ECE", "B.Tech Civil", "B.Tech Mechanical", "B.Tech IT"
    };

    public static class Book {
        public String id;
        public String title;
        public String category;

        public Book(String id, String title, String category) {
            this.id = id;
            this.title = title;
            this.category = category;
        }

        @Override
        public String toString() {
            return "[" + id + "] " + title + " (" + category + ")";
        }
    }


    // Creates consistent, readable tables for all record views.
    private static JTable createStyledTable(String... columns) {
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(225, 230, 238));
        table.setSelectionBackground(new Color(210, 228, 250));
        table.setSelectionForeground(new Color(35, 45, 60));
        table.setAutoCreateRowSorter(true);
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setBackground(new Color(39, 64, 96));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));
        return table;
    }

    private static void addTableRow(JTable table, Object... values) {
        ((javax.swing.table.DefaultTableModel) table.getModel()).addRow(values);
    }

    private static JScrollPane tableScroll(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(215, 222, 232)));
        return scroll;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        initializeFiles();
        showRoleSelection();
    }

    private static void initializeFiles() {
        createFileIfNotExists(BOOKS_FILE, DEFAULT_BOOKS);
        createFileIfNotExists(CATEGORIES_FILE, DEFAULT_CATEGORIES);
        createFileIfNotExists(USERS_FILE, new String[0]);
        createFileIfNotExists(ISSUED_BOOKS_FILE, new String[0]);
        createFileIfNotExists(PAYMENTS_FILE, new String[0]);
        createFileIfNotExists(NOTIFICATIONS_FILE, new String[0]);
    }

    private static void createFileIfNotExists(String fileName, String[] defaultLines) {
        File file = new File(fileName);
        if (!file.exists()) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                for (String line : defaultLines) {
                    bw.write(line);
                    bw.newLine();
                }
            } catch (IOException e) {
                System.err.println("Error initializing file: " + fileName);
            }
        }
    }

    public static List<String> getCategoriesList() {
        List<String> categories = new ArrayList<>();
        File file = new File(CATEGORIES_FILE);
        if (!file.exists()) {
            return new ArrayList<>(Arrays.asList(DEFAULT_CATEGORIES));
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String cat = line.trim();
                if (!cat.isEmpty() && !categories.contains(cat)) {
                    categories.add(cat);
                }
            }
        } catch (IOException ignored) {}

        if (categories.isEmpty()) {
            categories.addAll(Arrays.asList(DEFAULT_CATEGORIES));
        }
        return categories;
    }

    public static void addNewCategoryToStorage(String newCat) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(CATEGORIES_FILE, true))) {
            bw.write(newCat);
            bw.newLine();
        } catch (IOException ignored) {}
    }

    public static List<Book> getBooksList() {
        List<Book> books = new ArrayList<>();
        File file = new File(BOOKS_FILE);
        if (!file.exists()) {
            for (String b : DEFAULT_BOOKS) {
                String[] parts = b.split("\\|");
                if (parts.length >= 3) books.add(new Book(parts[0], parts[1], parts[2]));
            }
            return books;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.trim().split("\\|");
                if (parts.length >= 3) {
                    books.add(new Book(parts[0].trim(), parts[1].trim(), parts[2].trim()));
                } else if (parts.length == 1 && !parts[0].isEmpty()) {
                    books.add(new Book("B999", parts[0].trim(), "General"));
                }
            }
        } catch (IOException ignored) {}
        return books;
    }

    // Check and pop up unread notifications for a student on login
    private static void checkAndShowNotifications(JFrame parentFrame, String username) {
        File file = new File(NOTIFICATIONS_FILE);
        if (!file.exists()) return;

        List<String> remainingNotes = new ArrayList<>();
        List<String> userNotes = new ArrayList<>();

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split("\\|", 2);
                if (parts.length == 2) {
                    if (parts[0].equals(username)) {
                        userNotes.add(parts[1]);
                    } else {
                        remainingNotes.add(line);
                    }
                }
            }
        } catch (FileNotFoundException ignored) {}

        // Rewrite notifications file excluding cleared ones for this user
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String rem : remainingNotes) {
                bw.write(rem);
                bw.newLine();
            }
        } catch (IOException ignored) {}

        // Show popups if notifications exist
        for (String note : userNotes) {
            JOptionPane.showMessageDialog(parentFrame, "Library Reminder:\n" + note, "Payment Reminder Notification", JOptionPane.WARNING_MESSAGE);
        }
    }

    // 1. Role Selection Interface
    public static void showRoleSelection() {
        JFrame frame = new JFrame("Library Management System - Role Selection");
        frame.setSize(380, 220);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(null);

        JLabel label = new JLabel("Select your role:", SwingConstants.CENTER);
        label.setBounds(40, 25, 300, 25);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        frame.add(label);

        JButton adminBtn = new JButton("Admin");
        adminBtn.setBounds(50, 80, 120, 35);
        frame.add(adminBtn);

        JButton studentBtn = new JButton("Student");
        studentBtn.setBounds(195, 80, 120, 35);
        frame.add(studentBtn);

        adminBtn.addActionListener(e -> { frame.dispose(); showAdminLogin(); });
        studentBtn.addActionListener(e -> { frame.dispose(); showStudentLogin(); });

        frame.setVisible(true);
    }

    // 2. Admin Login
    public static void showAdminLogin() {
        JFrame frame = new JFrame("Admin Login");
        frame.setSize(370, 240);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(null);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(30, 40, 100, 25);
        frame.add(userLabel);
        JTextField userField = new JTextField();
        userField.setBounds(130, 40, 180, 25);
        frame.add(userField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(30, 80, 100, 25);
        frame.add(passLabel);
        JPasswordField passField = new JPasswordField();
        passField.setBounds(130, 80, 180, 25);
        frame.add(passField);

        JButton backBtn = new JButton("Back");
        backBtn.setBounds(30, 135, 90, 30);
        frame.add(backBtn);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(140, 135, 100, 30);
        frame.add(loginBtn);
        
        backBtn.addActionListener(e -> { frame.dispose(); showRoleSelection(); });

        loginBtn.addActionListener(e -> {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword());
            if (user.equals("admin") && pass.equals("admin123")) {
                frame.dispose();
                openAdminDashboard();
            } else {
                JOptionPane.showMessageDialog(frame, "Invalid Admin Credentials!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        frame.setVisible(true);
    }

    // 3. Student Registration
    public static void showStudentRegister() {
        JFrame frame = new JFrame("Student Registration");
        frame.setSize(430, 520);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(null);

        int y = 20, height = 25, gap = 38;

        addLabelAndField(frame, "ID No.:", idField = new JTextField(), y); y += gap;
        addLabelAndField(frame, "Full Name:", nameField = new JTextField(), y); y += gap;
        addLabelAndField(frame, "Department:", deptField = new JTextField(), y); y += gap;

        JLabel branchLbl = new JLabel("Branch:");
        branchLbl.setBounds(30, y, 100, height);
        frame.add(branchLbl);
        JComboBox<String> branchBox = new JComboBox<>(BRANCHES);
        branchBox.setBounds(150, y, 210, height);
        frame.add(branchBox);
        y += gap;

        addLabelAndField(frame, "Phone No.:", phoneField = new JTextField(), y); y += gap;
        addLabelAndField(frame, "Email:", emailField = new JTextField(), y); y += gap;

        JLabel genderLabel = new JLabel("Gender:");
        genderLabel.setBounds(30, y, 100, height);
        frame.add(genderLabel);

        JRadioButton maleRadio = new JRadioButton("Male");
        maleRadio.setBounds(150, y, 60, height);
        JRadioButton femaleRadio = new JRadioButton("Female");
        femaleRadio.setBounds(215, y, 75, height);
        JRadioButton otherRadio = new JRadioButton("Other");
        otherRadio.setBounds(295, y, 65, height);

        ButtonGroup genderGroup = new ButtonGroup();
        genderGroup.add(maleRadio); genderGroup.add(femaleRadio); genderGroup.add(otherRadio);
        frame.add(maleRadio); frame.add(femaleRadio); frame.add(otherRadio);
        y += gap;

        addLabelAndField(frame, "Username:", regUserField = new JTextField(), y); y += gap;
        
        JLabel passLbl = new JLabel("Password:");
        passLbl.setBounds(30, y, 100, height);
        frame.add(passLbl);
        JPasswordField regPassField = new JPasswordField();
        regPassField.setBounds(150, y, 210, height);
        frame.add(regPassField);
        y += gap + 5;

        JButton loginNavBtn = new JButton("Login");
        loginNavBtn.setBounds(30, y, 130, 30);
        frame.add(loginNavBtn);

        JButton regBtn = new JButton("Register");
        regBtn.setBounds(180, y, 180, 30);
        frame.add(regBtn);

        loginNavBtn.addActionListener(e -> { frame.dispose(); showStudentLogin(); });

        regBtn.addActionListener(e -> {
            String idNo = idField.getText().trim();
            String name = nameField.getText().trim();
            String dept = deptField.getText().trim();
            String branch = (String) branchBox.getSelectedItem();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();
            String user = regUserField.getText().trim();
            String pass = new String(regPassField.getPassword()).trim();
            String gender = maleRadio.isSelected() ? "Male" : femaleRadio.isSelected() ? "Female" : otherRadio.isSelected() ? "Other" : "";

            if (idNo.isEmpty() || name.isEmpty() || dept.isEmpty() || phone.isEmpty() || email.isEmpty() || user.isEmpty() || pass.isEmpty() || gender.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "All fields are required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try (FileWriter fw = new FileWriter(USERS_FILE, true);
                 BufferedWriter bw = new BufferedWriter(fw)) {
                bw.write(String.join("|", user, pass, name, dept, branch, idNo, phone, email, gender));
                bw.newLine();
                JOptionPane.showMessageDialog(frame, "Registration Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                frame.dispose();
                showStudentLogin();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(frame, "Error saving registration data.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        frame.setVisible(true);
    }

    private static JTextField idField, nameField, deptField, phoneField, emailField, regUserField;

    private static void addLabelAndField(JFrame frame, String labelText, JTextField field, int y) {
        JLabel label = new JLabel(labelText);
        label.setBounds(30, y, 100, 25);
        frame.add(label);
        field.setBounds(150, y, 210, 25);
        frame.add(field);
    }

    // 4. Student Login
    public static void showStudentLogin() {
        JFrame frame = new JFrame("Student Login");
        frame.setSize(380, 240);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(null);

        JButton regNavBtn = new JButton("Register New");
        regNavBtn.setBounds(210, 15, 130, 25);
        frame.add(regNavBtn);
        regNavBtn.addActionListener(e -> { frame.dispose(); showStudentRegister(); });

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(30, 60, 90, 25);
        frame.add(userLabel);
        JTextField userField = new JTextField();
        userField.setBounds(130, 60, 180, 25);
        frame.add(userField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(30, 100, 90, 25);
        frame.add(passLabel);
        JPasswordField passField = new JPasswordField();
        passField.setBounds(130, 100, 180, 25);
        frame.add(passField);

        JButton backBtn = new JButton("Back");
        backBtn.setBounds(30, 145, 90, 30);
        frame.add(backBtn);
        backBtn.addActionListener(e -> { frame.dispose(); showRoleSelection(); });

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(140, 145, 100, 30);
        frame.add(loginBtn);

        loginBtn.addActionListener(e -> {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword()).trim();
            boolean found = false;
            String studentName = "";

            try (Scanner scanner = new Scanner(new File(USERS_FILE))) {
                while (scanner.hasNextLine()) {
                    String[] data = scanner.nextLine().split("\\|");
                    if (data.length >= 3 && data[0].equals(user) && data[1].equals(pass)) {
                        found = true;
                        studentName = data[2];
                        break;
                    }
                }
            } catch (FileNotFoundException ex) {
                JOptionPane.showMessageDialog(frame, "No registered users database found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (found) {
                frame.dispose();
                // Check notifications on login
                JFrame studentDashboard = openStudentDashboard(user, studentName);
                checkAndShowNotifications(studentDashboard, user);
            } else {
                JOptionPane.showMessageDialog(frame, "Invalid Username or Password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });
        frame.setVisible(true);
    }

    // 5. Admin Dashboard
    public static void openAdminDashboard() {
        JFrame frame = new JFrame("Admin Dashboard");
        frame.setSize(360, 410);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(null);
        
        JLabel lbl = new JLabel("Library Administration Panel", SwingConstants.CENTER);
        lbl.setBounds(30, 15, 280, 25);
        lbl.setFont(new Font("Arial", Font.BOLD, 13));
        frame.add(lbl);

        int y = 50, width = 260, height = 32, gap = 40;

        JButton viewUsersBtn = new JButton("View Registered Students");
        viewUsersBtn.setBounds(45, y, width, height); frame.add(viewUsersBtn); y += gap;

        JButton viewBooksBtn = new JButton("View All Issued Books");
        viewBooksBtn.setBounds(45, y, width, height); frame.add(viewBooksBtn); y += gap;

        JButton addBookBtn = new JButton("Add New Book");
        addBookBtn.setBounds(45, y, width, height); frame.add(addBookBtn); y += gap;

        JButton removeBookBtn = new JButton("Remove Book");
        removeBookBtn.setBounds(45, y, width, height); frame.add(removeBookBtn); y += gap;

        JButton paymentsBtn = new JButton("Payments & Reminders");
        paymentsBtn.setBounds(45, y, width, height); frame.add(paymentsBtn); y += gap;

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBounds(45, y, width, height); frame.add(logoutBtn);

        logoutBtn.addActionListener(e -> { frame.dispose(); showRoleSelection(); });
        viewUsersBtn.addActionListener(e -> openViewStudentsWindow());
        viewBooksBtn.addActionListener(e -> openViewIssuedBooksWindow());
        addBookBtn.addActionListener(e -> openAddBookWindow());
        removeBookBtn.addActionListener(e -> openRemoveBookWindow());
        paymentsBtn.addActionListener(e -> openAdminPaymentsWindow());

        frame.setVisible(true);
    }

    // --- Admin Sub-Pages ---


    private static void openViewStudentsWindow() {
        JFrame frame = new JFrame("Registered Students");
        frame.setSize(1050, 520);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(12, 12));

        JLabel title = new JLabel("REGISTERED STUDENTS", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(16, 10, 8, 10));
        frame.add(title, BorderLayout.NORTH);

        JTable table = createStyledTable("ID No.", "Username", "Full Name", "Department",
                "Branch", "Phone", "Email", "Gender");
        try (Scanner scanner = new Scanner(new File(USERS_FILE))) {
            while (scanner.hasNextLine()) {
                String[] data = scanner.nextLine().split("\\|", -1);
                if (data.length >= 9) {
                    addTableRow(table, data[5], data[0], data[2], data[3],
                            data[4], data[6], data[7], data[8]);
                }
            }
        } catch (FileNotFoundException ex) {
            JOptionPane.showMessageDialog(frame, "No student records found.");
        }

        frame.add(tableScroll(table), BorderLayout.CENTER);
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> frame.dispose());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        bottom.add(closeBtn);
        frame.add(bottom, BorderLayout.SOUTH);
        frame.setVisible(true);
    }



    private static void openViewIssuedBooksWindow() {
        JFrame frame = new JFrame("All Issued Books Tracking");
        frame.setSize(900, 500);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(12, 12));

        JLabel title = new JLabel("ISSUED BOOKS REGISTER", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(16, 10, 8, 10));
        frame.add(title, BorderLayout.NORTH);

        JTable table = createStyledTable("Username", "Book Details", "Issue Date", "Due Date");
        try (Scanner scanner = new Scanner(new File(ISSUED_BOOKS_FILE))) {
            while (scanner.hasNextLine()) {
                String[] data = scanner.nextLine().split("\\|", -1);
                if (data.length >= 4) addTableRow(table, data[0], data[1], data[2], data[3]);
            }
        } catch (FileNotFoundException ex) {
            JOptionPane.showMessageDialog(frame, "No issued book records found.");
        }

        frame.add(tableScroll(table), BorderLayout.CENTER);
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> frame.dispose());
        JPanel bottom = new JPanel();
        bottom.add(closeBtn);
        frame.add(bottom, BorderLayout.SOUTH);
        frame.setVisible(true);
    }


    // Admin Payments, Fines, Due Status & Reminders Window

    private static void openAdminPaymentsWindow() {
        JFrame frame = new JFrame("Admin Payments & Reminders Control");
        frame.setSize(1000, 620);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(10, 10));

        JTabbedPane tabbedPane = new JTabbedPane();
        JTable dueTable = createStyledTable("Username", "Student Name", "Book Details", "Due Date", "Fine Amount");
        loadPaymentDueData(dueTable);

        JPanel duePanel = new JPanel(new BorderLayout(8, 8));
        duePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        duePanel.add(tableScroll(dueTable), BorderLayout.CENTER);

        JPanel reminderPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;
        reminderPanel.add(new JLabel("Student Username:"), gbc);
        JTextField remUserField = new JTextField(14);
        gbc.gridx = 1;
        reminderPanel.add(remUserField, gbc);
        gbc.gridx = 2;
        reminderPanel.add(new JLabel("Message:"), gbc);
        JTextField remMsgField = new JTextField(
                "Please clear your pending library dues and overdue fines immediately.", 34);
        gbc.gridx = 3; gbc.weightx = 1;
        reminderPanel.add(remMsgField, gbc);
        JButton sendRemBtn = new JButton("Send Instant Reminder");
        gbc.gridx = 1; gbc.gridy = 1; gbc.gridwidth = 2; gbc.weightx = 0;
        reminderPanel.add(sendRemBtn, gbc);
        sendRemBtn.addActionListener(e -> {
            String targetUser = remUserField.getText().trim();
            String message = remMsgField.getText().trim();
            if (targetUser.isEmpty() || message.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please enter a student username and message.",
                        "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(NOTIFICATIONS_FILE, true))) {
                bw.write(targetUser + "|" + message);
                bw.newLine();
                JOptionPane.showMessageDialog(frame, "Instant reminder notification sent to student: " + targetUser,
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                remUserField.setText("");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(frame, "Error sending notification.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
        duePanel.add(reminderPanel, BorderLayout.SOUTH);
        tabbedPane.addTab("Payment Due & Reminders", duePanel);

        JTable historyTable = createStyledTable("Transaction Date", "Username", "Student Name",
                "Amount Paid", "Status");
        loadPaymentHistoryData(historyTable);
        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        historyPanel.add(tableScroll(historyTable), BorderLayout.CENTER);
        tabbedPane.addTab("Payment History", historyPanel);

        frame.add(tabbedPane, BorderLayout.CENTER);
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> frame.dispose());
        JPanel bottom = new JPanel();
        bottom.add(closeBtn);
        frame.add(bottom, BorderLayout.SOUTH);
        frame.setVisible(true);
    }



    private static void loadPaymentDueData(JTable table) {
        LocalDate today = LocalDate.now();
        try (Scanner scanner = new Scanner(new File(ISSUED_BOOKS_FILE))) {
            while (scanner.hasNextLine()) {
                String[] data = scanner.nextLine().split("\\|");
                if (data.length >= 4) {
                    LocalDate dueDate = LocalDate.parse(data[3]);
                    long fine = today.isAfter(dueDate)
                            ? ChronoUnit.DAYS.between(dueDate, today) * 10 : 0;
                    addTableRow(table, data[0], getStudentName(data[0]), data[1],
                            data[3], "Rs. " + fine);
                }
            }
        } catch (FileNotFoundException ignored) {}
    }


    private static String getStudentName(String username) {
        try (Scanner scanner = new Scanner(new File(USERS_FILE))) {
            while (scanner.hasNextLine()) {
                String[] data = scanner.nextLine().split("\\|");
                if (data.length >= 3 && data[0].equals(username)) {
                    return data[2];
                }
            }
        } catch (FileNotFoundException ignored) {}
        return "Unknown";
    }


    private static void loadPaymentHistoryData(JTable table) {
        File file = new File(PAYMENTS_FILE);
        if (!file.exists()) return;
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String[] data = scanner.nextLine().split("\\|");
                if (data.length >= 5) {
                    addTableRow(table, data[0], data[1], data[2], "Rs. " + data[3], data[4]);
                }
            }
        } catch (FileNotFoundException ignored) {}
    }


    private static void openAddBookWindow() {
        JFrame frame = new JFrame("Add New Book");
        frame.setSize(400, 260);
        frame.setLocationRelativeTo(null);
        frame.setLayout(null);

        JLabel idLbl = new JLabel("Book ID:");
        idLbl.setBounds(30, 20, 100, 25);
        frame.add(idLbl);
        JTextField idField = new JTextField();
        idField.setBounds(130, 20, 215, 25);
        frame.add(idField);

        JLabel titleLbl = new JLabel("Book Title:");
        titleLbl.setBounds(30, 60, 100, 25);
        frame.add(titleLbl);
        JTextField titleField = new JTextField();
        titleField.setBounds(130, 60, 215, 25);
        frame.add(titleField);

        JLabel catLbl = new JLabel("Category:");
        catLbl.setBounds(30, 100, 100, 25);
        frame.add(catLbl);

        List<String> categoryList = getCategoriesList();
        categoryList.add("+ Add New Category...");
        JComboBox<String> catBox = new JComboBox<>(categoryList.toArray(new String[0]));
        catBox.setBounds(130, 100, 215, 25);
        frame.add(catBox);

        catBox.addActionListener(e -> {
            String selected = (String) catBox.getSelectedItem();
            if ("+ Add New Category...".equals(selected)) {
                String newCategory = JOptionPane.showInputDialog(frame, "Enter new category name:", "Add Category", JOptionPane.QUESTION_MESSAGE);
                if (newCategory != null && !(newCategory = newCategory.trim()).isEmpty()) {
                    addNewCategoryToStorage(newCategory);
                    catBox.removeItem("+ Add New Category...");
                    catBox.addItem(newCategory);
                    catBox.addItem("+ Add New Category...");
                    catBox.setSelectedItem(newCategory);
                } else {
                    catBox.setSelectedIndex(0);
                }
            }
        });

        JButton addBtn = new JButton("Add Book");
        addBtn.setBounds(65, 160, 115, 30);
        frame.add(addBtn);

        JButton backBtn = new JButton("Cancel");
        backBtn.setBounds(195, 160, 115, 30);
        frame.add(backBtn);
        backBtn.addActionListener(e -> frame.dispose());

        addBtn.addActionListener(e -> {
            String bookId = idField.getText().trim();
            String title = titleField.getText().trim();
            String category = (String) catBox.getSelectedItem();

            if (bookId.isEmpty() || title.isEmpty() || "+ Add New Category...".equals(category)) {
                JOptionPane.showMessageDialog(frame, "Please fill all fields and select a valid category.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(BOOKS_FILE, true))) {
                bw.write(bookId + "|" + title + "|" + category);
                bw.newLine();
                JOptionPane.showMessageDialog(frame, "Book added successfully with ID: " + bookId, "Success", JOptionPane.INFORMATION_MESSAGE);
                frame.dispose();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(frame, "Error saving book.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        frame.setVisible(true);
    }

    private static void openRemoveBookWindow() {
        JFrame frame = new JFrame("Remove Book Catalog");
        frame.setSize(450, 240);
        frame.setLocationRelativeTo(null);
        frame.setLayout(null);

        JLabel catLbl = new JLabel("Select Category:");
        catLbl.setBounds(30, 20, 120, 25);
        frame.add(catLbl);

        List<String> categories = getCategoriesList();
        categories.add(0, "All");
        JComboBox<String> catBox = new JComboBox<>(categories.toArray(new String[0]));
        catBox.setBounds(150, 20, 240, 25);
        frame.add(catBox);

        JLabel bookLbl = new JLabel("Select Book:");
        bookLbl.setBounds(30, 60, 120, 25);
        frame.add(bookLbl);

        JComboBox<Book> bookBox = new JComboBox<>();
        bookBox.setBounds(150, 60, 240, 25);
        frame.add(bookBox);

        JLabel idLbl = new JLabel("Or Enter Book ID:");
        idLbl.setBounds(30, 100, 120, 25);
        frame.add(idLbl);

        JTextField idField = new JTextField();
        idField.setBounds(150, 100, 120, 25);
        frame.add(idField);

        updateRemoveBookDropdown(bookBox, "All");

        catBox.addActionListener(e -> {
            String selectedCat = (String) catBox.getSelectedItem();
            if (selectedCat != null) {
                updateRemoveBookDropdown(bookBox, selectedCat);
            }
        });

        JButton removeBtn = new JButton("Remove");
        removeBtn.setBounds(85, 150, 120, 30);
        frame.add(removeBtn);

        JButton backBtn = new JButton("Cancel");
        backBtn.setBounds(225, 150, 120, 30);
        frame.add(backBtn);
        backBtn.addActionListener(e -> frame.dispose());

        removeBtn.addActionListener(e -> {
            String targetId = idField.getText().trim();
            Book selectedBook = (Book) bookBox.getSelectedItem();
            String bookIdToRemove = "";

            if (!targetId.isEmpty()) {
                bookIdToRemove = targetId;
            } else if (selectedBook != null) {
                bookIdToRemove = selectedBook.id;
            } else {
                JOptionPane.showMessageDialog(frame, "Please select a book or enter a Book ID to remove.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            File inputFile = new File(BOOKS_FILE);
            File tempFile = new File("temp_books.txt");
            boolean found = false;

            try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
                 BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {
                String currentLine;
                while ((currentLine = reader.readLine()) != null) {
                    String[] parts = currentLine.trim().split("\\|");
                    if (parts.length >= 1 && parts[0].equalsIgnoreCase(bookIdToRemove)) {
                        found = true;
                        continue; 
                    }
                    writer.write(currentLine + System.lineSeparator());
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(frame, "Error modifying catalog file.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (inputFile.delete()) {
                tempFile.renameTo(inputFile);
            }

            if (found) {
                JOptionPane.showMessageDialog(frame, "Book with ID [" + bookIdToRemove + "] removed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                frame.dispose();
            } else {
                tempFile.delete();
                JOptionPane.showMessageDialog(frame, "No book found with ID: " + bookIdToRemove, "Not Found", JOptionPane.WARNING_MESSAGE);
            }
        });

        frame.setVisible(true);
    }

    private static void updateRemoveBookDropdown(JComboBox<Book> bookBox, String category) {
        bookBox.removeAllItems();
        List<Book> books = getBooksList();
        for (Book b : books) {
            if (category.equals("All") || b.category.equalsIgnoreCase(category)) {
                bookBox.addItem(b);
            }
        }
    }

    // 6. Student Dashboard
    public static JFrame openStudentDashboard(String username, String studentName) {
        JFrame frame = new JFrame("Student Portal - " + studentName);
        frame.setSize(650, 530);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(null);

        JLabel welcomeLbl = new JLabel("Welcome, " + studentName + " (" + username + ")");
        welcomeLbl.setBounds(20, 15, 350, 20);
        frame.add(welcomeLbl);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBounds(515, 12, 100, 25);
        frame.add(logoutBtn);
        logoutBtn.addActionListener(e -> { frame.dispose(); showRoleSelection(); });

        JButton issueNavBtn = new JButton("Issue Book");
        issueNavBtn.setBounds(20, 50, 180, 35);
        frame.add(issueNavBtn);

        JButton returnNavBtn = new JButton("Return Book");
        returnNavBtn.setBounds(215, 50, 180, 35);
        frame.add(returnNavBtn);

        JButton fineNavBtn = new JButton("Fine Status");
        fineNavBtn.setBounds(410, 50, 195, 35);
        frame.add(fineNavBtn);

        JPanel contentPanel = new JPanel();
        contentPanel.setBounds(20, 100, 585, 375);
        contentPanel.setLayout(null);
        frame.add(contentPanel);

        loadIssueBookView(username, contentPanel);

        issueNavBtn.addActionListener(e -> loadIssueBookView(username, contentPanel));
        returnNavBtn.addActionListener(e -> loadReturnBookView(username, contentPanel));
        fineNavBtn.addActionListener(e -> loadFinePaymentView(username, studentName, contentPanel));

        frame.setVisible(true);
        return frame;
    }

    // --- Student Sub-Views ---

    private static void loadIssueBookView(String username, JPanel panel) {
        panel.removeAll();

        JLabel catLbl = new JLabel("Filter by Category:");
        catLbl.setBounds(10, 10, 130, 20);
        panel.add(catLbl);

        List<String> categories = getCategoriesList();
        categories.add(0, "All");
        JComboBox<String> categoryBox = new JComboBox<>(categories.toArray(new String[0]));
        categoryBox.setBounds(140, 7, 160, 25);
        panel.add(categoryBox);

        JLabel idSearchLbl = new JLabel("Or Enter ID:");
        idSearchLbl.setBounds(315, 10, 80, 20);
        panel.add(idSearchLbl);

        JTextField idSearchField = new JTextField();
        idSearchField.setBounds(395, 7, 105, 25);
        panel.add(idSearchField);

        JButton searchIdBtn = new JButton("Go");
        searchIdBtn.setBounds(510, 7, 65, 25);
        panel.add(searchIdBtn);

        JLabel selectBookLbl = new JLabel("Available Books:");
        selectBookLbl.setBounds(10, 42, 150, 20);
        panel.add(selectBookLbl);

        JComboBox<Book> bookList = new JComboBox<>();
        bookList.setBounds(10, 67, 450, 30);
        panel.add(bookList);

        JButton issueBtn = new JButton("Issue Book");
        issueBtn.setBounds(470, 67, 105, 30);
        panel.add(issueBtn);

        updateBookDropdown(bookList, "All");

        categoryBox.addActionListener(e -> {
            String selectedCat = (String) categoryBox.getSelectedItem();
            if (selectedCat != null) {
                updateBookDropdown(bookList, selectedCat);
            }
        });

        searchIdBtn.addActionListener(e -> {
            String targetId = idSearchField.getText().trim();
            if (targetId.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Please enter a valid Book ID.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            List<Book> allBooks = getBooksList();
            boolean found = false;
            for (Book b : allBooks) {
                if (b.id.equalsIgnoreCase(targetId)) {
                    bookList.setSelectedItem(b);
                    found = true;
                    break;
                }
            }
            if (!found) {
                JOptionPane.showMessageDialog(panel, "No book found with ID: " + targetId, "Not Found", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        JLabel currentLbl = new JLabel("Your Currently Issued Books:");
        currentLbl.setBounds(10, 110, 200, 20);
        panel.add(currentLbl);

        JTable issuedTable = createStyledTable("Book Name & ID", "Issue Date", "Return Date");
        JScrollPane scroll = tableScroll(issuedTable);
        scroll.setBounds(10, 135, 565, 215);
        panel.add(scroll);

        loadUserIssuedBooks(username, issuedTable);

        issueBtn.addActionListener(e -> {
            Book selectedBook = (Book) bookList.getSelectedItem();
            if (selectedBook == null) {
                JOptionPane.showMessageDialog(panel, "No book selected.");
                return;
            }
            LocalDate today = LocalDate.now();
            LocalDate returnDate = today.plusDays(14);
            
            try (FileWriter fw = new FileWriter(ISSUED_BOOKS_FILE, true);
                 BufferedWriter bw = new BufferedWriter(fw)) {
                bw.write(String.join("|", username, selectedBook.title + " (" + selectedBook.id + ")", today.toString(), returnDate.toString()));
                bw.newLine();
                
                JOptionPane.showMessageDialog(panel, "Book Issued Successfully!\nDue Date: " + returnDate, "Success", JOptionPane.INFORMATION_MESSAGE);
                loadUserIssuedBooks(username, issuedTable);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(panel, "Error saving issue record.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.revalidate();
        panel.repaint();
    }

    private static void updateBookDropdown(JComboBox<Book> bookList, String category) {
        bookList.removeAllItems();
        List<Book> books = getBooksList();
        for (Book b : books) {
            if (category.equals("All") || b.category.equalsIgnoreCase(category)) {
                bookList.addItem(b);
            }
        }
    }

    private static void loadReturnBookView(String username, JPanel panel) {
        panel.removeAll();

        JLabel returnLbl = new JLabel("Select Book to Return:");
        returnLbl.setBounds(10, 10, 200, 20);
        panel.add(returnLbl);

        JComboBox<String> issuedBooksBox = new JComboBox<>();
        issuedBooksBox.setBounds(10, 35, 300, 30);
        panel.add(issuedBooksBox);

        JButton returnBtn = new JButton("Return Book");
        returnBtn.setBounds(325, 35, 140, 30);
        panel.add(returnBtn);

        DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) issuedBooksBox.getModel();
        try (Scanner scanner = new Scanner(new File(ISSUED_BOOKS_FILE))) {
            while (scanner.hasNextLine()) {
                String[] data = scanner.nextLine().split("\\|");
                if (data.length >= 4 && data[0].equals(username)) {
                    model.addElement(data[1] + " (Due: " + data[3] + ")");
                }
            }
        } catch (FileNotFoundException ignored) {}

        JTextArea infoArea = new JTextArea("Late return fine policy: Rs. 10 per overdue day.");
        infoArea.setEditable(false);
        infoArea.setBounds(10, 80, 565, 270);
        panel.add(infoArea);

        returnBtn.addActionListener(e -> {
            String selectedItem = (String) issuedBooksBox.getSelectedItem();
            if (selectedItem == null) {
                JOptionPane.showMessageDialog(panel, "No books available to return.");
                return;
            }

            String bookIdentifier = selectedItem.substring(0, selectedItem.indexOf(" (Due:"));
            File inputFile = new File(ISSUED_BOOKS_FILE);
            File tempFile = new File("temp_issued_books.txt");

            boolean returned = false;
            long fineToPay = 0;

            try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
                 BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {
                
                LocalDate today = LocalDate.now();
                String currentLine;

                while ((currentLine = reader.readLine()) != null) {
                    String[] data = currentLine.split("\\|");
                    if (data.length >= 4 && data[0].equals(username) && data[1].equals(bookIdentifier)) {
                        LocalDate dueDate = LocalDate.parse(data[3]);
                        if (today.isAfter(dueDate)) {
                            long daysLate = ChronoUnit.DAYS.between(dueDate, today);
                            fineToPay = daysLate * 10;
                        }
                        returned = true;
                        continue; 
                    }
                    writer.write(currentLine + System.lineSeparator());
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(panel, "Error processing book return.");
                return;
            }

            if (returned) {
                if (inputFile.delete()) {
                    tempFile.renameTo(inputFile);
                }
                String msg = "Book Returned Successfully!";
                if (fineToPay > 0) {
                    msg += "\nOverdue Fine Applied: Rs. " + fineToPay;
                } else {
                    msg += "\nReturned on time. No fine.";
                }
                JOptionPane.showMessageDialog(panel, msg, "Return Complete", JOptionPane.INFORMATION_MESSAGE);
                loadReturnBookView(username, panel);
            }
        });

        panel.revalidate();
        panel.repaint();
    }


    private static void loadFinePaymentView(String username, String studentName, JPanel panel) {
        panel.removeAll();
        panel.setLayout(null);

        JLabel fineTitleLbl = new JLabel("PENDING FINES SUMMARY");
        fineTitleLbl.setFont(new Font("SansSerif", Font.BOLD, 16));
        fineTitleLbl.setBounds(10, 10, 300, 25);
        panel.add(fineTitleLbl);

        JTable fineTable = createStyledTable("Book Name / ID", "Due Date", "Status", "Fine");
        long totalFine = calculateTotalFine(username, fineTable);
        JScrollPane fineScroll = tableScroll(fineTable);
        fineScroll.setBounds(10, 45, 565, 230);
        panel.add(fineScroll);

        JButton payBtn = new JButton("Pay Total Fine (Rs. " + totalFine + ")");
        payBtn.addActionListener(e -> {
            if (totalFine <= 0) {
                JOptionPane.showMessageDialog(panel, "You have no pending fines to clear!",
                        "Fine Payment", JOptionPane.INFORMATION_MESSAGE);
            } else {
                try (BufferedWriter bw = new BufferedWriter(new FileWriter(PAYMENTS_FILE, true))) {
                    String timestamp = LocalDate.now().toString();
                    bw.write(String.join("|", timestamp, username, studentName,
                            String.valueOf(totalFine), "Cleared"));
                    bw.newLine();
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(panel, "Unable to save payment record.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                JOptionPane.showMessageDialog(panel, "Payment of Rs. " + totalFine
                        + " processed successfully!\nAll fines cleared and logged.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                loadFinePaymentView(username, studentName, panel);
            }
        });
        payBtn.setBounds(185, 300, 220, 35);
        panel.add(payBtn);
        panel.revalidate();
        panel.repaint();
    }



    private static long calculateTotalFine(String username, JTable table) {
        long totalFine = 0;
        LocalDate today = LocalDate.now();
        try (Scanner scanner = new Scanner(new File(ISSUED_BOOKS_FILE))) {
            while (scanner.hasNextLine()) {
                String[] data = scanner.nextLine().split("\\|");
                if (data.length >= 4 && data[0].equals(username)) {
                    LocalDate dueDate = LocalDate.parse(data[3]);
                    long fine = 0;
                    String status = "On Time";
                    if (today.isAfter(dueDate)) {
                        long daysLate = ChronoUnit.DAYS.between(dueDate, today);
                        fine = daysLate * 10;
                        status = "Overdue (" + daysLate + " days)";
                        totalFine += fine;
                    }
                    addTableRow(table, data[1], data[3], status, "Rs. " + fine);
                }
            }
        } catch (FileNotFoundException ignored) {}
        return totalFine;
    }



    private static void loadUserIssuedBooks(String username, JTable table) {
        javax.swing.table.DefaultTableModel model =
                (javax.swing.table.DefaultTableModel) table.getModel();
        model.setRowCount(0);
        try (Scanner scanner = new Scanner(new File(ISSUED_BOOKS_FILE))) {
            while (scanner.hasNextLine()) {
                String[] data = scanner.nextLine().split("\\|");
                if (data.length >= 4 && data[0].equals(username)) {
                    addTableRow(table, data[1], data[2], data[3]);
                }
            }
        } catch (FileNotFoundException ignored) {}
    }

}