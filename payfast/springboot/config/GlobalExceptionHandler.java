package springboot.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

@ControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(Exception.class)
	public ResponseEntity<?> handleGenericExceeption(Exception ex, WebRequest request) {
		Map<String, Object> error = new HashMap<>();
		error.put("error: ", error);
		error.put("error", ex.getClass().getSimpleName());
		error.put("message", ex.getMessage());
		
		return ResponseEntity.status(500).body(error);
	}
	
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<?> handleBadRequest(IllegalArgumentException ex) {
		return ResponseEntity.badRequest().body(Map.of("error", "Bad Request", "message", ex.getMessage()));
	}
}
