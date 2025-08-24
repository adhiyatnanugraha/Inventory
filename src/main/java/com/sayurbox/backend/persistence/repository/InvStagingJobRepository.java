package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvStagingJob;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface InvStagingJobRepository extends JpaRepository<InvStagingJob, Long>, JpaSpecificationExecutor<InvStagingJob>  {
	List<InvStagingJob> findAllByCreatedByAndCodeTransactionAndStatus(String email, String codeTransaction, Integer status);

	List<InvStagingJob> findAllByCreatedByAndCodeTransactionAndStatusAndCreatedAtBetween(
			String email, String codeTransaction, Integer status, Date startTime, Date resetTime);

	List<InvStagingJob> findAllByCreatedByAndCodeTransactionAndStatusAndCreatedAtBetween(
			String email, String codeTransaction, Integer status, Date startTime, Date resetTime, Pageable pageable);

	Integer countByCreatedByAndCodeTransactionAndStatusAndCreatedAtBetween(
			String email, String codeTransaction, Integer status, Date startTime, Date resetTime);

	InvStagingJob getByIdAndCodeTransaction(Long id, String codeTransaction);

	List<InvStagingJob> findAllByCreatedByAndCodeTransactionAndCreatedAtBetween(String email, String codeTransaction, Date startTime, Date endTime);
}
