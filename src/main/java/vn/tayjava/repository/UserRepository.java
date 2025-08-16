package vn.tayjava.repository;

import jakarta.validation.constraints.Email;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.userdetails.UserDetails;
import vn.tayjava.model.UserEntity;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity,Long> {
    @Query("SELECT u FROM UserEntity u " +
            "WHERE u.status = 'ACTIVE' AND (" +
            "u.firstName LIKE :keyword OR " +
            "u.lastName LIKE :keyword OR " +
            "u.phone LIKE :keyword OR " +
            "u.email LIKE :keyword)")
    Page<UserEntity> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    UserEntity findByEmail(@Email(message = "Email Invalid") String email);

    UserEntity findByUsername(String username);
}

