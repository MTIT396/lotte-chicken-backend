package squid_team.project.lotte_chicken_backend.repository.payment;

import org.springframework.data.jpa.repository.JpaRepository;
import squid_team.project.lotte_chicken_backend.repository.model.payment.JpaPaymentMethod;

import java.util.Optional;

public interface JpaPaymentMethodsRepository extends JpaRepository<JpaPaymentMethod, Long> {
    Optional<JpaPaymentMethod> findByCode(String code);

    boolean existsByCode(String code);
}
