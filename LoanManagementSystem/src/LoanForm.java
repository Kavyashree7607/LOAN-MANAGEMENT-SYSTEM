import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoanForm extends Frame implements ActionListener {
    Label l1, l2, l3, l4;
    TextField t1, t2, t3, t4;
    Button bSubmit, bExit, bView;
    Connection con;

    public LoanForm() {
        super("Loan Management System");

        // Overall frame styling
        setLayout(new BorderLayout());
        Color bg = new Color(245, 248, 250); // light neutral background
        Color panelBg = new Color(255, 255, 255); // white panels
        Color accent = new Color(30, 130, 230); // blue accent for buttons and header
        setBackground(bg);

        // Header
        Panel header = new Panel(new FlowLayout(FlowLayout.LEFT));
        header.setBackground(accent);
        Label title = new Label("Loan Management System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
    header.setPreferredSize(new Dimension(0, 50));
    // small left spacer (AWT alternative to Swing Box)
    Panel leftSpacer = new Panel();
    leftSpacer.setPreferredSize(new Dimension(10, 0));
    header.add(leftSpacer);
    header.add(title);

        // Form panel with GridBagLayout for precise alignment and spacing
        Panel formPanel = new Panel(new GridBagLayout());
        formPanel.setBackground(panelBg);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Labels and fields
        l1 = new Label("Customer Name:");
        l2 = new Label("Loan Amount:");
        l3 = new Label("Interest Rate (%):");
        l4 = new Label("Loan Term (Years):");

        Font labelFont = new Font("SansSerif", Font.PLAIN, 14);
        Font fieldFont = new Font("SansSerif", Font.PLAIN, 14);
        l1.setFont(labelFont); l2.setFont(labelFont); l3.setFont(labelFont); l4.setFont(labelFont);

        t1 = new TextField(20);
        t2 = new TextField(20);
        t3 = new TextField(20);
        t4 = new TextField(20);
        t1.setFont(fieldFont); t2.setFont(fieldFont); t3.setFont(fieldFont); t4.setFont(fieldFont);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.25;
        formPanel.add(l1, gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.75;
        formPanel.add(t1, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.25;
        formPanel.add(l2, gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.75;
        formPanel.add(t2, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.25;
        formPanel.add(l3, gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.75;
        formPanel.add(t3, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.25;
        formPanel.add(l4, gbc);
        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 0.75;
        formPanel.add(t4, gbc);

        // Button panel
        Panel buttonPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 16, 12));
        buttonPanel.setBackground(panelBg);
        bSubmit = new Button("Submit");
        bView = new Button("View All Loans");
        bExit = new Button("Exit");

        // Button styling helper
        styleButton(bSubmit, accent, Color.WHITE, new Font("SansSerif", Font.BOLD, 13));
        styleButton(bView, new Color(60, 180, 75), Color.WHITE, new Font("SansSerif", Font.BOLD, 13));
        styleButton(bExit, new Color(220, 75, 75), Color.WHITE, new Font("SansSerif", Font.BOLD, 13));

        buttonPanel.add(bSubmit);
        buttonPanel.add(bView);
        buttonPanel.add(bExit);

        // Container panel to create padding around formPanel
        Panel container = new Panel(new BorderLayout());
        container.setBackground(bg);
        Panel inner = new Panel(new BorderLayout());
        inner.setBackground(panelBg);
        inner.setPreferredSize(new Dimension(520, 220));
        inner.add(formPanel, BorderLayout.CENTER);
        inner.add(buttonPanel, BorderLayout.SOUTH);
        container.add(inner, BorderLayout.CENTER);

        // Add to frame
        add(header, BorderLayout.NORTH);
        add(container, BorderLayout.CENTER);

        // Actions
        bSubmit.addActionListener(this);
        bView.addActionListener(e -> new LoanTable());
        bExit.addActionListener(e -> System.exit(0));

        // Window close behaviour
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                System.exit(0);
            }
        });

        con = DatabaseConnection.getConnection();

        // Finalize
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // Small helper to style AWT buttons and add hover behavior
    private void styleButton(Button b, Color bg, Color fg, Font f) {
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(f);
        // Make AWT button size a bit larger
        b.setPreferredSize(new Dimension(140, 34));
        // Hover effect
        b.addMouseListener(new MouseAdapter() {
            Color original = b.getBackground();
            public void mouseEntered(MouseEvent me) {
                b.setBackground(original.darker());
            }
            public void mouseExited(MouseEvent me) {
                b.setBackground(original);
            }
        });
    }

    public void actionPerformed(ActionEvent e) {
        // Only handle submit here; other buttons use lambdas above
        try {
            String name = t1.getText().trim();
            if (name.isEmpty()) {
                System.out.println("Please enter a customer name.");
                return;
            }
            double amount = Double.parseDouble(t2.getText().trim());
            double rate = Double.parseDouble(t3.getText().trim());
            int term = Integer.parseInt(t4.getText().trim());
            double total = amount + (amount * rate * term / 100);

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO loans(customer_name, loan_amount, interest_rate, loan_term, total_payable) VALUES(?,?,?,?,?)"
            );
            ps.setString(1, name);
            ps.setDouble(2, amount);
            ps.setDouble(3, rate);
            ps.setInt(4, term);
            ps.setDouble(5, total);
            ps.executeUpdate();

            System.out.println("Loan details inserted successfully.");
            t1.setText(""); t2.setText(""); t3.setText(""); t4.setText("");
        } catch (NumberFormatException nfe) {
            System.out.println("Please enter valid numeric values for amount, rate and term.");
        } catch (Exception ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new LoanForm();
    }
}
