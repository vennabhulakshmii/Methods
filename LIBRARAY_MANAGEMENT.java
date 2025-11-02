// Main.java
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

class User {
    String username;
    String password;
    Map<Book, Date> borrowedBooks = new HashMap<>();

    User(String username, String password) {
        this.username = username;
        this.password = password;
    }
}

class Book {
    int id;
    String title;
    String author;
    boolean available;

    Book(int id, String title, String author, boolean available) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.available = available;
    }
}

 class Main {
    private static java.util.List<User> users = new ArrayList<>();
    private static java.util.List<Book> books = new ArrayList<>();
    private static User loggedInUser = null;

    public static void main(String[] args) {
        users.add(new User("admin", "admin123"));
        books.add(new Book(1, "Java Programming", "James Gosling", true));
        books.add(new Book(2, "Python Basics", "Guido van Rossum", true));
        books.add(new Book(3, "Data Structures", "Robert Lafore", false));

        SwingUtilities.invokeLater(Main::showLoginScreen);
    }

    private static void showLoginScreen() {
        final JFrame frame = new JFrame("Library Login");
        frame.setSize(360, 200);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(4, 2, 5, 5));

        JLabel lblUser = new JLabel("Username:");
        final JTextField txtUser = new JTextField();
        JLabel lblPass = new JLabel("Password:");
        final JPasswordField txtPass = new JPasswordField();

        JButton btnLogin = new JButton("Login");
        JButton btnRegister = new JButton("Register");

        frame.add(lblUser); frame.add(txtUser);
        frame.add(lblPass); frame.add(txtPass);
        frame.add(btnLogin); frame.add(btnRegister);

        btnLogin.addActionListener(e -> {
            String username = txtUser.getText().trim();
            String password = new String(txtPass.getPassword());
            for (User u : users) {
                if (u.username.equals(username) && u.password.equals(password)) {
                    loggedInUser = u;
                    JOptionPane.showMessageDialog(frame, "Login Successful!");
                    frame.dispose();
                    showUserMenu();
                    return;
                }
            }
            JOptionPane.showMessageDialog(frame, "Invalid username or password!");
        });

        btnRegister.addActionListener(e -> {
            frame.dispose();
            showRegisterScreen();
        });

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void showRegisterScreen() {
        final JFrame frame = new JFrame("Register");
        frame.setSize(360, 200);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(4, 2, 5, 5));

        JLabel lblUser = new JLabel("New Username:");
        final JTextField txtUser = new JTextField();
        JLabel lblPass = new JLabel("Password:");
        final JPasswordField txtPass = new JPasswordField();

        JButton btnRegister = new JButton("Register");
        JButton btnBack = new JButton("Back to Login");

        frame.add(lblUser); frame.add(txtUser);
        frame.add(lblPass); frame.add(txtPass);
        frame.add(btnRegister); frame.add(btnBack);

        btnRegister.addActionListener(e -> {
            String username = txtUser.getText().trim();
            String password = new String(txtPass.getPassword());
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please enter username and password.");
                return;
            }
            for (User u : users) {
                if (u.username.equals(username)) {
                    JOptionPane.showMessageDialog(frame, "User already exists!");
                    return;
                }
            }
            users.add(new User(username, password));
            JOptionPane.showMessageDialog(frame, "Registration successful! Please login.");
            frame.dispose();
            showLoginScreen();
        });

        btnBack.addActionListener(e -> {
            frame.dispose();
            showLoginScreen();
        });

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void showUserMenu() {
        final JFrame frame = new JFrame("Library Menu - User: " + loggedInUser.username);
        frame.setSize(400, 320);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(6, 1, 8, 8));

        JButton btnSearch = new JButton("Search Book");
        JButton btnView = new JButton("View All Books");
        JButton btnBorrow = new JButton("Borrow Book");
        JButton btnReturn = new JButton("Return Book");
        JButton btnLogout = new JButton("Logout");

        frame.add(btnSearch);
        frame.add(btnView);
        frame.add(btnBorrow);
        frame.add(btnReturn);

        if (loggedInUser.username.equals("admin")) {
            JButton btnAdmin = new JButton("Admin Panel");
            frame.add(btnAdmin);
            btnAdmin.addActionListener(e -> showAdminPanel());
        }

        frame.add(btnLogout);

        btnSearch.addActionListener(e -> searchBook());
        btnView.addActionListener(e -> viewBooks());
        btnBorrow.addActionListener(e -> borrowBook());
        btnReturn.addActionListener(e -> returnBook());
        btnLogout.addActionListener(e -> {
            loggedInUser = null;
            JOptionPane.showMessageDialog(frame, "Logged out!");
            frame.dispose();
            showLoginScreen();
        });

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void searchBook() {
        String title = JOptionPane.showInputDialog(null, "Enter book title to search:");
        if (title == null || title.trim().isEmpty()) return;

        StringBuilder result = new StringBuilder();
        for (Book b : books) {
            if (b.title.toLowerCase().contains(title.toLowerCase())) {
                result.append(b.id).append(" | ")
                      .append(b.title).append(" | ")
                      .append(b.author).append(" | Available: ")
                      .append(b.available ? "Yes" : "No")
                      .append("\n");
            }
        }

        if (result.length() == 0) {
            JOptionPane.showMessageDialog(null, "Book not found!");
        } else {
            JOptionPane.showMessageDialog(null, result.toString());
        }
    }

    private static void viewBooks() {
        final JFrame frame = new JFrame("Book List");
        frame.setSize(520, 300);

        String[] columns = {"ID", "Title", "Author", "Available"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Book b : books) {
            model.addRow(new Object[]{b.id, b.title, b.author, b.available ? "Yes" : "No"});
        }

        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        frame.add(scrollPane);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void borrowBook() {
        String input = JOptionPane.showInputDialog("Enter Book ID to borrow:");
        if (input == null) return;
        try {
            int bookId = Integer.parseInt(input);
            for (Book b : books) {
                if (b.id == bookId) {
                    if (!b.available) {
                        JOptionPane.showMessageDialog(null, "Book already borrowed!");
                        return;
                    }
                    b.available = false;
                    loggedInUser.borrowedBooks.put(b, new Date());
                    JOptionPane.showMessageDialog(null, "Book borrowed successfully!");
                    return;
                }
            }
            JOptionPane.showMessageDialog(null, "Book not found!");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid book ID!");
        }
    }

    private static void returnBook() {
        if (loggedInUser.borrowedBooks.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No borrowed books!");
            return;
        }

        StringBuilder list = new StringBuilder("Your borrowed books:\n");
        for (Book b : loggedInUser.borrowedBooks.keySet()) {
            list.append(b.id).append(" - ").append(b.title).append("\n");
        }

        String input = JOptionPane.showInputDialog(list.toString() + "\nEnter Book ID to return:");
        if (input == null) return;

        try {
            int bookId = Integer.parseInt(input);
            for (Book b : new ArrayList<>(loggedInUser.borrowedBooks.keySet())) {
                if (b.id == bookId) {
                    Date borrowDate = loggedInUser.borrowedBooks.get(b);
                    long days = (new Date().getTime() - borrowDate.getTime()) / (1000 * 60 * 60 * 24);
                    int fine = (days > 7) ? (int) ((days - 7) * 10) : 0;

                    b.available = true;
                    loggedInUser.borrowedBooks.remove(b);

                    JOptionPane.showMessageDialog(null, "Book returned! Fine: ₹" + fine);
                    return;
                }
            }
            JOptionPane.showMessageDialog(null, "Book ID not found in your borrowed list!");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid book ID!");
        }
    }

    private static void showAdminPanel() {
        final JFrame frame = new JFrame("Admin Panel - " + loggedInUser.username);
        frame.setSize(400, 250);
        frame.setLayout(new GridLayout(3, 1, 8, 8));

        JButton btnAdd = new JButton("Add Book");
        JButton btnRemove = new JButton("Remove Book");
        JButton btnBack = new JButton("Back to Menu");

        frame.add(btnAdd);
        frame.add(btnRemove);
        frame.add(btnBack);

        btnAdd.addActionListener(e -> addBook());
        btnRemove.addActionListener(e -> removeBook());
        btnBack.addActionListener(e -> {
            frame.dispose();
            showUserMenu();
        });

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void addBook() {
        String idStr = JOptionPane.showInputDialog("Enter Book ID:");
        String title = JOptionPane.showInputDialog("Enter Book Title:");
        String author = JOptionPane.showInputDialog("Enter Author Name:");

        try {
            int id = Integer.parseInt(idStr);
            for (Book b : books) {
                if (b.id == id) {
                    JOptionPane.showMessageDialog(null, "Book ID already exists!");
                    return;
                }
            }
            books.add(new Book(id, title, author, true));
            JOptionPane.showMessageDialog(null, "Book added successfully!");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid ID!");
        }
    }

    private static void removeBook() {
        String idStr = JOptionPane.showInputDialog("Enter Book ID to remove:");
        try {
            int id = Integer.parseInt(idStr);
            Iterator<Book> iterator = books.iterator();
            while (iterator.hasNext()) {
                Book b = iterator.next();
                if (b.id == id) {
                    iterator.remove();
                    JOptionPane.showMessageDialog(null, "Book removed successfully!");
                    return;
                }
            }
            JOptionPane.showMessageDialog(null, "Book not found!");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid ID!");
        }
    }
}