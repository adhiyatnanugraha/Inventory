package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvStagingLocation;
import com.sayurbox.backend.persistence.projection.StagingLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public interface InvStagingLocationRepository extends JpaRepository<InvStagingLocation, Long>, JpaSpecificationExecutor<InvStagingLocation> {
    Long deleteByJobId(Long jobId);

    List<InvStagingLocation> removeByJobId(Long jobId);

    @Query(value = "select isl.id as id, isl.code_transaction as codeTransaction, isl.job_id as jobId,\n" +
            "       isl.uom as uom, isl.qty as qty, isl.summaries_source as summaries, iis.sku_uuid as skuUuid, \n " +
            "       iis.wms_po_sku_code as wmsPoSkuCode, iis.supplier_name as supplierName, iis.expiry_date as expiryDate, \n" +
            "       isl.area_container_source as areaContainerId, \n" +
            "       isl.area_pallet_source as areaPalletId, \n" +
            "       isl.area_free_container_source as areaFreeContainerId, \n" +
            "       isl.area_shelf_source as areaShelfId, \n" +
            "       isl.shelf_source as shelfId, sh.shelf_code as shelfCode, sh.usage_status as shelfUsageStatus, \n" +
            "       sh.updated_at as shelfUpdatedAt, \n" +
            "       isl.pallet_source as palletId, sp.pallet_code as palletCode, sp.usage_status as palletUsageStatus,\n" +
            "       sp.updated_at as palletUpdatedAt, \n" +
            "       isl.container_source as containerId, sc.container_code as containerCode, sc.usage_status as containerUsageStatus, \n" +
            "       sc.updated_at as containerUpdatedAt, \n" +
            "       isl.free_container_source as freeContainerId, scfree.container_code as freeContainerCode, \n" +
            "       scfree.updated_at as freeContainerUpdatedAt, scfree.usage_status as freeContainerUsageStatus \n " +
            "from inv_staging_location isl \n" +
            "left join inv_storage_shelf sh on isl.shelf_source = sh.id\n" +
            "left join inv_storage_pallet sp on isl.pallet_source = sp.id\n" +
            "left join inv_storage_container sc on isl.container_source = sc.id\n" +
            "left join inv_storage_container scfree on isl.free_container_source = scfree.id\n" +
            "left join inv_inventory_summaries iis on isl.summaries_source = iis.id \n" +
            "where isl.job_id = :jobId" , nativeQuery = true)
    List<StagingLocation> getSourceStagingLocationByJobId(@Param("jobId") Long jobId);


    @Query(value = "select isl.id as id, isl.code_transaction as codeTransaction, isl.job_id as jobId,\n" +
            "       isl.uom as uom, isl.qty as qty, isl.summaries_destination as summaries, iis.sku_uuid as skuUuid, \n " +
            "       iis.wms_po_sku_code as wmsPoSkuCode, iis.supplier_name as supplierName, iis.expiry_date as expiryDate, \n" +
            "       isl.area_container_destination as areaContainerId, \n" +
            "       isl.area_pallet_destination as areaPalletId,\n" +
            "       isl.area_free_container_destination as areaFreeContainerId,\n" +
            "       isl.area_shelf_destination as areaShelfId,\n" +
            "       isl.shelf_destination as shelfId, sh.shelf_code as shelfCode, sh.usage_status as shelfUsageStatus,\n" +
            "       sh.updated_at as shelfUpdatedAt, \n" +
            "       isl.pallet_destination as palletId, sp.pallet_code as palletCode, sp.usage_status as palletUsageStatus,\n" +
            "       sp.updated_at as palletUpdatedAt, \n" +
            "       isl.container_destination as containerId, sc.container_code as containerCode, sc.usage_status as containerUsageStatus, \n" +
            "       sc.updated_at as containerUpdatedAt, \n" +
            "       isl.free_container_destination as freeContainerId, scfree.container_code as freeContainerCode, \n" +
            "       scfree.updated_at as freeContainerUpdatedAt, scfree.usage_status as freeContainerUsageStatus \n " +
            "from inv_staging_location isl \n" +
            "left join inv_storage_shelf sh on isl.shelf_destination = sh.id\n" +
            "left join inv_storage_pallet sp on isl.pallet_destination = sp.id\n" +
            "left join inv_storage_container sc on isl.container_destination = sc.id\n" +
            "left join inv_storage_container scfree on isl.free_container_destination = scfree.id\n" +
            "left join inv_inventory_summaries iis on isl.summaries_destination = iis.id \n" +
            "where isl.job_id = :jobId" , nativeQuery = true)
    List<StagingLocation> getDestinationStagingLocationByJobId(@Param("jobId") Long jobId);


    @Query(value = "UPDATE inv_staging_location l SET l.is_active = false where l.job_id = :jobId", nativeQuery = true)
    @Modifying
    void softDeleteStagingLocationByJobId(@Param("jobId") Long jobId);

}
