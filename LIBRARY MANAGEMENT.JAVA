import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LibraryGUI extends JFrame implements ActionListener {

    JTextField titleField, authorField, bookIdField;
    JButton addBtn, viewBtn, issueBtn, returnBtn;
    JTextArea output;
    Connection con;

    LibraryGUI() {
        super("Library Management System");
        con = DBConnection.getConnection();

        // UI Components
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new GridLayout(3, 2, 5, 5));
        top.add(new JLabel("Book Title:"));
        titleField = new JTextField();
        top.add(titleField);
        top.add(new JLabel("Author:"));
        authorField = new JTextField();
        top.add(authorField);
        top.add(new JLabel("Book ID (for Issue/Return):"));
        bookIdField = new JTextField();
        top.add(bookIdField);
        add(top, BorderLayout.NORTH);

        JPanel middle = new JPanel(new FlowLayout());
        addBtn = new JButton("Add Book");
        viewBtn = new JButton("View Books");
        issueBtn = new JButton("Issue Book");
        returnBtn = new JButton("Return Book");
        middle.add(addBtn);
        middle.add(viewBtn);
        middle.add(issueBtn);
        middle.add(returnBtn);
        add(middle, BorderLayout.CENTER);

        output = new JTextArea(10, 40);
        output.setEditable(false);
        add(new JScrollPane(output), BorderLayout.SOUTH);

        addBtn.addActionListener(this);
        viewBtn.addActionListener(this);
        issueBtn.addActionListener(this);
        returnBtn.addActionListener(this);

        setSize(550, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == addBtn) {
                String title = titleField.getText();
                String author = authorField.getText();
                PreparedStatement ps = con.prepareStatement("INSERT INTO books (title, author) VALUES (?,?)");
                ps.setString(1, title);
                ps.setString(2, author);
                ps.executeUpdate();
                output.setText(" Book Added Successfully!\n");
            }

            else if (e.getSource() == viewBtn) {
                output.setText("");
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT * FROM books");
                output.append("Book_ID | Title | Author | Available\n");
                output.append("-----------------------------------------\n");
                while (rs.next()) {
                    output.append(rs.getInt(1) + " | " + rs.getString(2) + " | " + rs.getString(3)
                            + " | " + (rs.getBoolean(4) ? "Yes" : "No") + "\n");
                }
            }

            else if (e.getSource() == issueBtn) {
                int id = Integer.parseInt(bookIdField.getText());
                PreparedStatement ps = con.prepareStatement("UPDATE books SET available=FALSE WHERE book_id=? AND available=TRUE");
                ps.setInt(1, id);
                int res = ps.executeUpdate();
                if (res > 0) output.setText(" Book Issued Successfully!");
                else output.setText(" Book Not Available or Invalid ID.");
            }

            else if (e.getSource() == returnBtn) {
                int id = Integer.parseInt(bookIdField.getText());
                PreparedStatement ps = con.prepareStatement("UPDATE books SET available=TRUE WHERE book_id=?");
                ps.setInt(1, id);
                int res = ps.executeUpdate();
                if (res > 0) output.setText("Book Returned Successfully!");
                else output.setText(" Invalid Book ID.");
            }
        } catch (Exception ex) {
            output.setText(" Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new LibraryGUI();
    }
}
