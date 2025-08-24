package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvCodeDescription;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvCodeDescriptionRepository extends JpaRepository<InvCodeDescription,Long>,JpaSpecificationExecutor<InvCodeDescription>{

    @Query(value = "SELECT A.id, A.type_key, A.code, A.description, A.created_by, A.created_at, A.updated_by, A.updated_at \n" +
            "FROM inv_code_description as A\n" +
            "where A.type_key = 'grade' and A.code in ('waste','semi_waste')", nativeQuery = true)
    List<InvCodeDescription> findGradeWaste();

    List<InvCodeDescription> findAllByTypeKey(String typeKey, Sort sort);

}
