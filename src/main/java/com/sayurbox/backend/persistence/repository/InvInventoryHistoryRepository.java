package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvInventoryHistory;
import com.sayurbox.backend.persistence.projection.InvHistory;
import com.sayurbox.backend.persistence.projection.InvItemHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Repository
public interface InvInventoryHistoryRepository extends JpaRepository<InvInventoryHistory, Long>, JpaSpecificationExecutor<InvInventoryHistory> {

    @Query(value = "select A.wms_po_sku_code as wmsPoSkuCode, A.warehouse_source as warehouseSource,A.warehouse_destination as warehouseDestination\n" +
            ", A.area_source as areaSource, A.area_destination as areaDestination,\n" +
            "A.sku_uuid as skuUuid, A.supplier_uuid as supplierUuid, A.supplier_name as supplierName,A.code_grade as codeGrade,\n" +
            "A.ripeness_level as ripenessLevel,A.uom,A.expiry_date as expiryDate,A.inbound_date as inboundDate, sum(A.qty) as qty\n" +
            "from inv_inventory_history A\n" +
            "join inv_staging B on A.inv_staging_id = B.id\n" +
            "where B.inv_staging_job_id = :stagingJobId and A.wms_po_sku_code IN :listPoSkuCode\n" +
            "group by A.wms_po_sku_code, A.warehouse_source, A.area_source,A.warehouse_destination, A.area_destination,\n" +
            "A.sku_uuid, A.supplier_uuid, A.supplier_name,A.code_grade,\n" +
            "A.ripeness_level,A.uom,A.expiry_date, A.inbound_date;",nativeQuery = true)
    List<InvHistory> findHistoryByWmsPoSkuCode(@Param("listPoSkuCode") List<String> listPoSkuCode,@Param("stagingJobId") Long stagingJobId);

    List<InvInventoryHistory> findByCodeTransactionAndWmsPoSkuCodeIn(String codeTransaction,List<String> wmsPoSkuCodes);
    List<InvInventoryHistory> findByCodeTransactionAndWmsPoSkuCode(String codeTransaction,String wmsPoSkuCode);

    @Query(value = "select A.wms_po_sku_code as wmsPoSkuCode, A.warehouse_source as warehouseSource,A.area_source as areaSource, \n" +
            "A.sku_uuid as skuUuid, A.supplier_uuid as supplierUuid, A.supplier_name as supplierName,A.area_destination as areaDestination\n" +
            "from inv_inventory_history A\n" +
            "join inv_staging B on A.inv_staging_id = B.id\n" +
            "where B.inv_staging_job_id = :stagingJobId\n" +
            "group by A.wms_po_sku_code, A.warehouse_source, A.area_source,\n" +
            "A.sku_uuid, A.supplier_uuid, A.supplier_name,A.area_destination;",nativeQuery = true)
    List<InvHistory> findHistoryByStagingJobId(@Param("stagingJobId") Long stagingJobId);

    @Query(value = "select A.wms_po_sku_code as wmsPoSkuCode, A.warehouse_source as warehouseSource,A.warehouse_destination as warehouseDestination,A.area_source as areaSource,A.area_destination as areaDestination, \n" +
            "A.sku_uuid as skuUuid, A.supplier_uuid as supplierUuid, A.supplier_name as supplierName,A.code_grade as codeGrade,A.pack as pack, A.qty as qty\n" +
            "from inv_inventory_history A\n" +
            "join inv_staging B on A.inv_staging_id = B.id\n" +
            "where B.inv_staging_job_id = :stagingJobId and A.wms_po_sku_code = :poSkuCode ;",nativeQuery = true)
    List<InvItemHistory> findHistoryByWmsPoSkuCodeAndStagingJobId(@Param("poSkuCode") String poSkuCode, @Param("stagingJobId") Long stagingJobId);


}
