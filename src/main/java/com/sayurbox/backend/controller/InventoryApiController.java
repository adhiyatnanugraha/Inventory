package com.sayurbox.backend.controller;

import com.sayurbox.backend.dto.*;
import com.sayurbox.backend.persistence.domain.*;
import com.sayurbox.backend.request.InventorySummaryLocationRequest;
import com.sayurbox.backend.request.InventorySummaryRequest;
import com.sayurbox.backend.request.LocationStorageRequest;
import com.sayurbox.backend.request.OutboundRequest;
import com.sayurbox.backend.request.SkuDetailRequest;
import com.sayurbox.backend.response.DataResponse;
import com.sayurbox.backend.response.GenericResponse;
import com.sayurbox.backend.response.InventorySummaryResponse;
import com.sayurbox.backend.service.*;
import com.sayurbox.backend.util.Constants;
import com.sayurbox.backend.util.Utilities;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.apache.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletResponse;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static com.sayurbox.backend.util.Constants.*;

@RestController
@RequestMapping("/api")
public class InventoryApiController {
	private static final Logger LOGGER = LoggerFactory.getLogger(InventoryApiController.class);
	private final DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	@Autowired
	private InventoryService inventoryService;

	@Autowired
	private WarehouseService warehouseService;

	@Autowired
	private AdditionalOutboundService additionalOutboundService;

	@Autowired
	private SyncService syncService;

	@Autowired
	private StorageContainerService storageContainerService;

	@Autowired
	private StoragePalletService storagePalletService;

	@Autowired
	private StorageShelfService storageShelfService;

	@Autowired
	private InvLocationTaggingService invLocationTaggingService;

	@Autowired
	private InvStagingJobLocationService invStagingJobLocationService;


	@Operation(
			summary = "Store an Inventory Summaries",
			description = "Save or update an Inventory Summaries",
			requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = {
					@Content(schema = @Schema(implementation = InventorySummaryLocationRequest.class))
			}, required = true),
			responses = {
					@ApiResponse(
							responseCode = "200",
							description = "Success response",
							content = {
									@Content(schema = @Schema(implementation = GenericResponse.class))
							}
					)
			}
	)
	@PostMapping(value = "/inventory_summaries/saveLocation")
	public GenericResponse saveInventoryLocationSummaries(@RequestBody InventorySummaryLocationRequest invSummaryRequest, HttpServletResponse response) {
		LOGGER.info("InventorySummaryRequest : {}", invSummaryRequest);

		Map<String,Object> areaJson = null;

		try {
			InvWarehouseArea areaDestination;
			if (invSummaryRequest.getCodeTransaction().equalsIgnoreCase(CODE_TRANSACTION_INBOUND)) {
				if (Utilities.isBlank(invSummaryRequest.getAreaDestination())) {
					return new GenericResponse(false, MESSAGE_AREA_DESTINATION_REQUIRED);
				}
				areaDestination = warehouseService.getWarehouseArea(invSummaryRequest.getAreaDestination());
				if (areaDestination == null) {
					return new GenericResponse(false, String.format(MESSAGE_AREA_NOT_FOUND, invSummaryRequest.getAreaDestination()));
				}

				List<Long> areaDestinationId = new ArrayList<Long>();
				areaDestinationId.add(areaDestination.getId());

				areaJson = new HashMap<>();
				areaJson.put("destination",areaDestinationId);

				if (Utilities.isNotBlank(invSummaryRequest.getAreaSource())) {
					InvWarehouseArea areaSource = warehouseService.getWarehouseArea(invSummaryRequest.getAreaSource());
					if (areaSource == null) {
						return new GenericResponse(false, String.format(MESSAGE_AREA_NOT_FOUND, invSummaryRequest.getAreaSource()));
					}
				}

			}
			else {
				return new GenericResponse(false, String.format(MESSAGE_CODE_TRANSACTION_NOT_SUPPORTED, invSummaryRequest.getCodeTransaction()));
			}

			Boolean isValidUom = Boolean.TRUE;
			Boolean isValidShelf = Boolean.TRUE;
			Boolean isValidPallet = Boolean.TRUE;
			Boolean isValidContainer = Boolean.TRUE;
			Boolean isShelfExist = Boolean.TRUE;
			Boolean isPalletExist = Boolean.TRUE;
			Boolean isContainerExist = Boolean.TRUE;

			List<InvLocationTagging> listTagging = new ArrayList<>();
			List<InvStorageContainer> listStorageContainer = new ArrayList<>();
			List<InvStoragePallet> listStoragePallet = new ArrayList<>();
			List<InvStorageShelf> listStorageShelf = new ArrayList<>();
			InvStorageShelf shelf = null;
			InvStoragePallet pallet = null;
			InvStorageContainer container = null;

			if(Utilities.isNotBlank(invSummaryRequest.getLocations())){
				String prevUom = null;
				for(LocationStorageRequest locationStorage :invSummaryRequest.getLocations()) {
					if (Utilities.isNotBlank(prevUom)) {
						if(!prevUom.equalsIgnoreCase(locationStorage.getUom().trim()) || Utilities.isBlank(locationStorage.getUom()) || locationStorage.getUom().equalsIgnoreCase("undefined"))
							isValidUom = Boolean.FALSE;
					}
					else {
						prevUom = locationStorage.getUom().trim();
					}
				}

				if (Boolean.FALSE.equals(isValidUom)) {
					response.setStatus(org.springframework.http.HttpStatus.BAD_REQUEST.value());
					return new GenericResponse(false, "not valid uom");
				}


                Iterator<LocationStorageRequest> itr = invSummaryRequest.getLocations().iterator();
                while(itr.hasNext()){
                    var item = itr.next();

					if(Utilities.isNotBlank(item.getShelf())) {
						 shelf = storageShelfService.getShelfByCodeFromCache(item.getShelf());
						LOGGER.info("shelf:{}", shelf);
						if (Utilities.isNotBlank(shelf)) {
							if (shelf.getUsageStatus().equalsIgnoreCase(STORAGE_USAGE_STATUS_USED)) {
								isValidShelf = false;
								break;
							}
							else {
								shelf.setUsageStatus(STORAGE_USAGE_STATUS_USED);
							}
						}
						else {
							isShelfExist = false;
						}
					}

					if(Utilities.isNotBlank(item.getPallet())) {
						pallet = storagePalletService.getPalletByCodeFromCache(item.getPallet());
						LOGGER.info("pallet:{}", pallet);
						if (Utilities.isNotBlank(pallet)) {
							if (pallet.getUsageStatus().equalsIgnoreCase(STORAGE_USAGE_STATUS_USED)) {
								isValidPallet = false;
								break;
							}
							else {
								pallet.setUsageStatus(STORAGE_USAGE_STATUS_USED);
							}
						}
						else {
							isPalletExist = false;
						}
					}

					if(Utilities.isNotBlank(item.getContainer())) {
						container = storageContainerService.getContainerByCodeFromCache(item.getContainer());
						LOGGER.info("container:{}", container);
						if (Utilities.isNotBlank(container)) {
							if (container.getUsageStatus().equalsIgnoreCase(STORAGE_USAGE_STATUS_USED)) {
								isValidContainer = false;
								break;
							}
							else {
								container.setUsageStatus(STORAGE_USAGE_STATUS_USED);
							}
						}
						else {
							isContainerExist = false;
						}
					}

                    InvLocationTagging invLocationTagging = new InvLocationTagging();
                    invLocationTagging.setAreaId(invSummaryRequest.getAreaDestination());
                    invLocationTagging.setContainer(Utilities.isNotBlank(container)?container.getId():null);
                    invLocationTagging.setPallet(Utilities.isNotBlank(pallet)? pallet.getId():null);
                    invLocationTagging.setShelf(Utilities.isNotBlank(shelf)? shelf.getId():null);
                    invLocationTagging.setQty(item.getQty());
                    invLocationTagging.setUom(item.getUom());
                    invLocationTagging.setIsActive(true);
                    invLocationTagging.setCreatedAt(Utilities.getCurrentDateTime());


                    listTagging.add(invLocationTagging);

                    if(Utilities.isNotBlank(container))
						listStorageContainer.add(container);

                    if(Utilities.isNotBlank(pallet))
                    	listStoragePallet.add(pallet);

                    if(Utilities.isNotBlank(shelf))
                    	listStorageShelf.add(shelf);
                }


                if(Boolean.FALSE.equals(isShelfExist) || Boolean.FALSE.equals(isPalletExist) || Boolean.FALSE.equals(isContainerExist)){
					var messageDisplay = Boolean.FALSE.equals(isShelfExist)?" not valid shelf ":(Boolean.FALSE.equals(isValidPallet)?" not valid pallet ":" not valid containers ");
					response.setStatus(org.springframework.http.HttpStatus.NOT_FOUND.value());
					return new GenericResponse(false,messageDisplay );
				}

				if(!isValidShelf || !isValidPallet || !isValidContainer){
					var messageDisplay = Boolean.FALSE.equals(isValidShelf)?" not valid shelf ":(Boolean.FALSE.equals(isValidPallet)?" not valid pallet ":" not valid containers ");
					response.setStatus(org.springframework.http.HttpStatus.BAD_REQUEST.value());
					return new GenericResponse(false,messageDisplay + Constants.STORAGE_USAGE_STATUS_USED);
				}
			}
			else{
				response.setStatus(org.springframework.http.HttpStatus.BAD_REQUEST.value());
				return new GenericResponse(false, "location empty");
			}

			Integer ripenessLevel = invSummaryRequest.getRipenessLevel() != null && invSummaryRequest.getRipenessLevel() >= 0
					? invSummaryRequest.getRipenessLevel() : 0;
			String codeGrade = invSummaryRequest.getSkuUuid();

			Date expiryDate = Utilities.isNotBlank(invSummaryRequest.getExpiryDate()) ?
					Utilities.getStartOfDay(new Date(invSummaryRequest.getExpiryDate())) : null;

			// prepare inv history
			var historyDto = new InvInventoryHistoryDto();
			historyDto.setAreaDestination(invSummaryRequest.getAreaDestination());
			historyDto.setAreaSource(invSummaryRequest.getAreaSource());
			historyDto.setCodeGrade(codeGrade);
			historyDto.setCodeTransaction(invSummaryRequest.getCodeTransaction());
			historyDto.setExpiryDate(expiryDate);
			historyDto.setInboundDate(new Date(invSummaryRequest.getInboundDate()));
			historyDto.setPhotos(invSummaryRequest.getPhoto());
			historyDto.setWmsPoSkuCode(invSummaryRequest.getPoSkuCode());

			if(Utilities.isNotBlank(invSummaryRequest.getLocations())) {
				Double totalQty = invSummaryRequest.getLocations().stream().mapToDouble(LocationStorageRequest::getQty).reduce(0, (a, b) -> a + b);
				historyDto.setQty(totalQty);

				historyDto.setUom(invSummaryRequest.getLocations().get(0).getUom());
			}
			historyDto.setRipenessLevel(ripenessLevel);
			historyDto.setSkuUuid(invSummaryRequest.getSkuUuid());
			historyDto.setSupplierName(invSummaryRequest.getSupplierName());
			historyDto.setSupplierUuid(invSummaryRequest.getSupplierUuid());

			historyDto.setWarehouseDestination(invSummaryRequest.getWarehouseDestination());
			historyDto.setWarehouseSource(invSummaryRequest.getWarehouseSource());

			// prepare inv summaries
			var summariesDto = new InvInventorySummariesDto();
			if (invSummaryRequest.getCodeTransaction().equals(CODE_TRANSACTION_STOCK_TAKE)) {
				summariesDto.setArea(invSummaryRequest.getAreaSource());
				summariesDto.setWarehouse(invSummaryRequest.getWarehouseSource());
			} else {
				// inbound, etc TO DO
				summariesDto.setArea(invSummaryRequest.getAreaDestination());
				summariesDto.setWarehouse(invSummaryRequest.getWarehouseDestination());
			}
			summariesDto.setCodeGrade(codeGrade);
			summariesDto.setExpiryDate(expiryDate);
			summariesDto.setInboundDate(new Date(invSummaryRequest.getInboundDate()));

			if(Utilities.isNotBlank(invSummaryRequest.getLocations())) {
				Double totalQty = invSummaryRequest.getLocations().stream().mapToDouble(LocationStorageRequest::getQty).reduce(0, (a, b) -> a + b);
				summariesDto.setQty(totalQty);

				summariesDto.setUom(invSummaryRequest.getLocations().get(0).getUom());
			}

			summariesDto.setPhotos(invSummaryRequest.getPhoto());
			summariesDto.setSkuUuid(invSummaryRequest.getSkuUuid());
			summariesDto.setSupplierUuid(invSummaryRequest.getSupplierUuid());
			summariesDto.setSupplierName(invSummaryRequest.getSupplierName());

			summariesDto.setWmsPoSkuCode(invSummaryRequest.getPoSkuCode());

			LOGGER.info("Saving histories and summaries at date millis {}", Utilities.getCurrentDateTime().getTime());
			var savedSummaries = inventoryService.saveInventoryHistoryAndSummaries(historyDto, summariesDto, areaDestination);


			if(listTagging.size() > 0) {
				var totalContainer = 0L;
				var totalPallets = 0L;
				List<InvStagingLocation> stagingLocationList = new ArrayList<>();
				for(InvLocationTagging item:listTagging){
					item.setSummaries(savedSummaries.getId());
					InvStagingLocation stagingLocation = new InvStagingLocation();
					stagingLocation.setAreaContainerDestination(invSummaryRequest.getAreaDestination());
					stagingLocation.setAreaDestination(item.getAreaId());
					stagingLocation.setAreaPalletDestination(item.getAreaId());
					stagingLocation.setAreaShelfDestination(item.getAreaId());
					stagingLocation.setCodeTransaction(CODE_TRANSACTION_INBOUND);
					stagingLocation.setContainerDestination(item.getContainer());
					stagingLocation.setIsActive(true);
					stagingLocation.setIsCompleted(true);
					stagingLocation.setPalletDestination(item.getPallet());
					stagingLocation.setShelfDestination(item.getShelf());
					stagingLocation.setQty(item.getQty());
					stagingLocation.setSummariesDestination(savedSummaries.getId());
					stagingLocation.setUom(item.getUom());
					stagingLocation.setCreatedAt(Utilities.getCurrentDateTime());
					stagingLocationList.add(stagingLocation);
				}

				invLocationTaggingService.saveAll(listTagging);

				if(Utilities.isNotBlank(listStorageContainer)) {
					totalContainer = listStorageContainer.size();
					var containerListResult = storageContainerService.saveAll(listStorageContainer);
					storageContainerService.updateContainerToCache(containerListResult);
				}

				if(Utilities.isNotBlank(listStoragePallet)) {
					totalPallets = listStoragePallet.size();
					var palletResult = storagePalletService.saveAll(listStoragePallet);
					storagePalletService.updatePalletToCache(palletResult);
				}

				if(Utilities.isNotBlank(listStorageShelf)) {
					var shelfResult = storageShelfService.saveAll(listStorageShelf);
					storageShelfService.updateShelfToCache(shelfResult);
				}

				InvStagingJobLocation stagingJobLocation = new InvStagingJobLocation();
				stagingJobLocation.setArea(areaJson);
				stagingJobLocation.setCodeTransaction(CODE_TRANSACTION_INBOUND);
				stagingJobLocation.setIsActive(true);
				stagingJobLocation.setTotalContainer(totalContainer);
				stagingJobLocation.setTotalPallet(totalPallets);
				stagingJobLocation.setTransactionStatus("completed");
				stagingJobLocation.setWarehouseUuid(invSummaryRequest.getWarehouseDestination());
				stagingJobLocation.setCreatedAt(Utilities.getCurrentDateTime());

				var stagingJobLocationResult = invStagingJobLocationService.saveStagingJobLocation(stagingJobLocation);
				if(Utilities.isNotBlank(stagingJobLocationResult)){
					for(InvStagingLocation itemStagingLocation :stagingLocationList){
						itemStagingLocation.setJobId(stagingJobLocationResult.getId());
					}
                      var stagingLocationResult = invStagingJobLocationService.saveStagingLocation(stagingLocationList);

					InvLocationTaggingHistory taggingHistory = new InvLocationTaggingHistory();
					taggingHistory.setCodeTransaction(CODE_TRANSACTION_INBOUND);
					taggingHistory.setIsActive(true);
					taggingHistory.setStagingJobLocationId(stagingJobLocationResult.getId());
					taggingHistory.setWarehouseUuid(savedSummaries.getWarehouse());
					taggingHistory.setCreatedAt(Utilities.getCurrentDateTime());

					var taggingHistoryResult= invStagingJobLocationService.saveLocationTaggingHistory(taggingHistory);

				}
			}




			/*
			// sync sku
			List<String> skuIds = new ArrayList<>();
			skuIds.add(summariesDto.getSkuUuid());
			Runnable syncRunnable = new SyncSkusRunnable(syncService, summariesDto.getWarehouse(), skuIds, "system", CODE_TRANSACTION_INBOUND);
			Thread syncThread = new Thread(syncRunnable);
			syncThread.start();
			 */

			return new GenericResponse(true, MESSAGE_INVENTORY_SUMMARIES_SAVED);
		} catch (Exception e) {
			return Utilities.errorResponse(e, response, LOGGER);
		}
	}

	@Operation(
			summary = "Store multiple Inventory Summaries with location",
			description = "Save or update multiple Inventory Summaries",
			requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = {
					@Content(array = @ArraySchema(schema = @Schema(implementation = InventorySummaryLocationRequest.class)))
			}, required = true),
			responses = {
					@ApiResponse(
							responseCode = "200",
							description = "Success response",
							content = {
									@Content(schema = @Schema(implementation = InventorySummaryResponse.class))
							}
					)
			}
	)
	@PostMapping(value = "/inventory_summaries/saveAllLocation")
	@Transactional
	public GenericResponse saveInventoryLocationSummaries(@RequestBody List<InventorySummaryLocationRequest> summaryRequests, HttpServletResponse response) {
		if (!LOGGER.isDebugEnabled()) {
			LOGGER.info("API summaries request : {}", Utilities.objToJsonString(summaryRequests));
		}
		try {
			List<InvInventoryHistoryDto> historyDtos = new ArrayList<>();
			Map<String, InvInventorySummariesDto> summariesHolder = new HashMap<>();
			Map<String, String> warehouseHolder = new HashMap<>();
			Map<String, List<InvLocationTagging>> invLocationTaggingHolder = new HashMap<>();

			List<String> skuIds = new ArrayList<>();
			List<InvStorageContainer> listStorageContainer = new ArrayList<>();
			List<InvStoragePallet> listStoragePallet = new ArrayList<>();
			List<InvStorageShelf> listStorageShelf = new ArrayList<>();
			Map<String,Object> areaJson = null;

			for (InventorySummaryLocationRequest summaryRequest : summaryRequests) {
				InvWarehouseArea areaDestination;
				if (summaryRequest.getCodeTransaction().equalsIgnoreCase(CODE_TRANSACTION_INBOUND)) {
					if (Utilities.isBlank(summaryRequest.getAreaDestination())) {
						return new GenericResponse(false, MESSAGE_AREA_DESTINATION_REQUIRED);
					}

					areaDestination = warehouseService.getWarehouseArea(summaryRequest.getAreaDestination());
					if (areaDestination == null) {
						return new GenericResponse(false, String.format(MESSAGE_AREA_NOT_FOUND, summaryRequest.getAreaDestination()));
					}

					List<Long> areaDestinationId = new ArrayList<Long>();
					areaDestinationId.add(areaDestination.getId());

					areaJson = new HashMap<>();
					areaJson.put("destination",areaDestinationId);

					if (Utilities.isNotBlank(summaryRequest.getAreaSource())) {
						InvWarehouseArea areaSource = warehouseService.getWarehouseArea(summaryRequest.getAreaSource());
						if (areaSource == null) {
							return new GenericResponse(false, String.format(MESSAGE_AREA_NOT_FOUND, summaryRequest.getAreaSource()));
						}
					}

					Boolean isValidUom = Boolean.TRUE;
					Boolean isValidShelf = Boolean.TRUE;
					Boolean isValidPallet = Boolean.TRUE;
					Boolean isValidContainer = Boolean.TRUE;
					Boolean isShelfExist = Boolean.TRUE;
					Boolean isPalletExist = Boolean.TRUE;
					Boolean isContainerExist = Boolean.TRUE;

					List<InvLocationTagging> listTagging = new ArrayList<>();

					InvStorageShelf shelf = null;
					InvStoragePallet pallet = null;
					InvStorageContainer container = null;


					if(Utilities.isNotBlank(summaryRequest.getLocations())){
						String prevUom = null;
						for(LocationStorageRequest locationStorage :summaryRequest.getLocations()) {
							if (Utilities.isNotBlank(prevUom)) {
								if(!prevUom.equalsIgnoreCase(locationStorage.getUom().trim()) || Utilities.isBlank(locationStorage.getUom()) || locationStorage.getUom().equalsIgnoreCase("undefined"))
									isValidUom = Boolean.FALSE;
							}
							else {
								prevUom = locationStorage.getUom().trim();
							}
						}

						if (Boolean.FALSE.equals(isValidUom)) {
							response.setStatus(org.springframework.http.HttpStatus.BAD_REQUEST.value());
							return new GenericResponse(false, "not valid uom");
						}

						Iterator<LocationStorageRequest> itr = summaryRequest.getLocations().iterator();
						while(itr.hasNext()){
							var item = itr.next();

							if(Utilities.isNotBlank(item.getShelf())) {
								shelf = storageShelfService.getShelfByCodeFromCache(item.getShelf());
								LOGGER.info("shelf:{}", shelf);
								if (Utilities.isNotBlank(shelf)) {
									if (shelf.getUsageStatus().equalsIgnoreCase(STORAGE_USAGE_STATUS_USED)) {
										isValidShelf = false;
										break;
									}
									else {
										shelf.setUsageStatus(STORAGE_USAGE_STATUS_USED);
									}
								}
								else {
									isShelfExist = false;
								}
							}

							if(Utilities.isNotBlank(item.getPallet())) {
								pallet = storagePalletService.getPalletByCodeFromCache(item.getPallet());
								LOGGER.info("pallet:{}", pallet);
								if (Utilities.isNotBlank(pallet)) {
									if (pallet.getUsageStatus().equalsIgnoreCase(STORAGE_USAGE_STATUS_USED)) {
										isValidPallet = false;
										break;
									}
									else {
										pallet.setUsageStatus(STORAGE_USAGE_STATUS_USED);
									}
								}
								else {
									isPalletExist = false;
								}
							}

							if(Utilities.isNotBlank(item.getContainer())) {
								container = storageContainerService.getContainerByCodeFromCache(item.getContainer());
								LOGGER.info("container:{}", container);
								if (Utilities.isNotBlank(container)) {
									if (container.getUsageStatus().equalsIgnoreCase(STORAGE_USAGE_STATUS_USED)) {
										isValidContainer = false;
										break;
									}
									else {
										container.setUsageStatus(STORAGE_USAGE_STATUS_USED);
									}
								}
								else {
									isContainerExist = false;
								}
							}

							InvLocationTagging invLocationTagging = new InvLocationTagging();
							invLocationTagging.setAreaId(summaryRequest.getAreaDestination());
							invLocationTagging.setContainer(Utilities.isNotBlank(container)? container.getId():null);
							invLocationTagging.setPallet(Utilities.isNotBlank(pallet)? pallet.getId():null);
							invLocationTagging.setShelf(Utilities.isNotBlank(shelf)? shelf.getId():null);
							invLocationTagging.setQty(item.getQty());
							invLocationTagging.setUom(item.getUom());
							invLocationTagging.setCreatedAt(Utilities.getCurrentDateTime());

							listTagging.add(invLocationTagging);

							if(Utilities.isNotBlank(container))
								listStorageContainer.add(container);

							if(Utilities.isNotBlank(pallet))
								listStoragePallet.add(pallet);

							if(Utilities.isNotBlank(shelf))
								listStorageShelf.add(shelf);
						}

						var locationTaggingKey = summaryRequest.getPoSkuCode()+"#"+summaryRequest.getSkuUuid();
						invLocationTaggingHolder.put(locationTaggingKey,listTagging);
					}
					else{
						response.setStatus(org.springframework.http.HttpStatus.BAD_REQUEST.value());
						return new GenericResponse(false, "location empty");
					}


					if(Boolean.FALSE.equals(isShelfExist) || Boolean.FALSE.equals(isPalletExist) || Boolean.FALSE.equals(isContainerExist)){
						var messageDisplay = Boolean.FALSE.equals(isShelfExist)?" not valid shelf ":(Boolean.FALSE.equals(isValidPallet)?" not valid pallet ":" not valid containers ");
						response.setStatus(org.springframework.http.HttpStatus.NOT_FOUND.value());
						return new GenericResponse(false,messageDisplay );
					}


					if(!isValidShelf || !isValidPallet || !isValidContainer){
						var messageDisplay = Boolean.FALSE.equals(isValidShelf)?" not valid shelf ":(Boolean.FALSE.equals(isValidPallet)?" not valid pallet ":" not valid containers ");
						response.setStatus(org.springframework.http.HttpStatus.BAD_REQUEST.value());
						return new GenericResponse(false,messageDisplay + Constants.STORAGE_USAGE_STATUS_USED);
					}


				}
				else {
					return new GenericResponse(false, String.format(MESSAGE_CODE_TRANSACTION_NOT_SUPPORTED, summaryRequest.getCodeTransaction()));
				}

				Integer ripenessLevel = summaryRequest.getRipenessLevel() != null && summaryRequest.getRipenessLevel() >= 0
						? summaryRequest.getRipenessLevel() : 0;
				String codeGrade = summaryRequest.getSkuUuid();
				Date expiryDate = Utilities.isNotBlank(summaryRequest.getExpiryDate()) ?
						Utilities.getStartOfDay(new Date(summaryRequest.getExpiryDate())) : null;

				// prepare inv history
				var historyDto = new InvInventoryHistoryDto();
				historyDto.setAreaDestination(summaryRequest.getAreaDestination());
				historyDto.setAreaSource(summaryRequest.getAreaSource());
				historyDto.setCodeGrade(codeGrade);
				historyDto.setCodeTransaction(summaryRequest.getCodeTransaction());
				historyDto.setExpiryDate(expiryDate);
				historyDto.setInboundDate(new Date(summaryRequest.getInboundDate()));
				historyDto.setPhotos(summaryRequest.getPhoto());
				historyDto.setWmsPoSkuCode(summaryRequest.getPoSkuCode());

				if(Utilities.isNotBlank(summaryRequest.getLocations())) {
					Double totalQty = summaryRequest.getLocations().stream().mapToDouble(LocationStorageRequest::getQty).reduce(0, (a, b) -> a + b);
					historyDto.setQty(totalQty);

					historyDto.setUom(summaryRequest.getLocations().get(0).getUom());
				}

				historyDto.setRipenessLevel(ripenessLevel);
				historyDto.setSkuUuid(summaryRequest.getSkuUuid());
				historyDto.setSupplierName(summaryRequest.getSupplierName());
				historyDto.setSupplierUuid(summaryRequest.getSupplierUuid());

				historyDto.setWarehouseDestination(summaryRequest.getWarehouseDestination());
				historyDto.setWarehouseSource(summaryRequest.getWarehouseSource());
				historyDtos.add(historyDto);

				//prepare for warehouse map
				if (Utilities.isBlank(warehouseHolder.get(summaryRequest.getWarehouseDestination())))
					warehouseHolder.put(summaryRequest.getWarehouseDestination(), summaryRequest.getWarehouseDestination());

				//prepare for sync sku
				skuIds.add(summaryRequest.getSkuUuid());

				// prepare inv summaries
				String summariesKey = summaryRequest.getPoSkuCode() + "#" + summaryRequest.getWarehouseDestination() + "#" + areaDestination.getId() + "#" +
						summaryRequest.getSkuUuid() + "#" + codeGrade + "#" + ripenessLevel + (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");
				LOGGER.info("summariesKey : {}", summariesKey);

				if (summariesHolder.get(summariesKey) != null) {
					LOGGER.info("summariesKey found : {}", summariesKey);
					if(Utilities.isNotBlank(summaryRequest.getLocations())) {
						Double totalQty = summaryRequest.getLocations().stream().mapToDouble(LocationStorageRequest::getQty).reduce(0, (a, b) -> a + b);
						summariesHolder.get(summariesKey).setQty(summariesHolder.get(summariesKey).getQty() + totalQty);
					}

				} else {
					LOGGER.info("summariesKey not found : {}", summariesKey);
					var summariesDto = new InvInventorySummariesDto();
					summariesDto.setArea(summaryRequest.getAreaDestination());
					summariesDto.setWarehouse(summaryRequest.getWarehouseDestination());
					summariesDto.setCodeGrade(codeGrade);
					summariesDto.setExpiryDate(expiryDate);
					summariesDto.setInboundDate(new Date(summaryRequest.getInboundDate()));

					if(Utilities.isNotBlank(summaryRequest.getLocations())) {
						Double totalQty = summaryRequest.getLocations().stream().mapToDouble(LocationStorageRequest::getQty).reduce(0, (a, b) -> a + b);
						summariesDto.setQty(totalQty);

						summariesDto.setUom(summaryRequest.getLocations().get(0).getUom());
					}

					summariesDto.setPhotos(summaryRequest.getPhoto());
					summariesDto.setSkuUuid(summaryRequest.getSkuUuid());
					summariesDto.setSupplierUuid(summaryRequest.getSupplierUuid());
					summariesDto.setSupplierName(summaryRequest.getSupplierName());

					summariesDto.setWmsPoSkuCode(summaryRequest.getPoSkuCode());
					summariesHolder.put(summariesKey, summariesDto);
				}
			}

			inventoryService.saveInventoryHistory(historyDtos);
			var listInvSummaries = inventoryService.saveInventorySummaries(new ArrayList<>(summariesHolder.values()));

			List<InvLocationTagging> invLocationTaggingList = new ArrayList<>();
			List<InvStagingLocation> stagingLocationList = new ArrayList<>();

			for(var key : invLocationTaggingHolder.keySet()){

				String[] stringSplit = key.split("#");
				var invSummariesList = listInvSummaries.stream().filter(x -> x.getWmsPoSkuCode().equalsIgnoreCase(stringSplit[0]) && x.getSkuUuid().equalsIgnoreCase(stringSplit[1])).collect(Collectors.toList());

				var locationTaggingSummaries = invLocationTaggingHolder.get(key);
				for(InvLocationTagging item:locationTaggingSummaries){
					var invSummaries = invSummariesList.get(0);
					item.setSummaries(invSummaries.getId());

					InvStagingLocation stagingLocation = new InvStagingLocation();
					stagingLocation.setAreaContainerDestination(invSummaries.getArea().getId());
					stagingLocation.setAreaDestination(item.getAreaId());
					stagingLocation.setAreaPalletDestination(item.getAreaId());
					stagingLocation.setAreaShelfDestination(item.getAreaId());
					stagingLocation.setCodeTransaction(CODE_TRANSACTION_INBOUND);
					stagingLocation.setContainerDestination(item.getContainer());
					stagingLocation.setIsActive(true);
					stagingLocation.setIsCompleted(true);
					stagingLocation.setPalletDestination(item.getPallet());
					stagingLocation.setShelfDestination(item.getShelf());
					stagingLocation.setQty(item.getQty());
					stagingLocation.setSummariesDestination(invSummaries.getId());
					stagingLocation.setUom(item.getUom());
					stagingLocation.setCreatedAt(Utilities.getCurrentDateTime());

					stagingLocationList.add(stagingLocation);
				}

			    invLocationTaggingList.addAll(locationTaggingSummaries);

				LOGGER.info("key: {}, list inv location tagging:{}",key,Utilities.objToJsonString(invLocationTaggingList));
			};

			invLocationTaggingService.saveAll(invLocationTaggingList);


			var totalContainer = 0L;
			var totalPallets = 0L;

			if(Utilities.isNotBlank(listStorageContainer)) {
				totalContainer = listStorageContainer.size();
				var containerListResult = storageContainerService.saveAll(listStorageContainer);
				storageContainerService.updateContainerToCache(containerListResult);
			}

			if(Utilities.isNotBlank(listStoragePallet)) {
				totalPallets = listStoragePallet.size();
				var palletResult = storagePalletService.saveAll(listStoragePallet);
				storagePalletService.updatePalletToCache(palletResult);
			}

			if(Utilities.isNotBlank(listStorageShelf)) {
				var shelfResult = storageShelfService.saveAll(listStorageShelf);
				storageShelfService.updateShelfToCache(shelfResult);
			}

			InvStagingJobLocation stagingJobLocation = new InvStagingJobLocation();
			stagingJobLocation.setArea(areaJson);
			stagingJobLocation.setCodeTransaction(CODE_TRANSACTION_INBOUND);
			stagingJobLocation.setIsActive(true);
			stagingJobLocation.setTotalContainer(totalContainer);
			stagingJobLocation.setTotalPallet(totalPallets);
			stagingJobLocation.setTransactionStatus("completed");
			stagingJobLocation.setWarehouseUuid(summaryRequests.get(0).getWarehouseDestination());
			stagingJobLocation.setCreatedAt(Utilities.getCurrentDateTime());

			var stagingJobLocationResult = invStagingJobLocationService.saveStagingJobLocation(stagingJobLocation);
			if(Utilities.isNotBlank(stagingJobLocationResult)){
				for(InvStagingLocation itemStagingLocation :stagingLocationList){
					itemStagingLocation.setJobId(stagingJobLocationResult.getId());
				}
				var stagingLocationResult = invStagingJobLocationService.saveStagingLocation(stagingLocationList);

				InvLocationTaggingHistory taggingHistory = new InvLocationTaggingHistory();
				taggingHistory.setCodeTransaction(CODE_TRANSACTION_INBOUND);
				taggingHistory.setIsActive(true);
				taggingHistory.setStagingJobLocationId(stagingJobLocationResult.getId());
				taggingHistory.setWarehouseUuid(summaryRequests.get(0).getWarehouseDestination());
				taggingHistory.setCreatedAt(Utilities.getCurrentDateTime());

				var taggingHistoryResult= invStagingJobLocationService.saveLocationTaggingHistory(taggingHistory);

			}
			

			return new InventorySummaryResponse(true, MESSAGE_INVENTORY_SUMMARIES_SAVED, summaryRequests.size());
		} catch (Exception e) {
			return Utilities.errorResponse(e, response, LOGGER);
		}
	}



	@Operation(
			summary = "Store an Inventory Summaries",
			description = "Save or update an Inventory Summaries",
			requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = {
					@Content(schema = @Schema(implementation = InventorySummaryRequest.class))
			}, required = true),
			responses = {
					@ApiResponse(
							responseCode = "200",
							description = "Success response",
							content = {
									@Content(schema = @Schema(implementation = GenericResponse.class))
							}
					)
			}
	)
	@PostMapping(value = "/inventory_summaries/save")
	public GenericResponse saveInventorySummaries(@RequestBody InventorySummaryRequest invSummaryRequest, HttpServletResponse response) {
		LOGGER.info("InventorySummaryRequest : {}", invSummaryRequest);

		try {
			InvWarehouseArea areaDestination;
			if (invSummaryRequest.getCodeTransaction().equalsIgnoreCase(CODE_TRANSACTION_INBOUND)) {
				if (Utilities.isBlank(invSummaryRequest.getAreaDestination())) {
					return new GenericResponse(false, MESSAGE_AREA_DESTINATION_REQUIRED);
				}
				areaDestination = warehouseService.getWarehouseArea(invSummaryRequest.getAreaDestination());
				if (areaDestination == null) {
					return new GenericResponse(false, String.format(MESSAGE_AREA_NOT_FOUND, invSummaryRequest.getAreaDestination()));
				}

				if (Utilities.isNotBlank(invSummaryRequest.getAreaSource())) {
					InvWarehouseArea areaSource = warehouseService.getWarehouseArea(invSummaryRequest.getAreaSource());
					if (areaSource == null) {
						return new GenericResponse(false, String.format(MESSAGE_AREA_NOT_FOUND, invSummaryRequest.getAreaSource()));
					}
				}

			} else {
				return new GenericResponse(false, String.format(MESSAGE_CODE_TRANSACTION_NOT_SUPPORTED, invSummaryRequest.getCodeTransaction()));
			}

			Integer ripenessLevel = invSummaryRequest.getRipenessLevel() != null && invSummaryRequest.getRipenessLevel() >= 0
					? invSummaryRequest.getRipenessLevel() : 0;
			String codeGrade = invSummaryRequest.getSkuUuid();

			Date expiryDate = Utilities.isNotBlank(invSummaryRequest.getExpiryDate()) ?
					Utilities.getStartOfDay(new Date(invSummaryRequest.getExpiryDate())) : null;

			// prepare inv history
			var historyDto = new InvInventoryHistoryDto();
			historyDto.setAreaDestination(invSummaryRequest.getAreaDestination());
			historyDto.setAreaSource(invSummaryRequest.getAreaSource());
			historyDto.setCodeGrade(codeGrade);
			historyDto.setCodeTransaction(invSummaryRequest.getCodeTransaction());
			historyDto.setExpiryDate(expiryDate);
			historyDto.setInboundDate(new Date(invSummaryRequest.getInboundDate()));
			historyDto.setPhotos(invSummaryRequest.getPhoto());
			historyDto.setWmsPoSkuCode(invSummaryRequest.getPoSkuCode());
			historyDto.setQty(invSummaryRequest.getQty());
			historyDto.setRipenessLevel(ripenessLevel);
			historyDto.setSkuUuid(invSummaryRequest.getSkuUuid());
			historyDto.setSupplierName(invSummaryRequest.getSupplierName());
			historyDto.setSupplierUuid(invSummaryRequest.getSupplierUuid());
			historyDto.setUom(invSummaryRequest.getUom());
			historyDto.setWarehouseDestination(invSummaryRequest.getWarehouseDestination());
			historyDto.setWarehouseSource(invSummaryRequest.getWarehouseSource());

			// prepare inv summaries
			var summariesDto = new InvInventorySummariesDto();
			if (invSummaryRequest.getCodeTransaction().equals(CODE_TRANSACTION_STOCK_TAKE)) {
				summariesDto.setArea(invSummaryRequest.getAreaSource());
				summariesDto.setWarehouse(invSummaryRequest.getWarehouseSource());
			} else {
				// inbound, etc TO DO
				summariesDto.setArea(invSummaryRequest.getAreaDestination());
				summariesDto.setWarehouse(invSummaryRequest.getWarehouseDestination());
			}
			summariesDto.setCodeGrade(codeGrade);
			summariesDto.setExpiryDate(expiryDate);
			summariesDto.setInboundDate(new Date(invSummaryRequest.getInboundDate()));
			summariesDto.setQty(invSummaryRequest.getQty());
			summariesDto.setPhotos(invSummaryRequest.getPhoto());
			summariesDto.setSkuUuid(invSummaryRequest.getSkuUuid());
			summariesDto.setSupplierUuid(invSummaryRequest.getSupplierUuid());
			summariesDto.setSupplierName(invSummaryRequest.getSupplierName());
			summariesDto.setUom(invSummaryRequest.getUom());
			summariesDto.setWmsPoSkuCode(invSummaryRequest.getPoSkuCode());

			LOGGER.info("Saving histories and summaries at date millis {}", Utilities.getCurrentDateTime().getTime());
			inventoryService.saveInventoryHistoryAndSummaries(historyDto, summariesDto, areaDestination);

			/*
			// sync sku
			List<String> skuIds = new ArrayList<>();
			skuIds.add(summariesDto.getSkuUuid());
			Runnable syncRunnable = new SyncSkusRunnable(syncService, summariesDto.getWarehouse(), skuIds, "system", CODE_TRANSACTION_INBOUND);
			Thread syncThread = new Thread(syncRunnable);
			syncThread.start();
			 */

			return new GenericResponse(true, MESSAGE_INVENTORY_SUMMARIES_SAVED);
		} catch (Exception e) {
			return Utilities.errorResponse(e, response, LOGGER);
		}
	}

	@Operation(
			summary = "Store multiple Inventory Summaries",
			description = "Save or update multiple Inventory Summaries",
			requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = {
					@Content(array = @ArraySchema(schema = @Schema(implementation = InventorySummaryRequest.class)))
			}, required = true),
			responses = {
					@ApiResponse(
							responseCode = "200",
							description = "Success response",
							content = {
									@Content(schema = @Schema(implementation = InventorySummaryResponse.class))
							}
					)
			}
	)
	@PostMapping(value = "/inventory_summaries/saveAll")
	@Transactional
	public GenericResponse saveInventorySummaries(@RequestBody List<InventorySummaryRequest> summaryRequests, HttpServletResponse response) {
		if (!LOGGER.isDebugEnabled()) {
			LOGGER.info("API summaries request : {}", Utilities.objToJsonString(summaryRequests));
		}
		try {
			List<InvInventoryHistoryDto> historyDtos = new ArrayList<>();
			Map<String, InvInventorySummariesDto> summariesHolder = new HashMap<>();
			Map<String, String> warehouseHolder = new HashMap<>();
			List<String> skuIds = new ArrayList<>();

			for (InventorySummaryRequest summaryRequest : summaryRequests) {
				InvWarehouseArea areaDestination;
				if (summaryRequest.getCodeTransaction().equalsIgnoreCase(CODE_TRANSACTION_INBOUND)) {
					if (Utilities.isBlank(summaryRequest.getAreaDestination())) {
						return new GenericResponse(false, MESSAGE_AREA_DESTINATION_REQUIRED);
					}
					areaDestination = warehouseService.getWarehouseArea(summaryRequest.getAreaDestination());
					if (areaDestination == null) {
						return new GenericResponse(false, String.format(MESSAGE_AREA_NOT_FOUND, summaryRequest.getAreaDestination()));
					}

					if (Utilities.isNotBlank(summaryRequest.getAreaSource())) {
						InvWarehouseArea areaSource = warehouseService.getWarehouseArea(summaryRequest.getAreaSource());
						if (areaSource == null) {
							return new GenericResponse(false, String.format(MESSAGE_AREA_NOT_FOUND, summaryRequest.getAreaSource()));
						}
					}

				} else {
					return new GenericResponse(false, String.format(MESSAGE_CODE_TRANSACTION_NOT_SUPPORTED, summaryRequest.getCodeTransaction()));
				}

				Integer ripenessLevel = summaryRequest.getRipenessLevel() != null && summaryRequest.getRipenessLevel() >= 0
						? summaryRequest.getRipenessLevel() : 0;
				String codeGrade = summaryRequest.getSkuUuid();
				Date expiryDate = Utilities.isNotBlank(summaryRequest.getExpiryDate()) ?
						Utilities.getStartOfDay(new Date(summaryRequest.getExpiryDate())) : null;

				// prepare inv history
				var historyDto = new InvInventoryHistoryDto();
				historyDto.setAreaDestination(summaryRequest.getAreaDestination());
				historyDto.setAreaSource(summaryRequest.getAreaSource());
				historyDto.setCodeGrade(codeGrade);
				historyDto.setCodeTransaction(summaryRequest.getCodeTransaction());
				historyDto.setExpiryDate(expiryDate);
				historyDto.setInboundDate(new Date(summaryRequest.getInboundDate()));
				historyDto.setPhotos(summaryRequest.getPhoto());
				historyDto.setWmsPoSkuCode(summaryRequest.getPoSkuCode());
				historyDto.setQty(summaryRequest.getQty());
				historyDto.setRipenessLevel(ripenessLevel);
				historyDto.setSkuUuid(summaryRequest.getSkuUuid());
				historyDto.setSupplierName(summaryRequest.getSupplierName());
				historyDto.setSupplierUuid(summaryRequest.getSupplierUuid());
				historyDto.setUom(summaryRequest.getUom());
				historyDto.setWarehouseDestination(summaryRequest.getWarehouseDestination());
				historyDto.setWarehouseSource(summaryRequest.getWarehouseSource());
				historyDtos.add(historyDto);

				//prepare for warehouse map
				if (Utilities.isBlank(warehouseHolder.get(summaryRequest.getWarehouseDestination())))
					warehouseHolder.put(summaryRequest.getWarehouseDestination(), summaryRequest.getWarehouseDestination());

				//prepare for sync sku
				skuIds.add(summaryRequest.getSkuUuid());

				// prepare inv summaries
				String summariesKey = summaryRequest.getPoSkuCode() + "#" + summaryRequest.getWarehouseDestination() + "#" + areaDestination.getId() + "#" +
						summaryRequest.getSkuUuid() + "#" + codeGrade + "#" + ripenessLevel + (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");
				LOGGER.info("summariesKey : {}", summariesKey);

				if (summariesHolder.get(summariesKey) != null) {
					LOGGER.info("summariesKey found : {}", summariesKey);
					summariesHolder.get(summariesKey).setQty(summariesHolder.get(summariesKey).getQty() + summaryRequest.getQty());
				} else {
					LOGGER.info("summariesKey not found : {}", summariesKey);
					var summariesDto = new InvInventorySummariesDto();
					summariesDto.setArea(summaryRequest.getAreaDestination());
					summariesDto.setWarehouse(summaryRequest.getWarehouseDestination());
					summariesDto.setCodeGrade(codeGrade);
					summariesDto.setExpiryDate(expiryDate);
					summariesDto.setInboundDate(new Date(summaryRequest.getInboundDate()));
					summariesDto.setQty(summaryRequest.getQty());
					summariesDto.setPhotos(summaryRequest.getPhoto());
					summariesDto.setSkuUuid(summaryRequest.getSkuUuid());
					summariesDto.setSupplierUuid(summaryRequest.getSupplierUuid());
					summariesDto.setSupplierName(summaryRequest.getSupplierName());
					summariesDto.setUom(summaryRequest.getUom());
					summariesDto.setWmsPoSkuCode(summaryRequest.getPoSkuCode());
					summariesHolder.put(summariesKey, summariesDto);
				}
			}

			inventoryService.saveInventoryHistory(historyDtos);
			inventoryService.saveInventorySummaries(new ArrayList<>(summariesHolder.values()));


			return new InventorySummaryResponse(true, MESSAGE_INVENTORY_SUMMARIES_SAVED, summaryRequests.size());
		} catch (Exception e) {
			return Utilities.errorResponse(e, response, LOGGER);
		}
	}



	@Operation(
			summary = "List of warehouse area and its storages",
			parameters = {
					@Parameter(name = "warehouseUuid", description = "Warehouse UUID", in = ParameterIn.QUERY, required = false)
			}
	)
	@GetMapping(value = {"/warehouse_areas"})
	@ResponseBody
	public GenericResponse getWarehouseAreas(@RequestParam(name = "warehouseUuid", required = false) String warehouseUuid, HttpServletResponse response) {
		try {
			if (Utilities.isNotBlank(warehouseUuid)) {
				return new DataResponse(true, inventoryService.getAreaByWarehouseUuid(warehouseUuid, true));
			} else {
				return new DataResponse(true, inventoryService.getAllWarehouseArea(true));
			}
		} catch (Exception e) {
			return Utilities.errorResponse(e, response, LOGGER);
		}
	}

	@Operation(
			summary = "List of warehouse area and its storages based on area",
			parameters = {
					@Parameter(name = "areaId", description = "Area ID", in = ParameterIn.QUERY, required = true)
			}
	)
	@GetMapping(value = {"/area_storages"})
	@ResponseBody
	public GenericResponse getAreaStorages(@RequestParam(name = "areaId") Long areaId, HttpServletResponse response) {
		try {
			InvWarehouseArea area = warehouseService.getWarehouseArea(areaId);
			if (area == null) {
				return new GenericResponse(false, String.format(MESSAGE_AREA_NOT_FOUND, areaId));
			}

			var areaDto = new InvWarehouseAreaDto(area.getId(), area.getWarehouseCode(), area.getAreaName(), area.getTypeId());
			List<InvWarehouseAreaDto> areas = new ArrayList<>();
			List<InvWarehouseAreaStorage> storages = warehouseService.getAllStorageByArea(area);
			if (Utilities.isNotBlank(storages)) {
				List<String> storageTypes = new ArrayList<>();
				for (InvWarehouseAreaStorage storage : storages) {
					storageTypes.add(storage.getOssStorageAreaUuid());
				}

				areaDto.setOssStorageTypes(storageTypes);
			}
			areas.add(areaDto);

			return new DataResponse(true, areas);
		} catch (Exception e) {
			return Utilities.errorResponse(e, response, LOGGER);
		}
	}

	@Operation(
			summary = "outbound request Inventory Summaries",
			requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = {
					@Content(array = @ArraySchema(schema = @Schema(implementation = OutboundRequest.class)))
			}, required = true),
			responses = {
					@ApiResponse(
							responseCode = "200",
							description = "Success response",
							content = {
									@Content(schema = @Schema(implementation = GenericResponse.class))
							}
					)
			}
	)
	@PostMapping(value = "/outbound/request")
	public GenericResponse wmsOutboundRequest(@RequestBody OutboundRequest outboundRequest, HttpServletResponse response) {
		LOGGER.info("Wms outbound Request : {}", outboundRequest);
		try {

			var result = additionalOutboundService.outboundWmsRequest(outboundRequest);

			if (Boolean.FALSE.equals(result.getIsSuccess()))
				response.setStatus(HttpStatus.SC_BAD_REQUEST);

			return result;
		} catch (Exception e) {
			return Utilities.errorResponse(e, response, LOGGER);
		}
	}


	@Operation(
			summary = "Get storage location (shelf, pallet, container) by code",
			parameters = {
					@Parameter(name = "code", description = "code storage", in = ParameterIn.PATH, required = true)
			}
	)
	@GetMapping(value = {"/location/{code}"})
	@ResponseBody
	public GenericResponse getAllContainer(@PathVariable String code, HttpServletResponse response) {
		try {
			Object result = null;

			if(Utilities.isNotBlank(code)) {
				var containerResult = (ContainerSummariesDto) storageContainerService.getContainerSummariesDetail(code);
				if(Utilities.isNotBlank(containerResult)){
					return new DataResponse(true, containerResult);
				}
				else{
					var palletResult = (PalletSummariesDto) storagePalletService.getPalletSummariesDetail(code);
					if(Utilities.isNotBlank(palletResult)){
						return new DataResponse(true, palletResult);
					}
					else{
						var shelfResult = (ShelfSummariesDto) storageShelfService.getShelfSummariesDetail(code);
						if(Utilities.isNotBlank(shelfResult)) {
							return new DataResponse(true, shelfResult);
						}
						else{
							response.setStatus(org.springframework.http.HttpStatus.NOT_FOUND.value());
							return new DataResponse(false, "", org.springframework.http.HttpStatus.NOT_FOUND.name().toLowerCase());
						}
					}
				}
			}
			else{
				response.setStatus(org.springframework.http.HttpStatus.BAD_REQUEST.value());
				return new DataResponse(false, "", org.springframework.http.HttpStatus.BAD_REQUEST.name().toLowerCase());
			}

		} catch (Exception e) {
			return Utilities.errorResponse(e, response, LOGGER);
		}
	}

	@Operation(
			summary = "sku detail location",
			requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = {
					@Content(array = @ArraySchema(schema = @Schema(implementation = SkuDetailRequest.class)))
			}, required = true),
			responses = {
					@ApiResponse(
							responseCode = "200",
							description = "Success response",
							content = {
									@Content(schema = @Schema(implementation = GenericResponse.class))
							}
					)
			}
	)
	@PostMapping(value = "/location/sku-details")
	public GenericResponse skuDetail(@RequestBody SkuDetailRequest skuRequest, HttpServletResponse response) {
		LOGGER.info("sku location detail Request : {}", skuRequest);
		try {

			if(Utilities.isBlank(skuRequest.getWarehouseCode())) {
				response.setStatus(org.springframework.http.HttpStatus.BAD_REQUEST.value());
				return new DataResponse(false, "", "warehouse code required");
			}

			if(Utilities.isBlank(skuRequest.getArea())) {
				response.setStatus(org.springframework.http.HttpStatus.BAD_REQUEST.value());
				return new DataResponse(false, "", "area required");
			}

			if(Utilities.isBlank(skuRequest.getSkuList())) {
				response.setStatus(org.springframework.http.HttpStatus.BAD_REQUEST.value());
				return new DataResponse(false, "", "sku number required");
			}

			var result = inventoryService.getSkuLocationDetail(skuRequest.getWarehouseCode(),skuRequest.getArea(),skuRequest.getSkuList());

			if(Utilities.isBlank(result))
				return new DataResponse(false,null, MESSAGE_EMPTY_DATA);

			return new DataResponse(true,result);
			
		} catch (Exception e) {
			return Utilities.errorResponse(e, response, LOGGER);
		}
	}
}
