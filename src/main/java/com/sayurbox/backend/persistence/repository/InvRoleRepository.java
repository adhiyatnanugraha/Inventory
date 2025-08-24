package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface InvRoleRepository extends JpaRepository<InvRole,Long>,JpaSpecificationExecutor<InvRole>{
}
