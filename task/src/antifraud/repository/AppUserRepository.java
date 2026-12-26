package antifraud.repository;

import antifraud.entity.AppUser;
import antifraud.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);

    List<AppUser> findAllByOrderByIdAsc();

    void deleteByUsername(String username);

    boolean existsByRole(Role role);
}
