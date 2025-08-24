package com.sayurbox.backend.service;

import com.sayurbox.backend.dto.*;
import com.sayurbox.backend.persistence.dao.*;
import com.sayurbox.backend.persistence.domain.*;
import com.sayurbox.backend.persistence.projection.PoBySkuId;
import com.sayurbox.backend.persistence.projection.SkuSearch;
import com.sayurbox.backend.request.JobPostRequest;
import com.sayurbox.backend.request.JobPostResponse;
import com.sayurbox.backend.util.Constants;
import com.sayurbox.backend.util.Utilities;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.sayurbox.backend.util.Constants.*;
import static com.sayurbox.backend.util.Constants.MOVEMENT_PAYLOAD;

@Service
@Slf4j
public class StockMovementService extends BaseService {
	@Autowired
	private OssService ossService;

	@Autowired
	private InventoryService inventoryService;

	@Autowired
	private InvStagingJobDao invStagingJobDao;

	@Autowired
	private InvStagingDao invStagingDao;

	@Autowired
	private InvInventoryHistoryDao invInventoryHistoryDao;

	@Autowired
	private InvInventorySummariesDao invInventorySummariesDao;

	@Autowired
	private InvWarehouseAreaDao invWarehouseAreaDao;

	@Autowired
	private InvTargetMovementDao invTargetMovementDao;

	@Autowired
	private StockBalanceService stockBalanceService;

	@Autowired
	private RedisService redisService;

	private List<InvInventoryHistory> saveInvHistory(List<InvStaging> listStaging,String email){

		List<InvInventoryHistory> listInventoryHistory = new ArrayList<>();
		for (InvStaging stagingItem: listStaging){
			var itemInvHistory = new InvInventoryHistory();
			var invStagingJob = stagingItem.getInvStagingJob();
			Long areaSourceId = invStagingJob.getAreaSource().getId();
			Long areaDestinationId = invStagingJob.getAreaDestination().getId();
			String warehouse = invStagingJob.getWarehouseSource();
			String poSkuCode = stagingItem.getWmsPoSkuCode();
			var supplierId = "";
			var supplierName = "";
			String uom = Utilities.isBlank(stagingItem.getUom())?"":stagingItem.getUom();
			List<InvInventorySummaries> listInvSumarries = invInventorySummariesDao.findAllByWmsPoSkuCode(poSkuCode);

			if(Boolean.FALSE.equals(listInvSumarries.isEmpty())){
				supplierId = listInvSumarries.get(0).getSupplierUuid();
				supplierName = listInvSumarries.get(0).getSupplierName();
			}

			itemInvHistory.setAreaDestination(areaDestinationId);
			itemInvHistory.setAreaSource(areaSourceId);
			itemInvHistory.setCodeGrade(stagingItem.getCodeGrade());
			itemInvHistory.setCodeTransaction(CODE_TRANSACTION_STOCK_MOVEMENT);
			itemInvHistory.setExpiryDate(stagingItem.getExpiryDate());
			itemInvHistory.setInboundDate(stagingItem.getInboundDate());
			itemInvHistory.setInvStaging(stagingItem);
			itemInvHistory.setQty(stagingItem.getQty());
			itemInvHistory.setRipenessLevel(stagingItem.getRipenessLevel());
			itemInvHistory.setSkuUuid(stagingItem.getSkuUuid());
			itemInvHistory.setSupplierName(supplierName);
			itemInvHistory.setSupplierUuid(supplierId);
			itemInvHistory.setUom(uom);
			itemInvHistory.setWarehouseDestination(warehouse);
			itemInvHistory.setWarehouseSource(warehouse);
			itemInvHistory.setWmsPoSkuCode(poSkuCode);
			itemInvHistory.setCreatedAt(Utilities.getCurrentDateTime());
			itemInvHistory.setCreatedBy(email);
			if(Utilities.isNotBlank(stagingItem.getUploadPhotos()))
				itemInvHistory.setUploadPhotos(stagingItem.getUploadPhotos());
			else
				itemInvHistory.setPhotos(stagingItem.getPhotos());

			itemInvHistory.setNote(stagingItem.getNote());
			itemInvHistory.setReason(stagingItem.getReason());
			listInventoryHistory.add(itemInvHistory);
		}

		return invInventoryHistoryDao.saveAll(listInventoryHistory);
	}

	private List<InvInventoryHistory> saveInvHistory(JobSheetDto jobPost,String email){
		List<InvInventoryHistory> listInventoryHistory = new ArrayList<>();
		List<PoSkuDto> poList = jobPost.getList();
		for(PoSkuDto itemPoSku:poList){
			String skuUuid = itemPoSku.getSkuUuid();
			String uom = itemPoSku.getUnitOfMeassures();
			List<PoInboundWeightDto> listInboundWeight = itemPoSku.getPoList();
			for(PoInboundWeightDto poInboundWeight:listInboundWeight){
				String poSkuCode = poInboundWeight.getWmsPoSkuCode();
				if(Utilities.isNotBlank(poSkuCode) && Utilities.isNotBlank(skuUuid)){
					Long expiryDate = poInboundWeight.getExpiryDate();
					Long inboundDate = poInboundWeight.getInboundDate();
					String supplierUuid = poInboundWeight.getSupplierId();
					String supplierName = poInboundWeight.getSupplierName();

					List<PoItemWeightDto> listSkuItem = poInboundWeight.getItemList();
					if(Utilities.isNotBlank(listSkuItem)){
						for (PoItemWeightDto skuItemWeight : listSkuItem){
							String codeGrade = determineCodeGrade(skuItemWeight, skuUuid, jobPost.getAreaDestination());

							Integer ripenessLevel = null;
							if (codeGrade.equals(CODE_GRADE_WASTE) || codeGrade.equals(CODE_GRADE_SEMI_WASTE)) {
								ripenessLevel = 0;
							} else {
								if (Utilities.isNotBlank(skuItemWeight.getRipeness())) {
									if (skuItemWeight.getRipeness().getValue() != null) {
										ripenessLevel = Integer.parseInt(skuItemWeight.getRipeness().getValue());
									} else {
										ripenessLevel = 0;
									}
								} else {
									ripenessLevel = 0;
								}
							}

							Double qty = Utilities.isBlank(skuItemWeight.getQty()) ? null : skuItemWeight.getQty();
							Integer pack = Utilities.isBlank(skuItemWeight.getPack()) ? null : skuItemWeight.getPack();
							String reason;
							if(Utilities.isBlank(skuItemWeight.getReason())){
								reason = null;
							}else{
								reason = (Utilities.isBlank(skuItemWeight.getReason().getValue()) ? null : skuItemWeight.getReason().getValue());
							}

							var itemInvHistory = new InvInventoryHistory();
							itemInvHistory.setAreaDestination(jobPost.getAreaDestination());
							itemInvHistory.setAreaSource(jobPost.getAreaSource());
							itemInvHistory.setCodeGrade(codeGrade);
							itemInvHistory.setCodeTransaction(CODE_TRANSACTION_STOCK_MOVEMENT);
							itemInvHistory.setExpiryDate(expiryDate != null ? new Date(expiryDate) : null);
							itemInvHistory.setInboundDate(inboundDate != null ? new Date(inboundDate) : null);
							itemInvHistory.setQty(qty);
							itemInvHistory.setRipenessLevel(ripenessLevel);
							itemInvHistory.setSkuUuid(skuUuid);
							itemInvHistory.setSupplierName(supplierName);
							itemInvHistory.setSupplierUuid(supplierUuid);
							itemInvHistory.setUom(uom);
							itemInvHistory.setWarehouseDestination(jobPost.getWarehouseDestination());
							itemInvHistory.setWarehouseSource(jobPost.getWarehouseSource());
							itemInvHistory.setWmsPoSkuCode(poSkuCode);
							if(Utilities.isNotBlank(skuItemWeight.getUploadPhoto()))
								itemInvHistory.setUploadPhotos(skuItemWeight.getUploadPhoto());
							else
								itemInvHistory.setPhotos(itemPoSku.getPhoto());

							itemInvHistory.setNote(skuItemWeight.getNote());
							itemInvHistory.setReason(reason);
							itemInvHistory.setPack(pack);
							itemInvHistory.setCreatedAt(Utilities.getCurrentDateTime());
							itemInvHistory.setCreatedBy(email);
							listInventoryHistory.add(itemInvHistory);
						}
					}
				}
			}
		}
		return invInventoryHistoryDao.saveAll(listInventoryHistory);
	}

	private List<InvInventorySummaries> saveSummaries(List<InvInventoryHistory> invHistories, String email){
		var movementTargetDate = determineTargetMovement();
		Map<String, InvInventorySummaries> movementMap = new HashMap<>();
		for(InvInventoryHistory invInventoryHistory : invHistories) {
			Long areaSourceId = invInventoryHistory.getAreaSource();
			Long areaDestinationId = invInventoryHistory.getAreaDestination();
			String poWmsSkuCode = invInventoryHistory.getWmsPoSkuCode();
			String warehouse = invInventoryHistory.getWarehouseDestination();
			String codeGrade = invInventoryHistory.getCodeGrade();
			String codeGradeS;
			String codeGradeD;

			Double previousQtyAreaSource = 0D;
			Double afterQtyAreaSource = 0D;
			Double previousQtyAreaDestination;
			Double afterQtyAreaDestination;

			String skuUuid = invInventoryHistory.getSkuUuid();
			var invAreaSource = invWarehouseAreaDao.get(areaSourceId);

			InvWarehouseArea invAreaDestination;
			if(codeGrade.equals(CODE_GRADE_WASTE) || codeGrade.equals(CODE_GRADE_SEMI_WASTE)) {
				invAreaDestination = invWarehouseAreaDao.getByWarehouseUuidAndTypeId(invInventoryHistory.getWarehouseSource(), WAREHOUSE_AREA_WASTE_TYPE_ID);
				codeGradeS = skuUuid;
			} else {
				invAreaDestination = invWarehouseAreaDao.get(areaDestinationId);
				codeGradeS = codeGrade;
			}
			codeGradeD = codeGrade;

			String mapKeySource = poWmsSkuCode + "#" + warehouse + "#" + areaSourceId + "#" + skuUuid + "#" + codeGradeS
					+ (invInventoryHistory.getExpiryDate() != null ? "#" + dateFormat.format(invInventoryHistory.getExpiryDate()) : "");
			logger.info("mapKeySource : {}", mapKeySource);

			String mapKeyDestination = poWmsSkuCode + "#" + warehouse + "#" + invAreaDestination.getId() + "#" + skuUuid + "#" + codeGradeD
					+ (invInventoryHistory.getExpiryDate() != null ? "#" + dateFormat.format(invInventoryHistory.getExpiryDate()) : "");
			logger.info("mapKeyDestination : {}", mapKeyDestination);

			var invSummariesSource = invInventorySummariesDao.get(poWmsSkuCode,
					warehouse, invAreaSource, skuUuid, codeGradeS, invInventoryHistory.getExpiryDate());

			var invSummariesDestination = invInventorySummariesDao.get(poWmsSkuCode,
					warehouse, invAreaDestination, skuUuid, codeGradeD, invInventoryHistory.getExpiryDate());

			// source
			if (movementMap.get(mapKeySource) != null) {
				if (Utilities.isNotBlank(invSummariesSource)) {
					previousQtyAreaSource = invSummariesSource.getQty();
					afterQtyAreaSource = invSummariesSource.getQty() - invInventoryHistory.getQty();

					movementMap.get(mapKeySource).setQty(movementMap.get(mapKeySource).getQty() - invInventoryHistory.getQty());
				}
			} else {
				if (Utilities.isNotBlank(invSummariesSource)) {
					previousQtyAreaSource = invSummariesSource.getQty();
					afterQtyAreaSource = invSummariesSource.getQty() - invInventoryHistory.getQty();

					invSummariesSource.setQty(invSummariesSource.getQty() - invInventoryHistory.getQty());
					invSummariesSource.setUpdatedBy(email);
					invSummariesSource.setUpdatedAt(Utilities.getCurrentDateTime());
					movementMap.put(mapKeySource, invSummariesSource);
				}
			}

			//destination
			if (movementMap.get(mapKeyDestination) != null) {
				previousQtyAreaDestination = invSummariesDestination.getQty();
				afterQtyAreaDestination = invSummariesDestination.getQty() + invInventoryHistory.getQty();

				movementMap.get(mapKeyDestination).setQty(movementMap.get(mapKeyDestination).getQty() + invInventoryHistory.getQty());
			} else {
				if (Utilities.isNotBlank(invSummariesDestination)) {
					previousQtyAreaDestination = invSummariesDestination.getQty();
					afterQtyAreaDestination = invSummariesDestination.getQty() + invInventoryHistory.getQty();

					invSummariesDestination.setQty(invSummariesDestination.getQty() + invInventoryHistory.getQty());
					invSummariesDestination.setUpdatedBy(email);
					invSummariesDestination.setUpdatedAt(Utilities.getCurrentDateTime());
					movementMap.put(mapKeyDestination, invSummariesDestination);
				} else {
					previousQtyAreaDestination = 0D;
					afterQtyAreaDestination = invInventoryHistory.getQty();

					invSummariesDestination = new InvInventorySummaries();
					invSummariesDestination.setWarehouse(warehouse);
					invSummariesDestination.setWmsPoSkuCode(poWmsSkuCode);
					invSummariesDestination.setCodeGrade(codeGradeD);
					invSummariesDestination.setExpiryDate(invInventoryHistory.getExpiryDate());
					invSummariesDestination.setArea(invAreaDestination);
					invSummariesDestination.setSkuUuid(invInventoryHistory.getSkuUuid());
					invSummariesDestination.setQty(invInventoryHistory.getQty());
					invSummariesDestination.setInboundDate(invInventoryHistory.getInboundDate());
					invSummariesDestination.setIsActive(true);
					invSummariesDestination.setSupplierName(invInventoryHistory.getSupplierName());
					invSummariesDestination.setSupplierUuid(invInventoryHistory.getSupplierUuid());
					invSummariesDestination.setUom(invInventoryHistory.getUom());
					invSummariesDestination.setCreatedAt(Utilities.getCurrentDateTime());
					invSummariesDestination.setCreatedBy(email);
					invSummariesDestination.setPhotos(invInventoryHistory.getPhotos());
					invSummariesDestination.setNote(invInventoryHistory.getNote());
					invInventorySummariesDao.save(invSummariesDestination);
					movementMap.put(mapKeyDestination, invSummariesDestination);
				}
			}

			// save stock balance
			stockBalanceService.save(invInventoryHistory, invSummariesSource, invSummariesDestination, previousQtyAreaSource, afterQtyAreaSource,
					previousQtyAreaDestination, afterQtyAreaDestination, CODE_TRANSACTION_STOCK_MOVEMENT, email);

			// save target movement
			saveTargetMovement(invInventoryHistory.getWarehouseSource(), skuUuid, movementTargetDate, invInventoryHistory.getQty(), email);
		}

		return invInventorySummariesDao.saveAll(new ArrayList<>(movementMap.values()));
	}

	public void saveTargetMovement(String warehouse, String skuUuid, Date targetDate, Double moveQty, String email) {
		var invTargetMovement = invTargetMovementDao.get(warehouse, skuUuid, targetDate);
		logger.info("InvTargetMovement : {}", invTargetMovement);
		logger.info("Move Qty : {}", moveQty);

		if(invTargetMovement != null) {
			invTargetMovement.setTotalMove(invTargetMovement.getTotalMove() + moveQty);
			invTargetMovement.setUpdatedAt(Utilities.getCurrentDateTime());
			invTargetMovement.setUpdatedBy(email);
			invTargetMovementDao.save(invTargetMovement);
		}
	}

	public Date determineTargetMovement() {
		var createdDate = Utilities.getCurrentDateTime();
		Date todayAtCutOffHour = Utilities.getTodayAt(propertyConfig.getStockMovementCutOffHour());

		if(createdDate.before(todayAtCutOffHour)) {
			return Utilities.getTodayDate();
		} else {
			return Utilities.getTomorrowDate();
		}
	}

	public JobSheetDto saveStockMovement(JobSheetDto jobPost, String email)
	{
		return inventoryService.saveStaging(jobPost,0,email,CODE_TRANSACTION_STOCK_MOVEMENT);
	}

	public void saveStockBalance(List<InvInventoryHistory> invHistories, String email){
		var movementBalanceMaps = (Map<String,InvStockBalance>) redisService.getValue(MOVEMENT_STOCKBALANCE);

		for(InvInventoryHistory invInventoryHistory : invHistories) {
			Long areaSourceId = invInventoryHistory.getAreaSource();
			Long areaDestinationId = invInventoryHistory.getAreaDestination();
			String skuUuid = invInventoryHistory.getSkuUuid();
			String poWmsSkuCode = invInventoryHistory.getWmsPoSkuCode();
			String warehouse = invInventoryHistory.getWarehouseDestination();
			String codeGrade = invInventoryHistory.getCodeGrade();
			String codeGradeS;
			String codeGradeD;

			Long expiryDate = Utilities.isNotBlank(invInventoryHistory.getExpiryDate())?invInventoryHistory.getExpiryDate().getTime():null;

			if(codeGrade.equals(CODE_GRADE_WASTE) || codeGrade.equals(CODE_GRADE_SEMI_WASTE)) {
				codeGradeS = skuUuid;
			} else {

				codeGradeS = codeGrade;
			}
			codeGradeD = codeGrade;

			String mapKeyStockBalance = poWmsSkuCode+ "#" + warehouse + "#" + skuUuid + "#" + areaSourceId + "#" + areaDestinationId + "#"
					+ invInventoryHistory.getQty() +  "#" + codeGradeS + "#" + codeGradeD + "#" + (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");

			if(Utilities.isNotBlank(movementBalanceMaps.get(mapKeyStockBalance))){
				movementBalanceMaps.get(mapKeyStockBalance).setHistory(invInventoryHistory);
				Double fromToQty = invInventoryHistory != null ? invInventoryHistory.getQty() : null;
				movementBalanceMaps.get(mapKeyStockBalance).setFromToQty(fromToQty);
			}

		}

		stockBalanceService.saveAll(new ArrayList<>(movementBalanceMaps.values()));
	}

	public Map<String,InvTargetMovement> getTargetMovement(String warehouse,Date  targetDate){
		var listTargetMovement = invTargetMovementDao.getByWarehouseAndTargetDate(warehouse,targetDate);

		if(Utilities.isBlank(listTargetMovement))
			return null;


		Map<String,InvTargetMovement> targetMap = new HashMap<>();
		for(InvTargetMovement targetMovement:listTargetMovement){
			var skuUuid = targetMovement.getSkuUuid();
			var mapKey = warehouse + "#" + skuUuid + "#" + targetDate;
			targetMap.put(mapKey,targetMovement);
		}
		return targetMap;

	}

	public void saveTargetMovement(List<InvInventoryHistory> invHistories, String email,String warehouse){
		var movementTargetDate = determineTargetMovement();
		Map<String,InvTargetMovement> mapTargetMovement = new HashMap<>();

		var mapInvTargetMovement = getTargetMovement(warehouse,movementTargetDate);
		if(Utilities.isNotBlank(mapInvTargetMovement)) {
			for (InvInventoryHistory invInventoryHistory : invHistories) {
				String skuUuid = invInventoryHistory.getSkuUuid();

				String mapKey = warehouse + "#" + skuUuid + '#' + movementTargetDate;
				// save target movement
				var invTargetMovement = mapInvTargetMovement.get(mapKey);  //invTargetMovementDao.get(warehouse, skuUuid, movementTargetDate);
				Double moveQty = invInventoryHistory.getQty();
				logger.info("Move Qty : {}", moveQty);

				if (invTargetMovement != null) {
					logger.info("InvTargetMovement : {}", invTargetMovement);
					if (Utilities.isNotBlank(mapTargetMovement.get(mapKey))) {
						invTargetMovement.setTotalMove(mapTargetMovement.get(mapKey).getTotalMove() + moveQty);
						invTargetMovement.setUpdatedAt(Utilities.getCurrentDateTime());
						invTargetMovement.setUpdatedBy(email);
					} else {
						invTargetMovement.setTotalMove(invTargetMovement.getTotalMove() + moveQty);
						invTargetMovement.setUpdatedAt(Utilities.getCurrentDateTime());
						invTargetMovement.setUpdatedBy(email);
						mapTargetMovement.put(mapKey, invTargetMovement);
					}
				}
			}

			if (Utilities.isNotBlank(mapTargetMovement) && Boolean.FALSE.equals(mapTargetMovement.values().isEmpty())) {
				invTargetMovementDao.saveAll(new ArrayList<>(mapTargetMovement.values()));
			}
		}
	}

	private List<InvInventorySummaries> saveNewSummaries(JobSheetDto jobPost, String email){
		var movementTargetDate = determineTargetMovement();
		logger.info("movementTargetDate : {}", movementTargetDate);
		Map<String, InvInventorySummaries> movementMap = new HashMap<>();
		Map<String,InvStockBalance> stockBalanceMap = new HashMap<>();

		List<PoSkuDto> poList = jobPost.getList();
		Long areaSourceId = jobPost.getAreaSource();
		Long areaDestinationId = jobPost.getAreaDestination();
		String warehouse = jobPost.getWarehouseSource();

		var invAreaSource = inventoryService.getWarehouseAreaById(areaSourceId);

		for(PoSkuDto itemPoSku:poList){
			String skuUuid = itemPoSku.getSkuUuid();
			String uom = itemPoSku.getUnitOfMeassures();
			List<PoInboundWeightDto> listInboundWeight = itemPoSku.getPoList();
			for(PoInboundWeightDto poInboundWeight:listInboundWeight){
				String poSkuCode = poInboundWeight.getWmsPoSkuCode();
				if(Utilities.isNotBlank(poSkuCode) && Utilities.isNotBlank(skuUuid)){
					Long expiryDate = poInboundWeight.getExpiryDate();
					Long inboundDate = poInboundWeight.getInboundDate();
					String supplierUuid = poInboundWeight.getSupplierId();
					String supplierName = poInboundWeight.getSupplierName();

					List<PoItemWeightDto> listSkuItem = poInboundWeight.getItemList();

					if(Utilities.isNotBlank(listSkuItem)){
						Double previousQtyAreaSource = 0D;
						double afterQtyAreaSource = 0D;
						Double previousQtyAreaDestination;
						Double afterQtyAreaDestination;

						for (PoItemWeightDto skuItemWeight : listSkuItem){

							InvStockBalance stockBalance = new InvStockBalance();

							String codeGradeS;
							String codeGradeD;
							String codeGrade;

							if(Utilities.isBlank(skuItemWeight.getGrade())){
								codeGrade = itemPoSku.getSkuUuid();
								codeGradeS = codeGrade;
							}else{
								codeGrade = skuItemWeight.getGrade().getValue();
								if(codeGrade.equals(CODE_GRADE_WASTE) || codeGrade.equals(CODE_GRADE_SEMI_WASTE)){
									codeGradeS = skuUuid;
								}
								else{
									codeGradeS = codeGrade;
								}
							}
							codeGradeD = codeGrade;

							InvWarehouseArea invAreaDestination = null;
							if(Utilities.isNotBlank(codeGrade)){
								if(codeGrade.equals(CODE_GRADE_WASTE) || codeGrade.equals(CODE_GRADE_SEMI_WASTE)){
									invAreaDestination = inventoryService.getAreaByWarehouseUuidAndTypeId(warehouse,WAREHOUSE_AREA_WASTE_TYPE_ID);
								}
								else{
									invAreaDestination = inventoryService.getWarehouseAreaById(areaDestinationId);
								}
							}


							String mapKeySource = poSkuCode + "#" + warehouse + "#" + areaSourceId + "#" + skuUuid + "#" + codeGradeS
									+ (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");
							logger.info("mapKeySource : {}", mapKeySource);

							String mapKeyDestination = poSkuCode + "#" + warehouse + "#" + areaDestinationId + "#" + skuUuid + "#" + codeGradeD
									+ (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");
							logger.info("mapKeyDestination : {}", mapKeyDestination);


							String mapKeyStockBalance = poSkuCode+ "#" + warehouse + "#" + skuUuid + "#" + areaSourceId + "#" + areaDestinationId + "#"
									+ skuItemWeight.getQty() + "#" + codeGradeS + "#" + codeGradeD + "#" + (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");


							logger.info("po sku code:{}",poSkuCode);
							logger.info("warehouse:{}",warehouse);
							logger.info("inv area source:{}",invAreaSource);
							logger.info("sku uuid:{}",skuUuid);
							logger.info("codegrade:{}",codeGradeS);
							logger.info("expired date:{}",expiryDate);


							var invSummariesSource = invInventorySummariesDao.get(poSkuCode,
									warehouse, invAreaSource, skuUuid, codeGradeS, Utilities.isNotBlank(poInboundWeight.getExpiryDate())?new Date(expiryDate):null);
							log.info("save summariesnnnnnnnn invSummariesSource ori qty:{}",invSummariesSource.getQty());

							var invSummariesDestination = invInventorySummariesDao.get(poSkuCode,
									warehouse, invAreaDestination, skuUuid, codeGradeD, Utilities.isNotBlank(poInboundWeight.getExpiryDate())? new Date(expiryDate):null);

							// source
							if (movementMap.get(mapKeySource) != null) {
								if (Utilities.isNotBlank(invSummariesSource)) {
									previousQtyAreaSource = movementMap.get(mapKeySource).getQty();
									afterQtyAreaSource = movementMap.get(mapKeySource).getQty() - - skuItemWeight.getQty();

									movementMap.get(mapKeySource).setQty(movementMap.get(mapKeySource).getQty() - skuItemWeight.getQty());
								}
							}
							else {
								if (Utilities.isNotBlank(invSummariesSource)) {

									previousQtyAreaSource = invSummariesSource.getQty();
									afterQtyAreaSource = invSummariesSource.getQty() - skuItemWeight.getQty();

									invSummariesSource.setQty(invSummariesSource.getQty() - skuItemWeight.getQty());
									invSummariesSource.setUpdatedBy(email);
									invSummariesSource.setUpdatedAt(Utilities.getCurrentDateTime());
									movementMap.put(mapKeySource, invSummariesSource);
								}
							}

							//destination
							if (movementMap.get(mapKeyDestination) != null) {
								previousQtyAreaDestination = movementMap.get(mapKeyDestination).getQty();
								afterQtyAreaDestination = movementMap.get(mapKeyDestination).getQty() + skuItemWeight.getQty();

								movementMap.get(mapKeyDestination).setQty(movementMap.get(mapKeyDestination).getQty() + skuItemWeight.getQty());
							}
							else {
								if (Utilities.isNotBlank(invSummariesDestination)) {

									previousQtyAreaDestination = invSummariesDestination.getQty();
									afterQtyAreaDestination = invSummariesDestination.getQty() + skuItemWeight.getQty();

									invSummariesDestination.setQty(invSummariesDestination.getQty() + skuItemWeight.getQty());
									invSummariesDestination.setUpdatedBy(email);
									invSummariesDestination.setUpdatedAt(Utilities.getCurrentDateTime());
								}
								else {

									previousQtyAreaDestination = 0D;
									afterQtyAreaDestination = skuItemWeight.getQty();

									invSummariesDestination = new InvInventorySummaries();
									invSummariesDestination.setWarehouse(warehouse);
									invSummariesDestination.setWmsPoSkuCode(poSkuCode);
									invSummariesDestination.setCodeGrade(codeGradeD);
									invSummariesDestination.setExpiryDate(Utilities.isNotBlank(poInboundWeight.getExpiryDate())? new Date(expiryDate):null);
									invSummariesDestination.setArea(invAreaDestination);
									invSummariesDestination.setSkuUuid(skuUuid);
									invSummariesDestination.setQty(skuItemWeight.getQty());
									invSummariesDestination.setInboundDate(new Date(inboundDate));
									invSummariesDestination.setIsActive(true);
									invSummariesDestination.setSupplierName(supplierName);
									invSummariesDestination.setSupplierUuid(supplierUuid);
									invSummariesDestination.setUom(uom);
									invSummariesDestination.setCreatedAt(Utilities.getCurrentDateTime());
									invSummariesDestination.setCreatedBy(email);

								}
								movementMap.put(mapKeyDestination, invSummariesDestination);
							}


							// stock balance
							stockBalance.setPreviousQtyAreaSource(previousQtyAreaSource);
							stockBalance.setAfterQtyAreaSource(afterQtyAreaSource);
							stockBalance.setPreviousQtyAreaDestination(previousQtyAreaDestination);
							stockBalance.setAfterQtyAreaDestination(afterQtyAreaDestination);
							stockBalance.setSummariesSource(invSummariesSource);
							stockBalance.setSummariesDestination(invSummariesDestination);
							stockBalance.setCodeTransaction(CODE_TRANSACTION_STOCK_MOVEMENT);
							stockBalance.setCreatedBy(email);
							stockBalance.setCreatedAt(Utilities.getCurrentDateTime());
							stockBalance.setUpdatedBy(email);
							stockBalance.setUpdatedAt(Utilities.getCurrentDateTime());
							stockBalanceMap.put(mapKeyStockBalance,stockBalance);
						}
					}
				}
			}
		}

		var results = invInventorySummariesDao.saveAll(new ArrayList<>(movementMap.values()));
		if(Utilities.isNotBlank(results) && Boolean.FALSE.equals(results.isEmpty()))
			redisService.setValue(MOVEMENT_STOCKBALANCE,stockBalanceMap,2L, TimeUnit.MINUTES);

		return results;
	}

	private Boolean validateUploadStockMovement(JobSheetDto jobPost){
		boolean success = Boolean.TRUE;
		var isWithoutPO = Boolean.FALSE;
		List<PoSkuDto> listPoSku = jobPost.getList();

		var invWarehouseAreaOri = inventoryService.getWarehouseAreaById(jobPost.getAreaSource());
		var invWarehouseAreaDest = inventoryService.getWarehouseAreaById(jobPost.getAreaDestination());

		for (PoSkuDto itemPoSku : listPoSku) {
			List<PoInboundWeightDto> listSkuWeight = itemPoSku.getPoList();

			for (PoInboundWeightDto skuWeight : listSkuWeight) {
				String poSkuCode = skuWeight.getWmsPoSkuCode();
				Date expiryDate = skuWeight.getExpiryDate() != null ? new Date(skuWeight.getExpiryDate()) : null;
				String codeGradeOri = skuWeight.getCodeGrade();

				InvInventorySummaries invSummariesOri = null;
				List<InvInventorySummaries> invSummariesWithoutPo = null;

				if(Utilities.isNotBlank(poSkuCode)) {
					invSummariesOri = inventoryService.determineInventorySummaries(poSkuCode, jobPost.getWarehouseSource(), invWarehouseAreaOri, itemPoSku.getSkuUuid(), codeGradeOri, expiryDate);

				}else{
					invSummariesWithoutPo = invInventorySummariesDao.getListSummariesForMovement(jobPost.getWarehouseSource(), invWarehouseAreaOri, itemPoSku.getSkuUuid(), codeGradeOri);
					isWithoutPO = true;
				}

				List<PoItemWeightDto> listSkuItem = skuWeight.getItemList();
				if (Utilities.isNotBlank(listSkuItem)) {
					for (PoItemWeightDto skuItemWeight : listSkuItem) {

						if (isWithoutPO.equals(false)) {
							if (invSummariesOri == null) {
								success = false;
								skuItemWeight.setIsSuccess(Boolean.FALSE);
								skuItemWeight.setErrorCode(CODE_INVENTORY_SUMMARIES_NOT_FOUND);
								skuItemWeight.setMessage(MESSAGE_INVENTORY_SUMMARIES_NOT_FOUND);

							}

							if (invSummariesOri != null) {
								if (Utilities.isNotBlank(invSummariesOri)) {
									itemPoSku.setUnitOfMeassures(Utilities.isBlank(itemPoSku.getUnitOfMeassures()) ? invSummariesOri.getUom() : itemPoSku.getUnitOfMeassures());

									skuWeight.setSupplierId(Utilities.isBlank(skuWeight.getSupplierId()) ?
											(Utilities.isNotBlank(invSummariesOri.getSupplierUuid()) ? invSummariesOri.getSupplierUuid() : null) :
											skuWeight.getSupplierId());

									skuWeight.setSupplierName(Utilities.isBlank(skuWeight.getSupplierName()) ?
											(Utilities.isNotBlank(invSummariesOri.getSupplierName()) ? invSummariesOri.getSupplierName() : null) :
											skuWeight.getSupplierName());

									skuWeight.setInboundDate(Utilities.isBlank(skuWeight.getInboundDate()) ?
											(Utilities.isNotBlank(invSummariesOri.getInboundDate()) ? invSummariesOri.getInboundDate().getTime() : null)
											: skuWeight.getInboundDate());

									skuWeight.setExpiryDate(Utilities.isBlank(skuWeight.getExpiryDate()) ?
											(Utilities.isNotBlank(invSummariesOri.getExpiryDate()) ? invSummariesOri.getExpiryDate().getTime() : null) :
											skuWeight.getExpiryDate());


									if (skuItemWeight.getQty() > invSummariesOri.getQty()) {

										success = false;
										skuItemWeight.setIsSuccess(Boolean.FALSE);
										skuItemWeight.setErrorCode(CODE_WEIGHT_EXCEED_INITIAL_WEIGHT);
										skuItemWeight.setMessage(MESSAGE_WEIGHT_EXCEED_INITIAL_WEIGHT
												.replaceAll("\\{poCode}", poSkuCode)
												.replaceAll("\\{initialWeight}", String.valueOf(invSummariesOri.getQty())));

									}
								}
							}

						}
						else {
							if (Utilities.isNotBlank(invSummariesWithoutPo) && Boolean.FALSE.equals(invSummariesWithoutPo.isEmpty())) {
								var qtyRequest = skuItemWeight.getQty();

								List<PoInboundWeightDto> newListPODto = new ArrayList<>();
								int rowIndex = 0;
								while (qtyRequest > 0) {

									List<PoItemWeightDto> newListItemWeightDto = new ArrayList<>();

									if(rowIndex < invSummariesWithoutPo.size()) {
										var currentInvSummary = invSummariesWithoutPo.get(rowIndex);

										var stockQty = currentInvSummary.getQty();
										var newPo = new PoInboundWeightDto();
										newPo.setCodeGrade(codeGradeOri);

										var newWeightItem = new PoItemWeightDto();

										if (qtyRequest > stockQty) {
											newWeightItem.setQty(stockQty);
										} else {
											newWeightItem.setQty(qtyRequest);

										}


										newWeightItem.setSkuNumber(itemPoSku.getSkuNumber().toString());
										newWeightItem.setAreaSource(invWarehouseAreaOri.getAreaName());
										newWeightItem.setAreaNameDestination(invWarehouseAreaDest.getAreaName());

										newPo.setWmsPoSkuCode(currentInvSummary.getWmsPoSkuCode());
										newPo.setExpiryDate(Utilities.isNotBlank(currentInvSummary.getExpiryDate()) ? currentInvSummary.getExpiryDate().getTime() : null);
										newPo.setSupplierId(currentInvSummary.getSupplierUuid());
										newPo.setSupplierName(currentInvSummary.getSupplierName());
										newPo.setInboundDate(Utilities.isNotBlank(currentInvSummary.getInboundDate()) ? currentInvSummary.getInboundDate().getTime() : null);

										newListItemWeightDto.add(newWeightItem);
										newPo.setItemList(newListItemWeightDto);
										newListPODto.add(newPo);
										itemPoSku.setUnitOfMeassures(currentInvSummary.getUom());
										itemPoSku.setPoList(newListPODto);
										itemPoSku.setUnitOfMeassures(currentInvSummary.getUom());

										qtyRequest -= stockQty;
									}
									else{
										success = false;
										var newPo = new PoInboundWeightDto();
										var newWeightItem = new PoItemWeightDto();
										newWeightItem.setIsSuccess(success);
										newWeightItem.setErrorCode(CODE_WEIGHT_EXCEED_INITIAL_WEIGHT);
										newWeightItem.setMessage(MESSAGE_WEIGHT_EXCEED_INITIAL_WEIGHT);

										newWeightItem.setSkuNumber(itemPoSku.getSkuNumber().toString());
										newWeightItem.setAreaSource(invWarehouseAreaOri.getAreaName());
										newWeightItem.setAreaNameDestination(invWarehouseAreaDest.getAreaName());

										newListItemWeightDto.add(newWeightItem);
										newPo.setItemList(newListItemWeightDto);
										newListPODto.add(newPo);
										itemPoSku.setPoList(newListPODto);

										qtyRequest = 0.0;
									}
									rowIndex++;


								}
							}
							else{
								success = false;
								skuItemWeight.setIsSuccess(Boolean.FALSE);
								skuItemWeight.setErrorCode(CODE_INVENTORY_SUMMARIES_NOT_FOUND);
								skuItemWeight.setMessage(MESSAGE_INVENTORY_SUMMARIES_NOT_FOUND);
							}

						}
					}
				}

			}
		}

		if(success)
			redisService.setValue(MOVEMENT_PAYLOAD,jobPost,2L, TimeUnit.MINUTES);

		return success;
	}

	public JobPostResponse submitStockMovement(JobPostRequest jobPostRequest, String email) {
		long start = new Date().getTime();
		JobSheetDto jobPost = jobPostRequest.getJobPost();

		boolean success;
		if (Utilities.isNotBlank(jobPostRequest.getSource()) && jobPostRequest.getSource().equals(UPLOAD_TEXT)) {
			success = validateUploadStockMovement(jobPost);
			if (success) {

				var payload = (JobSheetDto) redisService.getValue(MOVEMENT_PAYLOAD);


				List<InvInventorySummaries> listInvSummaries = this.saveNewSummaries(payload, email);
				logger.info("listInvSummaries : {}",listInvSummaries);

				Thread t1 = new Thread(() -> {
					var jobSheetDto = inventoryService.saveStaging(payload, 1, email, CODE_TRANSACTION_STOCK_MOVEMENT);
					var stagingJob = invStagingJobDao.get(jobSheetDto.getId(), CODE_TRANSACTION_STOCK_MOVEMENT);
					logger.info("stagingJob : {}",stagingJob);
				});
				t1.start();

				Thread t2 = new Thread(() -> {
					List<InvInventoryHistory> histories = saveInvHistory(payload, email);
					saveStockBalance(histories,email);
					saveTargetMovement(histories,email,payload.getWarehouseSource());
				});
				t2.start();
			}

			// log the time
			long end = new Date().getTime();
			float timeSecs = getElapsedSeconds(start, end);
			logger.info("Done processing upload StockMovement {} PO SKUs in {} seconds", jobPost.getList().size(), timeSecs);
		}
		else {
			success = validateUploadStockMovement(jobPost);
			if (success) {

				var payload = (JobSheetDto) redisService.getValue(MOVEMENT_PAYLOAD);

				List<InvInventorySummaries> listInvSummaries = this.saveNewSummaries(payload, email);
				logger.info("listInvSummaries : {}",listInvSummaries);

				Thread t1 = new Thread(() -> {
					var jobSheetDto = inventoryService.saveStaging(payload, 1, email, CODE_TRANSACTION_STOCK_MOVEMENT);
					var stagingJob = invStagingJobDao.get(jobSheetDto.getId(), CODE_TRANSACTION_STOCK_MOVEMENT);
					logger.info("stagingJob : {}",stagingJob);
				});
				t1.start();

				Thread t2 = new Thread(() -> {
					List<InvInventoryHistory> histories = saveInvHistory(payload, email);
					saveStockBalance(histories,email);
					saveTargetMovement(histories,email,payload.getWarehouseSource());
				});
				t2.start();

			}

			// log the time
			long end = new Date().getTime();
			float timeSecs = getElapsedSeconds(start, end);
			logger.info("Done processing StockMovement {} PO SKUs in {} seconds", jobPost.getList().size(), timeSecs);
		}
		return new JobPostResponse(success, jobPost);

	}

	public List<String>getListSkuUuid(JobSheetDto jobPost){
		List<String> skuIds = new ArrayList<>();
		List<PoSkuDto> listPoSku = jobPost.getList();
		for(PoSkuDto itemPoSku:listPoSku){
			skuIds.add(itemPoSku.getSkuUuid());
		}
		return skuIds;
	}

	public List<JobSheetDto> getUnfinishedEntries(String email) {
		return inventoryService.getUnfinishedEntriesStockMovement(email);
	}

	public PoBySkuIdDto getPoBySkuId(String warehouseId, Long areaId, String skuId) {
		long start = new Date().getTime();
		List<PoBySkuId> listPoBySkuId = invInventorySummariesDao.findPoBySkuIdMovement(warehouseId, areaId, skuId);

		List<PoItem> listPoItem = new ArrayList<>();
		for (PoBySkuId item : listPoBySkuId) {
			if(item.getInitialWeight() > 0) {
				listPoItem.add(new PoItem(item.getWmsPoSkuCode(), item.getSkuUuid(), null, null,
						item.getInboundDate().getTime(), item.getInitialWeight(), item.getUom(), item.getExpiryDate() != null ? item.getExpiryDate().getTime() : null,
						item.getSupplierId(), item.getSupplierName(),item.getCodeGrade(), item.getInboundQty(), null, null));
			}
		}

		var poBySkuId = new PoBySkuIdDto();
		if (Utilities.isNotBlank(listPoBySkuId)) {
			Double totalWeight = listPoItem.stream().mapToDouble(PoItem::getInitialWeight).reduce(0, (a, b) -> a + b);
			poBySkuId.setSkuUuid(listPoBySkuId.get(0).getSkuUuid());
			poBySkuId.setTotalWeight(totalWeight);
			poBySkuId.setPoItems(listPoItem);
		}

		// set up target movement
		List<TargetMovementDto> targetMovements = new ArrayList<>();
		var targetDate = determineTargetMovement();
		var invTargetMovement = invTargetMovementDao.get(warehouseId, skuId, targetDate);
		logger.info("invTargetMovement : {}", invTargetMovement);
		if(Utilities.isNotBlank(invTargetMovement)) {
			var targetMovementDto = new TargetMovementDto(invTargetMovement.getWarehouse(), invTargetMovement.getSkuUuid(), invTargetMovement.getSkuName(),
					invTargetMovement.getTargetDate(), invTargetMovement.getTargetUos(), invTargetMovement.getTotalMove());
			targetMovements.add(targetMovementDto);
		}
		logger.info("targetMovements : {}", Utilities.isNotBlank(targetMovements) ? targetMovements.size() : 0);

		poBySkuId.setTargetMovements(targetMovements);

		long end = new Date().getTime();
		float timeSecs = getElapsedSeconds(start, end);
		logger.info("Done StockMovement PoBySkuId {} warehouseId {} in {} seconds", skuId, warehouseId, timeSecs);
		return poBySkuId;
	}

	public List<PoItem> getPoByPoSkuCode(String warehouseId, Long areaId, String wmsPoSkuCode) {
		long start = new Date().getTime();
		List<PoBySkuId> listPoBySkuId = invInventorySummariesDao.findPoByPoSkuCodeStockMovement(warehouseId, areaId, wmsPoSkuCode);

		List<PoItem> poItems = new ArrayList<>();
		if(Utilities.isNotBlank(listPoBySkuId)) {
			Map<String, SkuSummariesDto> skuCacheMap = new HashMap<>();
			for (PoBySkuId item : listPoBySkuId) {
				String skuNumber = null;
				String skuName = null;
				String photo = null;
				String category = null;
				if(skuCacheMap.get(item.getSkuUuid()) != null) {
					skuNumber = skuCacheMap.get(item.getSkuUuid()).getSkuNumber();
					skuName = skuCacheMap.get(item.getSkuUuid()).getSkuDescription();
					photo = skuCacheMap.get(item.getSkuUuid()).getImageMd();
					category = ossService.getCategoryFromVariantId(skuCacheMap.get(item.getSkuUuid()).getVariantId());
				} else {
					var skuByIdResponse = ossService.getSkuForId(item.getSkuUuid());
					if(skuByIdResponse != null && skuByIdResponse.getSkuData() != null) {
						skuNumber = skuByIdResponse.getSkuData().getSkuNumber();
						skuName = skuByIdResponse.getSkuData().getSkuDescription();
						photo = skuByIdResponse.getSkuData().getImageMd();
						category = ossService.getCategoryFromVariantId(skuByIdResponse.getSkuData().getVariantId());
						skuCacheMap.put(item.getSkuUuid(), skuByIdResponse.getSkuData());
					} else {
						logger.info("No SKU data found for skuUuid: {}", item.getSkuUuid());
					}
				}

				poItems.add(new PoItem(item.getWmsPoSkuCode(), item.getSkuUuid(), skuNumber, skuName,
						item.getInboundDate().getTime(), item.getInitialWeight(), item.getUom(), item.getExpiryDate() != null ? item.getExpiryDate().getTime() : null,
						item.getSupplierId(), item.getSupplierName(), item.getCodeGrade(), item.getInboundQty(), photo, category));
			}
		}
		logger.debug("poItems : {}", poItems);
		long end = new Date().getTime();
		float timeSecs = getElapsedSeconds(start, end);
		logger.info("Done StockMovement PoByPoSkuCode {} warehouseId {} in {} seconds", wmsPoSkuCode, warehouseId, timeSecs);
		return poItems;
	}

	private String determineCodeGrade(PoItemWeightDto skuItemWeight, String skuUuid, Long areaDestinationId) {
		String codeGrade;
		if(Utilities.isBlank(skuItemWeight.getGrade())){
			codeGrade = skuUuid;
		}else{
			codeGrade = (Utilities.isBlank(skuItemWeight.getGrade().getValue()) ? skuUuid : skuItemWeight.getGrade().getValue());
		}

		var areaDestination = invWarehouseAreaDao.get(areaDestinationId);
		if (areaDestination != null && areaDestination.getTypeId().equals(WAREHOUSE_AREA_WASTE_TYPE_ID)
				&& !(codeGrade.equals(CODE_GRADE_WASTE) || codeGrade.equals(CODE_GRADE_SEMI_WASTE))) {
			codeGrade = CODE_GRADE_WASTE;
		}
		return codeGrade;
	}

	private JobSheetDto getJobSheetDto(String warehouseUuid,InvWarehouseArea areaSource,InvWarehouseArea areaDestination) {

		List<InvInventorySummaries> listInvSummaries = invInventorySummariesDao.findAllByWarehouseAndAreaAndIsActive(warehouseUuid,areaSource);

		JobSheetDto jobPost = null;

		if(Utilities.isNotBlank(listInvSummaries)) {
			List<PoSkuDto> list = new ArrayList<>();
			Map<String, List<InvInventorySummaries>> skuMap = new HashMap<>();

			jobPost = new JobSheetDto();
			jobPost.setWarehouseSource(warehouseUuid);
			jobPost.setWarehouseDestination(warehouseUuid);
			jobPost.setAreaSource(areaSource.getId());
			jobPost.setAreaDestination(areaDestination.getId());

			for (InvInventorySummaries invSummaries : listInvSummaries) {

				List<InvInventorySummaries> listSummaries = skuMap.get(invSummaries.getSkuUuid());
				if (Utilities.isNotBlank(listSummaries)) {
					listSummaries.add(invSummaries);
				} else {
					listSummaries = new ArrayList<>();
					listSummaries.add(invSummaries);
					skuMap.put(invSummaries.getSkuUuid(), listSummaries);
				}
			}

			for (Map.Entry<String, List<InvInventorySummaries>> entrySkuMap : skuMap.entrySet()) {
				String key = entrySkuMap.getKey();
				List<InvInventorySummaries> summaries = skuMap.get(key);
				List<PoBySkuId> listPoBySkuId;
				listPoBySkuId = invInventorySummariesDao.findPoBySkuIdMovement(warehouseUuid, Utilities.isNotBlank(areaSource) ? areaSource.getId() : null, key);

				var poSKuDto = new PoSkuDto();
				poSKuDto.setWarehouseId(warehouseUuid);
				poSKuDto.setUnitOfMeassures(summaries.get(0).getUom());
				poSKuDto.setPhoto(summaries.get(0).getPhotos());
				poSKuDto.setSkuUuid(key);
				List<SkuSearch> skuSearchResult = invInventorySummariesDao.searchSkuByWarehouseAndArea(warehouseUuid,
						areaSource.getId(), Collections.singletonList(key));

				if (Utilities.isNotBlank(skuSearchResult)) {
					poSKuDto.setTotalQty(skuSearchResult.get(0).getTotalWeight()); // TO 	DO
				}

				Map<String, List<InvInventorySummaries>> poMap = new HashMap<>();

				for (InvInventorySummaries poSummaries : summaries) {
					List<InvInventorySummaries> poList = poMap.get(poSummaries.getWmsPoSkuCode());
					if (Utilities.isNotBlank(poList)) {
						poList.add(poSummaries);
					} else {
						poList = new ArrayList<>();
						poList.add(poSummaries);
						poMap.put(poSummaries.getWmsPoSkuCode(), poList);
					}
				}

				List<PoInboundWeightDto> listPoInbound = new ArrayList<>();

				for (Map.Entry<String, List<InvInventorySummaries>> entryPoKey : poMap.entrySet()) {
					String poKey = entryPoKey.getKey();
					List<InvInventorySummaries> poSummaries = poMap.get(poKey);
					var inboundWeight = new PoInboundWeightDto();
					inboundWeight.setSupplierName(poSummaries.get(0).getSupplierName());
					inboundWeight.setSupplierId(poSummaries.get(0).getSupplierUuid());
					inboundWeight.setExpiryDate(poSummaries.get(0).getExpiryDate() != null ? poSummaries.get(0).getExpiryDate().getTime():null);
					inboundWeight.setCodeGrade(poSummaries.get(0).getCodeGrade());
					inboundWeight.setWmsPoSkuCode(poSummaries.get(0).getWmsPoSkuCode());
					inboundWeight.setInboundDate(poSummaries.get(0).getInboundDate().getTime());

					// set initial weight
					for (PoBySkuId poBySkuId : listPoBySkuId) {
						if (poBySkuId.getWmsPoSkuCode().equalsIgnoreCase(poKey)) {
							inboundWeight.setInitialWeight(poBySkuId.getInitialWeight());
							inboundWeight.setInboundQty(poBySkuId.getInboundQty());
							inboundWeight.setCodeGrade(poBySkuId.getCodeGrade());
						}
					}

					List<PoItemWeightDto> itemList = new ArrayList<>();
					for (InvInventorySummaries itemPoSummaries : poSummaries) {
						var itemWeight = new PoItemWeightDto();
						itemWeight.setQty(itemPoSummaries.getQty());
						if (Utilities.isBlank(itemPoSummaries.getCodeGrade()) || itemPoSummaries.getCodeGrade().equals("-")) {
							itemWeight.setGrade(null);
						} else {
							itemWeight.setGrade(new DropdownValueDto(null, itemPoSummaries.getCodeGrade()));
						}

						itemWeight.setExpiryDate(itemPoSummaries.getExpiryDate() != null ? itemPoSummaries.getExpiryDate().getTime():null);
						itemWeight.setPack(itemPoSummaries.getPack());
						itemWeight.setNote(itemPoSummaries.getNote());
						itemList.add(itemWeight);

					}
					inboundWeight.setItemList(itemList);
					listPoInbound.add(inboundWeight);
				}

				poSKuDto.setPoList(listPoInbound);
				list.add(poSKuDto);
			}

			jobPost.setList(list);
		}
		return jobPost;
	}

	public void autoSubmitMovement(String warehouse) {
		var areaSource = invWarehouseAreaDao.getByWarehouseUuidAndTypeId(warehouse, WAREHOUSE_AREA_PRODUCTION_TYPE_ID);
		var areaDestination = invWarehouseAreaDao.getByWarehouseUuidAndTypeId(warehouse, WAREHOUSE_AREA_STORAGE_TYPE_ID);

		var jobPost = this.getJobSheetDto(warehouse, areaSource,areaDestination);
		if(jobPost != null) {
			logger.info("autoSubmitMovement end");
			var jobRequest = new JobPostRequest();
			jobRequest.setJobPost(jobPost);
			var jobPostResponse = this.submitStockMovement(jobRequest, "system");
			logger.info("JobPostResponse success : {}", jobPostResponse.getIsSuccess());
			logger.info("autoSubmitMovement end");
		}
	}

	public JobPostResponse reloadQuantity(JobSheetDto jobPost) {
		String warehouseSource = jobPost.getWarehouseSource();
		var areaSource = invWarehouseAreaDao.get(jobPost.getAreaSource());

		List<PoSkuDto> poSkuList = jobPost.getList();
		for (PoSkuDto poSku : poSkuList) {
			String skuUuid = poSku.getSkuUuid();

			List<PoInboundWeightDto> listInboundWeight = poSku.getPoList();
			for (PoInboundWeightDto poInboundWeight : listInboundWeight) {
				String poSkuCode = poInboundWeight.getWmsPoSkuCode();
				String codeGrade = Utilities.isNotBlank(poInboundWeight.getCodeGrade()) ? poInboundWeight.getCodeGrade() : skuUuid;
				Date expiryDate = Utilities.isNotBlank(poInboundWeight.getExpiryDate()) ? new Date(poInboundWeight.getExpiryDate()) : null;

				String summariesKey = poSkuCode + "#" + warehouseSource + "#" + areaSource.getId() + "#" +
						skuUuid + "#" + codeGrade + (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");
				logger.info(SUMMARY_KEY, summariesKey);

				InvInventorySummaries invSummaries = inventoryService.determineInventorySummaries(poSkuCode, warehouseSource,
						areaSource, skuUuid, codeGrade, expiryDate);
				logger.info(INV_INVENTORY_SUMMARIES, invSummaries);

				if(invSummaries != null) {
					poInboundWeight.setInitialWeight(invSummaries.getQty());
				}
			}

			Double totalWeight = listInboundWeight.stream().mapToDouble(PoInboundWeightDto::getInitialWeight).reduce(0, Double::sum);
			poSku.setTotalQty(String.valueOf(totalWeight));
		}

		return new JobPostResponse(true, jobPost);
	}

	public void saveTargetMovements(List<TargetMovementDto> targetMovements) {
		String email = ThreadContext.get(USER_EMAIL);

		// dealing with target movement
		Map<String, InvTargetMovement> targetMovementMap = new HashMap<>();
		for(TargetMovementDto targetMovementDto : targetMovements) {
			var checkTargetMovement = invTargetMovementDao.get(targetMovementDto.getWarehouse(),
					targetMovementDto.getSkuUuid(), targetMovementDto.getTargetDate());

			String targetMovementKey = targetMovementDto.getWarehouse() + "#" + targetMovementDto.getSkuUuid() +
					"#" + dateFormat.format(targetMovementDto.getTargetDate());

			if(checkTargetMovement == null) {
				if (targetMovementMap.get(targetMovementKey) != null) {
					targetMovementMap.get(targetMovementKey).setTargetUos(targetMovementMap.get(targetMovementKey).getTargetUos() + targetMovementDto.getTargetUos());
				} else {
					var targetMovement = new InvTargetMovement();
					targetMovement.setTargetDate(targetMovementDto.getTargetDate());
					targetMovement.setWarehouse(targetMovementDto.getWarehouse());
					targetMovement.setSkuUuid(targetMovementDto.getSkuUuid());
					targetMovement.setSkuName(targetMovementDto.getSkuName());
					targetMovement.setTargetUos(targetMovementDto.getTargetUos());
					targetMovement.setTotalMove(0D);
					targetMovement.setCreatedAt(Utilities.getCurrentDateTime());
					targetMovement.setCreatedBy(email);
					targetMovementMap.put(targetMovementKey, targetMovement);
				}
			} else {
				checkTargetMovement.setUpdatedAt(Utilities.getCurrentDateTime());
				checkTargetMovement.setUpdatedBy(email);
				if (targetMovementMap.get(targetMovementKey) != null) {
					targetMovementMap.get(targetMovementKey).setTargetUos(targetMovementMap.get(targetMovementKey).getTargetUos() + targetMovementDto.getTargetUos());
				} else {
					checkTargetMovement.setTargetUos(targetMovementDto.getTargetUos());
					targetMovementMap.put(targetMovementKey, checkTargetMovement);
				}
			}
		}

		// sava target movements
		invTargetMovementDao.saveAll(new ArrayList<>(targetMovementMap.values()));
	}
}
