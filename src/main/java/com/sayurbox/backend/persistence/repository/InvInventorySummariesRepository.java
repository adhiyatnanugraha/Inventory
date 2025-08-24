package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvInventorySummaries;
import com.sayurbox.backend.persistence.domain.InvWarehouseArea;
import com.sayurbox.backend.persistence.projection.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface InvInventorySummariesRepository extends JpaRepository<InvInventorySummaries, Long>, JpaSpecificationExecutor<InvInventorySummaries> {

	@Query(value = "SELECT \n" +
			"A.wms_po_sku_code AS wmsPoSkuCode, \n" +
			"A.supplier_uuid AS supplierId, \n" +
			"A.supplier_name AS supplierName, \n" +
			"A.sku_uuid AS skuUuid, \n" +
			"A.inbound_date AS inboundDate, \n" +
			"A.uom, \n" +
			"A.qty AS initialWeight, \n" +
			"A.code_grade AS codeGrade, \n" +
			"A.expiry_date AS expiryDate, \n" +
			"A.pack AS totalPack, \n" +
			"sum( B.qty ) AS inboundQty \n" +
			"FROM \n" +
			"inv_inventory_summaries A \n" +
			"JOIN inv_inventory_history B ON A.wms_po_sku_code = B.wms_po_sku_code \n" +
			"AND A.warehouse = B.warehouse_destination \n" +
			"AND B.code_transaction = 'inbound' \n" +
			"WHERE \n" +
			"A.warehouse = :warehouseId \n" +
			"AND A.area = :areaId \n" +
			"AND A.sku_uuid = :skuId  \n" +
			"AND is_active = 1 \n" +
			"AND A.qty > 0 \n" +
			"GROUP BY \n" +
			"A.wms_po_sku_code, \n" +
			"A.sku_uuid, \n" +
			"A.supplier_uuid, \n" +
			"A.supplier_name, \n" +
			"A.expiry_date, \n" +
			"A.uom, \n" +
			"A.qty, \n" +
			"A.code_grade, \n" +
			"A.pack, \n" +
			"A.inbound_date \n" +
			"ORDER BY \n" +
			"inboundDate;", nativeQuery = true)
	List<PoBySkuId> getPoBySkuIdStockTake(@Param("warehouseId") String warehouseId, @Param("areaId") Long areaId, @Param("skuId") String skuId);

	@Query(value = "SELECT \n" +
			"A.wms_po_sku_code AS wmsPoSkuCode, \n" +
			"A.supplier_uuid AS supplierId, \n" +
			"A.supplier_name AS supplierName, \n" +
			"A.sku_uuid AS skuUuid, \n" +
			"A.inbound_date AS inboundDate, \n" +
			"A.uom, \n" +
			"A.qty AS initialWeight, \n" +
			"A.code_grade AS codeGrade, \n" +
			"A.expiry_date AS expiryDate, \n" +
			"A.pack AS totalPack, \n" +
			"sum( B.qty ) AS inboundQty \n" +
			"FROM \n" +
			"inv_inventory_summaries A \n" +
			"JOIN inv_inventory_history B ON A.wms_po_sku_code = B.wms_po_sku_code \n" +
			"AND A.warehouse = B.warehouse_destination \n" +
			"AND B.code_transaction = 'inbound' \n" +
			"WHERE\n" +
			"A.warehouse = :warehouseId \n" +
			"AND A.area = :areaId \n" +
			"AND A.sku_uuid = :skuId  \n" +
			"AND is_active = 1 \n" +
			"AND A.qty = 0 \n" +
			"GROUP BY \n" +
			"A.wms_po_sku_code, \n" +
			"A.sku_uuid, \n" +
			"A.supplier_uuid, \n" +
			"A.supplier_name, \n" +
			"A.expiry_date, \n" +
			"A.uom, \n" +
			"A.qty, \n" +
			"A.code_grade,\n" +
			"A.pack,\n" +
			"A.inbound_date \n" +
			"ORDER BY \n" +
			"inboundDate ASC \n" +
			"LIMIT 1;", nativeQuery = true)
	List<PoBySkuId> getPoBySkuIdStockTakeZero(@Param("warehouseId") String warehouseId, @Param("areaId") Long areaId, @Param("skuId") String skuId);

	@Query(value = "SELECT \n" +
			"A.wms_po_sku_code AS wmsPoSkuCode, \n" +
			"A.supplier_uuid AS supplierId, \n" +
			"A.supplier_name AS supplierName, \n" +
			"A.sku_uuid AS skuUuid, \n" +
			"A.inbound_date AS inboundDate, \n" +
			"A.uom, \n" +
			"A.qty AS initialWeight, \n" +
			"A.code_grade AS codeGrade, \n" +
			"A.expiry_date AS expiryDate, \n" +
			"A.pack AS totalPack, \n" +
			"sum( B.qty ) AS inboundQty \n" +
			"FROM \n" +
			"inv_inventory_summaries A \n" +
			"JOIN inv_inventory_history B ON A.wms_po_sku_code = B.wms_po_sku_code \n" +
			"AND A.warehouse = B.warehouse_destination \n" +
			"AND B.code_transaction = 'inbound' \n" +
			"WHERE \n" +
			"A.warehouse = :warehouseId \n" +
			"AND A.area = :areaId \n" +
			"AND A.wms_po_sku_code = :wmsPoSkuCode \n" +
			"AND is_active = 1 \n" +
			"AND A.qty > 0 \n" +
			"GROUP BY \n" +
			"A.wms_po_sku_code, \n" +
			"A.sku_uuid, \n" +
			"A.supplier_uuid, \n" +
			"A.supplier_name, \n" +
			"A.expiry_date, \n" +
			"A.uom, \n" +
			"A.qty, \n" +
			"A.code_grade, \n" +
			"A.pack, \n" +
			"A.inbound_date \n" +
			"ORDER BY \n" +
			"inboundDate;", nativeQuery = true)
	List<PoBySkuId> getPoByPoSkuCodeStockTake(@Param("warehouseId") String warehouseId, @Param("areaId") Long areaId, @Param("wmsPoSkuCode") String wmsPoSkuCode);

	@Query(value = "SELECT \n" +
			"A.wms_po_sku_code AS wmsPoSkuCode, \n" +
			"A.supplier_uuid AS supplierId, \n" +
			"A.supplier_name AS supplierName, \n" +
			"A.sku_uuid AS skuUuid, \n" +
			"A.inbound_date AS inboundDate, \n" +
			"A.uom, \n" +
			"A.qty AS initialWeight, \n" +
			"A.code_grade AS codeGrade, \n" +
			"A.expiry_date AS expiryDate, \n" +
			"A.pack AS totalPack, \n" +
			"sum( B.qty ) AS inboundQty \n" +
			"FROM \n" +
			"inv_inventory_summaries A \n" +
			"JOIN inv_inventory_history B ON A.wms_po_sku_code = B.wms_po_sku_code \n" +
			"AND A.warehouse = B.warehouse_destination \n" +
			"AND B.code_transaction = 'inbound' \n" +
			"WHERE \n" +
			"A.warehouse = :warehouseId \n" +
			"AND A.area = :areaId \n" +
			"AND A.sku_uuid = :skuId \n" +
			"AND is_active = 1 \n" +
			"AND A.qty > 0 \n" +
			"GROUP BY \n" +
			"A.wms_po_sku_code, \n" +
			"A.sku_uuid, \n" +
			"A.supplier_uuid, \n" +
			"A.supplier_name, \n" +
			"A.expiry_date, \n" +
			"A.uom, \n" +
			"A.qty, \n" +
			"A.code_grade, \n" +
			"A.pack, \n" +
			"A.inbound_date \n" +
			"ORDER BY \n" +
			"inboundDate;", nativeQuery = true)
	List<PoBySkuId> getPoBySkuIdOutbound(@Param("warehouseId") String warehouseId, @Param("areaId") Long areaId, @Param("skuId") String skuId);

	@Query(value = "SELECT \n" +
			"A.wms_po_sku_code AS wmsPoSkuCode,\n" +
			"A.supplier_uuid AS supplierId, \n" +
			"A.supplier_name AS supplierName, \n" +
			"A.sku_uuid AS skuUuid, \n" +
			"A.inbound_date AS inboundDate, \n" +
			"A.uom, \n" +
			"A.code_grade AS codeGrade, \n" +
			"A.qty AS initialWeight, \n" +
			"A.expiry_date AS expiryDate, \n" +
			"sum( B.qty ) AS inboundQty \n" +
			"FROM \n" +
			"inv_inventory_summaries A \n" +
			"JOIN inv_inventory_history B ON A.wms_po_sku_code = B.wms_po_sku_code \n" +
			"AND A.warehouse = B.warehouse_destination \n" +
			"WHERE \n" +
			"A.warehouse = :warehouseId \n" +
			"AND A.area = :areaId \n" +
			"AND A.sku_uuid = :skuId \n" +
			"AND is_active = 1 \n" +
			"AND B.code_transaction = 'inbound' \n" +
			"GROUP BY \n" +
			"A.wms_po_sku_code, \n" +
			"A.sku_uuid, \n" +
			"A.supplier_name, \n" +
			"A.supplier_uuid, \n" +
			"A.expiry_date, \n" +
			"A.uom, \n" +
			"A.qty, \n" +
			"A.inbound_date, \n" +
			"A.code_grade \n" +
			"ORDER BY \n" +
			"inboundDate;", nativeQuery = true)
	List<PoBySkuId> getPoBySkuIdMovement(@Param("warehouseId") String warehouseId, @Param("areaId") Long areaId, @Param("skuId") String skuId);

	@Query(value = "SELECT \n" +
			"A.wms_po_sku_code AS wmsPoSkuCode, \n" +
			"A.supplier_uuid AS supplierId, \n" +
			"A.supplier_name AS supplierName, \n" +
			"A.sku_uuid AS skuUuid, \n" +
			"A.inbound_date AS inboundDate, \n" +
			"A.uom, \n" +
			"A.code_grade AS codeGrade, \n" +
			"A.qty AS initialWeight, \n" +
			"A.expiry_date AS expiryDate, \n" +
			"sum( B.qty ) AS inboundQty \n" +
			"FROM \n" +
			"inv_inventory_summaries A \n" +
			"JOIN inv_inventory_history B ON A.wms_po_sku_code = B.wms_po_sku_code \n" +
			"AND A.warehouse = B.warehouse_destination \n" +
			"WHERE \n" +
			"A.warehouse = :warehouseId \n" +
			"AND A.area = :areaId \n" +
			"AND A.wms_po_sku_code = :wmsPoSkuCode \n" +
			"AND is_active = 1 \n" +
			"AND B.code_transaction = 'inbound' \n" +
			"GROUP BY \n" +
			"A.wms_po_sku_code, \n" +
			"A.sku_uuid, \n" +
			"A.supplier_uuid, \n" +
			"A.supplier_name, \n" +
			"A.expiry_date, \n" +
			"A.uom, \n" +
			"A.qty, \n" +
			"A.inbound_date, \n" +
			"A.code_grade \n" +
			"ORDER BY \n" +
			"inboundDate;", nativeQuery = true)
	List<PoBySkuId> getPoByPoSkuCodeStockMovement(@Param("warehouseId") String warehouseId, @Param("areaId") Long areaId, @Param("wmsPoSkuCode") String wmsPoSkuCode);

	@Query(value = "SELECT \n" +
			"A.wms_po_sku_code AS wmsPoSkuCode, \n" +
			"A.supplier_uuid AS supplierId, \n" +
			"A.supplier_name AS supplierName, \n" +
			"A.sku_uuid AS skuUuid, \n" +
			"A.inbound_date AS inboundDate, \n" +
			"A.uom, \n" +
			"A.code_grade AS codeGrade, \n" +
			"A.qty AS initialWeight, \n" +
			"A.expiry_date AS expiryDate \n" +
			"FROM \n" +
			"inv_inventory_summaries A \n" +
			"WHERE \n" +
			"A.warehouse = :warehouseId \n" +
			"AND A.area = :areaId \n" +
			"AND A.sku_uuid = :skuId \n" +
			"AND is_active = 1;", nativeQuery = true)
	List<PoBySkuId> getPoBySkuId(@Param("warehouseId") String warehouseId, @Param("areaId") Long areaId, @Param("skuId") String skuId);


	@Query(value = "SELECT \n" +
			"A.wms_po_sku_code AS wmsPoSkuCode,\n" +
			"A.supplier_uuid AS supplierId, \n" +
			"A.supplier_name AS supplierName, \n" +
			"A.sku_uuid AS skuUuid, \n" +
			"A.inbound_date AS inboundDate, \n" +
			"A.uom, \n" +
			"A.code_grade AS codeGrade, \n" +
			"A.qty AS initialWeight, \n" +
			"A.expiry_date AS expiryDate, \n" +
			"sum( B.qty ) AS inboundQty \n" +
			"FROM \n" +
			"inv_inventory_summaries A \n" +
			"JOIN inv_inventory_history B ON A.wms_po_sku_code = B.wms_po_sku_code \n" +
			"AND A.warehouse = B.warehouse_destination \n" +
			"WHERE \n" +
			"A.warehouse = :warehouseId \n" +
			"AND A.sku_uuid = :skuId \n" +
			"AND is_active = 1 \n" +
			"AND B.code_transaction = 'inbound' \n" +
			"AND A.is_unpack IN ( 1, 0 ) \n" +
			"AND A.area IN ( SELECT id FROM inv_warehouse_area WHERE type_id = 2 ) \n" +
			"GROUP BY \n" +
			"A.wms_po_sku_code, \n" +
			"A.sku_uuid, \n" +
			"A.supplier_name, \n" +
			"A.supplier_uuid, \n" +
			"A.expiry_date, \n" +
			"A.uom, \n" +
			"A.qty, \n" +
			"A.inbound_date, \n" +
			"A.code_grade \n" +
			"ORDER BY \n" +
			"inboundDate;", nativeQuery = true)
	List<PoBySkuId> getPoBySkuIdRepack(@Param("warehouseId") String warehouseId, @Param("skuId") String skuId);

	@Query(value = "SELECT \n" +
			"A.wms_po_sku_code AS wmsPoSkuCode,\n" +
			"A.supplier_uuid AS supplierId, \n" +
			"A.supplier_name AS supplierName, \n" +
			"A.sku_uuid AS skuUuid, \n" +
			"A.inbound_date AS inboundDate, \n" +
			"A.uom, \n" +
			"A.code_grade AS codeGrade, \n" +
			"A.qty AS initialWeight, \n" +
			"A.expiry_date AS expiryDate, \n" +
			"sum( B.qty ) AS inboundQty \n" +
			"FROM \n" +
			"inv_inventory_summaries A \n" +
			"JOIN inv_inventory_history B ON A.wms_po_sku_code = B.wms_po_sku_code \n" +
			"AND A.warehouse = B.warehouse_destination \n" +
			"WHERE \n" +
			"A.warehouse = :warehouseId \n" +
			"AND A.wms_po_sku_code = :wmsPoSkuCode \n" +
			"AND is_active = 1 \n" +
			"AND B.code_transaction = 'inbound' \n" +
			"AND A.is_unpack IN ( 1, 0 ) \n" +
			"AND A.area IN ( SELECT id FROM inv_warehouse_area WHERE type_id = 2 ) \n" +
			"GROUP BY \n" +
			"A.wms_po_sku_code, \n" +
			"A.sku_uuid, \n" +
			"A.supplier_name, \n" +
			"A.supplier_uuid, \n" +
			"A.expiry_date, \n" +
			"A.uom, \n" +
			"A.qty, \n" +
			"A.inbound_date, \n" +
			"A.code_grade \n" +
			"ORDER BY \n" +
			"inboundDate;", nativeQuery = true)
	List<PoBySkuId> getPoByPoSkuCodeRepack(@Param("warehouseId") String warehouseId, @Param("wmsPoSkuCode") String wmsPoSkuCode);

	@Query(value = "SELECT \n" +
			"A.wms_po_sku_code AS wmsPoSkuCode,\n" +
			"A.supplier_uuid AS supplierId, \n" +
			"A.supplier_name AS supplierName, \n" +
			"A.sku_uuid AS skuUuid, \n" +
			"A.inbound_date AS inboundDate, \n" +
			"A.uom, \n" +
			"A.code_grade AS codeGrade, \n" +
			"A.qty AS initialWeight, \n" +
			"A.expiry_date AS expiryDate, \n" +
			"sum( B.qty ) AS inboundQty \n" +
			"FROM \n" +
			"inv_inventory_summaries A \n" +
			"JOIN inv_inventory_history B ON A.wms_po_sku_code = B.wms_po_sku_code \n" +
			"AND A.warehouse = B.warehouse_destination \n" +
			"WHERE \n" +
			"A.warehouse = :warehouseId \n" +
			"AND A.sku_uuid = :skuId \n" +
			"AND is_active = 1 \n" +
			"AND B.code_transaction = 'inbound' \n" +
			"AND A.area IN ( SELECT id FROM inv_warehouse_area WHERE type_id = 5 ) \n" +
			"GROUP BY \n" +
			"A.wms_po_sku_code, \n" +
			"A.sku_uuid, \n" +
			"A.supplier_name, \n" +
			"A.supplier_uuid, \n" +
			"A.expiry_date, \n" +
			"A.uom, \n" +
			"A.qty, \n" +
			"A.inbound_date, \n" +
			"A.code_grade \n" +
			"ORDER BY \n" +
			"inboundDate;", nativeQuery = true)
	List<PoBySkuId> getPoBySkuIdWaste(@Param("warehouseId") String warehouseId, @Param("skuId") String skuId);

	@Query(value = "SELECT \n" +
			"A.wms_po_sku_code AS wmsPoSkuCode,\n" +
			"A.supplier_uuid AS supplierId, \n" +
			"A.supplier_name AS supplierName, \n" +
			"A.sku_uuid AS skuUuid, \n" +
			"A.inbound_date AS inboundDate, \n" +
			"A.uom, \n" +
			"A.code_grade AS codeGrade, \n" +
			"A.qty AS initialWeight, \n" +
			"A.expiry_date AS expiryDate, \n" +
			"sum( B.qty ) AS inboundQty \n" +
			"FROM \n" +
			"inv_inventory_summaries A \n" +
			"JOIN inv_inventory_history B ON A.wms_po_sku_code = B.wms_po_sku_code \n" +
			"AND A.warehouse = B.warehouse_destination \n" +
			"WHERE \n" +
			"A.warehouse = :warehouseId \n" +
			"AND A.area = :areaId \n" +
			"AND A.sku_uuid = :skuId \n" +
			"AND is_active = 1 \n" +
			"AND B.code_transaction = 'inbound' \n" +
			"GROUP BY \n" +
			"A.wms_po_sku_code, \n" +
			"A.sku_uuid, \n" +
			"A.supplier_name, \n" +
			"A.supplier_uuid, \n" +
			"A.expiry_date, \n" +
			"A.uom, \n" +
			"A.qty, \n" +
			"A.inbound_date, \n" +
			"A.code_grade \n" +
			"ORDER BY \n" +
			"inboundDate;", nativeQuery = true)
	List<PoBySkuId> getPoBySkuIdStockTransfer(@Param("warehouseId") String warehouseId, @Param("areaId") Long areaId, @Param("skuId") String skuId);

	@Query(value = "select A.warehouse, A.sku_uuid as uuid, sum(A.qty) as totalWeight, A.uom as unitOfMeasures \n" +
			"from inv_inventory_summaries A\n" +
			//"where A.warehouse= :warehouseId and A.area= :areaId and A.is_active = 1 and A.sku_uuid IN :skuIds AND code_grade NOT IN ('waste','semi_waste') \n" +
			"where A.warehouse= :warehouseId and A.area= :areaId and A.is_active = 1 and A.sku_uuid IN :skuIds and A.qty >= 0 \n" +
			"group by A.sku_uuid, A.uom, A.warehouse;", nativeQuery = true)
	List<SkuSearch> searchSkuByWarehouseAndArea(@Param("skuIds") List<String> skuIds, @Param("warehouseId") String warehouseId, @Param("areaId") Long areaId);

	@Query(value = "select * \n" +
			"from inv_inventory_summaries A\n" +
			"where A.warehouse= :warehouseId and A.is_active = 1 and A.sku_uuid = :skuIds \n" +
			"LIMIT 1;", nativeQuery = true)
	InvInventorySummaries findSkuByWarehouse(@Param("skuIds") String skuIds, @Param("warehouseId") String warehouseId);

	@Query(value = "select * \n" +
			"from inv_inventory_summaries A\n" +
			"where A.warehouse=:warehouseId " +
			"and A.area =:area " +
			"and A.is_active = 1 " +
			"and A.sku_uuid =:skuIds " +
			"and A.qty > 0 " +
			"and A.code_grade =:skuIds", nativeQuery = true)
	List<InvInventorySummaries> findSkuByWarehouseArea(@Param("warehouseId") String warehouseId,@Param("area") String area, @Param("skuIds") String skuIds);

	@Query(value = "select * \n" +
			"from inv_inventory_summaries A\n" +
			"where A.warehouse=:warehouseId " +
			"and A.area =:area " +
			"and A.is_active = 1 " +
			"and A.sku_uuid =:skuIds " +
			"and A.qty > 0 " +
			"and A.code_grade =:skuIds " +
			"order by inbound_date asc", nativeQuery = true)
	List<InvInventorySummaries> findSkuByWarehouseAreaWithStock(@Param("warehouseId") String warehouseId,@Param("area") String area, @Param("skuIds") String skuIds);

	@Query(value = "select * \n" +
			"from inv_inventory_summaries A\n" +
			"where A.warehouse= :warehouseId " +
			"and A.area =:area " +
			"and A.is_active = 1 " +
			"and A.sku_uuid =:skuIds " +
			"and A.qty > 0 " +
			"and A.expiry_date =:expiryDate " +
			"and A.code_grade =:skuIds " +
			"order by inbound_date asc", nativeQuery = true)
	List<InvInventorySummaries> findSkuByWarehouseAreaExpiryDateWithStock(@Param("warehouseId") String warehouseId,@Param("area") String area, @Param("skuIds") String skuIds, @Param("expiryDate") Date expiryDate);

	@Query(value = "select A.warehouse, A.sku_uuid as uuid, sum(A.qty) as totalWeight, A.uom as unitOfMeasures \n" +
			"from inv_inventory_summaries A\n" +
				"where A.warehouse= :warehouseId and A.area= :areaId and A.is_active = 1 and A.sku_uuid = :skuIds and A.wms_po_sku_code = :wmsPo \n" , nativeQuery = true)
	SkuSearch findSkuByWarehouseAndAreaAndWmsPo(@Param("skuIds") String skuIds, @Param("warehouseId") String warehouseId, @Param("areaId") Long areaId, @Param("wmsPo") String wmsPo);


	@Query(value = "select A.warehouse,A.sku_uuid as uuid,sum(A.qty)as totalWeight, A.uom as unitOfMeasures \n" +
			"from inv_inventory_summaries A\n" +
			"where A.warehouse= :warehouseId and A.area= :areaId and A.is_active = 1 and A.sku_uuid IN :skuIds and A.code_grade IN :codeGrades\n" +
			"group by A.sku_uuid, A.uom, A.warehouse;", nativeQuery = true)
	List<SkuSearch> searchSkuByWarehouseAndAreaAndCodeGrades(@Param("skuIds") List<String> skuIds, @Param("warehouseId") String warehouseId,
															 @Param("areaId") Long areaId, @Param("codeGrades") List<String> codeGrades);

	List<InvInventorySummaries> findAllByWmsPoSkuCodeAndIsActiveTrue(String wmsPoSkuCode);

	@Query(value = "select * from inv_inventory_summaries \n" +
			"where wms_po_sku_code = :wmsPoSkuCode and warehouse = :warehouse and area = :area and sku_uuid = :skuUuid and \n" +
			"code_grade = :codeGrade and DATE(expiry_date) = :expiryDate", nativeQuery = true)
	List<InvInventorySummaries> findAllByWmsPoSkuCodeAndWarehouseAndAreaAndSkuUuidAndCodeGradeAndExpiryDate(
			String wmsPoSkuCode, String warehouse, Long area, String skuUuid, String codeGrade, String expiryDate
	);

	List<InvInventorySummaries> findAllByWmsPoSkuCodeAndWarehouseAndAreaAndSkuUuidAndCodeGrade(
			String wmsPoSkuCode, String warehouse, InvWarehouseArea area, String skuUuid, String codeGrade
	);

	@Query(value = "select * from inv_inventory_summaries \n" +
			"where wms_po_sku_code = :wmsPoSkuCode and warehouse = :warehouse and area = :area and sku_uuid = :skuUuid and \n" +
			"code_grade = :codeGrade and DATE(expiry_date) = :expiryDate", nativeQuery = true)
	InvInventorySummaries getByWmsPoSkuCodeAndWarehouseAndAreaAndSkuUuidAndCodeGradeAndExpiryDate(
			String wmsPoSkuCode, String warehouse, Long area, String skuUuid, String codeGrade, String expiryDate
	);

	InvInventorySummaries getByWmsPoSkuCodeAndWarehouseAndAreaAndSkuUuidAndCodeGradeAndExpiryDate(
			String wmsPoSkuCode, String warehouse, InvWarehouseArea area, String skuUuid, String codeGrade, Date expiryDate
	);

	InvInventorySummaries getByWmsPoSkuCodeAndWarehouseAndAreaAndSkuUuidAndCodeGradeAndExpiryDateIsNull(
			String wmsPoSkuCode, String warehouse, InvWarehouseArea area, String skuUuid, String codeGrade
	);



	InvInventorySummaries getByWmsPoSkuCodeAndWarehouseAndAreaAndSkuUuid(
			String wmsPoSkuCode, String warehouse, InvWarehouseArea area, String skuUuid
	);

	InvInventorySummaries getByWmsPoSkuCodeAndWarehouseAndAreaAndSkuUuidAndParentIdAndIsUnpack(
			String wmsPoSkuCode, String warehouse, InvWarehouseArea area, String skuUuid, Integer parentId, Boolean isUnpack
	);

	@Query(value = "select wms_po_sku_code as wmsPoSkuCode, \n" +
			"max(expiry_date) as expiryDate,max(inbound_date) as inboundDate, \n" +
			"max(supplier_uuid) as supplierUuid, max(supplier_name) as supplierName, \n" +
			"max(uom) as uom, max(photos) as photos \n" +
			"from inv_inventory_summaries \n" +
			"where wms_po_sku_code IN :poSkuCodes group by wms_po_sku_code;", nativeQuery = true)
	List<RowValidationInvSummaries> rowValidationInvSummaries(@Param("poSkuCodes") List<String> poSkuCodes);

	@Query(value = "select wms_po_sku_code as wmsPoSkuCode, \n" +
			"max(expiry_date) as expiryDate,max(inbound_date) as inboundDate, \n" +
			"max(supplier_uuid) as supplierUuid, max(supplier_name) as supplierName, \n" +
			"max(uom) as uom, max(photos) as photos \n" +
			"from inv_inventory_summaries \n" +
			"where wms_po_sku_code=:poSkuCode LIMIT 1;", nativeQuery = true)
	RowValidationInvSummaries rowValidationInvSummaries(@Param("poSkuCode") String poSkuCode);

	@Query(value = "select wms_po_sku_code as wmsPoSkuCode, \n" +
			"max(expiry_date) as expiryDate,max(inbound_date) as inboundDate, \n" +
			"max(supplier_uuid) as supplierUuid, max(supplier_name) as supplierName, \n" +
			"max(uom) as uom, max(photos) as photos \n" +
			"from inv_inventory_summaries \n" +
			"where wms_po_sku_code=:poSkuCode and sku_uuid=:skuUuid LIMIT 1;", nativeQuery = true)
	RowValidationInvSummaries rowValidationInvSummaries(@Param("poSkuCode") String poSkuCode,@Param("skuUuid") String skuUuid);

	@Query(value = "select CASE \n" +
			"    WHEN b.wms_po_sku_code IS NULL THEN CONCAT(DATE_FORMAT(CURDATE(), '%d%m%y'),\"000001\")\n" +
			"    WHEN b.wms_po_sku_code ='' THEN CONCAT(DATE_FORMAT(CURDATE(), '%d%m%y'),\"000001\")\n" +
			"    ELSE b.wms_po_sku_code\n" +
			"    end as wmsPoSkuCode\n" +
			"from (select \"XX\" as xx\n" +
			")a left join  (\n" +
			"SELECT CONCAT(left(wms_po_sku_code,6),\n" +
			"right(CONCAT(\"00000\", cast(cast(right(wms_po_sku_code,6) as unsigned)+1 as char)),6)\n" +
			") as wms_po_sku_code\n" +
			"FROM wms_dev.inv_inventory_summaries \n" +
			"where length(wms_po_sku_code) =12\n" +
			"and left(wms_po_sku_code,6) =DATE_FORMAT(CURDATE(), '%d%m%y')\n" +
			"order by cast(right(wms_po_sku_code,6) as unsigned) desc\n" +
			"limit 1\n" +
			")b on 1=1\n", nativeQuery = true)
	PoSkuCodeStaging getWmsPoSkuCodeIncremental();

	@Query(value = "select distinct(A.sku_uuid) as uuid \n" +
			"from inv_inventory_summaries A\n" +
			"where A.warehouse= :warehouseId and A.area= :areaId and A.is_active = 1;", nativeQuery = true)
	List<String> findDistinctByWarehouseAndArea(@Param("warehouseId") String warehouseId, @Param("areaId") Long areaId);

	@Query(value = "SELECT A.sku_uuid AS skuUuid, sum(A.qty) AS totalWeight, A.uom \n" +
			"FROM inv_inventory_summaries A \n" +
			"WHERE A.warehouse = :warehouseId AND A.sku_uuid = :skuId AND A.uom = :uom \n" +
			"AND A.is_active = 1 AND (A.parent_id = 0 OR A.parent_id IS NULL) \n" +
			"AND A.area IN (SELECT id FROM inv_warehouse_area WHERE type_id = 2) \n" +
			"GROUP BY A.sku_uuid, A.uom \n" +
			"HAVING sum(A.qty) > 0", nativeQuery = true)
	TotalWeightBySku getTotalWeightBySkuRepack(@Param("warehouseId") String warehouseId, @Param("skuId") String skuId, @Param("uom") String uom);

	List<InvInventorySummaries> findAllByWarehouseAndAreaAndIsActiveTrue(String warehouse, InvWarehouseArea area);

	List<InvInventorySummaries> findAllByWarehouseAndAreaAndQtyGreaterThanAndIsActiveTrue(String warehouse, InvWarehouseArea area, Double qty);

	@Query(value = "SELECT * FROM inv_inventory_summaries A \n" +
			"WHERE A.warehouse = :warehouseId AND A.sku_uuid = :skuId AND A.uom = :uom \n" +
			"AND A.is_active = 1 AND (A.parent_id = 0 OR A.parent_id IS NULL) \n" +
			"AND A.area IN (SELECT id FROM inv_warehouse_area WHERE type_id = 2) ORDER BY inbound_date", nativeQuery = true)
	List<InvInventorySummaries> findSummariesForRepack(@Param("warehouseId") String warehouseId, @Param("skuId") String skuId, @Param("uom") String uom);

	@Query(value = "SELECT SUM(pack) FROM inv_inventory_summaries \n" +
			"WHERE warehouse = :warehouseId AND area = :areaId AND sku_uuid = :skuId", nativeQuery = true)
	Integer getRepackTotalPack(@Param("warehouseId") String warehouseId, @Param("areaId") Long areaId,
							   @Param("skuId") String skuId);


	@Query(value = "select A.warehouse as warehouse,A.sku_uuid as skuUuid,supplier_uuid as supplierUuid,uom as uom,expiry_date as expiryDate,sum(A.qty) as quantity\n" +
			"from inv_inventory_summaries A\n" +
			"inner join inv_warehouse_area B on A.area = B.id\n" +
			"where B.type_id IN :areaTypesId and A.qty > 0\n" +
			"and A.warehouse = :warehouseId  \n" +
			"group by A.warehouse,A.sku_uuid,supplier_uuid,uom,expiry_date", nativeQuery = true)
	List<SyncItem> getSyncAllSkus(@Param("warehouseId") String warehouseId,@Param("areaTypesId") List<Integer> areaTypesId );

	@Query(value = "select A.warehouse as warehouse,A.sku_uuid as skuUuid,supplier_uuid as supplierUuid,uom as uom,expiry_date as expiryDate,sum(A.qty) as quantity\n" +
			"from inv_inventory_summaries A\n" +
			"inner join inv_warehouse_area B on A.area = B.id\n" +
			"where B.type_id IN :areaTypesId and A.qty > 0\n" +
			"and A.warehouse = :warehouseId  and A.sku_uuid IN :skuIds \n" +
			"group by A.warehouse,A.sku_uuid,supplier_uuid,uom,expiry_date", nativeQuery = true)
	List<SyncItem> getSyncBySkus(@Param("warehouseId") String warehouseId,@Param("areaTypesId") List<Integer> areaTypesId,@Param("skuIds") List<String> skuIds );

	@Query(value = "select A.warehouse as warehouse,A.sku_uuid as skuUuid,supplier_uuid as supplierUuid,uom as uom,expiry_date as expiryDate,sum(A.qty) as quantity\n" +
			"from inv_inventory_summaries A\n" +
			"inner join inv_warehouse_area B on A.area = B.id\n" +
			"where B.type_id IN :areaTypesId and A.qty > 0\n" +
			"and A.warehouse = :warehouseId  and A.sku_uuid = :skuIds \n" +
			"group by A.warehouse,A.sku_uuid,supplier_uuid,uom,expiry_date", nativeQuery = true)
	List<SyncItem> getSyncBySku(@Param("warehouseId") String warehouseId,@Param("areaTypesId") List<Integer> areaTypesId,@Param("skuIds") String skuId );

	@Query(value = "select A.warehouse as warehouse,A.sku_uuid as skuUuid,supplier_uuid as supplierUuid,uom as uom,expiry_date as expiryDate,sum(A.qty) as quantity\n" +
			"from inv_inventory_summaries A\n" +
			"inner join inv_warehouse_area B on A.area = B.id\n" +
			"where B.type_id IN :areaTypesId and A.qty > 0\n" +
			"and A.warehouse IN :warehouseIds  and A.sku_uuid IN :skuIds \n" +
			"group by A.warehouse,A.sku_uuid,supplier_uuid,uom,expiry_date", nativeQuery = true)
	List<SyncItem> getSyncBySkusManyWarehouses(@Param("warehouseIds") List<String> warehouseIds,@Param("areaTypesId") List<Integer> areaTypesId,@Param("skuIds") List<String> skuIds );

	List<InvInventorySummaries> findAllByWarehouseAndAreaAndSkuUuidAndCodeGradeAndUomAndQtyGreaterThanAndIsActiveTrueOrderByExpiryDateAscInboundDateAsc(String warehouse,InvWarehouseArea area,String skuUuid,String codeGrade,String uom,Double qty);

	InvInventorySummaries findTopByWarehouseAndAreaAndSkuUuidAndCodeGradeAndQtyGreaterThanOrderByExpiryDateAscInboundDateAsc(String warehouse,InvWarehouseArea area,String skuUuid,String codeGrade,Double qty);
	List<InvInventorySummaries> findByWarehouseAndAreaAndSkuUuidAndCodeGradeAndQtyGreaterThanOrderByExpiryDateAscInboundDateAsc(String warehouse,InvWarehouseArea area,String skuUuid,String codeGrade,Double qty);

	List<InvInventorySummaries> findByIdInAndIsActiveTrue(List<Long> idList);

	@Query(value = "select a.wms_po_sku_code as poSkuCode,a.warehouse,a.area,a.sku_uuid as skuUuid,a.expiry_date as expiryDate,a.qty,\n" +
			"c.container_code as containerCode,d.pallet_code as palletCode,e.shelf_code as shelfCode,a.uom \n" +
			"from inv_inventory_summaries a\n" +
			"left join inv_location_tagging b on a.id = b.summaries_id and b.is_active = 1\n" +
			"left join inv_storage_container c on b.container_id = c.id\n" +
			"left join inv_storage_pallet d on b.pallet_id = d.id\n" +
			"left join inv_storage_shelf e on b.shelf_id = e.id\n" +
			"where a.warehouse = :warehouseId\n" +
			"and a.area = :areaId and a.sku_uuid IN :skuIds\n" +
			"and a.qty > 0\n" +
			"order by inbound_date asc, expiry_date asc", nativeQuery = true)
	List<InvSkuSummariesLocationDetail> getSkuLocationDetail(@Param("warehouseId") String warehouseId,@Param("areaId") Long areaId,@Param("skuIds") List<String> skuIds );

}
