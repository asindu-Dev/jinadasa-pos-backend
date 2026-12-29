package com.asindu.jinadasa_pos.repository;

import com.asindu.jinadasa_pos.entity.Extra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExtraRepository extends JpaRepository<Extra, Long> {
    List<Extra> findAllByOrderByName();

    Optional<Extra> findByName(String name);
}
