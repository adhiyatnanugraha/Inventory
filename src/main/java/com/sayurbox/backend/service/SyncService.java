package com.sayurbox.backend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sayurbox.backend.dto.*;
import com.sayurbox.backend.persistence.dao.InvInventorySummariesDao;
import com.sayurbox.backend.persistence.dao.InvSyncHistoryDao;
import com.sayurbox.backend.persistence.dao.InvSyncHistoryDetailDao;
import com.sayurbox.backend.persistence.domain.InvSyncHistory;
import com.sayurbox.backend.persistence.domain.InvSyncHistoryDetail;
import com.sayurbox.backend.persistence.projection.SyncItem;
import com.sayurbox.backend.persistence.repository.InvCodeDescriptionRepository;
import com.sayurbox.backend.request.SyncSku;
import com.sayurbox.backend.response.*;
import com.sayurbox.backend.util.Utilities;
import org.apache.commons.text.WordUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientResponseException;

import java.util.*;

import static com.sayurbox.backend.util.Constants.*;
import static com.sayurbox.backend.util.Constants.SYNC_SKU_URL;

@Service
@SuppressWarnings("unchecked")
public class SyncService extends BaseService {
	private HttpService httpService;

	@Autowired
	private InvSyncHistoryDao invSyncHistoryDao;
	@Autowired
	private InvSyncHistoryDetailDao invSyncHistoryDetailDao;

	@Autowired
	private InvInventorySummariesDao invInventorySummariesDao;

	@Autowired
	private InvCodeDescriptionRepository invCodeDescriptionRepository;

	@Autowired
	public SyncService(HttpService httpService) {
		this.httpService = httpService;
	}

	public List<InvSyncHistoryDto> findAllSyncHistory(String warehouse){

		var startDate = Utilities.yesterday();
		var endDate = Utilities.getCurrentDateTime();
		List<InvSyncHistory> listSyncHistory = invSyncHistoryDao.findAllByCreatedAtBetweenOrderByIdDesc(warehouse,startDate,endDate);

		List<InvSyncHistoryDto> listInvHistorySyncDTO = new ArrayList<>();
		if(Utilities.isNotBlank(listSyncHistory)){
			for (InvSyncHistory syncHistory:listSyncHistory){
				var itemDto = new InvSyncHistoryDto();
				itemDto.setCreatedBy(syncHistory.getCreatedBy());
				itemDto.setCreatedAt(syncHistory.getCreatedAt());
				itemDto.setModule(syncHistory.getModule());
				itemDto.setResponseMessage(syncHistory.getResponseMessage());
				itemDto.setResult(syncHistory.getResult());
				itemDto.setId(syncHistory.getId());
				listInvHistorySyncDTO.add(itemDto);
			}

		}
		return listInvHistorySyncDTO;
	}

	public InvSyncHistoryDto findSyncHistoryDetail(Long historyId){
		var syncHistoryDto = new InvSyncHistoryDto();
		Optional<InvSyncHistory> syncHistory = invSyncHistoryDao.findById(historyId);
		logger.info("list sync size: {}", syncHistory.isPresent());
		if(Utilities.isNotBlank(syncHistory) && syncHistory.isPresent()){
			List<Integer> areaTypesId = new ArrayList<>();
			areaTypesId.add(WAREHOUSE_AREA_STORAGE_TYPE_ID);
			areaTypesId.add(WAREHOUSE_AREA_PRODUCTION_TYPE_ID);
			areaTypesId.add(WAREHOUSE_AREA_STAGING_TYPE_ID);

			String warehouseUuid = syncHistory.get().getWarehouse();
			String module = syncHistory.get().getModule();

			syncHistoryDto.setModule(module);
			syncHistoryDto.setWarehouseUuid(warehouseUuid);
			syncHistoryDto.setResponseMessage(syncHistory.get().getResponseMessage());

			List<InvSyncHistoryDetail> listSyncHistoryDetail = invSyncHistoryDetailDao.findAllByHistoryId(historyId);
			logger.info("list sync Detail size: {}", listSyncHistoryDetail.size());

			List<InvSyncHistoryDetailDto> listInvHistorySyncDTO = new ArrayList<>();
			if(Utilities.isNotBlank(listSyncHistoryDetail)){
				for (InvSyncHistoryDetail syncHistoryDetail:listSyncHistoryDetail) {
					List<SyncItem> invSummaries = invInventorySummariesDao.getSyncBySku(warehouseUuid,areaTypesId, syncHistoryDetail.getSkuUuid());
					logger.info(LIST_SKU_SIZE, invSummaries.size());
					var itemDto = new InvSyncHistoryDetailDto();
					itemDto.setReason(syncHistoryDetail.getReason());
					itemDto.setSkuNumber(syncHistoryDetail.getSkuNumber());
					itemDto.setSkuDescription(syncHistoryDetail.getSkuDescription());
					itemDto.setSupplier(syncHistoryDetail.getSupplierName());
					itemDto.setStatus(syncHistoryDetail.getResult());
					itemDto.setCreatedBy(syncHistoryDetail.getCreatedBy());
					itemDto.setCreatedAt(syncHistoryDetail.getCreatedAt());
					listInvHistorySyncDTO.add(itemDto);
				}
				syncHistoryDto.setSyncDetailDto(listInvHistorySyncDTO);
			}
		}
		return syncHistoryDto;
	}

	public SyncSkusDataResponse syncAllSyncHistories(String warehouseUuid, String email){
		return this.syncSkus(warehouseUuid, null, email, CODE_TRANSACTION_SYNC_ALL);
	}

	public List<InvSyncHistoryDto> getLastSyncHistory(){
		var listSyncHistory = invSyncHistoryDao.findByLatestUpdatedAt();
		List<InvSyncHistoryDto> listInvHistorySyncDTO = new ArrayList<>();
		if(Utilities.isNotBlank(listSyncHistory)){
			var itemDto = new InvSyncHistoryDto();
			itemDto.setModule(WordUtils.capitalize(listSyncHistory.getModule().replace("_", " ")));
			itemDto.setResponseMessage(listSyncHistory.getResponseMessage());
			itemDto.setResult(listSyncHistory.getResult());
			itemDto.setCreatedBy(listSyncHistory.getCreatedBy());
			itemDto.setCreatedAt(listSyncHistory.getCreatedAt());
			itemDto.setUpdatedAt(listSyncHistory.getUpdatedAt());
			itemDto.setUpdatedBy(listSyncHistory.getUpdatedBy());
			itemDto.setId(listSyncHistory.getId());
			listInvHistorySyncDTO.add(itemDto);
		}
		return  listInvHistorySyncDTO;
	}

	public List<InvSyncHistoryDto> getAllSyncHistoryByWarehouse(String warehouse){
		List<InvSyncHistory> listSyncHistory = invSyncHistoryDao.findByWarehouse(warehouse);
		List<InvSyncHistoryDto> listInvHistorySyncDTO = new ArrayList<>();
		if(Utilities.isNotBlank(listSyncHistory)){
			for(InvSyncHistory syncHistory :listSyncHistory) {
				var itemDto = new InvSyncHistoryDto();
				itemDto.setModule(WordUtils.capitalize(syncHistory.getModule().replace("_", " ")));
				itemDto.setResponseMessage(syncHistory.getResponseMessage());
				itemDto.setResult(syncHistory.getResult());
				itemDto.setCreatedBy(syncHistory.getCreatedBy());
				itemDto.setCreatedAt(syncHistory.getCreatedAt());
				itemDto.setUpdatedAt(syncHistory.getUpdatedAt());
				itemDto.setUpdatedBy(syncHistory.getUpdatedBy());
				itemDto.setId(syncHistory.getId());
				listInvHistorySyncDTO.add(itemDto);
			}
			if (!logger.isDebugEnabled()) {
				logger.info("list sync history: {}", Utilities.objToJsonString(listInvHistorySyncDTO));
			}
		}
		return  listInvHistorySyncDTO;
	}

	private String getHttpStatusText(Integer httpStatus){
		var httpStatusText = "";
		switch (httpStatus){
			case 400:
				httpStatusText = "Bad request";
				break;
			case 401:
				httpStatusText = "Unauthorized";
				break;
			case 404:
				httpStatusText = "Not found";
				break;
			case 405:
				httpStatusText = "Method not allowed";
				break;
			case 408:
				httpStatusText = "Request timeout";
				break;
			case 409:
				httpStatusText = "Conflict";
				break;
			case 500:
				httpStatusText = "Internal server error";
				break;
			case 503:
				httpStatusText = "Service unavailable";
				break;
			default:
				break;

		}
		return httpStatusText;
	}

	public SyncSkusDataResponse syncSkus(String warehouseUuid, List<String> skuIds, String createdByMail, String module)
	{
		try {
			List<Integer> areaTypesId = new ArrayList<>();
			areaTypesId.add(WAREHOUSE_AREA_STORAGE_TYPE_ID);
			areaTypesId.add(WAREHOUSE_AREA_PRODUCTION_TYPE_ID);
			areaTypesId.add(WAREHOUSE_AREA_STAGING_TYPE_ID);

			List<SyncItem> listSku = (skuIds == null) ? invInventorySummariesDao.getSyncAllSkus(warehouseUuid, areaTypesId) : invInventorySummariesDao.getSyncBySkus(warehouseUuid, areaTypesId, skuIds);
			logger.info(LIST_SKU_SIZE, listSku.size());

			List<SyncSku> listSyncSku = this.getListSyncSkuForModule(listSku,module);

			logger.info("size list param sync sku: {}", listSyncSku.size());

			String base = ossSyncUrl + SYNC_SKU_URL;
			String endpoint = base + "?user=" + createdByMail;
			Boolean pingServices = httpService.option(base, String.class, new HashMap<>());
			SyncSkusDataResponse result;
			if (Boolean.TRUE.equals(pingServices)) {
				logger.info("ping sync services: {}", pingServices);

				result = (SyncSkusDataResponse) httpService.putHeaders(endpoint, SyncSkusDataResponse.class, listSyncSku, new HashMap<>(), new HashMap<>());

				var invSyncHistory = new InvSyncHistory();
				invSyncHistory.setWarehouse(warehouseUuid);
				invSyncHistory.setModule(module);
				invSyncHistory.setResult(result.getIsSuccess());
				invSyncHistory.setCreatedAt(Utilities.getCurrentDateTime());
				invSyncHistory.setCreatedBy(createdByMail);
				invSyncHistory.setResponseMessage(RESPONSE_STATUS_SYNC+ result.getIsSuccess());
				var syncHistoryResult = invSyncHistoryDao.save(invSyncHistory);
				logger.info("saved to log sync history id:{}, module:{}, isSuccess:{}, createdBy:{}, createdDate:{}", syncHistoryResult.getId(), syncHistoryResult.getModule(), syncHistoryResult.getResult(), syncHistoryResult.getCreatedBy(), syncHistoryResult.getCreatedAt());

				if(Utilities.isNotBlank(result.getData())){
					List<InvSyncHistoryDetail> listSyncDetailHist = new ArrayList<>();
					List<SyncSkuResponseDto> listDetail = result.getData();

					for(SyncSkuResponseDto itemDetail:listDetail){
						String reason = Boolean.TRUE.equals(itemDetail.getSuccessFlag()) ? itemDetail.getSuccessMsg():itemDetail.getErrorMsg();

						var syncHistDetail = new InvSyncHistoryDetail();
						syncHistDetail.setHistoryId(syncHistoryResult.getId());
						syncHistDetail.setResult(itemDetail.getSuccessFlag());
						syncHistDetail.setReason(reason);
						syncHistDetail.setCreatedBy(createdByMail);

						if(Utilities.isNotBlank(itemDetail.getInvDetails())){
							SyncSkuResponseDetailDto syncDetailDto = itemDetail.getInvDetails();
							syncHistDetail.setSkuNumber(syncDetailDto.getSkuNumber());
							syncHistDetail.setSupplierName(syncDetailDto.getSupplierName());
							syncHistDetail.setSkuUuid(syncDetailDto.getSkuUuid());
							syncHistDetail.setSkuDescription(syncDetailDto.getSkuDescription());
						}

						listSyncDetailHist.add(syncHistDetail);
					}

					List<InvSyncHistoryDetail> savedDetailSync = invSyncHistoryDetailDao.save(listSyncDetailHist);
					logger.info("savedDetailSync : {} ",savedDetailSync.size());

				}

			} else {
				result = new SyncSkusDataResponse();
				result.setIsSuccess(false);
				result.setError("Services not available");
				logger.info("sync service not available ");
			}
			return result;
		}catch (RestClientResponseException e){
			logger.error("A RestClientResponseException happens");
			SyncSkusDataResponse errorResponse = this.getObjectFromString(e.getResponseBodyAsString());
			assert errorResponse != null: "Error Response is Null";
			errorResponse.setIsSuccess(false);

			String httpStatusText = this.getHttpStatusText(e.getRawStatusCode());

			var invSyncHistory = new InvSyncHistory();
			invSyncHistory.setWarehouse(warehouseUuid);
			invSyncHistory.setModule(module);
			invSyncHistory.setResult(errorResponse.getIsSuccess());
			invSyncHistory.setCreatedAt(Utilities.getCurrentDateTime());
			invSyncHistory.setCreatedBy(createdByMail);
			invSyncHistory.setResponseMessage(RESPONSE_STATUS_SYNC+ errorResponse.getIsSuccess()+" "+ e.getRawStatusCode()+" "+ httpStatusText);
			var syncHistoryResult = invSyncHistoryDao.save(invSyncHistory);

			logger.info("sync result :{}", syncHistoryResult.getResponseMessage());
			return errorResponse;

		} catch (Exception e) {
			logger.error("Error during sync SKUs", e);
			SyncSkusDataResponse errorResponse = new SyncSkusDataResponse();
			errorResponse.setIsSuccess(false);
			errorResponse.setError("Error during sync SKUs");
			return errorResponse;
		}
	}

	public SyncSkusDataResponse syncSkus(List<String> warehouseUuids, List<String> skuIds, String createdByMail, String module)
	{
		try {
			List<Integer> areaTypesId = new ArrayList<>();
			areaTypesId.add(WAREHOUSE_AREA_STORAGE_TYPE_ID);
			areaTypesId.add(WAREHOUSE_AREA_PRODUCTION_TYPE_ID);
			areaTypesId.add(WAREHOUSE_AREA_STAGING_TYPE_ID);

			List<SyncItem> listSku = invInventorySummariesDao.getSyncBySkuManyWarehouses(warehouseUuids, areaTypesId,skuIds);
			logger.info(LIST_SKU_SIZE, listSku.size());

			List<SyncSku> listSyncSku = this.getListSyncSkuForModule(listSku,module);
			logger.info("size list param sync sku: {}", listSyncSku.size());

			String base = ossSyncUrl + SYNC_SKU_URL;
			String endpoint = base + "?user=" + createdByMail;
			Boolean pingServices = httpService.option(base, String.class, new HashMap<>());
			SyncSkusDataResponse result;
			if (Boolean.TRUE.equals(pingServices)) {
				logger.info("ping sync services: {}", pingServices);

				result = (SyncSkusDataResponse) httpService.putHeaders(endpoint, SyncSkusDataResponse.class, listSyncSku, new HashMap<>(), new HashMap<>());

				List<InvSyncHistory> listSyncHist = new ArrayList<>();
				for(String warehouseUuid:warehouseUuids){
					var invSyncHistory = new InvSyncHistory();
					invSyncHistory.setWarehouse(warehouseUuid);
					invSyncHistory.setModule(module);
					invSyncHistory.setResult(result.getIsSuccess());
					invSyncHistory.setCreatedAt(Utilities.getCurrentDateTime());
					invSyncHistory.setCreatedBy(createdByMail);
					invSyncHistory.setResponseMessage(RESPONSE_STATUS_SYNC+ result.getIsSuccess());
					listSyncHist.add(invSyncHistory);
				}

				List<InvSyncHistory> syncHistoryResult = invSyncHistoryDao.save(listSyncHist);
				logger.info("saved to log sync history {} records", syncHistoryResult.size());


			} else {
				result = new SyncSkusDataResponse();
				result.setIsSuccess(false);
				result.setError("Services not available");
				logger.info("sync service not available ");
			}
			return result;
		} catch (HttpClientErrorException e) { // status code 4xx
			logger.info("sync error status code:{}, Result {} ", e.getRawStatusCode(),e.getMessage());

			List<InvSyncHistory> listSyncHist = new ArrayList<>();
			for(String warehouseUuid:warehouseUuids){
				var invSyncHistory = new InvSyncHistory();
				invSyncHistory.setWarehouse(warehouseUuid);
				invSyncHistory.setModule(module);
				invSyncHistory.setResult(false);
				invSyncHistory.setCreatedAt(Utilities.getCurrentDateTime());
				invSyncHistory.setCreatedBy(createdByMail);
				invSyncHistory.setResponseMessage(RESPONSE_STATUS+e.getStatusCode()+" "+ e.getStatusText());
				listSyncHist.add(invSyncHistory);
			}

			List<InvSyncHistory> syncHistoryResult = invSyncHistoryDao.save(listSyncHist);
			logger.info("syncHistoryResult : {} ",syncHistoryResult.size());

			SyncSkusDataResponse errorResponse = this.getObjectFromString(e.getResponseBodyAsString());
			assert errorResponse != null : ERROR_RESPONSE_NULL;
			logger.info(SYNC_RESULT_MESSAGE, errorResponse.getIsSuccess(),e.getStatusCode()+" "+ e.getStatusText());
			return errorResponse;
		} catch (HttpServerErrorException e) { // status code 5xx
			logger.info("sync error status code:{}, Result {} ", e.getRawStatusCode(),e.getMessage());

			List<InvSyncHistory> listSyncHist = new ArrayList<>();
			for(String warehouseUuid:warehouseUuids){
				var invSyncHistory = new InvSyncHistory();
				invSyncHistory.setWarehouse(warehouseUuid);
				invSyncHistory.setModule(module);
				invSyncHistory.setResult(false);
				invSyncHistory.setCreatedAt(Utilities.getCurrentDateTime());
				invSyncHistory.setCreatedBy(createdByMail);
				invSyncHistory.setResponseMessage(RESPONSE_STATUS+e.getStatusCode()+" "+ e.getStatusText());
				listSyncHist.add(invSyncHistory);
			}

			List<InvSyncHistory> syncHistoryResult = invSyncHistoryDao.save(listSyncHist);

			logger.info("sync History Result Size {} ", syncHistoryResult.size());

			return this.getObjectFromString(e.getResponseBodyAsString());
		} catch (Exception e) {
			logger.error("Error during sync SKUs", e);
			SyncSkusDataResponse errorResponse = new SyncSkusDataResponse();
			errorResponse.setIsSuccess(false);
			errorResponse.setError("Error during sync SKUs");
			return errorResponse;
		}
	}

	private List<SyncSku> getListSyncSkuForModule(List<SyncItem> listSku,String module){
		List<SyncSku> listSyncSku = new ArrayList<>();
		for (SyncItem item : listSku) {
			String skuUuid = item.getSkuUuid().trim();
			String uom = item.getUom().trim();
			String supplierUuid = item.getSupplierUuid().trim();
			Double qty = item.getQuantity();
			String warehouse = item.getWarehouse().trim();

			var syncSku = new SyncSku();
			syncSku.setWarehouseUuid(warehouse);
			syncSku.setSkuUuid(skuUuid);
			syncSku.setUom(uom);
			syncSku.setSupplierUuid(supplierUuid);
			syncSku.setQuantity(qty);
			syncSku.setReason("sync from transaction : " + module);

			if (Utilities.isNotBlank(item.getExpiryDate())) {
				syncSku.setExpiryDate(item.getExpiryDate());
			}

			listSyncSku.add(syncSku);
		}
		return listSyncSku;
	}

	private SyncSkusDataResponse getObjectFromString(String content)
	{
		try {
			if(Utilities.isNotBlank(content)) {
				var mapper = new ObjectMapper();
				return mapper.readValue(content, SyncSkusDataResponse.class);
			}else{
				return null;
			}
		}catch (JsonProcessingException e){
			return null;
		}catch (Exception e){
			logger.error("Error: " + e.getMessage());
			return null;
		}
	}
}
