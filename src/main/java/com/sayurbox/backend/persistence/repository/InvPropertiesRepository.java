package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvProperty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvPropertiesRepository extends JpaRepository<InvProperty, Long>, JpaSpecificationExecutor<InvProperty> {

	@Query(value = "select * from inv_properties where is_active=1", nativeQuery = true)
	List<InvProperty> findAllActiveProperties();
	
}
