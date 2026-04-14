package kz.example.creditservice.repository;

import kz.example.creditservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByBin(String bin);

    boolean existsByBin(String bin);
}
