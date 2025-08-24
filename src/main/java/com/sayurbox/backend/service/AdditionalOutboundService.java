package com.sayurbox.backend.service;

import com.sayurbox.backend.dto.*;
import com.sayurbox.backend.persistence.dao.*;
import com.sayurbox.backend.persistence.domain.*;
import com.sayurbox.backend.persistence.projection.*;
import com.sayurbox.backend.request.JobPostRequest;
import com.sayurbox.backend.request.JobPostResponse;
import com.sayurbox.backend.request.OutboundRequest;
import com.sayurbox.backend.response.DataResponse;
import com.sayurbox.backend.util.Utilities;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static com.sayurbox.backend.util.Constants.*;

@Service
@Slf4j
public class AdditionalOutboundService extends BaseService {
	@Autowired
	private HttpService httpService;

	@Autowired
	private OssService ossService;

	@Autowired
	private InventoryService inventoryService;

	@Autowired
	private StockBalanceService stockBalanceService;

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
		return inventoryService.getUnfinishedEntriesOutbound(email);
	}

	private List<InvInventoryHistory> saveInvHistory(List<InvStaging> listStaging,String email){

		List<InvInventoryHistory> listInventoryHistory = new ArrayList<>();
		for (InvStaging stagingItem: listStaging){
			var itemInvHistory = new InvInventoryHistory();
			var invStagingJob = stagingItem.getInvStagingJob();
			Long areaId = invStagingJob.getAreaSource().getId();
			String warehouse = invStagingJob.getWarehouseSource();
			String poSkuCode = stagingItem.getWmsPoSkuCode();

			var supplierId = "";
			var supplierName = "";
			var uom = "";
			List<InvInventorySummaries> listInvSumarries = invInventorySummariesDao.findAllByWmsPoSkuCode(poSkuCode);

			if(Boolean.FALSE.equals(listInvSumarries.isEmpty())){
				supplierId = listInvSumarries.get(0).getSupplierUuid();
				supplierName = listInvSumarries.get(0).getSupplierName();
				uom = listInvSumarries.get(0).getUom();
			}

			itemInvHistory.setAreaDestination(areaId);
			itemInvHistory.setAreaSource(areaId);
			itemInvHistory.setCodeGrade(stagingItem.getCodeGrade());
			itemInvHistory.setCodeOutbound(stagingItem.getCodeOutbound());
			itemInvHistory.setCodeTransaction(CODE_TRANSACTION_OUTBOUND);
			itemInvHistory.setExpiryDate(stagingItem.getExpiryDate());
			itemInvHistory.setInboundDate(stagingItem.getInboundDate());
			itemInvHistory.setInvStaging(stagingItem);
			itemInvHistory.setPhotos(stagingItem.getPhotos());
			itemInvHistory.setQty(stagingItem.getQty());
			itemInvHistory.setPack(stagingItem.getPack());
			itemInvHistory.setRipenessLevel(stagingItem.getRipenessLevel());
			itemInvHistory.setSkuUuid(stagingItem.getSkuUuid());
			itemInvHistory.setSupplierName(supplierName);
			itemInvHistory.setSupplierUuid(supplierId);
			itemInvHistory.setUom(uom);
			itemInvHistory.setWarehouseDestination(warehouse);
			itemInvHistory.setWarehouseSource(warehouse);
			itemInvHistory.setWmsPoSkuCode(poSkuCode);
			itemInvHistory.setNote(stagingItem.getNote());
			itemInvHistory.setCreatedAt(Utilities.getCurrentDateTime());
			itemInvHistory.setCreatedBy(email);
			listInventoryHistory.add(itemInvHistory);
		}

		return invInventoryHistoryDao.saveAll(listInventoryHistory);
	}

	public List<InvInventoryHistory> saveInvHistory(JobSheetDto jobPost, String email){
		List<InvInventoryHistory> listInventoryHistory = new ArrayList<>();
		List<PoSkuDto> listPoSku = jobPost.getList();
		for (PoSkuDto itemPoSku : listPoSku) {
			String skuUuid = itemPoSku.getSkuUuid();
			String uom = itemPoSku.getUnitOfMeassures();
			List<PoInboundWeightDto> listSkuWeight = itemPoSku.getPoList();
			for (PoInboundWeightDto skuWeight : listSkuWeight) {
				String poSkuCode = skuWeight.getWmsPoSkuCode();
				if(Utilities.isNotBlank(poSkuCode) && Utilities.isNotBlank(skuUuid)) {
					Long expiryDate = skuWeight.getExpiryDate();
					Long inboundDate = skuWeight.getInboundDate();
					String supplierUuid = skuWeight.getSupplierId();
					String supplierName = skuWeight.getSupplierName();

					List<PoItemWeightDto> listSkuItem = skuWeight.getItemList();
					if(Utilities.isNotBlank(listSkuItem)) {
						for (PoItemWeightDto skuItemWeight : listSkuItem) {
							String codeGrade = determineCodeGrade(skuItemWeight, skuUuid, jobPost.getAreaDestination());
							int ripenessLevel;
							if(Utilities.isBlank(skuItemWeight.getRipeness())) {
								ripenessLevel = 0;
							}else{
								ripenessLevel = (Utilities.isBlank(skuItemWeight.getRipeness().getValue()) ? 0 : Integer.parseInt(skuItemWeight.getRipeness().getValue()));
							}
							Double qty = Utilities.isBlank(skuItemWeight.getQty()) ? null : skuItemWeight.getQty();
							Integer pack = Utilities.isBlank(skuItemWeight.getPack()) ? null : skuItemWeight.getPack();
							String note = Utilities.isBlank(skuItemWeight.getNote()) ? null : skuItemWeight.getNote();
							String codeOutbound;
							if(Utilities.isBlank(skuItemWeight.getCodeOutbound())){
								codeOutbound = null;
							}else{
								codeOutbound = (Utilities.isBlank(skuItemWeight.getCodeOutbound().getValue()) ? null : skuItemWeight.getCodeOutbound().getValue());
							}
							var itemInvHistory = new InvInventoryHistory();
							itemInvHistory.setAreaDestination(jobPost.getAreaDestination());
							itemInvHistory.setAreaSource(jobPost.getAreaSource());
							itemInvHistory.setCodeGrade(codeGrade);
							itemInvHistory.setCodeOutbound(codeOutbound);
							itemInvHistory.setCodeTransaction(CODE_TRANSACTION_OUTBOUND);
							itemInvHistory.setCreatedAt(Utilities.getCurrentDateTime());
							itemInvHistory.setCreatedBy(email);
							itemInvHistory.setExpiryDate(expiryDate != null ? new Date(expiryDate) : null);
							itemInvHistory.setInboundDate(inboundDate != null ? new Date(inboundDate) : null);
							itemInvHistory.setNote(note);
							itemInvHistory.setPack(pack);
							itemInvHistory.setPhotos(itemPoSku.getPhoto());
							itemInvHistory.setQty(qty);
							itemInvHistory.setRipenessLevel(ripenessLevel);
							itemInvHistory.setSkuUuid(skuUuid);
							itemInvHistory.setSupplierName(supplierName);
							itemInvHistory.setSupplierUuid(supplierUuid);
							itemInvHistory.setUom(uom);
							itemInvHistory.setWarehouseDestination(jobPost.getWarehouseDestination());
							itemInvHistory.setWarehouseSource(jobPost.getWarehouseSource());
							itemInvHistory.setWmsPoSkuCode(poSkuCode);
							listInventoryHistory.add(itemInvHistory);
						}
					}
				}
			}
		}

		return invInventoryHistoryDao.saveAll(listInventoryHistory);
	}

	public List<InvInventorySummaries> saveSummaries(List<InvInventoryHistory> histories, String email){
		Map<String, InvInventorySummaries> summariesHolder = new HashMap<>();

		for (InvInventoryHistory history : histories) {
			var invWarehouseArea = invWarehouseAreaDao.get(history.getAreaDestination());
			String codeGrade = history.getCodeGrade();
			String skuUuid = history.getSkuUuid();
			Integer ripenessLevel = history.getRipenessLevel();

			InvInventorySummaries invSummaries = inventoryService.determineInventorySummaries(history.getWmsPoSkuCode(), history.getWarehouseDestination(),
					invWarehouseArea, skuUuid, codeGrade, history.getExpiryDate());

			String summariesKey = history.getWmsPoSkuCode() + "#" + history.getWarehouseDestination() + "#" + invWarehouseArea.getId() + "#" +
					skuUuid + "#" + codeGrade + "#" + ripenessLevel + (history.getExpiryDate() != null ? "#" + dateFormat.format(history.getExpiryDate()) : "");
			logger.info("summariesKey : {}", summariesKey);

			if (Utilities.isNotBlank(invSummaries)) {
				logger.info("Attempting to update existing outbound summaries poSkuCode : {}", invSummaries.getWmsPoSkuCode());
				Double previousQtyAreaSource;
				Double afterQtyAreaSource;

				if(summariesHolder.get(summariesKey) != null) {
					logger.info("Existing outbound summariesKey found : {}", summariesKey);
					previousQtyAreaSource = invSummaries.getQty();
					if(Utilities.isNotBlank(history.getQty())) {
						afterQtyAreaSource = invSummaries.getQty() - history.getQty();

						summariesHolder.get(summariesKey).setQty(summariesHolder.get(summariesKey).getQty() - history.getQty());
					} else {
						afterQtyAreaSource = invSummaries.getQty();
					}

					if(Utilities.isNotBlank(summariesHolder.get(summariesKey).getPack()) && Utilities.isNotBlank(history.getPack())) {
						summariesHolder.get(summariesKey).setPack(summariesHolder.get(summariesKey).getPack() - history.getPack());
					}
				} else {
					logger.info("Existing outbound summariesKey not found : {}", summariesKey);
					previousQtyAreaSource = invSummaries.getQty();
					if(Utilities.isNotBlank(history.getQty())) {
						afterQtyAreaSource = invSummaries.getQty() - history.getQty();

						invSummaries.setQty(invSummaries.getQty() - history.getQty());
					} else {
						afterQtyAreaSource = invSummaries.getQty();
					}

					if(Utilities.isNotBlank(invSummaries.getPack()) && Utilities.isNotBlank(history.getPack())) {
						invSummaries.setPack(invSummaries.getPack() - history.getPack());
					}
					invSummaries.setUpdatedBy(email);
					invSummaries.setUpdatedAt(Utilities.getCurrentDateTime());
					summariesHolder.put(summariesKey, invSummaries);
				}

				// save stock balance
				stockBalanceService.save(history, invSummaries, null, previousQtyAreaSource, afterQtyAreaSource,
						null, null, CODE_TRANSACTION_OUTBOUND, email);
			}
		}

		List<InvInventorySummaries> listUpdate = new ArrayList<>();
		if(Utilities.isNotBlank(summariesHolder.values())) {
			listUpdate = invInventorySummariesDao.saveAll(new ArrayList<>(summariesHolder.values()));
		}

		return listUpdate;
	}

	public List<InvInventorySummaries> saveAutoOutboundSummaries(List<InvInventoryHistory> histories, String email){
		Map<String, InvInventorySummaries> summariesHolder = new HashMap<>();

		for (InvInventoryHistory history : histories) {
			var invWarehouseArea = invWarehouseAreaDao.get(history.getAreaDestination());
			String codeGrade = history.getCodeGrade();
			String skuUuid = history.getSkuUuid();
			Integer ripenessLevel = history.getRipenessLevel();

			InvInventorySummaries invSummaries = inventoryService.determineInventorySummaries(history.getWmsPoSkuCode(), history.getWarehouseDestination(),
					invWarehouseArea, skuUuid, codeGrade, history.getExpiryDate());

			String summariesKey = history.getWmsPoSkuCode() + "#" + history.getWarehouseDestination() + "#" + invWarehouseArea.getId() + "#" +
					skuUuid + "#" + codeGrade + "#" + ripenessLevel + (history.getExpiryDate() != null ? "#" + dateFormat.format(history.getExpiryDate()) : "");
			logger.info("summariesKey : {}", summariesKey);

			if (Utilities.isNotBlank(invSummaries)) {

				logger.info("Attempting to update existing outbound summaries poSkuCode : {}", invSummaries.getWmsPoSkuCode());
				if(summariesHolder.get(summariesKey) != null) {
					logger.info("Existing outbound summariesKey found : {}", summariesKey);
					if(Utilities.isNotBlank(invSummaries.getQty())) {
						summariesHolder.get(summariesKey).setQty(0.0);
					}
					if(Utilities.isNotBlank(summariesHolder.get(summariesKey).getPack()) && Utilities.isNotBlank(invSummaries.getPack())) {
						summariesHolder.get(summariesKey).setPack(0);
					}

				} else {
					logger.info("Existing outbound summariesKey not found : {}", summariesKey);
					if(Utilities.isNotBlank(invSummaries.getQty())) {
						invSummaries.setQty(0.0);
					}
					if(Utilities.isNotBlank(invSummaries.getPack())) {
						invSummaries.setPack(0);
					}
					invSummaries.setUpdatedBy(email);
					invSummaries.setUpdatedAt(Utilities.getCurrentDateTime());
					summariesHolder.put(summariesKey, invSummaries);

				}
			}
		}

		List<InvInventorySummaries> listUpdate = new ArrayList<>();
		if(Utilities.isNotBlank(summariesHolder.values())) {
			listUpdate = invInventorySummariesDao.saveAll(new ArrayList<>(summariesHolder.values()));
		}
		
		return listUpdate;
	}

	public JobSheetDto saveOutbound(JobSheetDto jobPost, String email) {
		return inventoryService.saveStaging(jobPost,0,email,CODE_TRANSACTION_OUTBOUND);
	}

	public JobPostResponse submitOutbound(JobPostRequest jobPostRequest, String email) {
		long start = new Date().getTime();
		JobSheetDto jobPost = jobPostRequest.getJobPost();

				List<InvInventoryHistory> histories;
				Boolean success;
				if (Utilities.isNotBlank(jobPostRequest.getSource()) && jobPostRequest.getSource().equalsIgnoreCase(UPLOAD_TEXT)) {
					success = inventoryService.validateJob(jobPost);
					if (Boolean.TRUE.equals(success)) {

						var jobSheetDto = inventoryService.saveStaging(jobPost, 1, email, CODE_TRANSACTION_OUTBOUND);
						var stagingJob = invStagingJobDao.get(jobSheetDto.getId(), CODE_TRANSACTION_OUTBOUND);
						success = inventoryService.validateJob(jobPost, stagingJob);
						if (Boolean.TRUE.equals(success)) {
							histories = this.saveInvHistory(jobPost, email);
							List<InvInventorySummaries> listInvSummaries = this.saveSummaries(histories, email);
							logger.info("outbound list summary size: {}", listInvSummaries.size());

						}
					}

					// log the time
					long end = new Date().getTime();
					float timeSecs = getElapsedSeconds(start, end);
					logger.info("Done processing upload Outbound {} PO SKUs in {} seconds", jobPost.getList().size(), timeSecs);
				} else {

					var jobSheetDto = inventoryService.saveStaging(jobPost, 1, email, CODE_TRANSACTION_OUTBOUND);
					var stagingJob = invStagingJobDao.get(jobSheetDto.getId(), CODE_TRANSACTION_OUTBOUND);
					success = inventoryService.validateJob(jobPost, stagingJob);
					logger.info("outbound validate: {}, with staging job id:{}", success, stagingJob.getId());
					if (Boolean.TRUE.equals(success)) {
						List<InvStaging> listStaging = invStagingDao.getDetailsByJob(stagingJob);
						logger.info("outbound list staging size: {}", listStaging.size());
						histories = this.saveInvHistory(listStaging, email);
						logger.info("outbound list history size: {}", histories.size());
						List<InvInventorySummaries> listInvSummaries = this.saveSummaries(histories, email);
						logger.info("outbound list summary size: {}", listInvSummaries.size());


					}

					// log the time
					long end = new Date().getTime();
					float timeSecs = getElapsedSeconds(start, end);
					logger.info("Done processing Outbound {} PO SKUs in {} seconds", jobPost.getList().size(), timeSecs);
				}
				return new JobPostResponse(success, jobPost);

	}

	public DataResponse outboundWmsRequest(OutboundRequest payload){
		DataResponse response = new DataResponse();
		Map<String,InvStockBalance> mapStockBalance = new HashMap<>();
		if(Utilities.isNotBlank(payload.getSkuData())) {
			if(Utilities.isNotBlank(payload.getWarehouse())) {
				Boolean isValid = Boolean.TRUE;
				List<InvInventorySummaries> listInvInventorySummaries = new ArrayList<>();
				List<InvInventoryHistory> listInvInventoryHistory = new ArrayList<>();
				List<SkuDataDto> listNotValidSku = new ArrayList<>();

				for (SkuDataDto itemPayload : payload.getSkuData()) {
					String skuUuid = itemPayload.getSkuUuid();
					Double payloadQty = itemPayload.getQty();
					String uom = itemPayload.getUom();
					Long areaid = itemPayload.getArea();

					if (Utilities.isBlank(itemPayload.getArea())) {
						response.setIsSuccess(false);
						response.setMessage(NOT_VALID_AREA);
						return response;
					}

					if (Utilities.isBlank(itemPayload.getSkuUuid())) {
						response.setIsSuccess(false);
						response.setMessage(NOT_VALID_SKU);
						return response;
					}

					if (itemPayload.getQty() <= 0) {
						response.setIsSuccess(false);
						response.setMessage(NOT_VALID_QTY);
						return response;
					}

					log.info("request qty:{}, for sku uuid:{}, uom:{} ", payloadQty, skuUuid, uom);

					var area = invWarehouseAreaDao.get(areaid);
					var listAvailableSku = invInventorySummariesDao.getAvailableOutboundListInvSummaries(payload.getWarehouse(),
							area, skuUuid, skuUuid, uom);


					Double reqQty = payloadQty;
					Integer rowIndex = 0;

					if(Utilities.isNotBlank(listAvailableSku)) {
						while (reqQty > 0) {
							log.info("row index:{}", rowIndex);
							if (rowIndex <= listAvailableSku.size() - 1) {
								InvStockBalance stockBalance = new InvStockBalance();

								var invSummaries = listAvailableSku.get(rowIndex);
								Double availableQty = invSummaries.getQty();
								log.info("available qty:{}", availableQty);

								String stockBalanceKey = invSummaries.getWmsPoSkuCode() + "#" + invSummaries.getWarehouse() +"#"+ invSummaries.getSkuUuid()
										+ "#" + invSummaries.getArea().getId() + (invSummaries.getExpiryDate() != null ? "#" + dateFormat.format(invSummaries.getExpiryDate()) : "");


								if (availableQty - reqQty >= 0) {

									var qty = availableQty - reqQty;

									invSummaries.setQty(qty);
									invSummaries.setUpdatedAt(Utilities.getCurrentDateTime());
									invSummaries.setUpdatedBy(CREATED_BY_SYSTEM);
									listInvInventorySummaries.add(invSummaries);

									var itemInvHistory = new InvInventoryHistory();
									itemInvHistory.setAreaSource(areaid);
									itemInvHistory.setAreaDestination(areaid);
									itemInvHistory.setCodeGrade(skuUuid);
									itemInvHistory.setCodeTransaction(CODE_TRANSACTION_OUTBOUND);
									itemInvHistory.setCreatedAt(Utilities.getCurrentDateTime());
									itemInvHistory.setCreatedBy(CREATED_BY_SYSTEM);
									itemInvHistory.setExpiryDate(invSummaries.getExpiryDate());
									itemInvHistory.setInboundDate(invSummaries.getInboundDate());
									itemInvHistory.setNote(payload.getRemarks());
									itemInvHistory.setPack(invSummaries.getPack());
									itemInvHistory.setPhotos(invSummaries.getPhotos());
									itemInvHistory.setQty(reqQty);
									itemInvHistory.setSkuUuid(skuUuid);
									itemInvHistory.setSupplierName(invSummaries.getSupplierName());
									itemInvHistory.setSupplierUuid(invSummaries.getSupplierUuid());
									itemInvHistory.setUom(invSummaries.getUom());
									itemInvHistory.setWarehouseSource(payload.getWarehouse());
									itemInvHistory.setWarehouseDestination(payload.getWarehouse());
									itemInvHistory.setWmsPoSkuCode(invSummaries.getWmsPoSkuCode());
									itemInvHistory.setRipenessLevel(0);
									listInvInventoryHistory.add(itemInvHistory);

									reqQty = 0.0;

									// stock balance
									stockBalance.setPreviousQtyAreaSource(availableQty);
									stockBalance.setAfterQtyAreaSource(qty);
									stockBalance.setPreviousQtyAreaDestination(null);
									stockBalance.setAfterQtyAreaDestination(null);
									stockBalance.setSummariesSource(invSummaries);
									stockBalance.setSummariesDestination(null);
									stockBalance.setCodeTransaction(CODE_TRANSACTION_OUTBOUND);
									stockBalance.setCreatedBy(CREATED_BY_SYSTEM);
									stockBalance.setCreatedAt(Utilities.getCurrentDateTime());
									stockBalance.setUpdatedBy(CREATED_BY_SYSTEM);
									stockBalance.setUpdatedAt(Utilities.getCurrentDateTime());

									mapStockBalance.put(stockBalanceKey,stockBalance);

								}
								else {
									var qty = 0.0;
									reqQty = reqQty - availableQty;
									invSummaries.setQty(qty);
									invSummaries.setUpdatedAt(Utilities.getCurrentDateTime());
									invSummaries.setUpdatedBy(CREATED_BY_SYSTEM);
									listInvInventorySummaries.add(invSummaries);

									var itemInvHistory = new InvInventoryHistory();
									itemInvHistory.setAreaSource(areaid);
									itemInvHistory.setAreaDestination(areaid);
									itemInvHistory.setCodeGrade(skuUuid);
									itemInvHistory.setCodeTransaction(CODE_TRANSACTION_OUTBOUND);
									itemInvHistory.setCreatedAt(Utilities.getCurrentDateTime());
									itemInvHistory.setCreatedBy(CREATED_BY_SYSTEM);
									itemInvHistory.setExpiryDate(invSummaries.getExpiryDate());
									itemInvHistory.setInboundDate(invSummaries.getInboundDate());
									itemInvHistory.setNote(payload.getRemarks());
									itemInvHistory.setPack(invSummaries.getPack());
									itemInvHistory.setPhotos(invSummaries.getPhotos());
									itemInvHistory.setQty(availableQty);
									itemInvHistory.setSkuUuid(skuUuid);
									itemInvHistory.setSupplierName(invSummaries.getSupplierName());
									itemInvHistory.setSupplierUuid(invSummaries.getSupplierUuid());
									itemInvHistory.setUom(invSummaries.getUom());
									itemInvHistory.setWarehouseSource(payload.getWarehouse());
									itemInvHistory.setWarehouseDestination(payload.getWarehouse());
									itemInvHistory.setWmsPoSkuCode(invSummaries.getWmsPoSkuCode());
									itemInvHistory.setRipenessLevel(0);
									listInvInventoryHistory.add(itemInvHistory);

									// stock balance
									stockBalance.setPreviousQtyAreaSource(availableQty);
									stockBalance.setAfterQtyAreaSource(qty);
									stockBalance.setPreviousQtyAreaDestination(null);
									stockBalance.setAfterQtyAreaDestination(null);
									stockBalance.setSummariesSource(invSummaries);
									stockBalance.setSummariesDestination(null);
									stockBalance.setCodeTransaction(CODE_TRANSACTION_OUTBOUND);
									stockBalance.setCreatedBy(CREATED_BY_SYSTEM);
									stockBalance.setCreatedAt(Utilities.getCurrentDateTime());
									stockBalance.setUpdatedBy(CREATED_BY_SYSTEM);
									stockBalance.setUpdatedAt(Utilities.getCurrentDateTime());

									mapStockBalance.put(stockBalanceKey,stockBalance);

								}
							}
							else {
								log.info("Not enough quantity request:{}", payloadQty);
								isValid = false;
								reqQty = 0.0;
								listNotValidSku.add(itemPayload);

							}
							rowIndex++;
						}
					}
					else{
						isValid = false;
						listNotValidSku.add(itemPayload);
					}
				}

				if (Boolean.TRUE.equals(isValid)) {
					if (Utilities.isNotBlank(listInvInventorySummaries) && listInvInventorySummaries.size() > 0 ) {

						var result = invInventorySummariesDao.saveAll(listInvInventorySummaries);

						Thread t2 = new Thread(() -> {
							List<InvInventoryHistory> histories = invInventoryHistoryDao.saveAll(listInvInventoryHistory);
							saveStockBalance(histories,mapStockBalance);
						});
						t2.start();

						if (result.size() > 0) {
							response.setIsSuccess(true);
							response.setMessage("Data has been updated");
						}
					}
				} else {
					response.setMessage(NOT_ENOUGH_QTY);
					response.setIsSuccess(false);
					response.setData(listNotValidSku);
				}
			}
			else{
				response.setMessage(NOT_VALID_WAREHOUSE);
				response.setIsSuccess(false);
			}
		}
		else{
			response.setMessage(NOT_VALID_PAYLOAD_REQ);
			response.setIsSuccess(false);
		}

		return response;
	}


	public void saveStockBalance(List<InvInventoryHistory> invHistories,Map<String,InvStockBalance> mapStockBalance){
		for(InvInventoryHistory invInventoryHistory : invHistories) {

			log.info("history stock balance:{}",Utilities.objToJsonString(invInventoryHistory));
			log.info("list stock balance:{}",Utilities.objToJsonString(mapStockBalance));

			Long areaSourceId = invInventoryHistory.getAreaSource();
			String skuUuid = invInventoryHistory.getSkuUuid();
			String poWmsSkuCode = invInventoryHistory.getWmsPoSkuCode();
			String warehouse = invInventoryHistory.getWarehouseDestination();


			Long expiryDate = Utilities.isNotBlank(invInventoryHistory.getExpiryDate())?invInventoryHistory.getExpiryDate().getTime():null;

			String mapKeyStockBalance = poWmsSkuCode+ "#" + warehouse + "#" + skuUuid + "#" + areaSourceId
					+ (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");

			log.info("stock balance key:{}",mapKeyStockBalance);

			if(Utilities.isNotBlank(mapStockBalance.get(mapKeyStockBalance))){
				log.info("stock balance map values:{}",mapStockBalance.get(mapKeyStockBalance));
				mapStockBalance.get(mapKeyStockBalance).setHistory(invInventoryHistory);
				Double fromToQty = invInventoryHistory.getQty();
				mapStockBalance.get(mapKeyStockBalance).setFromToQty(fromToQty);
			}
		}

		stockBalanceService.saveAll(new ArrayList<>(mapStockBalance.values()));
	}

	public List<String>getListSkuUuid(JobSheetDto jobPost){
		List<String> skuIds = new ArrayList<>();
		List<PoSkuDto> listPoSku = jobPost.getList();
		for(PoSkuDto itemPoSku:listPoSku){
			skuIds.add(itemPoSku.getSkuUuid());
		}
		return skuIds;
	}

	public JobPostResponse submitAutoOutbound(JobPostRequest jobPostRequest, String email) {
		JobSheetDto jobPost = jobPostRequest.getJobPost();
		List<InvInventoryHistory> histories;
		histories = this.saveInvHistory(jobPost, email);
		List<InvInventorySummaries> listSavedSummaries = this.saveAutoOutboundSummaries(histories, email);
		logger.info("list saved inv summaries auto outbound size: {}", listSavedSummaries.size());
		return new JobPostResponse(Boolean.FALSE.equals(listSavedSummaries.isEmpty()), jobPost);
	}

	public PoBySkuIdDto getPoBySkuId(String warehouseId, Long areaId, String skuId) {
		long start = new Date().getTime();
		List<PoBySkuId> listPoBySkuId = invInventorySummariesDao.findPoBySkuIdOutbound(warehouseId, areaId, skuId);
		List<PoItem> listPoItem = new ArrayList<>();
		for (PoBySkuId item : listPoBySkuId) {
			if(item.getInitialWeight() > 0) {
				listPoItem.add(new PoItem(item.getWmsPoSkuCode(), item.getSkuUuid(),
						item.getInboundDate().getTime(), item.getInitialWeight(), item.getUom(), item.getExpiryDate() != null ? item.getExpiryDate().getTime() : null,
						item.getSupplierId(), item.getSupplierName(), item.getCodeGrade(), item.getInboundQty(), item.getTotalPack()));
			}
		}

		var poBySkuId = new PoBySkuIdDto();
		if (Utilities.isNotBlank(listPoBySkuId)) {
			Double totalWeight = listPoItem.stream().mapToDouble(PoItem::getInitialWeight).reduce(0, (a, b) -> a + b);
			poBySkuId.setSkuUuid(listPoBySkuId.get(0).getSkuUuid());
			poBySkuId.setTotalWeight(totalWeight);
			poBySkuId.setPoItems(listPoItem);
		}

		long end = new Date().getTime();
		float timeSecs = getElapsedSeconds(start, end);
		logger.info("Done Outbound PoBySkuId {} warehouseId {} in {} seconds", skuId, warehouseId, timeSecs);
		return poBySkuId;
	}

	public List<RowValidInvSummariesDto> rowValidationInvSummaries(List<String> wmsPoSkuCodes) {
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

		return listRowValidationResponse;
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

	private JobSheetDto getJobSheetDto(String warehouseUuid,InvWarehouseArea area) {
		List<InvInventorySummaries> listInvSummaries = invInventorySummariesDao.findAllByWarehouseAndAreaAndIsActive(warehouseUuid,area);

		JobSheetDto jobPost = null;

		if(Utilities.isNotBlank(listInvSummaries)) {
			List<PoSkuDto> list = new ArrayList<>();
			Map<String, List<InvInventorySummaries>> skuMap = new HashMap<>();

			jobPost = new JobSheetDto();
			jobPost.setWarehouseSource(warehouseUuid);
			jobPost.setWarehouseDestination(warehouseUuid);
			jobPost.setAreaSource(area.getId());
			jobPost.setAreaDestination(area.getId());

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
				listPoBySkuId = invInventorySummariesDao.findPoBySkuIdOutbound(warehouseUuid, Utilities.isNotBlank(area) ? area.getId() : null, key);

				var poSKuDto = new PoSkuDto();
				poSKuDto.setWarehouseId(warehouseUuid);
				poSKuDto.setUnitOfMeassures(summaries.get(0).getUom());
				poSKuDto.setPhoto(summaries.get(0).getPhotos());
				poSKuDto.setSkuUuid(key);
				List<SkuSearch> skuSearchResult = invInventorySummariesDao.searchSkuByWarehouseAndArea(warehouseUuid,
						area.getId(), Collections.singletonList(key));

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

						itemWeight.setCodeOutbound(new DropdownValueDto(null, "B2C"));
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

	public void autoSubmitOutbound(String warehouse) {
			var warehouseArea = invWarehouseAreaDao.getByWarehouseUuidAndTypeId(warehouse, WAREHOUSE_AREA_STAGING_TYPE_ID);

			var jobPost = this.getJobSheetDto(warehouse, warehouseArea);

			if(jobPost != null) {
				logger.info("autoSubmitOutbound start");
				var jobRequest = new JobPostRequest();
				jobRequest.setJobPost(jobPost);
				var jobPostResponse = this.submitAutoOutbound(jobRequest, "system");
				logger.info("outbound submit auto outbound: {}", jobPostResponse.getIsSuccess());
				logger.info("autoSubmitOutbound end");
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
}
