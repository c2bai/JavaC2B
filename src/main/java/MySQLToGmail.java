
import java.sql.*;
import java.util.Properties;

import jakarta.mail.*;
import jakarta.mail.internet.*;

public class MySQLToGmail {

    public static void main(String[] args) {

        // MySQL connection
        String dbUrl = "jdbc:mysql://localhost:3306/c2bai";
        String dbUser = "root";
        String dbPassword = "admin";

        // Gmail configuration
        String senderEmail = "yourname@gmail.com";
        String senderPassword = System.getenv("GMAIL_APP_PASSWORD");
        String receiverEmail = "recipient@gmail.com";

        // SQL Query
        String sql = "SELECT * FROM test";

        try {
            // Connect to MySQL
            try (Connection con = DriverManager.getConnection(
                    dbUrl, dbUser, dbPassword);
                 Statement stmt = con.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                // Generate HTML output
                StringBuilder html = new StringBuilder();

                html.append("<h2>MySQL Query Report</h2>");
                html.append("<table border='1' cellpadding='8'>");

                ResultSetMetaData meta = rs.getMetaData();
                int columns = meta.getColumnCount();

                // Column headings
                html.append("<tr>");

                for (int i = 1; i <= columns; i++) {
                    html.append("<th>")
                        .append(escape(meta.getColumnLabel(i)))
                        .append("</th>");
                }

                html.append("</tr>");

                // Query output
                int rowCount = 0;

                while (rs.next()) {
                    html.append("<tr>");

                    for (int i = 1; i <= columns; i++) {
                        html.append("<td>")
                            .append(escape(rs.getString(i)))
                            .append("</td>");
                    }

                    html.append("</tr>");
                    rowCount++;
                }

                html.append("</table>");
                html.append("<p>Total Records: ")
                    .append(rowCount)
                    .append("</p>");

                // Send Gmail
                sendEmail("c2baichatbot@gmail.com", "Wisor@1980","c2baichatbot@gmail.com", html.toString());

                System.out.println("Gmail sent successfully!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Escape HTML special characters
    private static String escape(String value) {
        if (value == null) return "";

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;");
    }

    // Gmail sending method
    public static void sendEmail(
            String sender,
            String password,
            String receiver,
            String html) throws Exception {

        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                "GMAIL_APP_PASSWORD environment variable is missing"
            );
        }

        Properties props = new Properties();

        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(
            props,
            new Authenticator() {
                protected PasswordAuthentication
                getPasswordAuthentication() {
                    return new PasswordAuthentication(
                        sender, password
                    );
                }
            }
        );

        Message message = new MimeMessage(session);

        message.setFrom(new InternetAddress(sender));

        message.setRecipients(
            Message.RecipientType.TO,
            InternetAddress.parse(receiver)
        );

        message.setSubject("MySQL Query Output Report");

        message.setContent(html, "text/html; charset=UTF-8");

        Transport.send(message);
    }
}
