package springboot.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import springboot.model.PaymentLog;

public interface PaymentLogRepository extends JpaRepository<PaymentLog, Long> {

}
