package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvMenu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvMenuRepository extends JpaRepository<InvMenu,Long>,JpaSpecificationExecutor<InvMenu>{
    List<InvMenu> findByMenuCodeIn(List<String> codes);
    List<InvMenu> findAllByIsActive(Integer isActive);
}
