package com.asindu.jinadasa_pos.repository;

import com.asindu.jinadasa_pos.entity.Order;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByRequestKey(String requestKey);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findByIdForUpdate(Long id);

    /** Null dates and an empty search match everything. */
    @EntityGraph(attributePaths = {"customer", "user"})
    @Query("""
            select o from Order o left join o.customer c
            where (:from is null or o.completedAt >= :from) and (:to is null or o.completedAt < :to)
            and (:search = '' or c.name like concat('%', :search, '%')
                or (:digits <> '' and c.phone like concat('%', :digits, '%')) or o.billNumber = :billNumber)
            order by o.id desc""")
    Page<Order> search(LocalDateTime from, LocalDateTime to, String search, String digits, Long billNumber, Pageable page);

    @EntityGraph(attributePaths = {"customer", "user"})
    List<Order> findTop200ByCustomerIdOrderByIdDesc(Long customerId);

    @Query("""
            select coalesce(sum(o.total), 0) from Order o
            where o.customer.id = :customerId and o.status = com.asindu.jinadasa_pos.enums.OrderStatus.COMPLETED""")
    BigDecimal totalSpent(Long customerId);
}
