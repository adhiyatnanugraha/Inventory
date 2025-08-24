package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvUser;
import com.sayurbox.backend.persistence.domain.InvUserCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;


@Repository
public interface InvUserCategoryRepository extends JpaRepository<InvUserCategory,Long>{

    List<InvUserCategory> findByUser(InvUser user);

    @Query(value = "SELECT A.* FROM inv_user_category_access A\n" +
            "inner join inv_user B on A.id_user = B.id\n" +
            "Where B.email= :email", nativeQuery = true)
    List<InvUserCategory> findByUserMail(@Param("email")String email);
}
