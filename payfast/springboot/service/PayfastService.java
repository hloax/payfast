package springboot.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.util.UriComponentsBuilder;

import jakarta.servlet.http.HttpServletRequest;
import springboot.config.PayFastConfig;
import springboot.model.*;
import springboot.repository.PaymentNotificationRepository;
import springboot.repository.PaymentLogRepository;

@Service
public class PayFastService {

	private static final Logger logger = LoggerFactory.getLogger(PayFastService.class);
	
	private final PayFastConfig config;
	private final PaymentNotificationRepository repository;
	private final MailService mailService;
	private final PaymentLogRepository logRepository;
	
	public PayFastService(PayFastConfig config, 
					PaymentNotificationRepository repository, 
					MailService mailService,
					PaymentLogRepository logRepository) {
		this.config = config;
		this.repository = repository;
		this.mailService = mailService;
		this.logRepository = logRepository;
	}
	
	public String initiatePayment(PaymentRequest request) {
		if (request.getAmount() == null 
				|| request.getAmount().compareTo(BigDecimal.ZERO) <= 0
				|| request.getItemName() == null 
				|| request.getItemName().trim().isEmpty()) {
			throw new IllegalArgumentException("Amount and Item are required");
		}
		
		MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
		params.add("merchant_id", config.getMerchantId());
		params.add("merchant_key", config.getMerchantKey());
		params.add("return_url", config.getReturnUrl());
		params.add("cancel_url", config.getCancelUrl());
		params.add("notify_url", config.getNotifyUrl());
		params.add("amount", request.getAmount().setScale(2, RoundingMode.HALF_UP).toString());
		params.add("item_name", request.getItemName());
		params.add("email_address", request.getEmail());
		params.add("name_first", request.getName());
		params.add("name_last", request.getSurname());
		params.add("m_payment_id", request.getPaymentId());
		
		return UriComponentsBuilder
				.fromHttpUrl(config.getPayFastUrl())
				.queryParams(params)
				.build()
				.toUriString();
	}
	
	public String returning(HttpServletRequest request) {
		logger.info("Return received. Params: {}", request.getQueryString());
		return "Payment completed. You may close this page.";
	}
	
	public String canceling(HttpServletRequest request) {
		logger.info("Payment cancelled. Params: {}", request.getQueryString());
		return "Payment cancelled.";
	}
	
	public String notifying(HttpServletRequest request) {
		boolean emailSent = false;
		String message;
		
		try {
			Map<String, String> params = extractParams(request);
			
			PaymentNotification notification = new PaymentNotification();
			notification.setPaymentId(params.get("m_payment_id"));
			notification.setPfPaymentId(params.get("pf_payment_id"));
			notification.setPaymentStatus(params.get("payment_status"));
			notification.setItemName(params.get("item_name"));
			notification.setAmountGross(new BigDecimal(params.get("amount_gross")));
			notification.setPayerEmail(params.get("email_address"));
			notification.setPayerName(params.get("name_first"));
			notification.setPayerSurname(params.get("name_last"));
			notification.setReceivedAt(LocalDateTime.now());
			
			repository.save(notification);
			
			logger.info("Saved PayFast notification: {}", notification);
			
			//Send email
			if ("COMPLETE".equalsIgnoreCase(notification.getPaymentStatus())) {
				try {
					mailService.sendPaymentSuccessEmail(
							new String[] {"mymail.com", "backupmail.com"},
							notification.getPayerEmail(),
							notification.getPayerName(),
							notification.getPayerSurname(),
							notification.getPaymentId(),
							notification.getItemName(),
							notification.getAmountGross()
					);
					emailSent = true;
					message = "Email sent successfully.";
				} catch (Exception e) {
					message = "Email sending failed: " + e.getMessage();
				}
			} else {
				message = "Payment not complete. No email sent.";
			}
			
			PaymentLog log = new PaymentLog();
			log.setPaymentId(notification.getPaymentId());
			log.setStatus(notification.getPaymentStatus());
			log.setEmailSent(emailSent);
			log.setPayerEmail(notification.getPayerEmail());
			log.setPayerName(notification.getPayerName());
			log.setPayerSurname(notification.getPayerSurname());
			log.setMessage(message);
			log.setAmount(notification.getAmountGross());
			
			logRepository.save(log);
			
			return "Notification received.";
		} catch (IOException e) {
			logger.error("Failed to handle notification", e);
			
			PaymentLog log = new PaymentLog();
			log.setPaymentId("UNKNOWN");
			log.setStatus("ERROR");
			log.setEmailSent(false);
			log.setPayerEmail("UNKNOWN");
			log.setMessage("IOException: " + e.getMessage());
			logRepository.save(log);
			
			return "Error saving notification.";
		}
	}
	
	private Map<String, String> extractParams(HttpServletRequest request) throws IOException {
		Map<String, String> paramMap = new HashMap<>();
		String line;
		BufferedReader reader = request.getReader();
		while ((line = reader.readLine()) != null) {
			String[] pairs = line.split("&");
			for (String pair : pairs) {
				String[] keyValue = pair.split("=");
				if (keyValue.length == 2) {
					paramMap.put(URLDecoder.decode(keyValue[0], StandardCharsets.UTF_8),
								URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8));
				}
			}
		}
		return paramMap;
	}
}
