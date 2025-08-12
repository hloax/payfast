package springboot.service;

import java.math.BigDecimal;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {

	private final JavaMailSender mailSender;
	
	public MailService(JavaMailSender mailSender) {
		this.mailSender = mailSender;
	}
	
	public void sendPaymentSuccessEmail(String[] recipients, String payerEmail, String payerName, String payerSurname, String paymentId, String item, BigDecimal amount) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setTo(recipients);
		message.setFrom("mymail.com");
		message.setSubject("Payment Received");
		message.setText(payerName + " "+ payerSurname + 
					" (" + payerEmail + ") has paid \n\n" +
					"Payment ID: " + paymentId + "\n" +
					"Item: " + item + "\n" +
					"Amount: R" + amount + "\n");
		mailSender.send(message);
	}
}
