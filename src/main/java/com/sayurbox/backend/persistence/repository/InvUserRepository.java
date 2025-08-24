package com.sayurbox.backend.persistence.repository;


import com.sayurbox.backend.persistence.domain.InvUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface InvUserRepository extends JpaRepository<InvUser,Long>{

    InvUser findByEmail(String email);
    List<InvUser> findByEmailContaining(String email);

}
