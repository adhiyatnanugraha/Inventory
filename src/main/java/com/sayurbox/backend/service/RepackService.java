package com.sayurbox.backend.service;

import com.sayurbox.backend.dto.*;
import com.sayurbox.backend.persistence.dao.*;
import com.sayurbox.backend.persistence.domain.*;
import com.sayurbox.backend.persistence.projection.*;

import com.sayurbox.backend.request.JobPostRequest;
import com.sayurbox.backend.request.JobPostResponse;
import com.sayurbox.backend.response.SkuGradeResponse;
import com.sayurbox.backend.util.Constants;
import com.sayurbox.backend.util.Utilities;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;

import org.apache.logging.log4j.ThreadContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static com.sayurbox.backend.util.Constants.*;

@Service
@Slf4j
public class RepackService extends BaseService {
	@Autowired
	private OssService ossService;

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
	private InvTargetRepackDao invTargetRepackDao;

	@Autowired
	private InvTargetMovementDao invTargetMovementDao;

	@Autowired
	private InventoryService inventoryService;

	@Autowired
	private StockBalanceService stockBalanceService;

	public List<JobSheetDto> getUnfinishedEntries(String email) {
		return inventoryService.getUnfinishedEntriesRepack(email);
	}

	public List<InvInventoryHistory> saveInvHistory(List<InvStaging> listStaging,String email){

		List<InvInventoryHistory> listInventoryHistory = new ArrayList<>();
		for (InvStaging stagingItem: listStaging){
			var itemInvHistory = new InvInventoryHistory();
			var invStagingJob = stagingItem.getInvStagingJob();
			Long areaId = invStagingJob.getAreaSource().getId();
			Long areaStagingId = invWarehouseAreaDao.findByWarehouseUuidAndAreaName(invStagingJob.getAreaSource().getWarehouseUuid(),"Staging").getId();
			String warehouse = invStagingJob.getWarehouseSource();
			String poSkuCode = stagingItem.getWmsPoSkuCode();

			InvInventorySummaries invSummariesOri = inventoryService.determineInventorySummaries(poSkuCode, warehouse,
					invStagingJob.getAreaSource(), stagingItem.getSkuUuid(), stagingItem.getCodeGrade(), stagingItem.getExpiryDate());
			logger.info("inv history repack invSummariesOri:{}",invSummariesOri);

			String supplierId = stagingItem.getSupplierUuid();
			logger.info("inv history repack supplierId:{}",supplierId);
			String supplierName = stagingItem.getSupplierName();
			logger.info("inv history repack supplierName:{}",supplierName);
			String uom = stagingItem.getUom();
			logger.info("inv history repack uom:{}",uom);
			Integer parentId = Utilities.isNotBlank(invSummariesOri)? invSummariesOri.getId().intValue():null;
			logger.info("inv history repack parentId:{}",parentId);

			itemInvHistory.setAreaDestination(areaStagingId);
			itemInvHistory.setAreaSource(areaId);
			itemInvHistory.setCodeGrade(stagingItem.getCodeGrade());
			itemInvHistory.setCodeTransaction(Constants.CODE_TRANSACTION_REPACK);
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
			itemInvHistory.setParentId(parentId);
			itemInvHistory.setIsUnpack(stagingItem.getIsUnpack());
			itemInvHistory.setPack(stagingItem.getPack());
			itemInvHistory.setPhotos(stagingItem.getPhotos());
			itemInvHistory.setUploadPhotos(stagingItem.getUploadPhotos());
			listInventoryHistory.add(itemInvHistory);
		}

		return invInventoryHistoryDao.saveAll(listInventoryHistory);
	}

	public List<InvInventoryHistory> saveInvHistory(JobSheetDto jobPost, String email) {
		var invWarehouseAreaOri = invWarehouseAreaDao.get(jobPost.getAreaSource());
		var invWarehouseAreaStaging = invWarehouseAreaDao.getByWarehouseUuidAndTypeId(jobPost.getWarehouseSource(), WAREHOUSE_AREA_STAGING_TYPE_ID);

		List<InvInventoryHistory> listInventoryHistory = new ArrayList<>();
		List<PoSkuDto> listPoSku = jobPost.getList();
		for (PoSkuDto itemPoSku : listPoSku) {
			String skuUuid = itemPoSku.getSkuUuid();
			String uom = itemPoSku.getUnitOfMeassures();
			List<PoInboundWeightDto> listSkuWeight = itemPoSku.getPoList();
			for (PoInboundWeightDto skuWeight : listSkuWeight) {
				String poSkuCode = skuWeight.getWmsPoSkuCode();
				Date expiryDate = skuWeight.getExpiryDate() != null ? new Date(skuWeight.getExpiryDate()) : null;
				Date inboundDate = skuWeight.getInboundDate() != null ? new Date(skuWeight.getInboundDate()) : null;
				String supplierUuid = skuWeight.getSupplierId();
				String supplierName = skuWeight.getSupplierName();
				String codeGradeOri = skuWeight.getCodeGrade();

				InvInventorySummaries invSummariesOri = inventoryService.determineInventorySummaries(poSkuCode, jobPost.getWarehouseSource(),
						invWarehouseAreaOri, itemPoSku.getSkuUuid(), codeGradeOri, expiryDate);
				logger.info("InvInventorySummaries ORI : {}", invSummariesOri);

				List<PoItemWeightDto> listSkuItem = skuWeight.getItemList();
				if(Utilities.isNotBlank(listSkuItem)) {
					for (PoItemWeightDto skuItemWeight : listSkuItem) {
						String codeGrade;
						if(Utilities.isBlank(skuItemWeight.getGrade())){
							codeGrade = skuUuid;
						}else{
							codeGrade = (Utilities.isBlank(skuItemWeight.getGrade().getValue()) ? skuUuid : skuItemWeight.getGrade().getValue());
						}
						int ripenessLevel;
						if(Utilities.isBlank(skuItemWeight.getRipeness())){
							ripenessLevel = 0;
						}else{
							ripenessLevel = (Utilities.isBlank(skuItemWeight.getRipeness().getValue()) ? 0 : Integer.parseInt(skuItemWeight.getRipeness().getValue()));
						}

						Double qty = Utilities.isBlank(skuItemWeight.getQty()) ? null : skuItemWeight.getQty();
						Integer pack = Utilities.isBlank(skuItemWeight.getPack()) ? null : skuItemWeight.getPack();
						String note = Utilities.isBlank(skuItemWeight.getNote()) ? null : skuItemWeight.getNote();

						var itemInvHistory = new InvInventoryHistory();
						itemInvHistory.setAreaDestination(invWarehouseAreaStaging.getId());
						itemInvHistory.setAreaSource(jobPost.getAreaSource());
						itemInvHistory.setCodeGrade(codeGrade);
						itemInvHistory.setCodeTransaction(Constants.CODE_TRANSACTION_REPACK);
						itemInvHistory.setExpiryDate(expiryDate);
						itemInvHistory.setInboundDate(inboundDate);
						itemInvHistory.setQty(qty);
						itemInvHistory.setRipenessLevel(ripenessLevel);
						itemInvHistory.setSkuUuid(skuUuid);
						itemInvHistory.setSupplierName(supplierName);
						itemInvHistory.setSupplierUuid(supplierUuid);
						itemInvHistory.setUom(uom);
						itemInvHistory.setWarehouseDestination(jobPost.getWarehouseDestination());
						itemInvHistory.setWarehouseSource(jobPost.getWarehouseSource());
						itemInvHistory.setWmsPoSkuCode(poSkuCode);
						itemInvHistory.setCreatedAt(Utilities.getCurrentDateTime());
						itemInvHistory.setCreatedBy(email);
						if(invSummariesOri != null) {
                            itemInvHistory.setParentId(invSummariesOri.getId().intValue());    // TO DO check?
                        }
						itemInvHistory.setIsUnpack(true);
						itemInvHistory.setPack(pack);
						itemInvHistory.setPhotos(itemPoSku.getPhoto());
						itemInvHistory.setUploadPhotos(skuItemWeight.getUploadPhoto());
						itemInvHistory.setNote(note);
						listInventoryHistory.add(itemInvHistory);
					}
				}
			}
		}

		return invInventoryHistoryDao.saveAll(listInventoryHistory);
	}

	public List<InvInventorySummaries> saveSummariesPrevious(JobSheetDto jobPost, String email) {
		List<PoSkuDto> listPoSku = jobPost.getList();
		Map<String, InvInventorySummaries> summariesHolder = new HashMap<>();
		var invWarehouseAreaOri = invWarehouseAreaDao.get(jobPost.getAreaSource());

		for (PoSkuDto itemPoSku : listPoSku) {
			String unitOfMeassures = itemPoSku.getUnitOfMeassures();
			List<PoInboundWeightDto> listSkuWeight = itemPoSku.getPoList();

			for (PoInboundWeightDto skuWeight : listSkuWeight) {
				String poSkuCode = skuWeight.getWmsPoSkuCode();
				Date expiryDate = skuWeight.getExpiryDate() != null ? new Date(skuWeight.getExpiryDate()) : null;
				Date inboundDate = skuWeight.getInboundDate() != null ? new Date(skuWeight.getInboundDate()) : null;
				String supplierUuid = skuWeight.getSupplierId();
				String supplierName = skuWeight.getSupplierName();
				String codeGradeOri = skuWeight.getCodeGrade();
				Double totalQty = 0D;
				Integer totalPack = 0;

				InvInventorySummaries invSummariesOri = inventoryService.determineInventorySummaries(poSkuCode, jobPost.getWarehouseSource(),
						invWarehouseAreaOri, itemPoSku.getSkuUuid(), codeGradeOri, expiryDate);
				logger.info("repack inv summaries ORI : {}", invSummariesOri);

				String summariesKeyOri = poSkuCode + "#" + jobPost.getWarehouseSource() + "#" + invWarehouseAreaOri.getId() + "#" +
						itemPoSku.getSkuUuid() + "#" + codeGradeOri + (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");
				logger.info("repack summariesKey ORI : {}", summariesKeyOri);

				Double initialWeight = skuWeight.getInitialWeight() != null ? skuWeight.getInitialWeight() : invSummariesOri.getQty();
				logger.info("initialWeight for poSkuCode {} : {}", poSkuCode, initialWeight);

				List<PoItemWeightDto> listSkuItem = skuWeight.getItemList();
				if(Utilities.isNotBlank(listSkuItem)) {
                    for (PoItemWeightDto skuItemWeight : listSkuItem) {
                        Integer areaType = WAREHOUSE_AREA_STAGING_TYPE_ID;
                        String codeGrade;
                        if(Utilities.isBlank(skuItemWeight.getGrade())){
                        	codeGrade = itemPoSku.getSkuUuid();
						}else{
                        	codeGrade = (Utilities.isBlank(skuItemWeight.getGrade().getValue()) ? itemPoSku.getSkuUuid() : skuItemWeight.getGrade().getValue());
						}

						Integer ripenessLevel = Utilities.isNotBlank(skuItemWeight.getRipeness()) && Utilities.isNotBlank(skuItemWeight.getRipeness().getValue()) ?
                                Integer.parseInt(skuItemWeight.getRipeness().getValue()) : 0;

                        if (codeGrade.equals(CODE_GRADE_WASTE) || codeGrade.equals(CODE_GRADE_SEMI_WASTE)) {
                            ripenessLevel = 0;
                            areaType = WAREHOUSE_AREA_WASTE_TYPE_ID;
                        }
                        Double qty = Utilities.isBlank(skuItemWeight.getQty()) ? 0 : skuItemWeight.getQty();
                        Integer pack = Utilities.isBlank(skuItemWeight.getPack()) ? 0 : skuItemWeight.getPack();
                        String skuUuid;
                        if (codeGrade.equals(itemPoSku.getSkuUuid()) || codeGrade.equals(CODE_GRADE_WASTE) || codeGrade.equals(CODE_GRADE_SEMI_WASTE)) {
                            skuUuid = itemPoSku.getSkuUuid();
                        } else {
                            skuUuid = codeGrade;
                        }

                        String uom = Utilities.isNotBlank(skuItemWeight.getUom()) ? skuItemWeight.getUom() : unitOfMeassures;
                        var invWarehouseAreaStaging = invWarehouseAreaDao.getByWarehouseUuidAndTypeId(jobPost.getWarehouseSource(), areaType);
                        InvInventorySummaries invSummaries = inventoryService.determineInventorySummaries(poSkuCode, jobPost.getWarehouseSource(),
                                invWarehouseAreaStaging, skuUuid, codeGrade, expiryDate);
                        logger.info("InvInventorySummaries : {}", invSummaries);

                        String summariesKey = poSkuCode + "#" + jobPost.getWarehouseSource() + "#" + invWarehouseAreaStaging.getId() + "#" +
                                skuUuid + "#" + codeGrade + "#" + ripenessLevel + (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");
                        logger.info("summariesKey : {}", summariesKey);

                        if (Utilities.isNotBlank(invSummaries)) {
                            logger.info("Attempting to update existing repack summaries poSkuCode : {}", invSummaries.getWmsPoSkuCode());
                            if (summariesHolder.get(summariesKey) != null) {
                                logger.info("Existing repack summariesKey found : {}", summariesKey);
                                summariesHolder.get(summariesKey).setQty(summariesHolder.get(summariesKey).getQty() + qty);
                                summariesHolder.get(summariesKey).setPack(summariesHolder.get(summariesKey).getPack() + pack);
                            } else {
                                logger.info("Existing repack summariesKey not found : {}", summariesKey);
                                invSummaries.setQty(invSummaries.getQty() + qty);
                                invSummaries.setPack(Utilities.isNotBlank(invSummaries.getPack()) ? invSummaries.getPack() + pack : pack);
                                invSummaries.setUpdatedBy(email);
                                invSummaries.setUpdatedAt(Utilities.getCurrentDateTime());
                                summariesHolder.put(summariesKey, invSummaries);
                            }
                        } else {
                            logger.info("Attempting to insert repack summaries poSkuCode : {}", poSkuCode);
                            if (summariesHolder.get(summariesKey) != null) {
                                logger.info("New repack summariesKey found : {}", summariesKey);
                                summariesHolder.get(summariesKey).setQty(summariesHolder.get(summariesKey).getQty() + qty);
                                summariesHolder.get(summariesKey).setPack(summariesHolder.get(summariesKey).getPack() + pack);
                            } else {
                                logger.info("New repack summariesKey not found : {}", summariesKey);
                                var newItemSummaries = new InvInventorySummaries();
                                newItemSummaries.setWarehouse(jobPost.getWarehouseSource());
                                newItemSummaries.setWmsPoSkuCode(poSkuCode);
                                newItemSummaries.setCodeGrade(codeGrade);
                                newItemSummaries.setExpiryDate(expiryDate);
                                newItemSummaries.setArea(invWarehouseAreaStaging);
                                newItemSummaries.setSkuUuid(skuUuid);
                                newItemSummaries.setQty(qty);
                                newItemSummaries.setInboundDate(inboundDate);
                                newItemSummaries.setIsActive(true);
                                newItemSummaries.setSupplierName(supplierName);
                                newItemSummaries.setSupplierUuid(supplierUuid);
                                newItemSummaries.setUom(uom);
                                newItemSummaries.setCreatedAt(Utilities.getCurrentDateTime());
                                newItemSummaries.setCreatedBy(email);
                                newItemSummaries.setPhotos(itemPoSku.getPhoto());
                                newItemSummaries.setParentId(invSummariesOri.getId().intValue());
                                newItemSummaries.setPack(pack);
                                newItemSummaries.setIsUnpack(true);
                                summariesHolder.put(summariesKey, newItemSummaries);
                            }
                        }

                        totalQty += qty;
                        totalPack += pack;
                    }
					logger.info("totalQty for poSkuCode {} : {}", poSkuCode, totalQty);
					logger.info("totalPack for poSkuCode {} : {}", poSkuCode, totalPack);

					logger.info("Updating original repack summariesKey : {}", summariesKeyOri);
					invSummariesOri.setQty(invSummariesOri.getQty() - totalQty);
					invSummariesOri.setUpdatedBy(email);
					invSummariesOri.setUpdatedAt(Utilities.getCurrentDateTime());
					summariesHolder.put(summariesKeyOri, invSummariesOri);
				}
			}
		}

		logger.info(REPACK_LIST_UPDATE_SUMMARIES, summariesHolder.values());
		List<InvInventorySummaries> listUpdate = invInventorySummariesDao.saveAll(new ArrayList<>(summariesHolder.values()));
		logger.info(REPACK_LIST_UPDATE, listUpdate);
		return listUpdate;
	}

	public List<InvInventorySummaries> saveHistoryAndSummaries(JobSheetDto jobPost, String email) {
		List<PoSkuDto> listPoSku = jobPost.getList();
		Map<String, InvInventorySummaries> summariesHolder = new HashMap<>();

		var invWarehouseAreaOri = inventoryService.getWarehouseAreaById(jobPost.getAreaSource());
		var invWarehouseAreaStaging = inventoryService.getAreaByWarehouseUuidAndTypeId(jobPost.getWarehouseSource(), WAREHOUSE_AREA_STAGING_TYPE_ID);

		for (PoSkuDto itemPoSku : listPoSku) {
			String unitOfMeassures = itemPoSku.getUnitOfMeassures();
			List<PoInboundWeightDto> listSkuWeight = itemPoSku.getPoList();

			for (PoInboundWeightDto skuWeight : listSkuWeight) {
				String poSkuCode = skuWeight.getWmsPoSkuCode();
				Date expiryDate = skuWeight.getExpiryDate() != null ? new Date(skuWeight.getExpiryDate()) : null;
				Date inboundDate = skuWeight.getInboundDate() != null ? new Date(skuWeight.getInboundDate()) : null;
				String supplierUuid = skuWeight.getSupplierId();
				String supplierName = skuWeight.getSupplierName();
				String codeGradeOri = skuWeight.getCodeGrade();
				Double totalQty = 0D;
				int totalPack = 0;

				InvInventorySummaries invSummariesOri = inventoryService.determineInventorySummaries(poSkuCode, jobPost.getWarehouseSource(),
						invWarehouseAreaOri, itemPoSku.getSkuUuid(), codeGradeOri, expiryDate);
				logger.info("repack inv summaries ORI : {}", invSummariesOri);
				Double summariesOriQty = invSummariesOri.getQty();

				String summariesKeyOri = poSkuCode + "#" + jobPost.getWarehouseSource() + "#" + invWarehouseAreaOri.getId() + "#" +
						itemPoSku.getSkuUuid() + "#" + codeGradeOri + (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");
				logger.info("repack summariesKey ORI : {}", summariesKeyOri);

				Double initialWeight = skuWeight.getInitialWeight() != null ? skuWeight.getInitialWeight() : invSummariesOri.getQty();
				logger.info("initialWeight for poSkuCode {} : {}", poSkuCode, initialWeight);

				List<PoItemWeightDto> listSkuItem = skuWeight.getItemList();
				if(Utilities.isNotBlank(listSkuItem)) {
					for (PoItemWeightDto skuItemWeight : listSkuItem) {
						// save history
						InvInventoryHistory history = saveHistory(poSkuCode, invSummariesOri, skuItemWeight, itemPoSku.getSkuUuid(), jobPost.getWarehouseSource(), jobPost.getWarehouseDestination(),
								jobPost.getAreaSource(), invWarehouseAreaStaging.getId(), expiryDate, inboundDate, supplierUuid, supplierName,
								itemPoSku.getUnitOfMeassures(), itemPoSku.getPhoto(), email);

						// save summaries
						Integer areaType = WAREHOUSE_AREA_STAGING_TYPE_ID;
						String codeGrade;
						if(Utilities.isBlank(skuItemWeight.getGrade())){
							codeGrade = itemPoSku.getSkuUuid();
						}else{
							codeGrade = (Utilities.isBlank(skuItemWeight.getGrade().getValue()) ? itemPoSku.getSkuUuid() : skuItemWeight.getGrade().getValue());
						}

						int ripenessLevel = Utilities.isNotBlank(skuItemWeight.getRipeness()) && Utilities.isNotBlank(skuItemWeight.getRipeness().getValue()) ?
								Integer.parseInt(skuItemWeight.getRipeness().getValue()) : 0;

						if (codeGrade.equals(CODE_GRADE_WASTE) || codeGrade.equals(CODE_GRADE_SEMI_WASTE)) {
							ripenessLevel = 0;
							areaType = WAREHOUSE_AREA_WASTE_TYPE_ID;
						}
						Double qty = Utilities.isBlank(skuItemWeight.getQty()) ? 0 : skuItemWeight.getQty();
						Integer pack = Utilities.isBlank(skuItemWeight.getPack()) ? 0 : skuItemWeight.getPack();
						String skuUuid;
						if (codeGrade.equals(itemPoSku.getSkuUuid()) || codeGrade.equals(CODE_GRADE_WASTE) || codeGrade.equals(CODE_GRADE_SEMI_WASTE)) {
							skuUuid = itemPoSku.getSkuUuid();
						} else {
							skuUuid = codeGrade;
						}

						String uom = Utilities.isNotBlank(skuItemWeight.getUom()) ? skuItemWeight.getUom() : unitOfMeassures;
						var invWarehouseAreaDestination = inventoryService.getAreaByWarehouseUuidAndTypeId(jobPost.getWarehouseSource(), areaType);
						var invSummaries = inventoryService.determineInventorySummaries(poSkuCode, jobPost.getWarehouseSource(),
								invWarehouseAreaDestination, skuUuid, codeGrade, expiryDate);
						logger.info("InvInventorySummaries : {}", invSummaries);

						String summariesKey = poSkuCode + "#" + jobPost.getWarehouseSource() + "#" + invWarehouseAreaDestination.getId() + "#" +
								skuUuid + "#" + codeGrade + "#" + ripenessLevel + (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");
						logger.info("summariesKey : {}", summariesKey);

						Double previousQtyAreaSource = summariesOriQty;
						Double afterQtyAreaSource = summariesOriQty - qty;
						Double previousQtyAreaDestination;
						double afterQtyAreaDestination;
						if (Utilities.isNotBlank(invSummaries)) {
							logger.info("Attempting to update existing repack summaries poSkuCode : {}", invSummaries.getWmsPoSkuCode());
							if (summariesHolder.get(summariesKey) != null) {
								logger.info("Existing repack summariesKey found : {}", summariesKey);
								previousQtyAreaDestination = summariesHolder.get(summariesKey).getQty();
								afterQtyAreaDestination = summariesHolder.get(summariesKey).getQty() + qty;

								summariesHolder.get(summariesKey).setQty(summariesHolder.get(summariesKey).getQty() + qty);
								summariesHolder.get(summariesKey).setPack(summariesHolder.get(summariesKey).getPack() + pack);
							} else {
								logger.info("Existing repack summariesKey not found : {}", summariesKey);
								previousQtyAreaDestination = invSummaries.getQty();
								afterQtyAreaDestination = invSummaries.getQty() + qty;

								invSummaries.setQty(invSummaries.getQty() + qty);
								invSummaries.setPack(Utilities.isNotBlank(invSummaries.getPack()) ? invSummaries.getPack() + pack : pack);
								invSummaries.setUpdatedBy(email);
								invSummaries.setUpdatedAt(Utilities.getCurrentDateTime());
								summariesHolder.put(summariesKey, invSummaries);
							}

							// save stock balance
							stockBalanceService.save(history, invSummariesOri, invSummaries, previousQtyAreaSource, afterQtyAreaSource,
									previousQtyAreaDestination, afterQtyAreaDestination, CODE_TRANSACTION_REPACK, email);
						}
						else {
							logger.info("Attempting to insert repack summaries poSkuCode : {}", poSkuCode);
							if (summariesHolder.get(summariesKey) != null) {
								logger.info("New repack summariesKey found : {}", summariesKey);
								previousQtyAreaDestination = summariesHolder.get(summariesKey).getQty();
								afterQtyAreaDestination = summariesHolder.get(summariesKey).getQty() + qty;

								summariesHolder.get(summariesKey).setQty(summariesHolder.get(summariesKey).getQty() + qty);
								summariesHolder.get(summariesKey).setPack(summariesHolder.get(summariesKey).getPack() + pack);
							} else {
								logger.info("New repack summariesKey not found : {}", summariesKey);
								previousQtyAreaDestination = 0D;
								afterQtyAreaDestination = qty;

								var newItemSummaries = new InvInventorySummaries();
								newItemSummaries.setWarehouse(jobPost.getWarehouseSource());
								newItemSummaries.setWmsPoSkuCode(poSkuCode);
								newItemSummaries.setCodeGrade(codeGrade);
								newItemSummaries.setExpiryDate(expiryDate);
								newItemSummaries.setArea(invWarehouseAreaDestination);
								newItemSummaries.setSkuUuid(skuUuid);
								newItemSummaries.setQty(qty);
								newItemSummaries.setInboundDate(inboundDate);
								newItemSummaries.setIsActive(true);
								newItemSummaries.setSupplierName(supplierName);
								newItemSummaries.setSupplierUuid(supplierUuid);
								newItemSummaries.setUom(uom);
								newItemSummaries.setCreatedAt(Utilities.getCurrentDateTime());
								newItemSummaries.setCreatedBy(email);
								newItemSummaries.setPhotos(itemPoSku.getPhoto());
								newItemSummaries.setParentId(invSummariesOri.getId().intValue());
								newItemSummaries.setPack(pack);
								newItemSummaries.setIsUnpack(true);
								summariesHolder.put(summariesKey, newItemSummaries);
							}

							// save stock balance
							stockBalanceService.save(history, invSummariesOri, invSummaries, previousQtyAreaSource, afterQtyAreaSource,
									previousQtyAreaDestination, afterQtyAreaDestination, CODE_TRANSACTION_REPACK, email);
						}

						summariesOriQty -= qty;
						totalQty += qty;
						totalPack += pack;
					}

					logger.info("Updating original repack summariesKey : {}", summariesKeyOri);
					logger.info("TotalPack : {}", totalPack);
					invSummariesOri.setQty(invSummariesOri.getQty() - totalQty);
					invSummariesOri.setUpdatedBy(email);
					invSummariesOri.setUpdatedAt(Utilities.getCurrentDateTime());
					summariesHolder.put(summariesKeyOri, invSummariesOri);
				}
			}
		}

		List<InvInventorySummaries> listUpdate = invInventorySummariesDao.saveAll(new ArrayList<>(summariesHolder.values()));

		logger.info(REPACK_LIST_UPDATE, listUpdate.size());
		return listUpdate;
	}

	public void saveSummaries(JobSheetDto jobPost, String email) {
		List<PoSkuDto> listPoSku = jobPost.getList();
		String warehouse = jobPost.getWarehouseSource();
		Long areaSource = jobPost.getAreaSource();
		Long areaTarget = jobPost.getAreaDestination();

		for (PoSkuDto itemPoSku : listPoSku) {
			String skuUuidOri = itemPoSku.getSkuUuid();
			String uom = itemPoSku.getUnitOfMeassures();
			List<PoInboundWeightDto> listSkuWeight = itemPoSku.getPoList();

			for (PoInboundWeightDto skuWeight : listSkuWeight) {
				List<PoItemWeightDto> listSkuItem = skuWeight.getItemList();
				if(Utilities.isNotBlank(listSkuItem)) {
					for (PoItemWeightDto skuItemWeight : listSkuItem) {
                        List<InvInventorySummaries> summaries = invInventorySummariesDao.findSummariesForRepack(warehouse, skuUuidOri, uom);

                        if(Boolean.FALSE.equals(summaries.isEmpty())
								&& !logger.isDebugEnabled()) {
                        	logger.debug("list repack summaries: {}", Utilities.objToJsonString(summaries));
                        }

						Integer areaType = WAREHOUSE_AREA_STAGING_TYPE_ID;
						String codeGrade = skuItemWeight.getGrade().getValue();
						Integer ripenessLevel = Utilities.isNotBlank(skuItemWeight.getRipeness()) ? Integer.parseInt(skuItemWeight.getRipeness().getValue()) : 0;

						if(codeGrade.equals(CODE_GRADE_WASTE) || codeGrade.equals(CODE_GRADE_SEMI_WASTE)){
							ripenessLevel = 0;
							areaType = WAREHOUSE_AREA_WASTE_TYPE_ID;
						}

						Double qty = Utilities.isBlank(skuItemWeight.getQty()) ? 0 : skuItemWeight.getQty();
						int pack = Utilities.isBlank(skuItemWeight.getPack()) ? 0 : skuItemWeight.getPack();
						String skuUuid;
						if(codeGrade.equals(itemPoSku.getSkuUuid()) || codeGrade.equals(CODE_GRADE_WASTE) || codeGrade.equals(CODE_GRADE_SEMI_WASTE)) {
							skuUuid = itemPoSku.getSkuUuid();
						} else {
							skuUuid = codeGrade;
						}

						var sourceArea = inventoryService.getWarehouseAreaById(areaSource);
						InvWarehouseArea targetArea;
						if(areaTarget != null && !areaType.equals(WAREHOUSE_AREA_WASTE_TYPE_ID)) {
							targetArea = inventoryService.getWarehouseAreaById(areaTarget);
						} else {
							targetArea = inventoryService.getAreaByWarehouseUuidAndTypeId(warehouse, areaType);
						}

						var repackTargetDate = determineTargetDate();
                        Double remainingQty = qty;
                        for(InvInventorySummaries summary : summaries) {
                            if (summary.getQty() > 0
									&& remainingQty > 0) {
									InvInventoryHistory history;
									Double previousQtyAreaSource;
									double afterQtyAreaSource;
									Double previousQtyAreaDestination;
									double afterQtyAreaDestination;

									logger.debug("Repack Remaining Qty: {}", remainingQty);

                                    if (remainingQty <= summary.getQty()) {
										previousQtyAreaSource = summary.getQty();
										afterQtyAreaSource = summary.getQty() - remainingQty;

										logger.debug("Repack Pre Qty Area Source: {}", previousQtyAreaSource);
										logger.debug("Repack After Qty Area Source: {}", afterQtyAreaSource);

                                        Double currentQty = remainingQty;
										logger.debug("Repack Current Qty: {}", currentQty);
										logger.debug("Repack Saved Qty: {}", (summary.getQty() - remainingQty));
										summary.setQty(summary.getQty() - remainingQty);
                                        invInventorySummariesDao.save(summary);

										Double partialPack = (currentQty / qty) * pack;
                                        InvInventorySummaries checkSummary = inventoryService.determineInventorySummaries(summary.getWmsPoSkuCode(), warehouse,
                                        		targetArea, skuUuid, codeGrade, summary.getExpiryDate());

										logger.debug("Repack Partial Pack: {}", partialPack);

										if(checkSummary != null) {
											logger.debug("Repack Check Summary: {}", checkSummary);
											previousQtyAreaDestination = checkSummary.getQty();
											afterQtyAreaDestination = checkSummary.getQty() + currentQty;

											logger.debug("Repack Previous Destination: {}", previousQtyAreaDestination);
											logger.debug("Repack After Destination: {}", afterQtyAreaDestination);

											checkSummary.setQty(checkSummary.getQty() + currentQty);
                                            checkSummary.setPack(Utilities.isNotBlank(checkSummary.getPack()) ? checkSummary.getPack() + partialPack.intValue() : partialPack.intValue());
                                            checkSummary.setUpdatedBy(email);
                                            checkSummary.setUpdatedAt(Utilities.getCurrentDateTime());
                                            invInventorySummariesDao.save(checkSummary);
											history = createHistoryFromSummaries(checkSummary, sourceArea, targetArea, currentQty, partialPack.intValue(),
													skuUuid, codeGrade, ripenessLevel, skuItemWeight.getNote(), email);

										} else {
											previousQtyAreaDestination = 0D;
											afterQtyAreaDestination = currentQty;

                                            checkSummary = createSummariesFromSummaries(summary, targetArea, currentQty, partialPack.intValue(), skuUuid, codeGrade, email);
											history = createHistoryFromSummaries(summary, sourceArea, targetArea, currentQty, partialPack.intValue(), skuUuid, codeGrade,
													ripenessLevel, skuItemWeight.getNote(), email);

										}
										if (!logger.isDebugEnabled()) {
											logger.debug(REPACK_HISTORY, Utilities.objToJsonString(history));
										}
										if(skuItemWeight.getSlot() != null && Utilities.isNotBlank(skuItemWeight.getSlot().getValue())) {
											logger.info("saveTargetRepack 1 : Slot {}, partialPack {}, currentQty {}", skuItemWeight.getSlot().getValue(), partialPack, currentQty);
											Thread targetRepackThread = new Thread(() -> saveTargetRepack(warehouse, skuUuid, repackTargetDate, skuItemWeight.getSlot().getValue(), partialPack.intValue(), currentQty, email));
											targetRepackThread.start();
										}

                                        // save stock balance
										stockBalanceService.save(history, summary, checkSummary, previousQtyAreaSource, afterQtyAreaSource,
												previousQtyAreaDestination, afterQtyAreaDestination, CODE_TRANSACTION_REPACK, email);

                                        break;
                                    } else {
										previousQtyAreaSource = summary.getQty();
										afterQtyAreaSource = 0D;

                                        Double currentQty = summary.getQty();
                                        remainingQty = remainingQty - currentQty;
                                        summary.setQty(0D);
                                        invInventorySummariesDao.save(summary);

										Double partialPack = (currentQty / qty) * pack;
										if(partialPack % 1 != 0) {
											partialPack += 1D;	// TO DO hopefully ok
										}

                                        InvInventorySummaries checkSummary = inventoryService.determineInventorySummaries(summary.getWmsPoSkuCode(), warehouse,
                                                targetArea, skuUuid, codeGrade, summary.getExpiryDate());

                                        if(checkSummary != null) {
											previousQtyAreaDestination = checkSummary.getQty();
											afterQtyAreaDestination = checkSummary.getQty() + currentQty;

											checkSummary.setQty(checkSummary.getQty() + currentQty);
                                            checkSummary.setPack(Utilities.isNotBlank(checkSummary.getPack()) ? checkSummary.getPack() + partialPack.intValue() : partialPack.intValue());
                                            checkSummary.setUpdatedBy(email);
                                            checkSummary.setUpdatedAt(Utilities.getCurrentDateTime());
                                            invInventorySummariesDao.save(checkSummary);

											history = createHistoryFromSummaries(checkSummary, sourceArea, targetArea, currentQty, partialPack.intValue(),
													skuUuid, codeGrade, ripenessLevel, skuItemWeight.getNote(), email);

										} else {
											previousQtyAreaDestination = 0D;
											afterQtyAreaDestination = currentQty;

											checkSummary = createSummariesFromSummaries(summary, targetArea, currentQty, partialPack.intValue(), skuUuid, codeGrade, email);
											history = createHistoryFromSummaries(summary, sourceArea, targetArea, currentQty, partialPack.intValue(),
													skuUuid, codeGrade, ripenessLevel, skuItemWeight.getNote(), email);

										}
										if (!logger.isDebugEnabled()) {
											logger.debug(REPACK_HISTORY, Utilities.objToJsonString(history));
										}

										if(skuItemWeight.getSlot() != null && Utilities.isNotBlank(skuItemWeight.getSlot().getValue())) {
											logger.info("saveTargetRepack 2 : Slot {}, partialPack {}, currentQty {}", skuItemWeight.getSlot().getValue(), partialPack, currentQty);
											final Integer finalPartialPack = partialPack.intValue();
											Thread targetRepackThread = new Thread(() -> saveTargetRepack(warehouse, skuUuid, repackTargetDate, skuItemWeight.getSlot().getValue(), finalPartialPack, currentQty, email));
											targetRepackThread.start();
										}

										// save stock balance
										stockBalanceService.save(history, summary, checkSummary, previousQtyAreaSource, afterQtyAreaSource,
												previousQtyAreaDestination, afterQtyAreaDestination, CODE_TRANSACTION_REPACK, email);
                                    }
                                }
                            }
					}
				}
			}
		}

	}

	private InvInventorySummaries createSummariesFromSummaries(InvInventorySummaries summary, InvWarehouseArea area,
                                              Double qty, Integer pack, String skuUuid, String codeGrade, String email) {
        var newSummary = new InvInventorySummaries();
        newSummary.setWarehouse(summary.getWarehouse());
        newSummary.setWmsPoSkuCode(summary.getWmsPoSkuCode());
        newSummary.setCodeGrade(codeGrade);
        newSummary.setExpiryDate(summary.getExpiryDate());
        newSummary.setArea(area);
        newSummary.setSkuUuid(skuUuid);
        newSummary.setQty(qty);
        newSummary.setInboundDate(summary.getInboundDate());
        newSummary.setIsActive(true);
        newSummary.setSupplierName(summary.getSupplierName());
        newSummary.setSupplierUuid(summary.getSupplierUuid());
        newSummary.setUom(summary.getUom());
        newSummary.setCreatedAt(Utilities.getCurrentDateTime());
        newSummary.setCreatedBy(email);
        newSummary.setPhotos(summary.getPhotos());
        newSummary.setParentId(summary.getId().intValue());
        newSummary.setPack(pack);
        newSummary.setIsUnpack(true);
        invInventorySummariesDao.save(newSummary);
        return newSummary;
    }

    private InvInventoryHistory createHistoryFromSummaries(InvInventorySummaries summary, InvWarehouseArea sourceArea, InvWarehouseArea destinationArea, Double qty,
                                            Integer pack, String skuUuid, String codeGrade, Integer ripenessLevel,
											String note, String email) {
        var newHistory = new InvInventoryHistory();
		newHistory.setAreaSource(sourceArea.getId());
		newHistory.setAreaDestination(destinationArea.getId());
        newHistory.setCodeGrade(codeGrade);
        newHistory.setCodeTransaction(Constants.CODE_TRANSACTION_REPACK);
        newHistory.setExpiryDate(summary.getExpiryDate());
        newHistory.setInboundDate(summary.getInboundDate());
        newHistory.setQty(qty);
        newHistory.setRipenessLevel(ripenessLevel);
        newHistory.setSkuUuid(skuUuid);
        newHistory.setSupplierName(summary.getSupplierName());
        newHistory.setSupplierUuid(summary.getSupplierUuid());
        newHistory.setUom(summary.getUom());
        newHistory.setWarehouseDestination(summary.getWarehouse());
        newHistory.setWarehouseSource(summary.getWarehouse());
        newHistory.setWmsPoSkuCode(summary.getWmsPoSkuCode());
        newHistory.setCreatedAt(Utilities.getCurrentDateTime());
        newHistory.setCreatedBy(email);
        newHistory.setParentId(summary.getId().intValue());
        newHistory.setIsUnpack(true);
        newHistory.setPack(pack);
        newHistory.setPhotos(summary.getPhotos());
		newHistory.setNote(note);
        invInventoryHistoryDao.save(newHistory);
        return newHistory;
    }

	public JobSheetDto saveRepack(JobSheetDto jobPost, String email) {
		return inventoryService.saveStaging(jobPost,0,email,Constants.CODE_TRANSACTION_REPACK);
	}

	public JobPostResponse submitRepack(JobPostRequest jobPostRequest, String email) {
		long start = new Date().getTime();
		JobSheetDto jobPost = jobPostRequest.getJobPost();

				var success = true;
				if (Utilities.isNotBlank(jobPostRequest.getSource()) && jobPostRequest.getSource().equalsIgnoreCase(UPLOAD_TEXT)) {
					success = inventoryService.validateJob(jobPost);
					if (success) {
						var jobSheetDto = inventoryService.saveStaging(jobPost, 1, email, CODE_TRANSACTION_REPACK);
						var stagingJob = invStagingJobDao.get(jobSheetDto.getId(), CODE_TRANSACTION_REPACK);
						success = inventoryService.validateJobRepack(jobPost, stagingJob);
						if (success) {
							var savedInvSummaries = this.saveHistoryAndSummaries(jobPost, email);
							logger.info(String.valueOf(savedInvSummaries));
						}
					}

					// log the time
					long end = new Date().getTime();
					float timeSecs = getElapsedSeconds(start, end);
					logger.info("Done processing upload Repack {} PO SKUs in {} seconds", jobPost.getList().size(), timeSecs);
				} else {

					this.saveSummaries(jobPost, email);

					// log the time
					long end = new Date().getTime();
					float timeSecs = getElapsedSeconds(start, end);
					logger.info("Done processing Repack {} PO SKUs in {} seconds", jobPost.getList().size(), timeSecs);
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

	public PoBySkuIdDto getPoBySkuId(String warehouseId, String skuId){
		long start = new Date().getTime();
		List<PoBySkuId> listPoBySkuId = invInventorySummariesDao.findPoBySkuIdRepack(warehouseId,skuId);
		logger.debug("list Po item by sku uuid: {}", listPoBySkuId);
		List<PoItem> listPoItem = new ArrayList<>();
		for (PoBySkuId item : listPoBySkuId){
			if(item.getInitialWeight() > 0) {
				listPoItem.add(new PoItem(item.getWmsPoSkuCode(), item.getSkuUuid(), null, null,
						item.getInboundDate().getTime(), item.getInitialWeight(), item.getUom(),
						item.getExpiryDate() != null ? item.getExpiryDate().getTime() : null,
						item.getSupplierId(), item.getSupplierName(), item.getCodeGrade(), item.getInboundQty(), null, null));
			}
		}

		var poBySkuId = new PoBySkuIdDto();
		if(Utilities.isNotBlank(listPoBySkuId)){
			Double totalWeight = listPoItem.stream().mapToDouble(PoItem::getInitialWeight).reduce(0,(a, b) -> a + b);
			poBySkuId.setSkuUuid(listPoBySkuId.get(0).getSkuUuid());
			poBySkuId.setTotalWeight(totalWeight);
			poBySkuId.setPoItems(listPoItem);
		}
		logger.debug("list Po by sku uuid : {}", poBySkuId);
		long end = new Date().getTime();
		float timeSecs = getElapsedSeconds(start, end);
		logger.info("Done Repack PoBySkuId {} warehouseId {} in {} seconds", skuId, warehouseId, timeSecs);
		return poBySkuId;
	}

	public List<PoItem> getPoByPoSkuCode(String warehouseId, String wmsPoSkuCode) {
		long start = new Date().getTime();
		List<PoBySkuId> listPoBySkuId = invInventorySummariesDao.findPoByPoSkuCodeRepack(warehouseId, wmsPoSkuCode);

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
						item.getSupplierId(), item.getSupplierName(), item.getCodeGrade(), item.getInboundQty(), photo, category, item.getTotalPack()));
			}
		}
		logger.debug("poItems : {}", poItems);
		long end = new Date().getTime();
		float timeSecs = getElapsedSeconds(start, end);
		logger.info("Done Repack PoByPoSkuCode {} warehouseId {} in {} seconds", wmsPoSkuCode, warehouseId, timeSecs);
		return poItems;
	}

	public List<RowValidInvSummariesDto> rowValidationInvSummaries(List<String> wmsPoSkuCodes) {
		long start = new Date().getTime();
		List<RowValidationInvSummaries> listRowValidationinvSummaries = invInventorySummariesDao.rowValidationUploadInvSummaries(wmsPoSkuCodes);
		List<RowValidInvSummariesDto> listRowValidationResponse = new ArrayList<>();
		if(Utilities.isNotBlank(listRowValidationinvSummaries)) {
			for (RowValidationInvSummaries itemRow : listRowValidationinvSummaries) {
				var item = new RowValidInvSummariesDto(itemRow.getWmsPoSkuCode());
				item.setSupplierUuid(itemRow.getSupplierUuid());
				item.setSupplierName(itemRow.getSupplierName());
				item.setExpiryDate(itemRow.getExpiryDate() != null ? itemRow.getExpiryDate().getTime() : null);
				item.setInboundDate(itemRow.getInboundDate() != null ? itemRow.getInboundDate().getTime() : null);
				item.setUom(itemRow.getUom());
				item.setPhotos(itemRow.getPhotos());
				item.setIsExist(true);
				listRowValidationResponse.add(item);
			}
		}
		logger.debug("list row validation : {}", listRowValidationResponse);
		long end = new Date().getTime();
		float timeSecs = getElapsedSeconds(start, end);
		logger.info("Done Repack rowValidation {} PoSkuCodes in {} seconds", wmsPoSkuCodes.size(), timeSecs);
		return listRowValidationResponse;
	}

	public TotalWeightBySkuDto getTotalWeightBySkuRepack(String warehouseId, String skuId, String uom) {
		var totalSkuWeight = invInventorySummariesDao.findTotalWeightBySkuRepack(warehouseId, skuId, uom);
		var totalSkuWeightDto = new TotalWeightBySkuDto();
		if (Utilities.isNotBlank(totalSkuWeight)) {
			totalSkuWeightDto = new TotalWeightBySkuDto(totalSkuWeight.getSkuUuid(), totalSkuWeight.getTotalWeight(), totalSkuWeight.getUom());
		}

		List<String> skuUuids = new ArrayList<>();
		skuUuids.add(skuId);

		SkuGradeResponse gradeResponse = ossService.getSkuGrades(skuId);
		if(Utilities.isNotBlank(gradeResponse) && Utilities.isNotBlank(gradeResponse.getSkuGrades())) {
			skuUuids.addAll(gradeResponse.getSkuGrades().stream().map(skuGrade -> skuGrade.getSku().getId()).collect(Collectors.toList()));
		}
		logger.info("TotalWeightBySkuRepack skuUuids : {}", skuUuids);

		List<TargetRepackDto> targetRepacks = new ArrayList<>();
		var targetDate = determineTargetDate();
		List<InvTargetRepack> invTargetRepacks = getTargetRepacks(warehouseId, targetDate, skuUuids);
		logger.info("invTargetRepacks : {}", Utilities.isNotBlank(invTargetRepacks) ? invTargetRepacks.size() : 0);
		if(Utilities.isNotBlank(invTargetRepacks)) {
			for(InvTargetRepack invTargetRepack : invTargetRepacks) {
				Integer totalPack = Utilities.isNotBlank(invTargetRepack.getTotalPack()) ? invTargetRepack.getTotalPack() : 0;
				Double totalPackUos = Utilities.isNotBlank(invTargetRepack.getTotalPackUos()) ? invTargetRepack.getTotalPackUos() : 0;
				var targetRepackDto = new TargetRepackDto(invTargetRepack.getWarehouse(), invTargetRepack.getSkuUuid(),  invTargetRepack.getSkuName(),
						invTargetRepack.getTargetDate(), totalPack, totalPackUos, invTargetRepack.getTargetUom(), null, invTargetRepack.getSlot());

				targetRepacks.add(targetRepackDto);
			}
		}
		logger.info("targetRepacks : {}", Utilities.isNotBlank(targetRepacks) ? targetRepacks.size() : 0);

		totalSkuWeightDto.setTargetRepacks(targetRepacks);
		return totalSkuWeightDto;
	}

	public List<InvTargetRepack> getTargetRepacks(String warehouse, Date targetDate, List<String> skuUuids) {
		return invTargetRepackDao.findAllByWarehouseAndTargetDateAndSkuUuidIn(warehouse, targetDate, skuUuids);
	}

	public List<InvTargetRepack> getTargetRepacks(String warehouse, Date targetDate) {
		return invTargetRepackDao.findAllByWarehouseAndTargetDate(warehouse, targetDate);
	}

	public List<InvTargetRepack> getAllTargetRepacks() {
		return invTargetRepackDao.findAll();
	}

	public void saveTargetRepacks(List<TargetRepackDto> targetRepacks) {
		String email = ThreadContext.get(USER_EMAIL);
		List<InvTargetRepack> invTargetRepacks = targetRepacks.stream().map(tr -> new InvTargetRepack(tr.getWarehouse(), tr.getSkuUuid(), tr.getSkuName(),
						tr.getTargetDate(), (Utilities.isNotBlank(tr.getTotalPack()) ? tr.getTotalPack() : 0),
						(Utilities.isNotBlank(tr.getTotalPackUos()) ? tr.getTotalPackUos() : 0), tr.getTargetUom(), tr.getSlot())).collect(Collectors.toList());

		// dealing with target repack
		for(InvTargetRepack invTargetRepack : invTargetRepacks) {
			var checkTargetRepack = invTargetRepackDao.get(invTargetRepack.getWarehouse(),
					invTargetRepack.getSkuUuid(), invTargetRepack.getTargetDate(), invTargetRepack.getSlot());

			if(checkTargetRepack != null) {
				checkTargetRepack.setSkuName(invTargetRepack.getSkuName());
				checkTargetRepack.setTargetUom(invTargetRepack.getTargetUom());
				checkTargetRepack.setUpdatedAt(Utilities.getCurrentDateTime());
				checkTargetRepack.setUpdatedBy(email);
				invTargetRepackDao.save(checkTargetRepack);
			} else {
				invTargetRepack.setCreatedAt(Utilities.getCurrentDateTime());
				invTargetRepack.setCreatedBy(email);
				invTargetRepackDao.save(invTargetRepack);
			}
		}
	}

	public void saveTargetRepack(String warehouse, String skuUuid, Date targetDate, String slotOri, Integer pack, Double packUos, String email) {
		String slot = Utilities.isNotBlank(slotOri) ? slotOri : "0";
		var targetRepack = invTargetRepackDao.get(warehouse, skuUuid, targetDate, slot);

		if(targetRepack != null) {
			Integer totalPackOri = Utilities.isNotBlank(targetRepack.getTotalPack()) ? targetRepack.getTotalPack() : 0;
			Double totalPackUosOri = Utilities.isNotBlank(targetRepack.getTotalPackUos()) ? targetRepack.getTotalPackUos() : 0;

			if(totalPackOri + pack <= targetRepack.getTargetUom()) {
				targetRepack.setTotalPack(totalPackOri + pack);
				targetRepack.setTotalPackUos(totalPackUosOri + packUos);
				targetRepack.setUpdatedAt(Utilities.getCurrentDateTime());
				targetRepack.setUpdatedBy(email);
				invTargetRepackDao.save(targetRepack);
			} else {
				InvTargetRepack lastSlotTargetRepack = invTargetRepackDao.getLastSlot(warehouse, skuUuid, targetDate);
				Integer remainingPack = pack;
				Double remainingPackUos = packUos;
				InvTargetRepack currentTargetRepack = null;
				while (remainingPack > 0) {

					if(currentTargetRepack == null) {
						currentTargetRepack = targetRepack;
					} else {
						String nextSlot = String.valueOf(Integer.parseInt(currentTargetRepack.getSlot()) + 1);
						currentTargetRepack = invTargetRepackDao.get(warehouse, skuUuid, targetDate, nextSlot);
					}

					if(currentTargetRepack != null) {
						totalPackOri = Utilities.isNotBlank(currentTargetRepack.getTotalPack()) ? currentTargetRepack.getTotalPack() : 0;
						totalPackUosOri = Utilities.isNotBlank(currentTargetRepack.getTotalPackUos()) ? currentTargetRepack.getTotalPackUos() : 0;
						if (currentTargetRepack.getSlot().equals(lastSlotTargetRepack.getSlot())) {
							currentTargetRepack.setTotalPack(totalPackOri + remainingPack);
							currentTargetRepack.setTotalPackUos(totalPackUosOri + remainingPackUos);
							currentTargetRepack.setUpdatedAt(Utilities.getCurrentDateTime());
							currentTargetRepack.setUpdatedBy(email);
							invTargetRepackDao.save(currentTargetRepack);
							remainingPack = 0;
							remainingPackUos = 0D;
						} else {
							Integer neededPack = currentTargetRepack.getTargetUom() - totalPackOri;
							if(remainingPack < neededPack) {
								neededPack = remainingPack;
							}
							Double neededPackUos = (neededPack.doubleValue() / remainingPack.doubleValue()) * remainingPackUos;
							remainingPack = remainingPack - neededPack;
							remainingPackUos = remainingPackUos - neededPackUos;
							currentTargetRepack.setTotalPack(totalPackOri + neededPack);
							currentTargetRepack.setTotalPackUos(totalPackUosOri + neededPackUos);
							currentTargetRepack.setUpdatedAt(Utilities.getCurrentDateTime());
							currentTargetRepack.setUpdatedBy(email);
							invTargetRepackDao.save(currentTargetRepack);
						}
					} else {
						logger.info("TargetRepack is not found for slot {}", (Integer.parseInt(slot) + 1));
					}
				}
			}
		}
	}

	public Date determineTargetDate() {
		var createdDate = Utilities.getCurrentDateTime();

		Date todayAtCutOffHour = Utilities.getTodayAt(propertyConfig.getRepackCutOffHour());

		if(createdDate.before(todayAtCutOffHour)) {
			return Utilities.getTodayDate();
		} else {
			return Utilities.getTomorrowDate();
		}
	}

	private InvInventoryHistory saveHistory(String poSkuCode, InvInventorySummaries invSummariesOri, PoItemWeightDto skuItemWeight, String skuUuid, String warehouseSource, String warehouseDestination,
											Long areaSourceId, Long areaDestinationId, Date expiryDate, Date inboundDate, String supplierUuid, String supplierName,
											String uom, String photo, String email) {
		String codeGrade;
		if(Utilities.isBlank(skuItemWeight.getGrade())){
			codeGrade = skuUuid;
		}else{
			codeGrade = (Utilities.isBlank(skuItemWeight.getGrade().getValue()) ? skuUuid : skuItemWeight.getGrade().getValue());
		}

		int ripenessLevel;
		if(Utilities.isBlank(skuItemWeight.getRipeness())){
			ripenessLevel = 0;
		}else{
			ripenessLevel = (Utilities.isBlank(skuItemWeight.getRipeness().getValue()) ? 0 : Integer.parseInt(skuItemWeight.getRipeness().getValue()));
		}

		Double qty = Utilities.isBlank(skuItemWeight.getQty()) ? null : skuItemWeight.getQty();
		Integer pack = Utilities.isBlank(skuItemWeight.getPack()) ? null : skuItemWeight.getPack();
		String note = Utilities.isBlank(skuItemWeight.getNote()) ? null : skuItemWeight.getNote();

		var itemInvHistory = new InvInventoryHistory();
		itemInvHistory.setAreaSource(areaSourceId);
		itemInvHistory.setAreaDestination(areaDestinationId);
		itemInvHistory.setCodeGrade(codeGrade);
		itemInvHistory.setCodeTransaction(Constants.CODE_TRANSACTION_REPACK);
		itemInvHistory.setExpiryDate(expiryDate);
		itemInvHistory.setInboundDate(inboundDate);
		itemInvHistory.setQty(qty);
		itemInvHistory.setRipenessLevel(ripenessLevel);
		itemInvHistory.setSkuUuid(skuUuid);
		itemInvHistory.setSupplierName(supplierName);
		itemInvHistory.setSupplierUuid(supplierUuid);
		itemInvHistory.setUom(uom);
		itemInvHistory.setWarehouseSource(warehouseSource);
		itemInvHistory.setWarehouseDestination(warehouseDestination);
		itemInvHistory.setWmsPoSkuCode(poSkuCode);
		itemInvHistory.setCreatedAt(Utilities.getCurrentDateTime());
		itemInvHistory.setCreatedBy(email);
		if(invSummariesOri != null) {
			itemInvHistory.setParentId(invSummariesOri.getId().intValue());
		}
		itemInvHistory.setIsUnpack(true);
		itemInvHistory.setPack(pack);
		itemInvHistory.setPhotos(photo);
		itemInvHistory.setUploadPhotos(skuItemWeight.getUploadPhoto());
		itemInvHistory.setNote(note);
		invInventoryHistoryDao.save(itemInvHistory);

		return itemInvHistory;
	}

	public JobPostResponse reloadQuantity(JobSheetDto jobPost) {
		String warehouseSource = jobPost.getWarehouseSource();

		List<PoSkuDto> poSkuList = jobPost.getList();
		for (PoSkuDto poSku : poSkuList) {
			String skuUuid = poSku.getSkuUuid();
			String uom = poSku.getUnitOfMeassures();

			logger.info("Reload quantity for warehouse {}, skuUuid {}, uom {}", warehouseSource, skuUuid, uom);
			var totalSkuWeight = invInventorySummariesDao.findTotalWeightBySkuRepack(warehouseSource, skuUuid, uom);
			if(totalSkuWeight != null && totalSkuWeight.getTotalWeight() != null) {
				logger.info("TotalWeight : {}", totalSkuWeight.getTotalWeight());
				poSku.setTotalQty(String.valueOf(totalSkuWeight.getTotalWeight()));
			}
		}

		return new JobPostResponse(true, jobPost);
	}
}
