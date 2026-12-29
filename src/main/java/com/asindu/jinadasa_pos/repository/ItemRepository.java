package com.asindu.jinadasa_pos.repository;

import com.asindu.jinadasa_pos.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Long> {
    @Query("select i from Item i join fetch i.category c order by c.name, i.name")
    List<Item> findAllWithCategory();

    Optional<Item> findByName(String name);
}
