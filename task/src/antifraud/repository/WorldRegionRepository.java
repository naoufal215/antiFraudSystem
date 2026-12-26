package antifraud.repository;

import antifraud.entity.WorldRegion;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface WorldRegionRepository extends CrudRepository<WorldRegion, Long> {
    Optional<WorldRegion> findByCode(String code);
}
