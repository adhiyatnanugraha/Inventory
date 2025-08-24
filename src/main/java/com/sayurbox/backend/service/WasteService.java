package com.sayurbox.backend.service;

import com.sayurbox.backend.dto.*;
import com.sayurbox.backend.persistence.dao.*;
import com.sayurbox.backend.persistence.domain.InvInventoryHistory;
import com.sayurbox.backend.persistence.domain.InvInventorySummaries;
import com.sayurbox.backend.persistence.domain.InvStaging;
import com.sayurbox.backend.persistence.domain.InvWarehouseArea;
import com.sayurbox.backend.persistence.projection.PoBySkuId;
import com.sayurbox.backend.persistence.projection.RowValidationInvSummaries;
import com.sayurbox.backend.persistence.projection.SkuSearch;
import com.sayurbox.backend.request.JobPostRequest;
import com.sayurbox.backend.request.JobPostResponse;
import com.sayurbox.backend.util.Utilities;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static com.sayurbox.backend.util.Constants.*;

@Service
@Slf4j
public class WasteService extends BaseService {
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

	public List<JobSheetDto> getUnfinishedEntries(String email) {
		return inventoryService.getUnfinishedEntriesWaste(email);
	}

	public PoBySkuIdDto getPoBySkuId(String warehouseId, String skuId) {
		long start = new Date().getTime();
		List<PoBySkuId> listPoBySkuId = invInventorySummariesDao.findPoBySkuIdWaste(warehouseId,skuId);
		logger.debug("Waste listPoBySkuId size: {}", Utilities.isBlank(listPoBySkuId) ? 0 : listPoBySkuId.size());

		List<PoItem> listPoItem = new ArrayList<>();
		for (PoBySkuId item : listPoBySkuId) {
			if(item.getInitialWeight() > 0) {
				listPoItem.add(new PoItem(item.getWmsPoSkuCode(), item.getSkuUuid(), null, null,
						item.getInboundDate() != null ? item.getInboundDate().getTime() : null, item.getInitialWeight(), item.getUom(), item.getExpiryDate() != null ? item.getExpiryDate().getTime() : null,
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

		logger.debug("Waste poBySkuId : {}", poBySkuId);
		long end = new Date().getTime();
		float timeSecs = getElapsedSeconds(start, end);
		logger.info("Done Waste PoBySkuId {} warehouseId {} in {} seconds", skuId, warehouseId, timeSecs);
		return poBySkuId;
	}

	public JobSheetDto saveWaste(JobSheetDto jobPost, String email) {
		return inventoryService.saveStaging(jobPost, 0, email, CODE_TRANSACTION_WASTE);
	}

	@Transactional
	public JobPostResponse submitWaste(JobPostRequest jobPostRequest, String email) {
		long start = new Date().getTime();
		JobSheetDto jobPost = jobPostRequest.getJobPost();

				boolean success;
				if (Utilities.isNotBlank(jobPostRequest.getSource()) && jobPostRequest.getSource().equals(UPLOAD_TEXT)) {
					success = inventoryService.validateJob(jobPost);
					if (success) {

						var jobSheetDto = inventoryService.saveStaging(jobPost, 1, email, CODE_TRANSACTION_WASTE);
						var stagingJob = invStagingJobDao.get(jobSheetDto.getId(), CODE_TRANSACTION_WASTE);
						success = inventoryService.validateJob(jobPost, stagingJob);
						if (success) {

							List<InvStaging> listStaging = invStagingDao.getDetailsByJob(stagingJob);
							List<InvInventoryHistory> histories = this.saveInvHistory(listStaging, email);
							List<InvInventorySummaries> listSavedSummaries = this.saveSummaries(histories, email);
							logger.debug("Waste summaries size : {}", listSavedSummaries.size());

						}
					}

					// log the time
					long end = new Date().getTime();
					float timeSecs = getElapsedSeconds(start, end);
					logger.info("Done processing upload Waste {} PO SKUs in {} seconds", jobPost.getList().size(), timeSecs);
				} else {
					var jobSheetDto = inventoryService.saveStaging(jobPost, 1, email, CODE_TRANSACTION_WASTE);
					var stagingJob = invStagingJobDao.get(jobSheetDto.getId(), CODE_TRANSACTION_WASTE);
					success = inventoryService.validateJob(jobPost, stagingJob);
					if (success) {

						List<InvStaging> listStaging = invStagingDao.getDetailsByJob(stagingJob);
						List<InvInventoryHistory> histories = this.saveInvHistory(listStaging, email);
						List<InvInventorySummaries> listSavedSummaries = this.saveSummaries(histories, email);
						logger.debug("Waste savedSummaries size : {}", listSavedSummaries.size());
						logger.debug("Waste Histories size : {}", histories.size());

					}

					// log the time
					long end = new Date().getTime();
					float timeSecs = getElapsedSeconds(start, end);
					logger.info("Done processing Waste {} PO SKUs in {} seconds", jobPost.getList().size(), timeSecs);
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

	private List<InvInventoryHistory> saveInvHistory(List<InvStaging> listStaging, String email) {
		List<InvInventoryHistory> listInventoryHistory = new ArrayList<>();
		for (InvStaging stagingItem : listStaging) {
			var itemInvHistory = new InvInventoryHistory();
			var invStagingJob = stagingItem.getInvStagingJob();

			String warehouse = invStagingJob.getWarehouseSource();
			List<InvWarehouseArea> wasteAreas = this.invWarehouseAreaDao.findByWarehouseUuidAndTypeId(warehouse, WAREHOUSE_AREA_WASTE_TYPE_ID);
			Long areaId;
			if(Utilities.isNotBlank(invStagingJob.getAreaDestination().getId())){
				areaId = invStagingJob.getAreaDestination().getId();
			}else{
				areaId = (Utilities.isNotBlank(wasteAreas) ? wasteAreas.get(0).getId() : 0);
			}

			String poSkuCode = stagingItem.getWmsPoSkuCode();
			var supplierId = "";
			var supplierName = "";
			var uom = "";

			List<InvInventorySummaries> listInvSumarries = invInventorySummariesDao.findAllByWmsPoSkuCode(poSkuCode);
			if (Boolean.FALSE.equals(listInvSumarries.isEmpty())) {
				supplierId = listInvSumarries.get(0).getSupplierUuid();
				supplierName = listInvSumarries.get(0).getSupplierName();
				uom = listInvSumarries.get(0).getUom();
			}

			itemInvHistory.setAreaDestination(areaId);
			itemInvHistory.setAreaSource(areaId);
			itemInvHistory.setCodeGrade(stagingItem.getCodeGrade());
			itemInvHistory.setCodeTransaction(CODE_TRANSACTION_WASTE);
			itemInvHistory.setExpiryDate(stagingItem.getExpiryDate());
			itemInvHistory.setInboundDate(stagingItem.getInboundDate());
			itemInvHistory.setInvStaging(stagingItem);
			itemInvHistory.setNote(stagingItem.getNote());
			itemInvHistory.setQty(stagingItem.getQty());
			itemInvHistory.setReason(stagingItem.getReason());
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
			itemInvHistory.setUploadPhotos(stagingItem.getUploadPhotos());
			itemInvHistory.setWasteType(stagingItem.getWasteType());
			listInventoryHistory.add(itemInvHistory);
		}

		List<InvInventoryHistory> result = invInventoryHistoryDao.saveAll(listInventoryHistory);
		logger.debug("submit inv history : {}", result);
		return result;
	}

	private List<InvInventorySummaries> saveSummaries(List<InvInventoryHistory> invHistories, String email) {
		Map<String, InvInventorySummaries> wasteMap = new HashMap<>();
		logger.info("inv history:{}",invHistories);
		for(InvInventoryHistory invInventoryHistory :invHistories) {
			String poWmsSkuCode = invInventoryHistory.getWmsPoSkuCode();
			String warehouse = invInventoryHistory.getWarehouseDestination();
			List<InvWarehouseArea> wasteAreas = this.invWarehouseAreaDao.findByWarehouseUuidAndTypeId(warehouse, WAREHOUSE_AREA_WASTE_TYPE_ID);
			Long areaId = Utilities.isNotBlank(wasteAreas) ? wasteAreas.get(0).getId() : 0;
			var invArea = invWarehouseAreaDao.get(areaId);
			String codeGrade = invInventoryHistory.getCodeGrade();

			String skuUuid = invInventoryHistory.getSkuUuid();
			var expiryDate = Utilities.convertDateToString(invInventoryHistory.getExpiryDate());

			String mapKeySource = poWmsSkuCode + "#" + warehouse + "#" + areaId + "#" +
					skuUuid +"#"+ codeGrade  + (invInventoryHistory.getExpiryDate() != null ? "#" + expiryDate : "");
			logger.info("mapKey : {}", mapKeySource);

			logger.info("waste submit - key-poWmsSkuCode:{}", poWmsSkuCode);
			logger.info("waste submit - key-warehouse:{}", warehouse);
			logger.info("waste submit - key-invArea:{}", invArea);
			logger.info("waste submit - key-skuUuid:{}", skuUuid);
			logger.info("waste submit - key-codeGrade:{}", codeGrade);
			logger.info("waste submit - key-expiryDate:{}", invInventoryHistory.getExpiryDate());

			var invSummariesSource = invInventorySummariesDao.get(poWmsSkuCode,
					warehouse, invArea, skuUuid, codeGrade,invInventoryHistory.getExpiryDate());
			logger.info("waste submit - invSummariesSource:{}", invSummariesSource);

			// source
			if (wasteMap.get(mapKeySource) != null) {
					wasteMap.get(mapKeySource).setQty(wasteMap.get(mapKeySource).getQty() - invInventoryHistory.getQty());
			} else {
				if (Utilities.isNotBlank(invSummariesSource)) {
					invSummariesSource.setQty(invSummariesSource.getQty() - invInventoryHistory.getQty());
					invSummariesSource.setUpdatedBy(email);
					invSummariesSource.setUpdatedAt(Utilities.getCurrentDateTime());
					wasteMap.put(mapKeySource, invSummariesSource);
				}
			}
		}

		List<InvInventorySummaries> listUpdate = invInventorySummariesDao.saveAll(new ArrayList<>(wasteMap.values()));
		logger.info("list waste update summaries:{}",listUpdate);
		return listUpdate;
	}

	public List<RowValidInvSummariesDto> rowValidationInvSummaries(List<String> wmsPoSkuCodes) {
		long start = new Date().getTime();
		List<RowValidationInvSummaries> listRowValidationInvSummaries = invInventorySummariesDao.rowValidationUploadInvSummaries(wmsPoSkuCodes);
		List<RowValidInvSummariesDto> listRowValidationResponse = new ArrayList<>();
		if(Utilities.isNotBlank(listRowValidationInvSummaries)) {
			for (RowValidationInvSummaries itemRow : listRowValidationInvSummaries) {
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
		logger.info("Done Waste rowValidation {} PoSkuCodes in {} seconds", wmsPoSkuCodes.size(), timeSecs);
		return listRowValidationResponse;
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
				listPoBySkuId = invInventorySummariesDao.findPoBySkuIdWaste(warehouseUuid, key);

				var poSKuDto = new PoSkuDto();
				poSKuDto.setWarehouseId(warehouseUuid);
				poSKuDto.setUnitOfMeassures(summaries.get(0).getUom());
				poSKuDto.setPhoto(summaries.get(0).getPhotos());
				poSKuDto.setSkuUuid(key);
				List<SkuSearch> skuSearchResult = invInventorySummariesDao.searchSkuByWarehouseAndArea(warehouseUuid,
						areaSource.getId(), Collections.singletonList(key));

				if (Utilities.isNotBlank(skuSearchResult)) {
					poSKuDto.setTotalQty(skuSearchResult.get(0).getTotalWeight()); // TO DO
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

				for (Map.Entry<String, List<InvInventorySummaries>> entryPoMap : poMap.entrySet()) {
					String poKey = entryPoMap.getKey();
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

	private List<InvInventorySummaries> clearWaste(List<InvInventoryHistory> invHistories, String email) {
		Map<String, InvInventorySummaries> wasteMap = new HashMap<>();
		for(InvInventoryHistory invInventoryHistory :invHistories) {

			String poWmsSkuCode = invInventoryHistory.getWmsPoSkuCode();
			String warehouse = invInventoryHistory.getWarehouseDestination();
			Long areaId = invInventoryHistory.getAreaSource();

			var invArea = invWarehouseAreaDao.get(areaId);
			String codeGrade = invInventoryHistory.getCodeGrade();

			String skuUuid = invInventoryHistory.getSkuUuid();

			String mapKeySource = poWmsSkuCode + "#" + warehouse + "#" + areaId + "#" +
					skuUuid +"#"+ codeGrade  + (invInventoryHistory.getExpiryDate() != null ? "#" + dateFormat.format(invInventoryHistory.getExpiryDate()) : "");

			var invSummariesSource = invInventorySummariesDao.get(poWmsSkuCode,
					warehouse, invArea, skuUuid, codeGrade, invInventoryHistory.getExpiryDate());
			logger.info("waste invSummariesSource:{}", invSummariesSource);

			// source
			if (wasteMap.get(mapKeySource) != null) {
				wasteMap.get(mapKeySource).setQty(0D);
			} else {
				if (Utilities.isNotBlank(invSummariesSource)) {
					invSummariesSource.setQty(0D);
					invSummariesSource.setUpdatedBy(email);
					invSummariesSource.setUpdatedAt(Utilities.getCurrentDateTime());
					wasteMap.put(mapKeySource, invSummariesSource);
				}
			}
		}

		return invInventorySummariesDao.saveAll(new ArrayList<>(wasteMap.values()));
	}

	public void autoClearWaste(String warehouse) {
		var createdBy = "system";

		var areaSource = invWarehouseAreaDao.getByWarehouseUuidAndTypeId(warehouse, WAREHOUSE_AREA_WASTE_TYPE_ID);
		var areaDestination = invWarehouseAreaDao.getByWarehouseUuidAndTypeId(warehouse, WAREHOUSE_AREA_WASTE_TYPE_ID);
		var jobPost = this.getJobSheetDto(warehouse, areaSource,areaDestination);

		var jobSheetDto = inventoryService.saveStaging(jobPost, 1, "system", CODE_TRANSACTION_WASTE);
		var stagingJob = invStagingJobDao.get(jobSheetDto.getId(), CODE_TRANSACTION_WASTE);
		logger.debug("Waste staging job : {}", stagingJob);
		List<InvStaging> listStaging = invStagingDao.getDetailsByJob(stagingJob);
		logger.debug("Waste staging list item size : {}", listStaging.size());
		List<InvInventoryHistory> histories = this.saveInvHistory(listStaging, createdBy);
		logger.debug("Waste staging list item history size : {}", histories.size());
		List<InvInventorySummaries> wasteSummaries = this.clearWaste(histories,createdBy);
		logger.debug("Waste result clear qty size : {}", wasteSummaries.size());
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
}
