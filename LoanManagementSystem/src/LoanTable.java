import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoanTable extends Frame {
    public LoanTable() {
        super("All Loan Records");
        setLayout(new BorderLayout());
        // Make window larger for comfortable viewing
        setSize(900, 600);

        Panel container = new Panel(new BorderLayout());
        container.setBackground(new Color(250, 250, 250));

        try {
            Connection con = DatabaseConnection.getConnection();
            Statement stmt = con.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            ResultSet rs = stmt.executeQuery("SELECT * FROM loans");

            // Get metadata for column names
            ResultSetMetaData rsmd = rs.getMetaData();
            int columns = rsmd.getColumnCount();
            String[] colNames = new String[columns];
            for (int i = 0; i < columns; i++) {
                colNames[i] = rsmd.getColumnLabel(i + 1);
            }

            // Get row count
            rs.last();
            int rows = rs.getRow();
            rs.beforeFirst();

            if (rows == 0) {
                Label empty = new Label("No loan records found.", Label.CENTER);
                empty.setFont(new Font("SansSerif", Font.PLAIN, 16));
                container.add(empty, BorderLayout.CENTER);
            } else {
                Panel table = new Panel();
                table.setLayout(new GridLayout(rows + 1, columns, 2, 2));
                table.setBackground(Color.WHITE);

                // Column headers
                for (String col : colNames) {
                    Label hl = new Label(col, Label.CENTER);
                    hl.setBackground(new Color(230, 230, 230));
                    hl.setFont(new Font("SansSerif", Font.BOLD, 12));
                    table.add(hl);
                }

                // Data rows
                int r = 0;
                while (rs.next()) {
                    Color rowBg = (r % 2 == 0) ? new Color(250, 250, 250) : Color.WHITE;
                    for (int c = 0; c < columns; c++) {
                        String val = rs.getString(c + 1);
                        if (val == null) val = "";
                        Label cell = new Label(val, Label.CENTER);
                        cell.setBackground(rowBg);
                        cell.setFont(new Font("SansSerif", Font.PLAIN, 12));
                        table.add(cell);
                    }
                    r++;
                }

                ScrollPane sp = new ScrollPane(ScrollPane.SCROLLBARS_AS_NEEDED);
                sp.add(table);
                container.add(sp, BorderLayout.CENTER);
            }

            con.close();
        } catch (Exception e) {
            Label err = new Label("Error loading table: " + e.getMessage(), Label.CENTER);
            err.setForeground(Color.RED);
            container.add(err, BorderLayout.CENTER);
            System.out.println("Error loading table: " + e);
        }

        add(container, BorderLayout.CENTER);

        // Window close behaviour
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
            }
        });

        // Center on screen and show
        setLocationRelativeTo(null);
        setVisible(true);
    }
}
