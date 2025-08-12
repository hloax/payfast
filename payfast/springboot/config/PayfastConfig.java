package springboot.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class PayfastConfig {

	/*@Value("${payfast.sandbox:true}")
	private boolean sandbox;*/
	
	@Value("${payfast.id}")
	private String merchantId;
	
	@Value("${payfast.key}")
	private String merchantKey;
	
	@Value("${payfast.return-url}")
	private String returnUrl;
	
	@Value("${payfast.cancel-url}")
	private String cancelUrl;
	
	@Value("${payfast.notify-url}")
	private String notifyUrl;
	
	public String getPayFastUrl() {
		return /*sandbox ? "https://sandbox.payfast.co.za/eng/process" :*/ "https://payfast.co.za/eng/process";
	}

	public String getMerchantId() {
		return merchantId;
	}

	public void setMerchantId(String merchantId) {
		this.merchantId = merchantId;
	}

	public String getMerchantKey() {
		return merchantKey;
	}

	public void setMerchantKey(String merchantKey) {
		this.merchantKey = merchantKey;
	}

	public String getReturnUrl() {
		return returnUrl;
	}

	public void setReturnUrl(String returnUrl) {
		this.returnUrl = returnUrl;
	}

	public String getCancelUrl() {
		return cancelUrl;
	}

	public void setCancelUrl(String cancelUrl) {
		this.cancelUrl = cancelUrl;
	}

	public String getNotifyUrl() {
		return notifyUrl;
	}

	public void setNotifyUrl(String notifyUrl) {
		this.notifyUrl = notifyUrl;
	}
	
	
}
