package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvStockBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface InvStockBalanceRepository extends JpaRepository<InvStockBalance, Long>, JpaSpecificationExecutor<InvStockBalance> {
}
