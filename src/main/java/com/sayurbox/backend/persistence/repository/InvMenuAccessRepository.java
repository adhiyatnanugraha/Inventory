package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvMenuAccess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvMenuAccessRepository extends JpaRepository<InvMenuAccess,Long>,JpaSpecificationExecutor<InvMenuAccess>{

        List<InvMenuAccess> findByUserId(Long userId);
}
