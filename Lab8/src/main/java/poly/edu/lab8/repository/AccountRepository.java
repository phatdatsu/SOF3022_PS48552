package poly.edu.lab8.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import poly.edu.lab8.entity.Account;

@Repository("lab8AccountRepository")
public interface AccountRepository
        extends JpaRepository<Account, Long> {

    Optional<Account> findByUsername(String username);
}