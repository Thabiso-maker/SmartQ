package za.ac.spu.smartq.util;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

public class EmailService {

    // ---- Gmail (used for customer resets) ----
    private static final String GMAIL_USER = "YOUR_GMAIL_ADDRESS@gmail.com";
    private static final String GMAIL_APP_PASSWORD = "YOUR_GMAIL_APP_PASSWORD";

    // ---- Outlook (used for staff/admin resets) ----
    private static final String OUTLOOK_USER = "YOUR_OUTLOOK_ADDRESS@outlook.com";
    private static final String OUTLOOK_APP_PASSWORD = "YOUR_OUTLOOK_APP_PASSWORD";

    public static void sendViaGmail(String toEmail, String subject, String body) throws MessagingException {
        send("smtp.gmail.com", 587, GMAIL_USER, GMAIL_APP_PASSWORD, toEmail, subject, body);
    }

    public static void sendViaOutlook(String toEmail, String subject, String body) throws MessagingException {
        send("smtp.office365.com", 587, OUTLOOK_USER, OUTLOOK_APP_PASSWORD, toEmail, subject, body);
    }

    private static void send(String host, int port, String fromUser, String fromPassword,
                              String toEmail, String subject, String body) throws MessagingException {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", String.valueOf(port));

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromUser, fromPassword);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(fromUser));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
        message.setSubject(subject);
        message.setText(body);

        Transport.send(message);
    }
}
