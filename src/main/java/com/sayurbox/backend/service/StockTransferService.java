package com.sayurbox.backend.service;

import com.sayurbox.backend.dto.*;
import com.sayurbox.backend.persistence.dao.*;
import com.sayurbox.backend.persistence.domain.InvInventoryHistory;
import com.sayurbox.backend.persistence.domain.InvInventorySummaries;
import com.sayurbox.backend.persistence.domain.InvStaging;
import com.sayurbox.backend.persistence.domain.InvStagingJob;
import com.sayurbox.backend.persistence.projection.PoBySkuId;
import com.sayurbox.backend.persistence.projection.RowValidationInvSummaries;
import com.sayurbox.backend.persistence.projection.WeightValidation;
import com.sayurbox.backend.request.*;
import com.sayurbox.backend.response.StockTransferResponse;
import com.sayurbox.backend.util.Utilities;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.util.*;
import java.util.stream.Collectors;

import static com.sayurbox.backend.util.Constants.*;

@Service
@Slf4j
public class StockTransferService extends BaseService {
	@Autowired
	private HttpService httpService;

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
	private InventoryService inventoryService;

	@Autowired
	private StockBalanceService stockBalanceService;

	@Autowired
	private InvCodeDescriptionDao invCodeDescriptionDao;

	public List<JobSheetDto> getUnfinishedEntries(String email) {
		return inventoryService.getUnfinishedEntriesStockTransfer(email);
	}

	public PoBySkuIdDto getPoBySkuId(String warehouseId, Long areaId, String skuId) {
		long start = new Date().getTime();
		List<PoBySkuId> listPoBySkuId = invInventorySummariesDao.findPoBySkuIdStockTransfer(warehouseId, areaId, skuId);
		logger.debug("StockTransfer listPoBySkuId size: {}", Utilities.isBlank(listPoBySkuId) ? 0 : listPoBySkuId.size());

		List<PoItem> listPoItem = new ArrayList<>();
		for (PoBySkuId item : listPoBySkuId) {
			if (item.getInitialWeight() > 0) {
				listPoItem.add(new PoItem(item.getWmsPoSkuCode(), item.getSkuUuid(),
						item.getInboundDate().getTime(), item.getInitialWeight(), item.getUom(), item.getExpiryDate() != null ? item.getExpiryDate().getTime() : null,
						item.getSupplierId(), item.getSupplierName(), item.getInboundQty()));
			}
		}

		var poBySkuId = new PoBySkuIdDto();
		if (Utilities.isNotBlank(listPoBySkuId)) {
			Double totalWeight = listPoItem.stream().mapToDouble(PoItem::getInitialWeight).reduce(0, (a, b) -> a + b);
			poBySkuId.setSkuUuid(listPoBySkuId.get(0).getSkuUuid());
			poBySkuId.setTotalWeight(totalWeight);
			poBySkuId.setPoItems(listPoItem);
		}

		logger.debug("poBySkuId : {}", poBySkuId);
		long end = new Date().getTime();
		float timeSecs = getElapsedSeconds(start, end);
		logger.info("Done StockTransfer PoBySkuId {} warehouseId {} in {} seconds", skuId, warehouseId, timeSecs);
		return poBySkuId;
	}

	private List<InvInventoryHistory> saveInvHistory(List<InvStaging> listStaging, String email) {
		List<InvInventoryHistory> listInventoryHistory = new ArrayList<>();
		for (InvStaging stagingItem : listStaging) {
			var itemInvHistory = new InvInventoryHistory();
			var invStagingJob = stagingItem.getInvStagingJob();
			Long areaId = invStagingJob.getAreaSource().getId();
			String warehouseSource = invStagingJob.getWarehouseSource();
			String warehouseDest = invStagingJob.getWarehouseDestination();
			String poSkuCode = stagingItem.getWmsPoSkuCode();
			var supplierId = "";
			var supplierName = "";
			var uom = "";
			List<InvInventorySummaries> listInvSummaries = invInventorySummariesDao.findAllByWmsPoSkuCode(poSkuCode);

			if (Boolean.FALSE.equals(listInvSummaries.isEmpty())) {
				supplierId = listInvSummaries.get(0).getSupplierUuid();
				supplierName = listInvSummaries.get(0).getSupplierName();
				uom = listInvSummaries.get(0).getUom();
			}

			itemInvHistory.setAreaDestination(null);
			itemInvHistory.setAreaSource(areaId);
			itemInvHistory.setCodeGrade(stagingItem.getCodeGrade());
			itemInvHistory.setCodeTransaction(CODE_TRANSACTION_STOCK_TRANSFER);
			itemInvHistory.setExpiryDate(stagingItem.getExpiryDate());
			itemInvHistory.setInboundDate(stagingItem.getInboundDate());
			itemInvHistory.setInvStaging(stagingItem);
			itemInvHistory.setQty(stagingItem.getQty());
			itemInvHistory.setRipenessLevel(stagingItem.getRipenessLevel());
			itemInvHistory.setSkuUuid(stagingItem.getSkuUuid());
			itemInvHistory.setSupplierName(supplierName);
			itemInvHistory.setSupplierUuid(supplierId);
			itemInvHistory.setUom(uom);
			itemInvHistory.setWarehouseDestination(warehouseDest);
			itemInvHistory.setWarehouseSource(warehouseSource);
			itemInvHistory.setWmsPoSkuCode(poSkuCode);
			itemInvHistory.setCreatedAt(Utilities.getCurrentDateTime());
			itemInvHistory.setCreatedBy(email);
			listInventoryHistory.add(itemInvHistory);
		}

		return invInventoryHistoryDao.saveAll(listInventoryHistory);
	}

	private List<InvInventoryHistory> saveInvHistory(JobSheetDto jobPost, String email) {
		List<InvInventoryHistory> listInventoryHistory = new ArrayList<>();
		List<PoSkuDto> poList = jobPost.getList();
		for (PoSkuDto itemPoSku : poList) {
			String skuUuid = itemPoSku.getSkuUuid();
			String uom = itemPoSku.getUnitOfMeassures();
			List<PoInboundWeightDto> listInboundWeight = itemPoSku.getPoList();
			for (PoInboundWeightDto poInboundWeight : listInboundWeight) {
				String poSkuCode = poInboundWeight.getWmsPoSkuCode();
				if (Utilities.isNotBlank(poSkuCode) && Utilities.isNotBlank(skuUuid)) {
					Long expiryDate = poInboundWeight.getExpiryDate();
					Long inboundDate = poInboundWeight.getInboundDate();
					String supplierUuid = poInboundWeight.getSupplierId();
					String supplierName = poInboundWeight.getSupplierName();

					List<PoItemWeightDto> listSkuItem = poInboundWeight.getItemList();
					if (Utilities.isNotBlank(listSkuItem)) {
						for (PoItemWeightDto skuItemWeight : listSkuItem) {
							String codeGrade;
							if(Utilities.isBlank(skuItemWeight.getGrade())){
								codeGrade = itemPoSku.getSkuUuid();
							}else{
								codeGrade = (Utilities.isBlank(skuItemWeight.getGrade().getValue()) ? itemPoSku.getSkuUuid() : skuItemWeight.getGrade().getValue());
							}

							int ripenessLevel;
							if (Utilities.isNotBlank(skuItemWeight.getRipeness())) {
								if (skuItemWeight.getRipeness().getValue() != null) {
									ripenessLevel = Integer.parseInt(skuItemWeight.getRipeness().getValue());
								} else {
									ripenessLevel = 0;
								}
							} else {
								ripenessLevel = 0;
							}


							var itemInvHistory = new InvInventoryHistory();
							itemInvHistory.setAreaDestination(null);
							itemInvHistory.setAreaSource(jobPost.getAreaSource());
							itemInvHistory.setCodeGrade(codeGrade);
							itemInvHistory.setCodeTransaction(CODE_TRANSACTION_STOCK_TRANSFER);
							itemInvHistory.setExpiryDate(expiryDate != null ? new Date(expiryDate) : null);
							itemInvHistory.setInboundDate(inboundDate != null ? new Date(inboundDate) : null);
							itemInvHistory.setQty(skuItemWeight.getQty());
							itemInvHistory.setRipenessLevel(ripenessLevel);
							itemInvHistory.setSkuUuid(skuUuid);
							itemInvHistory.setSupplierName(supplierName);
							itemInvHistory.setSupplierUuid(supplierUuid);
							itemInvHistory.setUom(uom);
							itemInvHistory.setWarehouseDestination(jobPost.getWarehouseDestination());
							itemInvHistory.setWarehouseSource(jobPost.getWarehouseSource());
							itemInvHistory.setWmsPoSkuCode(poSkuCode);
							itemInvHistory.setPhotos(itemPoSku.getPhoto());
							itemInvHistory.setNote(skuItemWeight.getNote());
							itemInvHistory.setPack(skuItemWeight.getPack());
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

	public List<InvInventorySummaries> saveSummaries(List<InvInventoryHistory> histories, String email) {
		Map<String, InvInventorySummaries> summariesHolder = new HashMap<>();
		for (InvInventoryHistory history : histories) {
			String codeGrade = Utilities.isBlank(history.getCodeGrade()) ? history.getSkuUuid() : history.getCodeGrade();

			// dealing with source warehouse
			var areaSource = invWarehouseAreaDao.get(history.getAreaSource());
			String summariesKeySource = history.getWmsPoSkuCode() + "#" + history.getWarehouseSource() + "#" + areaSource.getId() + "#" +
					history.getSkuUuid() + "#" + codeGrade + (history.getExpiryDate() != null ? "#" + dateFormat.format(history.getExpiryDate()) : "");
			logger.info("summariesKey Source : {}", summariesKeySource);
			var summariesSource = invInventorySummariesDao.get(history.getWmsPoSkuCode(), history.getWarehouseSource(),
					areaSource, history.getSkuUuid(), codeGrade, history.getExpiryDate());
			logger.info("StockTransfer summariesSource : {}", summariesSource);

			Double previousQtyAreaSource;
			double afterQtyAreaSource;

			if(summariesHolder.get(summariesKeySource) != null) {
				logger.info("Stock transfer summaries source key found : {}", summariesKeySource);
				previousQtyAreaSource = summariesHolder.get(summariesKeySource).getQty();
				afterQtyAreaSource = summariesHolder.get(summariesKeySource).getQty() - history.getQty();

				summariesHolder.get(summariesKeySource).setQty(summariesHolder.get(summariesKeySource).getQty() - history.getQty());
			} else {
				logger.info("Stock transfer summaries source key not found : {}", summariesKeySource);
				previousQtyAreaSource = summariesSource.getQty();
				afterQtyAreaSource = summariesSource.getQty() - history.getQty();

				summariesSource.setQty(summariesSource.getQty() - history.getQty());
				summariesSource.setUpdatedBy(email);
				summariesSource.setUpdatedAt(Utilities.getCurrentDateTime());
				summariesHolder.put(summariesKeySource, summariesSource);
			}

			// save stock balance
			stockBalanceService.save(history, summariesSource, null, previousQtyAreaSource, afterQtyAreaSource,
					null, null, CODE_TRANSACTION_STOCK_TRANSFER, email);
		}

		List<InvInventorySummaries> listUpdate = invInventorySummariesDao.saveAll(new ArrayList<>(summariesHolder.values()));
		logger.info("Stock transfer sku summaries updated  : {}", listUpdate.size());
		return listUpdate;
	}

	public StockTransferResponse stockTransferSentToWms(JobSheetDto jobPost, String createdByMail){
		try {
			List<PoSkuDto> poSkuList = jobPost.getList();
			if (Utilities.isNotBlank(poSkuList) && Boolean.FALSE.equals(poSkuList.isEmpty())) {
				String whsDestination = jobPost.getWarehouseDestination();
				var objRequest = new StockTransferRequest();
				List<SkuPoItem> skuPoItemList = new ArrayList<>();

				for (PoSkuDto skuItem : poSkuList) {
					Double qtyTransfer = 0.0;
					String skuUuid = skuItem.getSkuUuid();
					Integer skuNumber = skuItem.getSkuNumber();
					String uom = skuItem.getUnitOfMeassures();
					var skuItemPo = new SkuPoItem();
					skuItemPo.setSkuSummaryId(skuUuid);

					var itemUom = new PoItemUom();

					List<PoInboundWeightDto> poList = skuItem.getPoList();
					List<SkuItem> listSkuItem = new ArrayList<>();
					for (PoInboundWeightDto poInboundDto : poList) {
						var poSkuItem = new SkuItem();
						String poSkuCode = poInboundDto.getWmsPoSkuCode();
						List<PoItemWeightDto> poItemList = poInboundDto.getItemList();
						Double itemQty = poItemList.stream().map(PoItemWeightDto::getQty).reduce(0.0, Double::sum);
						poSkuItem.setPoSkuCode(poSkuCode);
						poSkuItem.setQuantityUom(itemQty);
						listSkuItem.add(poSkuItem);

						qtyTransfer += itemQty;
					}
					itemUom.setPackSizeId(uom);
					itemUom.setQuantityUom(qtyTransfer);
					skuItemPo.setPoItemUom(itemUom);

					skuItemPo.setBasePo(listSkuItem);
					skuPoItemList.add(skuItemPo);

				}
				objRequest.setWarehouseId(whsDestination);
				objRequest.setPoItems(skuPoItemList);


				Map<String, String> headers = new HashMap<>();
				headers.put("username", createdByMail);

				String endpoint = ossOmsUrl + WMS_STOCK_TRANSFER;
				Set<HttpMethod> optionAllowed = httpService.optionForAllow(endpoint, null);
				logger.info("Stock transfer option allowed  : {}", optionAllowed);


				if (optionAllowed.contains(HttpMethod.POST)) {
					return (StockTransferResponse) httpService.postHeaders(ossOmsUrl + WMS_STOCK_TRANSFER, StockTransferResponse.class, objRequest, new HashMap<>(), headers);
				}
				else {
					var result = new StockTransferResponse();
					result.setIsSuccess(false);
					result.setError(optionAllowed.toString());
					return result;
				}

			}
			else {
				var result = new StockTransferResponse();
				result.setIsSuccess(false);
				result.setError("cannot proceed payload empty");
				return result;
			}
		}catch (HttpClientErrorException e){
			logger.error("stock transfer error  : {}", e.toString());
			StockTransferResponse str = new StockTransferResponse();
			str.setIsSuccess(false);
			str.setMessage(e.getMessage());
			str.setError(e.getMessage());
			return str;
		}
	}

	public JobSheetDto saveStockTransfer(JobSheetDto jobPost, String email) {
		return inventoryService.saveStaging(jobPost, 0, email, CODE_TRANSACTION_STOCK_TRANSFER);
	}

	public JobPostResponse submitStockTransfer(JobPostRequest jobPostRequest, String email) {
		long start = new Date().getTime();
		JobSheetDto jobPost = jobPostRequest.getJobPost();

		boolean success;
				if (Utilities.isNotBlank(jobPostRequest.getSource()) && jobPostRequest.getSource().equals(UPLOAD_TEXT)) {
					success = this.validateJobUpload(jobPost);
					if (success) {
						var jobSheetDto = inventoryService.saveStaging(jobPost, 1, email, CODE_TRANSACTION_STOCK_TRANSFER);
						var stagingJob = invStagingJobDao.get(jobSheetDto.getId(), CODE_TRANSACTION_STOCK_TRANSFER);
						success = this.validateJobUpload(jobPost, stagingJob);
						if (success) {


							StockTransferResponse transferResult = stockTransferSentToWms(jobPost, email);

							var response = new JobPostResponse();
							if (Boolean.TRUE.equals(transferResult.getIsSuccess())) {
								List<InvInventoryHistory> histories = this.saveInvHistory(jobPost, email);
								List<InvInventorySummaries> listSavedSummaries = this.saveSummaries(histories, email);
								logger.info("Size Saved Summaries: {}", listSavedSummaries.size());
								response.setIsSuccess(true);

							} else {
								response.setIsSuccess(false);
							}
							response.setIsSuccess(transferResult.getIsSuccess());
							response.setData(transferResult.getIsSuccess()? transferResult.getData() :jobPost);
							response.setMessage(transferResult.getIsSuccess()?"":transferResult.getError());
							return response;
						}
					}

					long end = new Date().getTime();
					float timeSecs = getElapsedSeconds(start, end);
					logger.info("Done processing upload StockTransfer {} PO SKUs in {} seconds", jobPost.getList().size(), timeSecs);
				} else {
					var jobSheetDto = inventoryService.saveStaging(jobPost, 1, email, CODE_TRANSACTION_STOCK_TRANSFER);
					var stagingJob = invStagingJobDao.get(jobSheetDto.getId(), CODE_TRANSACTION_STOCK_TRANSFER);
					success = inventoryService.validateJob(jobPost, stagingJob);
					if (success) {

						StockTransferResponse transferResult = stockTransferSentToWms(jobPost, email);

						if (Boolean.TRUE.equals(transferResult.getIsSuccess())) {
							List<InvStaging> listStaging = invStagingDao.getDetailsByJob(stagingJob);
							logger.info("stock transfer staging saved:{} item", listStaging.size());
							List<InvInventoryHistory> histories = this.saveInvHistory(listStaging, email);
							logger.info("stock transfer history saved:{} item ", histories.size());
							List<InvInventorySummaries> listSavedSummaries = this.saveSummaries(histories, email);
							logger.info("stock transfer Summary saved:{} item ", listSavedSummaries.size());

						}
						var response = new JobPostResponse();
						response.setIsSuccess(transferResult.getIsSuccess());
						response.setData(transferResult.getIsSuccess()? transferResult.getData() : jobPost);
						response.setMessage(transferResult.getIsSuccess()?"":transferResult.getError());
						return response;
					}

					long end = new Date().getTime();
					float timeSecs = getElapsedSeconds(start, end);
					logger.info("Done processing StockTransfer {} PO SKUs in {} seconds", jobPost.getList().size(), timeSecs);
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

	public List<RowValidInvSummariesDto> rowValidationInvSummaries(List<StockTransferItem> stockTransferItemList) {
		long start = new Date().getTime();
		List<RowValidInvSummariesDto> listRowValidationResponse = new ArrayList<>();
		if(!stockTransferItemList.isEmpty()){
			for(StockTransferItem stockTransferItem : stockTransferItemList){
				RowValidationInvSummaries rowValidationInvSummaries;
				if(stockTransferItem.getPoSkuCode().isEmpty()){
					//check sku exist
					List<InvInventorySummaries> skuSearch = invInventorySummariesDao.findSkuByWarehouseArea(stockTransferItem.getWarehouseSource(),stockTransferItem.getAreaSource(),stockTransferItem.getSkuUuid());
					if(Boolean.FALSE.equals(skuSearch.isEmpty())){
						var item = new RowValidInvSummariesDto();
						//check total weight po
						Double totalSkuSearch = skuSearch.stream().filter(o -> o.getQty() > 0).mapToDouble(InvInventorySummaries::getQty).sum();
						if(stockTransferItem.getWeight() == null){
							item.setErrorMessage("Quantity Stock Transfer is empty!");
							item.setIsValid(false);
						}else{
							if(stockTransferItem.getWeight() > totalSkuSearch){
								item.setErrorMessage("Total Weight is exceed Warehouse stock!");
								item.setIsValid(false);
							}else{
								item.setIsValid(true);
							}
						}
						item.setId(stockTransferItem.getId());
						item.setSupplierUuid(skuSearch.get(0).getSupplierUuid());
						item.setSupplierName(skuSearch.get(0).getSupplierName());
						item.setExpiryDate(skuSearch.get(0).getExpiryDate() != null ? skuSearch.get(0).getExpiryDate().getTime() : null);
						item.setInboundDate(skuSearch.get(0).getInboundDate() != null ? skuSearch.get(0).getInboundDate().getTime() : null);
						item.setUom(skuSearch.get(0).getUom());
						item.setPhotos(skuSearch.get(0).getPhotos());
						item.setIsExist(true);
						listRowValidationResponse.add(item);
					}
				}else{
					if(Utilities.isNotBlank(stockTransferItem.getSkuUuid())){
						rowValidationInvSummaries = invInventorySummariesDao.rowValidationUploadInvSummary(stockTransferItem.getPoSkuCode(),stockTransferItem.getSkuUuid());
					}else{
						rowValidationInvSummaries = invInventorySummariesDao.rowValidationUploadInvSummary(stockTransferItem.getPoSkuCode());
					}

					if (rowValidationInvSummaries.getWmsPoSkuCode() != null) {
						RowValidInvSummariesDto item = new RowValidInvSummariesDto(rowValidationInvSummaries.getWmsPoSkuCode());
						item.setId(stockTransferItem.getId());
						item.setSupplierUuid(rowValidationInvSummaries.getSupplierUuid());
						item.setSupplierName(rowValidationInvSummaries.getSupplierName());
						item.setExpiryDate(rowValidationInvSummaries.getExpiryDate() != null ? rowValidationInvSummaries.getExpiryDate().getTime() : null);
						item.setInboundDate(rowValidationInvSummaries.getInboundDate() != null ? rowValidationInvSummaries.getInboundDate().getTime() : null);
						item.setUom(rowValidationInvSummaries.getUom());
						item.setPhotos(rowValidationInvSummaries.getPhotos());
						item.setIsExist(true);
						item.setIsValid(true);
						listRowValidationResponse.add(item);
					}
				}
			}
			long end = new Date().getTime();
			float timeSecs = getElapsedSeconds(start, end);
			logger.info("Done StockTransfer rowValidation {} ItemList in {} seconds", stockTransferItemList.size(), timeSecs);
		}
		return listRowValidationResponse;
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

	public Boolean validateJobRequest(JobPostRequest jobPostRequest){
		try {
			JobSheetDto jobPost = jobPostRequest.getJobPost();
			List<PoSkuDto> listPOSku = jobPost.getList();
			for (PoSkuDto poSku : listPOSku) {
				if(poSku.getSkuUuid() == null)
					return false;

				List<PoInboundWeightDto> listPoInbound = poSku.getPoList();
				for (PoInboundWeightDto poInboundWeight : listPoInbound) {
					List<PoItemWeightDto> listPoItemWeight = poInboundWeight.getItemList();
					if (Utilities.isNotBlank(listPoItemWeight) && Boolean.FALSE.equals(listPoItemWeight.isEmpty())) {
						for (PoItemWeightDto poItemWeight : listPoItemWeight) {
							if(poItemWeight.getQty() == null)
								return false;
						}
					}else{
						return false;
					}
				}
			}
			return true;
		}catch (Exception e){
			return false;
		}
	}

	public boolean validateJobUpload(JobSheetDto jobPost) {
		var success = true;
		List<PoSkuDto> listPoSku = jobPost.getList();
		var invWarehouseAreaOri = invWarehouseAreaDao.get(jobPost.getAreaSource());
		List<String> skuNumberList = new ArrayList<>();
		for(var itemPoSku: listPoSku ){
			skuNumberList.add(itemPoSku.getSkuNumber()+"");
		}

		Map<String, String> skuUomMapping = null;
		var skuSummariesList = ossService.getSkuByListSkuNumber(skuNumberList);
		if(Utilities.isNotBlank(skuSummariesList)){
			skuUomMapping = new HashMap<>();
			for(var skuSummaries: skuSummariesList) {
				skuUomMapping.put(skuSummaries.getSkuNumber(), skuSummaries.getUomCode());
			}
		}

		for (PoSkuDto itemPoSku : listPoSku) {
			List<PoInboundWeightDto> listSkuWeight = itemPoSku.getPoList();
			List<PoInboundWeightDto> tempListSkuWeight = new ArrayList<>();

			for (PoInboundWeightDto skuWeight : listSkuWeight) {
				Date expiryDate = skuWeight.getExpiryDate() != null ? new Date(skuWeight.getExpiryDate()) : null;
				String codeGradeOri = skuWeight.getCodeGrade();
				String poSkuCode;
				if(Utilities.isBlank(skuWeight.getWmsPoSkuCode())) {
					List<InvInventorySummaries> skuSearch;
					skuSearch = invInventorySummariesDao.findSkuByWarehouseAreaWithStock(jobPost.getWarehouseSource(), jobPost.getAreaSource().toString(),itemPoSku.getSkuUuid());

					logger.info("found {} sku summaries", skuSearch.size());
					//check total weight po
					double totalSkuSearch = skuSearch.stream().filter(o -> o.getQty() > 0).mapToDouble(InvInventorySummaries::getQty).sum();
					List<PoItemWeightDto> listSkuItem = skuWeight.getItemList();
					Double transferWeight = itemPoSku.getPoList().get(0).getItemList().get(0).getQty();

					if (Utilities.isNotBlank(listSkuItem)) {
						for (PoItemWeightDto skuItemWeight : listSkuItem) {
							logger.info("sku weight quantity: {}", skuItemWeight.getQty());

							if(transferWeight > totalSkuSearch){
								success = false;
								skuItemWeight.setIsSuccess(Boolean.FALSE);
								skuItemWeight.setErrorCode(CODE_WEIGHT_TOTAL_EXCEED_STOCK_TOTAL);
								skuItemWeight.setMessage("Total Weight is exceed Warehouse stock");
							}

							if(Utilities.isBlank(skuItemWeight.getQty())) {
								success = false;
								skuItemWeight.setIsSuccess(false);
								skuItemWeight.setMessage("quantity uom is required for sku: "+itemPoSku.getSkuNumber()	.toString());
							}
							if(Utilities.isNotBlank(skuUomMapping)){
								if(skuUomMapping.containsKey(skuItemWeight.getSkuNumber())) {
									var uomFromOss =  skuUomMapping.get(skuItemWeight.getSkuNumber());
									if(uomFromOss.equalsIgnoreCase("gram") || uomFromOss.equalsIgnoreCase("kg")) {
										var uomItem = itemPoSku.getUnitOfMeassures();
										if(!uomItem.equalsIgnoreCase("kg") && !uomItem.equalsIgnoreCase("gram")) {
											success = false;
											skuItemWeight.setIsSuccess(false);
											skuItemWeight.setMessage("invalid uom ("+ itemPoSku.getUnitOfMeassures()+ ") for sku: "+itemPoSku.getSkuNumber()+". " +
													"Please update to the latest uom ("+uomFromOss+") via stock take. ");
										}
									} else if(!itemPoSku.getUnitOfMeassures().equalsIgnoreCase(uomFromOss)) {

										success = false;
										skuItemWeight.setIsSuccess(false);
										skuItemWeight.setMessage("invalid uom ("+ itemPoSku.getUnitOfMeassures()+ ") for sku: "+itemPoSku.getSkuNumber()+". " +
												"Please update to the latest uom ("+uomFromOss+") via stock take. ");
									}

								}
							}


							/*

							if(itemPoSku.getUnitOfMeassures().equalsIgnoreCase("kg") && skuItemWeight.getQty() < 0.001) {
								success = false;
								logger.info("sku number {}and uom {} is less than 0.001", itemPoSku.getSkuNumber().toString(),itemPoSku.getUnitOfMeassures());
								skuItemWeight.setIsSuccess(false);
								skuItemWeight.setMessage("quantity uom is not valid or less than 0.001 (kg) for sku: "+itemPoSku.getSkuNumber().toString());
							}

							if(skuItemWeight.getQty() < 0.01) {
								success = false;
								logger.info("sku number {} and uom {} is less than 0.01", itemPoSku.getSkuNumber().toString(),itemPoSku.getUnitOfMeassures());
								skuItemWeight.setIsSuccess(false);
								skuItemWeight.setMessage("quantity uom is not valid or less than 0.01 for sku: "+itemPoSku.getSkuNumber().toString());
							}


							if(itemPoSku.getUnitOfMeassures().equalsIgnoreCase("pack") && skuItemWeight.getQty() != Math.floor(skuItemWeight.getQty())) {
								success = false;
								logger.info("sku number {}and uom {} ", itemPoSku.getSkuNumber().toString(),itemPoSku.getUnitOfMeassures());
								skuItemWeight.setIsSuccess(false);
								skuItemWeight.setMessage("quantity uom is not valid for " + skuItemWeight.getQty()+ " (pack) for sku: "+itemPoSku.getSkuNumber().toString());
							}

							if(itemPoSku.getUnitOfMeassures().equalsIgnoreCase("pcs") && skuItemWeight.getQty() != Math.floor(skuItemWeight.getQty())) {
								success = false;
								logger.info("sku number {}and uom {} ", itemPoSku.getSkuNumber().toString(),itemPoSku.getUnitOfMeassures());
								skuItemWeight.setIsSuccess(false);
								skuItemWeight.setMessage("quantity uom is not valid for "+ skuItemWeight.getQty() +" (pcs) for sku uuid: "+itemPoSku.getSkuNumber().toString());
							}

							 */
						}
					}

					if(success) {
						var getItemListSkuWeight = skuWeight.getItemList();
						PoItemWeightDto itemListSkuWeight = null;
						if (Boolean.FALSE.equals(getItemListSkuWeight.isEmpty())) {
							itemListSkuWeight = skuWeight.getItemList().get(0);
						}

						List<PoInboundWeightDto> listItemListPo = new ArrayList<>();
						for (InvInventorySummaries skuSearchItem : skuSearch) {
							logger.info("sku summaries for stock transfer : {}", skuSearchItem);
							if (transferWeight > 0 && Utilities.isNotBlank(itemListSkuWeight)) {
								var invNewListPo = new PoInboundWeightDto();
								if(skuSearchItem.getExpiryDate() != null ) {
									invNewListPo.setExpiryDate(skuSearchItem.getExpiryDate().getTime());
								}else{
									invNewListPo.setExpiryDate(null);
								}
								invNewListPo.setInboundDate(skuWeight.getInboundDate());
								invNewListPo.setSupplierId(skuWeight.getSupplierId());
								invNewListPo.setSupplierName(skuWeight.getSupplierName());
								invNewListPo.setWmsPoSkuCode(skuSearchItem.getWmsPoSkuCode());
								invNewListPo.setInboundQty(skuWeight.getInboundQty());
								invNewListPo.setCodeGrade(skuWeight.getCodeGrade());
								invNewListPo.setEdit(skuWeight.getEdit());

								PoItemWeightDto newItemList = new PoItemWeightDto();
								if (transferWeight > skuSearchItem.getQty()) {
									logger.info("extract Qty from stock wmsPo : {} qty : {} ", skuSearchItem.getWmsPoSkuCode(), skuSearchItem.getQty());
									invNewListPo.setInitialWeight(skuSearchItem.getQty());
									newItemList.setQty(skuSearchItem.getQty());
								} else {
									logger.info("extract Qty from stock wmsPo : {} TransferWeight : {} qty : {}", skuSearchItem.getWmsPoSkuCode(), transferWeight, skuSearchItem.getQty());
									if(skuSearchItem.getQty() == null){
										invNewListPo.setInitialWeight(transferWeight);
									}else{
										invNewListPo.setInitialWeight(skuSearchItem.getQty());
									}
									newItemList.setQty(transferWeight);
								}

								newItemList.setAreaSource(itemListSkuWeight.getAreaSource());
								newItemList.setSkuNumber(itemListSkuWeight.getSkuNumber());
								newItemList.setRipeness(itemListSkuWeight.getRipeness());
								newItemList.setExpiryDate(itemListSkuWeight.getExpiryDate());
								newItemList.setExpiryDateText(itemListSkuWeight.getExpiryDateText());
								newItemList.setGrade(itemListSkuWeight.getGrade());
								newItemList.setCodeOutbound(itemListSkuWeight.getCodeOutbound());
								newItemList.setNote(itemListSkuWeight.getNote());
								newItemList.setAreaName(skuSearchItem.getArea().getAreaName());
								newItemList.setPack(itemListSkuWeight.getPack());
								newItemList.setUom(skuSearchItem.getUom());
								newItemList.setWarehouseCodeSource(itemListSkuWeight.getWarehouseCodeSource());
								newItemList.setWarehouseCodeDestination(itemListSkuWeight.getWarehouseCodeDestination());

								List<PoItemWeightDto> listItemList = new ArrayList<>();
								listItemList.add(newItemList);
								invNewListPo.setItemList(listItemList);
								listItemListPo.add(invNewListPo);

								logger.info("new itemList : {}", invNewListPo);
								transferWeight -= skuSearchItem.getQty();
							}
						}
						if(!listItemListPo.isEmpty()) {
							logger.info("add new itemListPo : {}", listItemListPo);
							tempListSkuWeight.addAll(listItemListPo);
						}else{
							logger.info("new Old itemList : {}", skuWeight);
							tempListSkuWeight.add(skuWeight);
						}
					}else{
						tempListSkuWeight.add(skuWeight);
					}
				}
				else{
					poSkuCode = skuWeight.getWmsPoSkuCode();
					InvInventorySummaries invSummariesOri = inventoryService.determineInventorySummaries(poSkuCode, jobPost.getWarehouseSource(),
							invWarehouseAreaOri, itemPoSku.getSkuUuid(), codeGradeOri, expiryDate);
					logger.info("validateJob InvInventorySummaries ORI : {}", invSummariesOri);

					String summariesKeyOri = poSkuCode + "#" + jobPost.getWarehouseSource() + "#" + invWarehouseAreaOri.getId() + "#" +
							itemPoSku.getSkuUuid() + "#" + codeGradeOri + (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");
					logger.info("validateJob summariesKey ORI : {}", summariesKeyOri);

					List<PoItemWeightDto> listSkuItem = skuWeight.getItemList();
					if (Utilities.isNotBlank(listSkuItem)) {
						for (PoItemWeightDto skuItemWeight : listSkuItem) {
							logger.info("sku weight quantity: {}", skuItemWeight.getQty());
							if (invSummariesOri == null) {
								success = false;
								skuItemWeight.setIsSuccess(Boolean.FALSE);
								skuItemWeight.setErrorCode(CODE_INVENTORY_SUMMARIES_NOT_FOUND);
								skuItemWeight.setMessage(MESSAGE_INVENTORY_SUMMARIES_NOT_FOUND);
							}

							if(Utilities.isBlank(skuItemWeight.getQty())) {
								skuItemWeight.setIsSuccess(false);
								skuItemWeight.setMessage("quantity uom is required for sku: "+itemPoSku.getSkuNumber().toString());
							}

							/*

							if(itemPoSku.getUnitOfMeassures().equalsIgnoreCase("kg") && skuItemWeight.getQty() < 0.001) {
								skuItemWeight.setIsSuccess(false);
								skuItemWeight.setMessage("quantity uom is not valid or less than 0.001 (kg) for sku: "+itemPoSku.getSkuNumber().toString());
							}

							if(skuItemWeight.getQty() < 0.01) {
								success = false;
								logger.info("sku number {} and uom {} is less than 0.01", itemPoSku.getSkuNumber().toString(),itemPoSku.getUnitOfMeassures());
								skuItemWeight.setIsSuccess(false);
								skuItemWeight.setMessage("quantity uom is not valid or less than 0.01 for sku: "+itemPoSku.getSkuNumber().toString());
							}


							if(itemPoSku.getUnitOfMeassures().equalsIgnoreCase("pack") && skuItemWeight.getQty() != Math.floor(skuItemWeight.getQty())) {
								skuItemWeight.setIsSuccess(false);
								skuItemWeight.setMessage("quantity uom is not valid for " + skuItemWeight.getQty()+ " (pack) for sku: "+itemPoSku.getSkuNumber().toString());
							}

							if(itemPoSku.getUnitOfMeassures().equalsIgnoreCase("pcs") && skuItemWeight.getQty() != Math.floor(skuItemWeight.getQty())) {
								skuItemWeight.setIsSuccess(false);
								skuItemWeight.setMessage("quantity uom is not valid for "+ skuItemWeight.getQty() +" (pcs) for sku uuid: "+itemPoSku.getSkuNumber().toString());
							}
							 */
						}
					}
					tempListSkuWeight.add(skuWeight);
				}

			}

			listSkuWeight.removeAll(itemPoSku.getPoList());
			listSkuWeight.addAll(tempListSkuWeight);
		}

		return success;
	}

	public boolean validateJobUpload(JobSheetDto jobPost, InvStagingJob stagingJob) {
		var success = true;
		List<PoSkuDto> listPoSku = jobPost.getList();
		List<WeightValidation> weightValidations = invStagingDao.getWeightValidations(stagingJob);
		logger.info("weightValidations : {}", weightValidations.size());

		for (PoSkuDto itemPoSku : listPoSku) {
			List<PoInboundWeightDto> listSkuWeight = itemPoSku.getPoList();
			String skuUuid = itemPoSku.getSkuUuid();

			for (PoInboundWeightDto skuWeight : listSkuWeight) {
				String poSkuCode = skuWeight.getWmsPoSkuCode();
				Date expiryDatePo = Utilities.isNotBlank(skuWeight.getExpiryDate()) ? new Date(skuWeight.getExpiryDate()) : null;

				List<PoItemWeightDto> listSkuItem = skuWeight.getItemList();
				if (Utilities.isNotBlank(listSkuItem)) {
					for (PoItemWeightDto skuItemWeight : listSkuItem) {

						String codeGrade;
						if(Utilities.isBlank(skuItemWeight.getGrade()))
							codeGrade = skuUuid;
						else
							codeGrade = (Utilities.isBlank(skuItemWeight.getGrade().getValue()) ? skuUuid : skuItemWeight.getGrade().getValue());

						Date expiryDate = skuItemWeight.getExpiryDate() != null ? new Date(skuItemWeight.getExpiryDate()) : expiryDatePo;
						String singleSummariesKey = poSkuCode + "#" + skuUuid + "#" + codeGrade + (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");
						logger.info("singleSummariesKey : {}", singleSummariesKey);

						WeightValidation weightValidation;
						if(expiryDate != null) {
							weightValidation = weightValidations.stream().filter(wv -> wv.getWmsPoSkuCode().equals(poSkuCode)
									&& wv.getSkuUuid().equals(skuUuid) && wv.getCodeGrade().equals(codeGrade) && expiryDate.equals(wv.getExpiryDate())).findFirst().orElse(null);
						} else {
							weightValidation = weightValidations.stream().filter(wv -> wv.getWmsPoSkuCode().equals(poSkuCode)
									&& wv.getSkuUuid().equals(skuUuid) && wv.getCodeGrade().equals(codeGrade) && wv.getExpiryDate() == null).findFirst().orElse(null);
						}

						if(weightValidation != null) {
							logger.info("weightValidation PO code : {}", weightValidation.getWmsPoSkuCode());
							logger.info("weightValidation SKU uid : {}", weightValidation.getSkuUuid());
							logger.info("weightValidation cod grd : {}", weightValidation.getCodeGrade());
							logger.info("weightValidation exp dte : {}", weightValidation.getExpiryDate());
							logger.info("weightValidation int wei : {}", weightValidation.getInitialWeight());
							logger.info("weightValidation qty wei : {}", weightValidation.getQty());
							logger.info("weightValidation isValid : {}", weightValidation.getValid());

							if (weightValidation.getValid().equals(0)) {
								success = false;
								skuWeight.setInitialWeight(weightValidation.getInitialWeight());    // update to real time weight
								skuItemWeight.setIsSuccess(Boolean.FALSE);
								skuItemWeight.setErrorCode(CODE_WEIGHT_EXCEED_INITIAL_WEIGHT);
								skuItemWeight.setMessage(MESSAGE_WEIGHT_EXCEED_INITIAL_WEIGHT
										.replaceAll("\\{poCode}", weightValidation.getWmsPoSkuCode())
										.replaceAll("\\{initialWeight}", String.valueOf(weightValidation.getInitialWeight())));
							}
						} else {
							logger.info("weightValidation : {}", weightValidation);
						}
					}
				}
			}
		}

		return success;
	}
}
