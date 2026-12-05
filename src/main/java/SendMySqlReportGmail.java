
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

import com.resend.Resend;
import com.resend.core.exception.ResendException;
import com.resend.services.emails.model.CreateEmailOptions;
import com.resend.services.emails.model.CreateEmailResponse;

public class SendMySqlReportGmail {

    public static void main(String[] args) {

        // 1. MySQL Configuration
         String dbUrl = "jdbc:mysql://gondola.proxy.rlwy.net:55863/railway?useSSL=false&serverTimezone=UTC";
        String dbUser = "telcal";
        String dbPass = "KEXGZmGFxBBtnAJRMZXXCHOQMRsC";
        

        String storedProcedureCall = "{CALL GetDailyReport()}";





        // 2. Resend Configuration

String resendApiKey = System.getenv("RESEND_API_KEY");

if (resendApiKey == null || resendApiKey.isEmpty()) {
    throw new IllegalStateException("RESEND_API_KEY is missing");
}

Resend resend = new Resend(resendApiKey);

               String fromEmail = "onboarding@resend.dev";

        String recipientEmail = "c2baichatbot@gmail.com";
        String emailSubject = "Query Output";

        try {

            // Get MySQL Stored Procedure Result
            String htmlTable = getProcedureResultHtml(
                    dbUrl,
                    dbUser,
                    dbPass,
                    storedProcedureCall
            );

            // Send Email Using Resend
            sendEmailViaResend(
                    resendApiKey,
                    fromEmail,
                    recipientEmail,
                    emailSubject,
                    htmlTable
            );

            System.out.println("Success: Email sent using Resend API.");

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Read required environment variables
    private static String getRequiredEnv(String name) {

        String value = System.getenv(name);

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException(
                    "Missing environment variable: " + name
            );
        }

        return value;
    }

    // 3. Execute MySQL Stored Procedure
    private static String getProcedureResultHtml(
            String url,
            String user,
            String pass,
            String procCall
    ) throws SQLException {

        StringBuilder html = new StringBuilder();

        html.append("<html><body>");
        html.append("<h3>MySQL Report Output</h3>");

        html.append(
            "<table border='1' cellpadding='8' cellspacing='0' " +
            "style='border-collapse:collapse;font-family:Arial,sans-serif;'>"
        );

        try (
            Connection conn = DriverManager.getConnection(url, user, pass);
            CallableStatement stmt = conn.prepareCall(procCall);
            ResultSet rs = stmt.executeQuery()
        ) {

            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();

            // Table Header
            html.append("<tr style='background-color:#f4f4f4;'>");

            for (int i = 1; i <= colCount; i++) {
                html.append("<th>")
                    .append(escapeHtml(meta.getColumnLabel(i)))
                    .append("</th>");
            }

            html.append("</tr>");

            // Table Rows
            boolean hasRows = false;

            while (rs.next()) {

                hasRows = true;
                html.append("<tr>");

                for (int i = 1; i <= colCount; i++) {

                    String value = rs.getString(i);

                    html.append("<td>")
                        .append(escapeHtml(value != null ? value : ""))
                        .append("</td>");
                }

                html.append("</tr>");
            }

            if (!hasRows) {
                return "<html><body>" +
                       "<p>Query executed successfully, but returned 0 rows.</p>" +
                       "</body></html>";
            }
        }

        html.append("</table>");
        html.append("</body></html>");

        return html.toString();
    }

    // Escape database values before inserting into HTML
    private static String escapeHtml(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }

    // 4. Send Email Using Resend API
    private static void sendEmailViaResend(
            String apiKey,
            String fromEmail,
            String toEmail,
            String subject,
            String htmlContent
    ) throws ResendException {

        Resend resend = new Resend(apiKey);

        CreateEmailOptions params = CreateEmailOptions.builder()
                .from(fromEmail)
                .to(toEmail)
                .subject(subject)
                .html(htmlContent)
                .build();

        CreateEmailResponse response = resend.emails().send(params);

        System.out.println("Resend Email ID: " + response.getId());
    }
}
