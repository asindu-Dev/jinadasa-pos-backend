package com.asindu.jinadasa_pos.repository;

import com.asindu.jinadasa_pos.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findAllByOrderByName();

    Optional<Category> findByName(String name);
}
