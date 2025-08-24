package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvInventorySummaries;
import com.sayurbox.backend.persistence.domain.InvWarehouseArea;
import com.sayurbox.backend.persistence.projection.*;
import com.sayurbox.backend.persistence.repository.InvInventorySummariesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public class InvInventorySummariesDao {

	@Autowired
	private InvInventorySummariesRepository repository;

	public InvInventorySummaries get(Long id) {
		Optional<InvInventorySummaries> opt = repository.findById(id);
		return opt.orElse(null);
	}

	public InvInventorySummaries get(String wmsPoSkuCode, String warehouse, InvWarehouseArea area, String skuUuid, String codeGrade, Date expiryDate) {
		if (expiryDate != null) {
			return repository.getByWmsPoSkuCodeAndWarehouseAndAreaAndSkuUuidAndCodeGradeAndExpiryDate(
					wmsPoSkuCode, warehouse, area, skuUuid, codeGrade, expiryDate);
		} else {
			return repository.getByWmsPoSkuCodeAndWarehouseAndAreaAndSkuUuidAndCodeGradeAndExpiryDateIsNull(
					wmsPoSkuCode, warehouse, area, skuUuid, codeGrade);
		}
	}

	public InvInventorySummaries save(InvInventorySummaries obj) {
		return repository.save(obj);
	}

	public List<InvInventorySummaries>  saveAll(List<InvInventorySummaries> listObj) {
		return repository.saveAll(listObj);
	}

	public void delete(InvInventorySummaries obj) {
		repository.delete(obj);
	}

	public void deleteAll(List<InvInventorySummaries> objs) {
		repository.deleteAll(objs);
	}

	public List<InvInventorySummaries> findAll() {
		return repository.findAll();
	}

	public List<PoBySkuId> findPoBySkuIdStockTake(String warehouse, Long areaId, String skuId){
		return repository.getPoBySkuIdStockTake(warehouse, areaId, skuId);
	}

	public List<PoBySkuId> findPoBySkuIdStockTakeWithZero(String warehouse, Long areaId, String skuId, Boolean zeroQuantity){
		if(Boolean.TRUE.equals(zeroQuantity)){
			return repository.getPoBySkuIdStockTakeZero(warehouse, areaId, skuId);
		}else{
			return repository.getPoBySkuIdStockTake(warehouse, areaId, skuId);
		}
	}

	public List<PoBySkuId> findPoByPoSkuCodeStockTake(String warehouse, Long areaId, String wmsPoSkuCode){
		return repository.getPoByPoSkuCodeStockTake(warehouse, areaId, wmsPoSkuCode);
	}

	public List<PoBySkuId> findPoByPoSkuCodeStockMovement(String warehouse, Long areaId, String wmsPoSkuCode){
		return repository.getPoByPoSkuCodeStockMovement(warehouse, areaId, wmsPoSkuCode);
	}

	public List<PoBySkuId> getPoBySkuId(String warehouse, Long areaId, String skuId){
		return repository.getPoBySkuId(warehouse, areaId, skuId);
	}

	public List<PoBySkuId> findPoBySkuIdOutbound(String warehouse, Long areaId, String skuId){
		return repository.getPoBySkuIdOutbound(warehouse, areaId, skuId);
	}

	public List<PoBySkuId> findPoBySkuIdMovement(String warehouse, Long areaId, String skuId){
		return repository.getPoBySkuIdMovement(warehouse, areaId, skuId);
	}

	public List<PoBySkuId> findPoBySkuIdRepack(String warehouse,String skuId){
		return repository.getPoBySkuIdRepack(warehouse,skuId);
	}

	public List<PoBySkuId> findPoByPoSkuCodeRepack(String warehouse, String wmsPoSkuCode) {
		return repository.getPoByPoSkuCodeRepack(warehouse, wmsPoSkuCode);
	}

	public List<PoBySkuId> findPoBySkuIdWaste(String warehouse, String skuId){
		return repository.getPoBySkuIdWaste(warehouse, skuId);
	}

	public List<PoBySkuId> findPoBySkuIdInbound(String warehouse,String skuId){
		//masih dummy blm jelas,numpang pinjam data repack , temporary
		return repository.getPoBySkuIdRepack(warehouse,skuId);	// to do
	}

	public List<PoBySkuId> findPoBySkuIdStockTransfer(String warehouse, Long areaId, String skuId){
		return repository.getPoBySkuIdStockTransfer(warehouse, areaId, skuId);
	}

	public List<SkuSearch> searchSkuByWarehouseAndArea(String warehouse,Long area,List<String> skuIds){
		return repository.searchSkuByWarehouseAndArea(skuIds,warehouse,area);
	}

	public List<SkuSearch> searchSkuByWarehouseAndAreaAndCodeGrades(String warehouse, Long area, List<String> skuIds, List<String> codeGrades) {
		return repository.searchSkuByWarehouseAndAreaAndCodeGrades(skuIds, warehouse, area, codeGrades);
	}

	public List<RowValidationInvSummaries> rowValidationUploadInvSummaries(List<String> wmsPoSkuCodes){
		return repository.rowValidationInvSummaries(wmsPoSkuCodes);
	}

	public RowValidationInvSummaries rowValidationUploadInvSummary(String wmsPoSkuCodes){
		return repository.rowValidationInvSummaries(wmsPoSkuCodes);
	}
	public RowValidationInvSummaries rowValidationUploadInvSummary(String wmsPoSkuCodes, String skuUuid){
		return repository.rowValidationInvSummaries(wmsPoSkuCodes, skuUuid);
	}

	public List<InvInventorySummaries> findAllByWmsPoSkuCode(String wmsPoSkuCode) {
		return repository.findAllByWmsPoSkuCodeAndIsActiveTrue(wmsPoSkuCode);
	}

	public InvInventorySummaries findSkuByWarehouse(String warehouse, String skuIds){
		return repository.findSkuByWarehouse(skuIds,warehouse);
	}

	public List<InvInventorySummaries> findSkuByWarehouseArea(String warehouse,String area, String skuIds){
		return repository.findSkuByWarehouseArea(warehouse,area,skuIds);
	}

	public List<InvInventorySummaries> findSkuByWarehouseAreaWithStock(String warehouse,String area, String skuId){
		return repository.findSkuByWarehouseAreaWithStock(warehouse,area,skuId);
	}

	public List<InvInventorySummaries> findSkuByWarehouseAreaExpiryDateWithStock(String warehouse,String area, String skuId, Date expiryDate){
		return repository.findSkuByWarehouseAreaExpiryDateWithStock(warehouse, area, skuId, expiryDate);
	}

	public SkuSearch findSkuByWarehouseAndAreaAndWmsPo(String warehouse,Long area,String skuIds, String wmsPo){
		return repository.findSkuByWarehouseAndAreaAndWmsPo(skuIds,warehouse,area, wmsPo);
	}

	public InvInventorySummaries findByWmsPoSkuCodeAndWarehouseAndAreaAndSkuUuid(String wmsPoSkuCode, String warehouse, InvWarehouseArea area, String skuUuid){
		return repository.getByWmsPoSkuCodeAndWarehouseAndAreaAndSkuUuid(wmsPoSkuCode,warehouse,area,skuUuid);
	}

	public InvInventorySummaries findByWmsPoSkuCodeAndWarehouseAndAreaAndSkuUuidAndParentIdAndIsUnpack(String wmsPoSkuCode,String warehouse, InvWarehouseArea area, String skuUuid,Integer parentId,Boolean isUnpack){
		return repository.getByWmsPoSkuCodeAndWarehouseAndAreaAndSkuUuidAndParentIdAndIsUnpack(wmsPoSkuCode,warehouse,area,skuUuid,parentId,isUnpack);
	}

	public PoSkuCodeStaging getWmsPoSkuCodeIncremental()
	{
		return repository.getWmsPoSkuCodeIncremental();
	}

	public List<String>findDistinctByWarehouseAndArea(String warehouse,Long area){
		return repository.findDistinctByWarehouseAndArea(warehouse,area);
	}

	public TotalWeightBySku findTotalWeightBySkuRepack(String warehouseId, String skuId, String uom) {
		return repository.getTotalWeightBySkuRepack(warehouseId, skuId, uom);
	}

	public List<InvInventorySummaries> findSummariesForRepack(String warehouseId, String skuId, String uom) {
		return repository.findSummariesForRepack(warehouseId, skuId, uom);
	}

	public List<InvInventorySummaries>findAllByWarehouseAndAreaAndIsActive(String warehouse,InvWarehouseArea area){
		return repository.findAllByWarehouseAndAreaAndQtyGreaterThanAndIsActiveTrue(warehouse,area,0.0);
	}

	public Integer getRepackTotalPack(String warehouseId, Long areaId, String skuId){
		return repository.getRepackTotalPack(warehouseId, areaId, skuId);
	}

	public List<SyncItem> getSyncAllSkus(String warehouseId, List<Integer> areaTypesId){
		return repository.getSyncAllSkus(warehouseId, areaTypesId);
	}

	public List<SyncItem> getSyncBySkus(String warehouseId, List<Integer> areaTypesId, List<String> skuids){
		return repository.getSyncBySkus(warehouseId, areaTypesId, skuids);
	}

	public List<SyncItem> getSyncBySku(String warehouseId, List<Integer> areaTypesId, String skuId){
		return repository.getSyncBySku(warehouseId, areaTypesId, skuId);
	}

	public List<SyncItem> getSyncBySkuManyWarehouses(List<String> warehouseIds, List<Integer> areaTypesId, List<String> skuids){
		return repository.getSyncBySkusManyWarehouses(warehouseIds, areaTypesId, skuids);
	}

	public List<InvInventorySummaries>getAvailableOutboundListInvSummaries(String warehouse,InvWarehouseArea area,String skuUUid,String codeGrade,String uom){
		return repository.findAllByWarehouseAndAreaAndSkuUuidAndCodeGradeAndUomAndQtyGreaterThanAndIsActiveTrueOrderByExpiryDateAscInboundDateAsc(warehouse,area,skuUUid,codeGrade,uom,0.0);
	}

	public InvInventorySummaries getSummariesForMovement(String warehouse,InvWarehouseArea area,String skuUuid,String codeGrade){
		return repository.findTopByWarehouseAndAreaAndSkuUuidAndCodeGradeAndQtyGreaterThanOrderByExpiryDateAscInboundDateAsc(warehouse,area,skuUuid,codeGrade,0.0);
	}

	public List<InvInventorySummaries> getListSummariesForMovement(String warehouse,InvWarehouseArea area,String skuUuid,String codeGrade){
		return repository.findByWarehouseAndAreaAndSkuUuidAndCodeGradeAndQtyGreaterThanOrderByExpiryDateAscInboundDateAsc(warehouse,area,skuUuid,codeGrade,0.0);
	}

	public List<InvInventorySummaries> findByIdInAndIsActiveTrue(List<Long> idList) {
		return repository.findByIdInAndIsActiveTrue(idList);
	}

	public List<InvSkuSummariesLocationDetail> findLocationBySkuUuids(List<String> idList,String warehouse,Long area) {
		return repository.getSkuLocationDetail(warehouse,area,idList);
	}
}
