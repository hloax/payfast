package springboot.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentNotification {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String paymentId;
    private String pfPaymentId;
    private String paymentStatus;
    private String itemName;
    private BigDecimal amountGross;
    private String payerEmail;
    private String payerName;
    private String payerSurname;
    private LocalDateTime receivedAt;
	
    public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getPaymentId() {
		return paymentId;
	}
	public void setPaymentId(String paymentId) {
		this.paymentId = paymentId;
	}
	public String getPfPaymentId() {
		return pfPaymentId;
	}
	public void setPfPaymentId(String pfPaymentId) {
		this.pfPaymentId = pfPaymentId;
	}
	public String getPaymentStatus() {
		return paymentStatus;
	}
	public void setPaymentStatus(String paymentStatus) {
		this.paymentStatus = paymentStatus;
	}
	public String getItemName() {
		return itemName;
	}
	public void setItemName(String itemName) {
		this.itemName = itemName;
	}
	public BigDecimal getAmountGross() {
		return amountGross;
	}
	public void setAmountGross(BigDecimal amountGross) {
		this.amountGross = amountGross;
	}
	public String getPayerEmail() {
		return payerEmail;
	}
	public void setPayerEmail(String payerEmail) {
		this.payerEmail = payerEmail;
	}
	public String getPayerName() {
		return payerName;
	}
	public void setPayerName(String payerName) {
		this.payerName = payerName;
	}
	public String getPayerSurname() {
		return payerSurname;
	}
	public void setPayerSurname(String payerSurname) {
		this.payerSurname = payerSurname;
	}
	public LocalDateTime getReceivedAt() {
		return receivedAt;
	}
	public void setReceivedAt(LocalDateTime receivedAt) {
		this.receivedAt = receivedAt;
	}
}
