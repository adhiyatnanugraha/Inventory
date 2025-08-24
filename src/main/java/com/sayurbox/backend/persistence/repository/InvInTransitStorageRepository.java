package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvInTransitStorage;
import com.sayurbox.backend.persistence.domain.InvInventoryHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository

public interface InvInTransitStorageRepository extends JpaRepository<InvInTransitStorage, Long>, JpaSpecificationExecutor<InvInTransitStorage> {

    List<InvInTransitStorage> findAllByStagingJobLocationIdAndIsActiveTrue(Long stagingJobLocationId);

}
