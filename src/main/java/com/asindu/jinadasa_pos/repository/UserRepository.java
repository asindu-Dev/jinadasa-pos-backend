package com.asindu.jinadasa_pos.repository;

import com.asindu.jinadasa_pos.entity.User;
import com.asindu.jinadasa_pos.enums.Role;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByRole(Role role);

    List<User> findAllByOrderByUsername();

    /** Locks the active owners, so two changes cannot remove the last one together. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.role = com.asindu.jinadasa_pos.enums.Role.OWNER and u.active = true order by u.id")
    List<User> lockActiveOwners();
}
