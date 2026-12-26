package antifraud.repository;

import antifraud.entity.FraudLimit;
import org.springframework.data.repository.CrudRepository;

public interface FraudLimitRepository extends CrudRepository<FraudLimit, String> {
}
