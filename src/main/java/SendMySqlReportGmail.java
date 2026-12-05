import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Properties;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

public class SendMySqlReportGmail {

    public static void main(String[] args) {
        // 1. MySQL Database Configuration
        String dbUrl = "jdbc:mysql://gondola.proxy.rlwy.net:55863/railway?useSSL=false&serverTimezone=UTC";
        String dbUser = "telcal";
        String dbPass = "KEXGZmGFxBBtnAJRMZXXCHOQMRsC";
        String storedProcedureCall = "{CALL GetDailyReport()}";

        // 2. Gmail SMTP Configuration
        final String gmailUser = "c2baichatbot@gmail.com";
        final String gmailAppPassword = "cumqptbpemcqdygt"; // 16 lowercase letters, no spaces
        String recipientEmail = "c2baichatbot.in@gmail.com";
        String emailSubject = "Query Output";

        try {
            String htmlTable = getProcedureResultHtml(dbUrl, dbUser, dbPass, storedProcedureCall);
            sendEmailViaGmailSmtp(gmailUser, gmailAppPassword, recipientEmail, emailSubject, htmlTable);
            System.out.println("Success: Email sent via Gmail SMTP.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String getProcedureResultHtml(String url, String user, String pass, String procCall) throws SQLException {
        StringBuilder html = new StringBuilder();
        html.append("<html><body>");
        html.append("<h3>MySQL Report Output</h3>");
        html.append("<table border='1' cellpadding='8' cellspacing='0' style='border-collapse: collapse; font-family: Arial, sans-serif;'>");

        try (Connection conn = DriverManager.getConnection(url, user, pass);
             CallableStatement stmt = conn.prepareCall(procCall);
             ResultSet rs = stmt.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();

            html.append("<tr style='background-color: #f4f4f4;'>");
            for (int i = 1; i <= colCount; i++) {
                html.append("<th>").append(meta.getColumnLabel(i)).append("</th>");
            }
            html.append("</tr>");

            boolean hasRows = false;
            while (rs.next()) {
                hasRows = true;
                html.append("<tr>");
                for (int i = 1; i <= colCount; i++) {
                    String value = rs.getString(i);
                    html.append("<td>").append(value != null ? value : "").append("</td>");
                }
                html.append("</tr>");
            }

            if (!hasRows) {
                return "<p>Query executed successfully, but returned 0 rows.</p>";
            }
        }

        html.append("</table></body></html>");
        return html.toString();
    }

    private static void sendEmailViaGmailSmtp(String username, String appPassword, String toEmail, String subject, String htmlContent)
            throws MessagingException {

        Properties props = new Properties();



props.put("mail.smtp.host", "smtp.gmail.com");
props.put("mail.smtp.port", "587");
props.put("mail.smtp.auth", "true");
props.put("mail.smtp.starttls.enable", "true");
props.put("mail.smtp.connectiontimeout", "15000");
props.put("mail.smtp.timeout", "15000");
props.put("mail.smtp.writetimeout", "15000");



        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, appPassword);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(username));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
        message.setSubject(subject);
        message.setContent(htmlContent, "text/html; charset=utf-8");

        Transport.send(message);
    }
}
