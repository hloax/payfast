package springboot.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import jakarta.servlet.http.HttpServletRequest;
import springboot.dto.RedirectResponse;
import springboot.model.PaymentRequest;
import springboot.service.PayFastService;

//@CrossOrigin(origins = {"http://localhost:5500", "http://127.0.0.1:5500"})
@RestController
@RequestMapping("/payments")
public class PayFastController {
	
	private final PayFastService payFastService;
	
	public PayFastController(PayFastService payFastService) {
		this.payFastService = payFastService;
	}
	
	@PostMapping("/initiate")
	public ResponseEntity<?> initiatePayment(@RequestBody PaymentRequest request) {
		String redirectUrl = payFastService.initiatePayment(request);
		return ResponseEntity.ok(new RedirectResponse(redirectUrl));
	}
	
	@GetMapping("/home")
	public String home() {
		return "NaZo";
	}
	
	@GetMapping("/return")
	public RedirectView returning(HttpServletRequest request) {
		return new RedirectView("https://...html?status=success");
	}
	
	@GetMapping("/cancel")
	public RedirectView canceling(HttpServletRequest request) {
		return new RedirectView("https://...html?status=cancel");
	}
	
	@PostMapping("/notify")
	public String notifying(HttpServletRequest request) {
		return payFastService.notifying(request);
	}
}
