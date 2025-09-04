package MTS;

import java.util.Properties;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

public class Serviceclass {

	
	private static final String EMAIL_FROM = "vijaytest101.k@gmail.com";
	private static final String EMAIL_PASS = "dgygbkpushihfcpq";

	
	
	public void sendOtp(String email, String otp) {
	    String subject = "Your OTP for Signup";
	    String message = "Your OTP for signup is: " + otp;
	    sendEmail(email, subject, message);
	}
	
 public void sendEmail(String toEmail, String subject, String messageBody) {
	        Properties props = new Properties();
	        props.put("mail.smtp.host", "smtp.gmail.com");
	        props.put("mail.smtp.port", "587");
	        props.put("mail.smtp.auth", "true");
	        props.put("mail.smtp.starttls.enable", "true");

	        Session session = Session.getInstance(props, new Authenticator() {
	            @Override
	            protected PasswordAuthentication getPasswordAuthentication() {
	                return new PasswordAuthentication(EMAIL_FROM, EMAIL_PASS);
	            }
	        });

	        try {
	            Message msg = new MimeMessage(session);
	            msg.setFrom(new InternetAddress(EMAIL_FROM));
	            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
	            msg.setSubject(subject);
	            msg.setText(messageBody);
	            Transport.send(msg);
	            //System.out.println("Email sent to " + toEmail);
	        } catch (MessagingException e) {
	            e.printStackTrace();
	        }
	 }

	 
	 public void sendProductDownAlert(int productId, String productName, String url, int code, String email) {
	        String subject = "Product Down Alert";
	        String message = "Product " + productName + " is DOWN now. Code: " + code;
	        sendEmail(email, subject, message);
	    }
}
