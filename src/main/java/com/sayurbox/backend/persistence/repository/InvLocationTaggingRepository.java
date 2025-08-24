package com.sayurbox.backend.persistence.repository;


import com.sayurbox.backend.persistence.domain.InvLocationTagging;
import com.sayurbox.backend.persistence.projection.LocationScan;
import com.sayurbox.backend.persistence.projection.LocationSkuSummariesScan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public interface InvLocationTaggingRepository extends JpaRepository<InvLocationTagging, Long>, JpaSpecificationExecutor<InvLocationTagging> {


    @Query(value = "SELECT l.container_id as id, \n" +
            "l.summaries_id as summariesId, \n" +
            "l.uom as uom, \n " +
            "c.container_code as code, \n" +
            "p.pallet_code as parentCode, \n" +
            "a.id as areaId, \n" +
            "a.area_name as areaName \n" +
            "FROM inv_location_tagging l \n" +
            "JOIN inv_storage_container c ON l.container_id = c.id \n" +
            "JOIN inv_warehouse_area a ON l.area_id = a.id \n" +
            "LEFT JOIN inv_storage_pallet p ON l.pallet_id = p.id \n" +
            "WHERE l.container_id = :containerId AND l.is_active = true LIMIT 1 ", nativeQuery = true)
    LocationScan getLocationContainer(@Param("containerId") Long containerId);

    @Query(value = "SELECT p.pallet_code as code, \n" +
            "l.pallet_id as id, \n" +
            "l.uom as uom, \n" +
            "s.shelf_code as parentCode, \n" +
            "a.id as areaId, \n" +
            "a.area_name as areaName \n" +
            "FROM inv_location_tagging l \n" +
            "JOIN inv_storage_pallet p ON l.pallet_id = p.id \n" +
            "JOIN inv_warehouse_area a ON l.area_id = a.id \n" +
            "LEFT JOIN inv_storage_shelf s ON l.shelf_id = s.id \n" +
            "WHERE l.pallet_id = :palletId LIMIT 1", nativeQuery = true)
    LocationScan getLocationPallet(@Param("palletId") Long palletId);

    @Query(value = "SELECT s.shelf_code as code, \n" +
            "l.shelf_id as id, \n" +
            "l.uom as uom, \n" +
            "a.id as areaId, \n" +
            "a.area_name as areaName \n" +
            "FROM inv_location_tagging l \n" +
            "JOIN inv_storage_shelf s ON l.shelf_id = s.id \n" +
            "JOIN inv_warehouse_area a ON l.area_id = a.id \n" +
            "WHERE l.shelf_id = :shelfId LIMIT 1", nativeQuery = true)
    LocationScan getLocationShelf(@Param("shelfId") Long shelfId);

    @Query(value = "SELECT s.id as id, \n" +
            "s.sku_uuid as skuUuid, \n" +
            "s.supplier_name as supplierName, \n" +
            "s.wms_po_sku_code as wmsPoSkuCode, \n " +
            "s.expiry_date as expiryDate, \n " +
            "l.qty as qty, l.uom as uom \n" +
            "from inv_location_tagging l \n" +
            "join inv_inventory_summaries s on l.summaries_id = s.id \n" +
            "where l.summaries_id = :summariesId and l.container_id = :containerId", nativeQuery = true)
    LocationSkuSummariesScan getSkuLocationSummariesBySummariesIdAndContainerId(@Param("summariesId") Long summariesId,
                                                                                @Param("containerId") Long containerId);

    List<InvLocationTagging> getInvLocationTaggingByContainerInAndIsActiveTrue(List<Long> containerIdList);


    List<InvLocationTagging> findByPalletAndIsActiveTrue(Long pallet);

    List<InvLocationTagging> findByContainerAndIsActiveTrue(Long container);

    List<InvLocationTagging> findByShelfAndIsActiveTrue(Long shelf);

    List<InvLocationTagging> findByPalletAndShelf(Long pallet, Long shelf);

}
