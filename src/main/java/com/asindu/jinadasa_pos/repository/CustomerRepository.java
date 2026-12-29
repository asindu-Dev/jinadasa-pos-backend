package com.asindu.jinadasa_pos.repository;

import com.asindu.jinadasa_pos.entity.Customer;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByPhone(String phone);

    /** An empty phone matches no phone number, so searching for letters only checks names. */
    @Query("""
            select c from Customer c
            where c.name like concat('%', :name, '%') or (:phone <> '' and c.phone like concat('%', :phone, '%'))
            order by c.active desc, c.name""")
    List<Customer> search(String name, String phone, Limit limit);
}
