package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvStaging;
import com.sayurbox.backend.persistence.domain.InvStagingJob;
import com.sayurbox.backend.persistence.projection.*;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface InvStagingRepository extends JpaRepository<InvStaging, Long>, JpaSpecificationExecutor<InvStaging> {

	List<InvStaging> findAllByInvStagingJob(InvStagingJob job);

	@Query(value = "SELECT count(sku_number) as totalSKU,date(created_at) as createdAt  \n"
			+ " from inv_staging where status=0 and code_transaction='stock_take' \n"
			+ " and trim(created_by) =:userName GROUP BY date(created_at) order by created_at;", nativeQuery = true)
	List<InvStagUnfinishedSKU> getUnfinishedEntryStocktakeSKU(@Param("userName") String userName);

	@Query(value = "select date(a.created_at) as createdAt, area_source as areaSource\n" +
			"from inv_staging a where status=0 and code_transaction='stock_take'\n"
			+ " and trim(created_by) =:userName group by date(a.created_at) order by a.created_at;", nativeQuery = true)
	List<InvStagUnfinishedInfo> getUnfinishedEntryStocktakeInfo(@Param("userName") String userName);

	@Query(value = "SELECT a.id, a.sku_number as skuNumber,a.qty,a.uom,code_grade as codeGrade,a.ripeness_level as ripenessLevel,\n"
			+ " date(a.expiry_date) as expiryDate,date(a.inbound_date) as inBoundDate\n"
			+ " from inv_staging a where a.status = 0 and code_transaction='stock_take'\n"
			+ " and trim(a.created_by) =:userName order by a.created_at;", nativeQuery = true)
	List<InvStagUnfinishedView> getUnfinishedEntryStocktakeView(@Param("userName") String userName);

	@Query(value = " select distinct(a.wms_po_sku_code) as wmsPoSkuCode from inv_staging a where a.inv_staging_job_id = :jobSheetId", nativeQuery = true)
	List<PoSkuCodeStaging> distinctStagingByJobSheet(@Param("jobSheetId") Long jobSheetId);

	/*@Query(value = "SELECT a.wms_po_sku_code AS wmsPoSkuCode, a.sku_uuid AS skuUuid, a.supplier_name AS supplierName, \n" +
			"a.code_grade AS codeGrade, a.ripeness_level AS ripenessLevel, a.expiry_date AS expiryDate, \n" +
			"a.qty AS qty, b.qty AS initialWeight, \n" +
			"CASE WHEN a.qty <= b.qty THEN 1 ELSE 0 END AS valid \n" +
			"FROM inv_staging a \n" +
			"JOIN inv_staging_job c on a.inv_staging_job_id = c.id \n" +
			"LEFT JOIN inv_inventory_summaries b ON a.wms_po_sku_code = b.wms_po_sku_code \n" +
			"AND a.sku_uuid = b.sku_uuid AND c.area_source = b.area AND cast(a.expiry_date AS DATE) <=> cast(b.expiry_date AS DATE) \n" +
			"WHERE inv_staging_job_id = :jobId", nativeQuery = true)*/
	@Query(value = "SELECT a.wms_po_sku_code AS wmsPoSkuCode, a.sku_uuid AS skuUuid, a.code_grade AS codeGrade, \n" +
			"a.expiry_date AS expiryDate, max(b.qty) as initialWeight, sum(a.qty) AS qty, \n" +
			"CASE WHEN sum(a.qty) <= max(b.qty) THEN 1 ELSE 0 END AS valid \n" +
			"FROM inv_staging a \n" +
			"JOIN inv_staging_job c ON a.inv_staging_job_id = c.id \n" +
			"LEFT JOIN inv_inventory_summaries b ON a.wms_po_sku_code = b.wms_po_sku_code \n" +
			//"AND a.sku_uuid = b.sku_uuid AND a.code_grade = b.code_grade AND c.area_source = b.area AND a.expiry_date <=> b.expiry_date \n" +
			"AND a.sku_uuid = b.sku_uuid AND c.area_source = b.area AND a.expiry_date <=> b.expiry_date \n" +
			"WHERE inv_staging_job_id = :jobId \n" +
			"GROUP BY a.wms_po_sku_code, a.sku_uuid, a.code_grade, a.expiry_date", nativeQuery = true)
	List<WeightValidation> getWeightValidations(@Param("jobId") Long jobId);

	@Query(value = "SELECT a.wms_po_sku_code AS wmsPoSkuCode, a.sku_uuid AS skuUuid, \n" +
			"a.expiry_date AS expiryDate, max(b.qty) as initialWeight, sum(a.qty) AS qty, \n" +
			"CASE WHEN sum(a.qty) <= max(b.qty) THEN 1 ELSE 0 END AS valid \n" +
			"FROM inv_staging a \n" +
			"JOIN inv_staging_job c ON a.inv_staging_job_id = c.id \n" +
			"LEFT JOIN inv_inventory_summaries b ON a.wms_po_sku_code = b.wms_po_sku_code \n" +
			"AND a.sku_uuid = b.sku_uuid AND c.area_source = b.area AND a.expiry_date <=> b.expiry_date \n" +
			"WHERE inv_staging_job_id = :jobId \n" +
			"GROUP BY a.wms_po_sku_code, a.sku_uuid, a.expiry_date", nativeQuery = true)
	List<WeightValidation> getWeightValidationsRepack(@Param("jobId") Long jobId);

}