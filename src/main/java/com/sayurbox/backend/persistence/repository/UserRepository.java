package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

//@Repository
public interface UserRepository /*extends JpaRepository<User, Long>, JpaSpecificationExecutor<User>*/ {

	@Query(value = "select * from wms_user where is_active=1", nativeQuery = true)
	List<User> findAllActiveUsers();
	
	@Query(value = "select * from wms_user where email=:email", nativeQuery = true)
	List<User> findUserByEmail(@Param("email") String email);
	
}
