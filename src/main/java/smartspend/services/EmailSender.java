package com.smartspend.services;

import java.util.Properties;
// NOTE: You must include the JavaMail API JARs (or use a dependency manager like Maven/Gradle)
// e.g., implementation 'com.sun.mail:jakarta.mail:2.0.1' or javax.mail libraries

// import javax.mail.*;
// import javax.mail.internet.*;

/**
 * Handles sending the financial report via email using JavaMail API.
 * This class includes placeholder logic and instructions because JavaMail
 * requires external libraries and actual SMTP credentials.
 */
public class EmailSender {

    // !!! IMPORTANT CONFIGURATION NOTE !!!
    // REPLACE THESE PLACEHOLDERS WITH YOUR ACTUAL EMAIL CREDENTIALS
    private static final String SENDER_EMAIL = "your.email@gmail.com";
    private static final String SENDER_PASSWORD = "your-app-password"; // Use an App Password if using Gmail

    public static void sendEmail(String recipientEmail, String subject, String body) throws Exception {

        System.out.println("\n--- EMAIL INITIATED (JavaMail API) ---");
        System.out.println("To: " + recipientEmail);
        System.out.println("Subject: " + subject);
        System.out.println("Body Length: " + body.length() + " characters.");
        System.out.println("--------------------------------------");

        System.out.println("!!! ACTION REQUIRED: JavaMail API Setup !!!");
        System.out.println("1. Download the JavaMail API library and add it to your project classpath.");
        System.out.println("2. Uncomment the 'javax.mail.*' imports at the top of this file.");
        System.out.println("3. Replace SENDER_EMAIL and SENDER_PASSWORD with your actual credentials.");
        System.out.println("4. The actual email sending code is commented out below until the libraries are available.");

        /*
        // --- Actual JavaMail Code (Uncomment after setup) ---

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true"); // For TLS/STARTTLS
        props.put("mail.smtp.host", "smtp.gmail.com"); // Example: Gmail SMTP
        props.put("mail.smtp.port", "587"); // Example: Gmail port

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SENDER_EMAIL));
            message.setRecipients(
                Message.RecipientType.TO,
                InternetAddress.parse(recipientEmail)
            );
            message.setSubject(subject);
            message.setText(body);

            Transport.send(message);
            System.out.println("Report Email sent successfully to " + recipientEmail);

        } catch (MessagingException e) {
            System.err.println("Email failed to send. Check your configuration and network.");
            throw new Exception("Email Sending Error", e);
        }
        */
        
        System.out.println("--- EMAIL SIMULATION END ---");
    }
}
