import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.*;
import java.util.Scanner;

public class VulnerableApp {

    // Changed according to teammate comment:
    // Removed hard-coded credentials and added placeholders for safer approach.
    // (OWASP A02: Cryptographic Failures)
    private static final String DB_URL = System.getenv("DB_URL");
    private static final String DB_USER = System.getenv("DB_USER");
    private static final String DB_PASSWORD = System.getenv("DB_PASSWORD");

    public static String getUserInput() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter your name: ");
        return scanner.nextLine();
    }

    public static void sendEmail(String to, String subject, String body) {
        try {
            // Fixed as per comment: using Runtime.exec() can lead to command injection.
            // (OWASP A03: Injection)
            // Instead of running shell commands, this is a simple print to simulate email send safely.
            System.out.println("Simulating email sending to: " + to);
            System.out.println("Subject: " + subject);
            System.out.println("Body: " + body);
        } catch (Exception e) {
            System.out.println("Error sending email: " + e.getMessage());
        }
    }

    public static String getData() {
        StringBuilder result = new StringBuilder();
        try {
            // Changed as per comment: replaced "http" with "https" to avoid cleartext data transfer.
            // (OWASP A02: Cryptographic Failures)
            URL url = new URL("https://insecure-api.com/get-data");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            InputStream inputStream = conn.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            String line;

            while ((line = reader.readLine()) != null) {
                result.append(line);
            }

            reader.close();
        } catch (Exception e) {
            System.out.println("Error fetching data: " + e.getMessage());
        }

        return result.toString();
    }

    public static void saveToDb(String data) {
        // Changed according to teammate comment: this part was vulnerable to SQL Injection.
        // Now using a PreparedStatement instead of direct string concatenation.
        // (OWASP A03: Injection)
        String query = "INSERT INTO mytable (column1, column2) VALUES (?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, data);
            pstmt.setString(2, "Another Value");
            pstmt.executeUpdate();
            System.out.println("Data saved to database.");

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        String userInput = getUserInput();
        String data = getData();
        saveToDb(data);
        sendEmail("admin@example.com", "User Input", userInput);
    }
}
