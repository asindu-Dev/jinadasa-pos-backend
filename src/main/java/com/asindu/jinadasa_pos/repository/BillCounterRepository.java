package com.asindu.jinadasa_pos.repository;

import com.asindu.jinadasa_pos.entity.BillCounter;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface BillCounterRepository extends Repository<BillCounter, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BillCounter b where b.id = :id")
    BillCounter lock(Long id);
}
