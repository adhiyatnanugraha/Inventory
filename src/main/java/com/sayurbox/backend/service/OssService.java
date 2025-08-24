package com.sayurbox.backend.service;

import com.sayurbox.backend.config.InvConfig;
import com.sayurbox.backend.dto.*;
import com.sayurbox.backend.persistence.dao.InvUserDao;
import com.sayurbox.backend.persistence.domain.InvUser;
import com.sayurbox.backend.persistence.repository.InvCodeDescriptionRepository;
import com.sayurbox.backend.response.*;
import com.sayurbox.backend.util.Constants;
import com.sayurbox.backend.util.Utilities;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.sayurbox.backend.util.Constants.*;

@Service
@SuppressWarnings("unchecked")
public class OssService extends BaseService {
	private HttpService httpService;

	private InvConfig invConfig;

	private RedisService redisService;

	@Autowired
	private InvUserDao invUserDao;

	@Autowired
	private InvCodeDescriptionRepository invCodeDescriptionRepository;

	@Autowired
	public OssService(HttpService httpService, InvConfig invConfig, RedisService redisService) {
		this.httpService = httpService;
		this.invConfig = invConfig;
		this.redisService = redisService;
	}

	public void reloadCache() {
		getVariantMap(true);
		getCategoryMap(true);
		getPackSizeMap(true);
		getUomMap(true);
		getWarehouseList(true);
	}

	public List<WarehousesDto> getWarehouseList(boolean reloadCache) {
		List<WarehousesDto> warehouseList = (List<WarehousesDto>)redisService.getValue(Constants.REDIS_KEY_WAREHOUSE);
		if (Utilities.isBlank(warehouseList) || reloadCache) {
			logger.info("Fetching warehouse data from OSS");
			warehouseList = getAllWarehouseList();

			redisService.setValue(REDIS_KEY_WAREHOUSE, warehouseList,
					Long.parseLong(invConfig.getConfigMap().get(Constants.REDIS_DEFAULT_TIMEOUT)), TimeUnit.MINUTES);
			logger.info("warehouse  size : {}", warehouseList.size());
		}

		return warehouseList;
	}

	public void reloadInvUserCache(){
//		getWmsUser(true);
		getCacheInvUser(true);
	}

	public Map<String, InvUser> getCacheInvUser(Boolean reloadCache){
		Map<String,InvUser> invUserMap = (Map<String,InvUser>)redisService.getValue(REDIS_KEY_INV_USER);

		if(Utilities.isBlank(invUserMap) || Boolean.TRUE.equals(reloadCache)){

			var allUser = invUserDao.findAll();
			invUserMap = new HashMap<>();
			if(Utilities.isNotBlank(allUser)) {
				for (InvUser user : allUser) {
					String email = user.getEmail();
					logger.info("email : {}", email);
					user.setEmail(email.toLowerCase());
					invUserMap.put(email.toLowerCase(),user);

				}
				redisService.setValue(REDIS_KEY_INV_USER, invUserMap, DEFAULT_SESSION_TIMEOUT_MIN, TimeUnit.MINUTES);
			}
		}
		return invUserMap;
	}

	public Map<String,WmsUserDto> getWmsUser(Boolean reloadCache){

		Map<String,WmsUserDto> userMap = (Map<String,WmsUserDto>)redisService.getValue(Constants.REDIS_KEY_WMS_USER);
		if (Utilities.isBlank(userMap) || Boolean.TRUE.equals(reloadCache)) {
			String endpoint = wmsApiUrl+ "/user?page={page}&limit={limit}";
			Map<String, Object> uriVariable = new HashMap<>();
			uriVariable.put("page", 0);
			uriVariable.put(LIMIT, Constants.DEFAULT_LIMIT);
			Map<String,String> header = new HashMap<>();
			header.put("client","inventory");

			var userResponse = (WmsUserResponse) httpService.get(endpoint, WmsUserResponse.class,uriVariable,header);
			userMap = new HashMap<>();
			if(Utilities.isNotBlank(userResponse)) {
				var userList	 = userResponse.getUserData();
				for(WmsUserDto wmsUser:userList){
					String wmsUserEmail = wmsUser.getEmail().toLowerCase();
					wmsUser.setEmail(wmsUserEmail.toLowerCase());
					userMap.put(wmsUserEmail,wmsUser);
				}
			}

			redisService.setValue(REDIS_KEY_WMS_USER, userMap, DEFAULT_WMS_USER_TIMEOUT_MIN, TimeUnit.MINUTES);
			logger.info("wms user size : {}", userMap.values().size());
		}

		return userMap;

	}

	public Map<String,Object> getWmsUserPaging(Integer page,Integer limit){
		String endpoint = wmsApiUrl+ "/user?page={page}&limit={limit}";
		Map<String, Object> uriVariable = new HashMap<>();
		uriVariable.put("page", page);
		uriVariable.put(LIMIT, limit);
		Map<String,String> header = new HashMap<>();
		header.put("client","inventory");

		var userResponse = (WmsUserResponse) httpService.get(endpoint, WmsUserResponse.class,uriVariable,header);
		logger.info("user response:{}",Utilities.objToJsonString(userResponse));
		Map<String,Object> userMap = new HashMap<>();
		if(Utilities.isNotBlank(userResponse)) {
			var userList	 = userResponse.getUserData();
//			for(WmsUserDto wmsUser:userList){
//				String wmsUserEmail = wmsUser.getEmail().toLowerCase();
//				wmsUser.setEmail(wmsUserEmail.toLowerCase());
//				userMap.put(wmsUserEmail,wmsUser);
//			}
			userMap.put("data",userList);
			var totalRecord = Long.parseLong(userResponse.getElements());
			userMap.put("totalRecord",totalRecord);
		}

		return userMap;

	}

	public Map<String,Object> getWmsUserSearchingPaging(String email,Integer page,Integer limit){
		String endpoint = wmsApiUrl+ "/user?email={email}&page={page}&limit={limit}";
		Map<String, Object> uriVariable = new HashMap<>();
		uriVariable.put("email", email);
		uriVariable.put("page", page);
		uriVariable.put(LIMIT, limit);

		Map<String,String> header = new HashMap<>();
		header.put("client","inventory");

		var userResponse = (WmsUserResponse) httpService.get(endpoint, WmsUserResponse.class,uriVariable,header);
		logger.info("user response:{}",Utilities.objToJsonString(userResponse));
		Map<String,Object> userMap = new HashMap<>();
		if(Utilities.isNotBlank(userResponse)) {
			var userList	 = userResponse.getUserData();
//			for(WmsUserDto wmsUser:userList){
//				String wmsUserEmail = wmsUser.getEmail().toLowerCase();
//				wmsUser.setEmail(wmsUserEmail.toLowerCase());
//				userMap.put(wmsUserEmail,wmsUser);
//			}
			userMap.put("data",userList);
			var totalRecord = Long.parseLong(userResponse.getElements());
			userMap.put("totalRecord", totalRecord);
		}

		return userMap;

	}

	public List<WarehousesDto> getWarehouseList() {
		return getAllWarehouseList();
	}

	public WarehousesDto getWarehouseByCode(String code) {
		List<WarehousesDto> warehouses = getWarehouseList(false);

		Optional<WarehousesDto> opt = warehouses.stream().filter(e -> e.getCode().equalsIgnoreCase(code)).findFirst();
		return opt.orElse(null);
	}

	public WarehousesDto getWarehouse(String warehouseUuid) {
		WarehouseResponse warehouseResponse = (WarehouseResponse) httpService.get(
				ossWmsUrl + WMS_WAREHOUSE_URL + "/" + warehouseUuid,
				new WarehouseResponse(), new HashMap<>());

		return warehouseResponse.getData();
	}

	public List<SkuSummariesDto> getSkuList() {
		return getSkuList(false);
	}

	public List<WarehousesDto> getAllWarehouseList() {

		List<WarehousesDto> warehouseList = new ArrayList<>();
			List<WarehousesDto> warehousesResponse = getWarehouses().getData();
			for (WarehousesDto dto : warehousesResponse) {
				warehouseList.add(new WarehousesDto(dto.getId(), dto.getCode(), dto.getName(), dto.getWarehouseTypeName()));
			}

		return warehouseList;
	}

	public WarehousesResponse getWarehouses() {
		return (WarehousesResponse) httpService.get(
				ossWmsUrl + Constants.WAREHOUSES_URL,
				new WarehousesResponse(), new HashMap<>());
	}

	public SkuSummariesResponse getSkus() {
		return (SkuSummariesResponse) httpService.get(
				ossWmsUrl + Constants.SKU_SUMMARIES_URL,
				new SkuSummariesResponse(), new HashMap<>());
	}
	
	public SkuSummariesResponse getSkuBySkuNumber(String skuNumber, Boolean isActive) {
		Map<String, Object> map = new HashMap<>();
		String endpoint = ossWmsUrl + Constants.SKU_SUMMARIES_URL + "/bulkSearch?skuNumber="+skuNumber;
		if(isActive != null) {
			endpoint += "&isActive={isActive}";
			map.put(ISACTIVE, isActive);
		}
		return (SkuSummariesResponse) httpService.get(endpoint, new SkuSummariesResponse(), map);
	}
	
	public SkuSummariesResponse  getSkuByDescription(String description) {
		Map<String, Object> map = new HashMap<>();
		String url = ossWmsUrl + Constants.SKU_SUMMARIES_URL + "/bulkSearch?skuDescription="+description;
		return (SkuSummariesResponse ) httpService.get(url,new SkuSummariesResponse(), map);
	}

	public SkuSummariesResponse getSkuByDescriptionWithLimit(String description, String categoryUuid, int limit, Boolean isActive) {
		Map<String, Object> map = new HashMap<>();
		String url = ossWmsUrl + Constants.SKU_SUMMARIES_URL + "/bulkSearch?skuDescription={skuDescription}&category={category}&limit={limit}";
		if(isActive != null) {
			url += "&isActive={isActive}";
		}
		map.put(SKU_DESCRIPTION, (Utilities.isNotBlank(description) ? description : ""));
		map.put("category", (Utilities.isNotBlank(categoryUuid) ? categoryUuid : ""));
		map.put(LIMIT, limit);
		if(isActive != null) {
			map.put(ISACTIVE, isActive);
		}
		return (SkuSummariesResponse) httpService.get(url, new SkuSummariesResponse(), map);
	}

	public SkuSummariesResponse getSkuByBarcode(String skuBarcode, Boolean isActive) {
		Map<String, Object> map = new HashMap<>();
		String url = ossWmsUrl + Constants.SKU_SUMMARIES_URL + "/bulkSearch?skuBarcode={skuBarcode}";
		if(isActive != null) {
			url += "&isActive={isActive}";
			map.put(ISACTIVE, isActive);
		}
		map.put("skuBarcode", (Utilities.isNotBlank(skuBarcode) ? skuBarcode : ""));
		return (SkuSummariesResponse) httpService.get(url, new SkuSummariesResponse(), map);
	}

	public SkuSummariesResponse getSkuByDescriptionWithLimit(String description, int limit, Boolean isActive) {
		Map<String, Object> map = new HashMap<>();
		String url = ossWmsUrl + Constants.SKU_SUMMARIES_URL + "/bulkSearch?skuDescription={skuDescription}&limit={limit}";
		if(isActive != null) {
			url += "&isActive={isActive}";
		}
		map.put(SKU_DESCRIPTION, (Utilities.isNotBlank(description) ? description : ""));
		map.put(LIMIT, limit);
		if(isActive != null) {
			map.put(ISACTIVE, isActive);
		}
		return (SkuSummariesResponse) httpService.get(url, new SkuSummariesResponse(), map);
	}

	public SkuSummariesResponse getSkuByDescriptionWithLimit(String description, List<String> categoryUuid, int limit) {
		Map<String, Object> map = new HashMap<>();
		map.put(SKU_DESCRIPTION, (Utilities.isNotBlank(description) ? description : ""));

		StringBuilder categoryList = new StringBuilder("");
		for(String category : categoryUuid){
			categoryList.append("&categories=").append(category);
			map.put("categories", (Utilities.isNotBlank(category) ? category : ""));
		}
		map.put(LIMIT, limit);

		String url = ossWmsUrl + Constants.SKU_SUMMARIES_URL + "/filter?skuDescription="+description+categoryList+"&limit={limit}";
		return (SkuSummariesResponse) httpService.get(url, new SkuSummariesResponse(), map);
	}

	public SkuSummariesResponse  getSkuDescriptionWithLimit(String description, String categoryUuid, int limit) {
		Map<String, Object> map = new HashMap<>();
		String url = ossWmsUrl + Constants.SKU_SUMMARIES_URL + "/search/filter?skuDescription={skuDescription}&category={category}&limit={limit}";
		map.put(SKU_DESCRIPTION, (Utilities.isNotBlank(description) ? description : ""));
		map.put("category", (Utilities.isNotBlank(categoryUuid) ? categoryUuid : ""));
		map.put(LIMIT, limit);
		return (SkuSummariesResponse) httpService.get(url, new SkuSummariesResponse(), map);
	}

	public SkuSummariesResponse getSkuNumber(String skuNumber) {
		Map<String, Object> map = new HashMap<>();
		String endpoint = ossWmsUrl + Constants.SKU_SUMMARIES_URL + "/search/filter?skuNumber="+skuNumber;
		return (SkuSummariesResponse) httpService.get(endpoint, new SkuSummariesResponse(), map);
	}

	public SkuSummariesResponse getSkusWithPagination(int page, int pageSize, boolean sortBySkuDesc) {
		Map<String, Object> map = new HashMap<>();
		map.put("page", page);
		map.put(LIMIT, pageSize);
		return (SkuSummariesResponse) httpService
				.get(ossWmsUrl
								+ (sortBySkuDesc ? Constants.SKU_SUMMARIES_PAGINATED_URL_SORTBY_SKUDESC
								: Constants.SKU_SUMMARIES_PAGINATED_URL),
						new SkuSummariesResponse(), map);
	}
	
	public SkuByIdResponse getSkuForId(String skuUuid) {
//		String endpoint = ossWmsUrl + Constants.SKU_SUMMARIES_URL +"/"+skuUuid;
		String endpoint = ossWmsUrl + Constants.SKU_SUMMARIES_URL + "/" + skuUuid + "/obo";

		Boolean pingServices = httpService.option(endpoint,String.class,new HashMap<>());
		if(Boolean.FALSE.equals(pingServices))
			return null;

		return (SkuByIdResponse) httpService.get(endpoint, new SkuByIdResponse(), new HashMap<>());
	}

	public List<SkuSummariesDto> getSkuList(boolean reloadCache) {
		List<SkuSummariesDto> skuList = (List<SkuSummariesDto>) redisService.getValue(Constants.REDIS_KEY_SKU);
		if (Utilities.isBlank(skuList) || reloadCache) {
			SkuSummariesResponse skuResp = getSkus();
			skuList = new ArrayList<>(skuResp.getSkuData());

			redisService.setValue(Constants.REDIS_KEY_SKU, skuList,
					Long.parseLong(invConfig.getConfigMap().get(Constants.REDIS_DEFAULT_TIMEOUT)), TimeUnit.MINUTES);
		}
		return skuList;
	}

	public PoItemResponse getPoItemByPoId(String poId){
		return (PoItemResponse) httpService.get(
				ossOmsUrl + Constants.POSUMMARIES_URL + "/" + poId,
				new PoItemResponse(), new HashMap<>());
	}

	public SkuGradeResponse getSkuGrades(String skuId){
		//https://oss-wms-oss-dev.apps.aws.sayurbox.io/v2/sku-summaries/13679c8f-c4a0-11e9-bc06-42010ace910c/children
		//https://oss-wms-oss-dev.apps.aws.sayurbox.io/v2/sku-summaries/13679c8f-c4a0-11e9-bc06-42010ace910c/children/obo
//		String endPoint = ossWmsUrl + Constants.SKU_SUMMARIES_URL +"/"+skuId.trim()+"/children";
		String endPoint = ossWmsUrl + Constants.SKU_SUMMARIES_URL +"/"+skuId.trim()+"/children/obo";
		Boolean pingServices = httpService.option(endPoint,String.class,new HashMap<>());
		if(Boolean.FALSE.equals(pingServices))
			return null;

		return (SkuGradeResponse) httpService.get(endPoint,new SkuGradeResponse(), new HashMap<>());
	}

	public RipenessLevelResponse getRipenessLevel(){
		String endPoint = wmsApiUrl + Constants.RIPENESS_LEVEL_END_POINT;
		return (RipenessLevelResponse) httpService.get(endPoint,new RipenessLevelResponse(), new HashMap<>());
	}

	public List<SkuSummariesDto> getSkuByListSkuNumber(List<String> skuNumbers){
		List<SkuSummariesDto> listSkuSummaries = new ArrayList<>();
		StringBuilder stringQuery = new StringBuilder();
		var skuNumberIndex = 0;
		var skuNumberSend = 0;
		for(String skuNumber: skuNumbers) {
			if(skuNumber != null && !skuNumber.isEmpty() && isNumeric(skuNumber) && skuNumber.length() < 11) {
				stringQuery.append("&skuNumber=").append(skuNumber);
			}
			logger.info("skuNumberIndex :"+ skuNumberIndex);
			logger.info("skuNumbers.size() :"+ skuNumbers.size());
			logger.info("skuNumbers.size() :"+ skuNumberSend);
			if(stringQuery.length() > 1900 || (skuNumberIndex+skuNumberSend+1) == skuNumbers.size()) {
				Map<String, Object> map = new HashMap<>();
				logger.info("endpoint:{}",ossWmsUrl + Constants.SKU_SUMMARIES_URL + "/bulkSearch?limit=200" + stringQuery);
				SkuSummariesResponse response = (SkuSummariesResponse) httpService.get(
						ossWmsUrl + Constants.SKU_SUMMARIES_URL + "/bulkSearch?limit=200" + stringQuery,
						new SkuSummariesResponse(), map);
				logger.info("SkuSummariesResponse:{}",Utilities.objToJsonString(response));
				List<SkuSummariesDto> skuSummaryDtos = response.getSkuData();

				logger.info("Url Query :"+ stringQuery);
				logger.info("Response Size :"+ response.getSkuData().size());
				logger.info("Response Size :"+ skuNumberIndex);

				for (SkuSummariesDto skuSummary : skuSummaryDtos) {
//					try {
//						var packSizeDto = getPackSize(skuSummary.getPackSizeId());
//						logger.info("PackSizeDto : {}", packSizeDto);
//						if (packSizeDto != null) {
//							// get UOM info
//							var skuUomsDto = getUom(packSizeDto.getUomId());
//							logger.info("SkuUomsDto : {}", skuUomsDto);
//							if (skuUomsDto != null) {
//								skuSummary.setUom(skuUomsDto.getCode());
//								skuSummary.setUomCode(skuUomsDto.getCode());
//							}
//						}
//					} catch (Exception e) {
//						logger.error("Failed to get SKU UOM.", e);
//					}
					listSkuSummaries.add(skuSummary);
				}

				stringQuery = new StringBuilder();
				skuNumberSend += skuNumberIndex;
				skuNumberIndex = 0;
				logger.info("Response Size :"+ skuNumberIndex);
			}

			skuNumberIndex++;
		}

		return listSkuSummaries;
	}

	public static boolean isNumeric(String string) {
		int intValue;

		System.out.printf("Parsing string: \"%s\"%n", string);
		if(string == null || string.equals("")) {
			System.out.println("String cannot be parsed, it is null or empty.");
			return false;
		}

		try {
			intValue = Integer.parseInt(string);
			System.out.println(intValue);
			return true;
		} catch (NumberFormatException e) {
			System.out.println("Input String cannot be parsed to Integer.");
		}
		return false;
	}

	public PackSizeResponse getPackSizes() {
		return (PackSizeResponse) httpService.get(
				ossWmsUrl + Constants.PACK_SIZE_URL, new PackSizeResponse(),
				new HashMap<>());
	}

	public Map<String, PackSizeDto> getPackSizeMap(boolean reloadCache) {
		Map<String, PackSizeDto> packSizeMap = (Map<String, PackSizeDto>) redisService.getValue(Constants.REDIS_KEY_PACK_SIZE);
		if (packSizeMap == null || reloadCache) {
			logger.info("Fetching pack size data from OSS");
			packSizeMap = new HashMap<>();
			List<PackSizeDto> packSizeResponse = getPackSizes().getData();
			for (PackSizeDto dto : packSizeResponse) {
				packSizeMap.put(dto.getId(), dto);
			}
			redisService.setValue(Constants.REDIS_KEY_PACK_SIZE, packSizeMap,
					Long.parseLong(invConfig.getConfigMap().get(Constants.REDIS_DEFAULT_TIMEOUT)), TimeUnit.MINUTES);
		}

		return packSizeMap;
	}

	public PackSizeDto getPackSize(String uuid) {
		Map<String, PackSizeDto> packSizeMap = getPackSizeMap(false);

		PackSizeDto packSize;
		if (packSizeMap == null || packSizeMap.get(uuid) == null) {
			String endPoint = ossWmsUrl + Constants.PACK_SIZE_URL + "?searchBy=uuid&searchVal=" + uuid;

			logger.info("Getting packSize from OSS for uuid : {}", uuid);
			PackSizeResponse response = (PackSizeResponse) httpService.get(endPoint, new PackSizeResponse(), new HashMap<>());

			if (Boolean.FALSE.equals(response.getIsSuccess()) || Utilities.isBlank(response.getData())) {
				return null;
			}

			packSize = response.getData().get(0);
		} else {
			packSize = packSizeMap.get(uuid);
		}
		return packSize;
	}



	public SkuSummariesDto getSkuSummaries(String uuid) {
		Map<String, Object> params = new HashMap<>();
		params.put("searchBy", "uuid");
		params.put("searchVal", uuid);
		String url = ossWmsUrl + Constants.SKU_SUMMARIES_URL;

		SkuSummariesResponse response = (SkuSummariesResponse) httpService.get(
				url,
				new SkuSummariesResponse(), params);

		if (Boolean.FALSE.equals(response.getIsSuccess()) || Utilities.isBlank(response.getSkuData())) {
			return null;
		}
		return response.getSkuData().get(0);
	}

	public SkuUomsResponse getUoms() {
		return (SkuUomsResponse) httpService.get(
				ossWmsUrl + Constants.UOMS_URL, new SkuUomsResponse(),
				new HashMap<>());
	}

	public Map<String, SkuUomsDto> getUomMap(boolean reloadCache) {
		Map<String, SkuUomsDto> uomMap = (Map<String, SkuUomsDto>) redisService.getValue(Constants.REDIS_KEY_UOM);
		if (uomMap == null || reloadCache) {
			logger.info("Fetching uom data from OSS");
			uomMap = new HashMap<>();
			List<SkuUomsDto> uomResponse = getUoms().getData();
			for (SkuUomsDto dto : uomResponse) {
				uomMap.put(dto.getId(), dto);
			}
			redisService.setValue(Constants.REDIS_KEY_UOM, uomMap,
					Long.parseLong(invConfig.getConfigMap().get(Constants.REDIS_DEFAULT_TIMEOUT)), TimeUnit.MINUTES);
		}
		return uomMap;
	}

	public SkuUomsDto getUom(String uuid) {
		Map<String, SkuUomsDto> uomMap = getUomMap(false);

		SkuUomsDto uom;
		if (uomMap == null || uomMap.get(uuid) == null) {
			logger.info("Getting UOM from OSS for uuid : {}", uuid);
			SkuUomsResponse response = (SkuUomsResponse) httpService.get(
					ossWmsUrl + Constants.UOMS_URL + "?searchBy=uuid&searchVal=" + uuid,
					new SkuUomsResponse(), new HashMap<>());

			if (Boolean.FALSE.equals(response.getIsSuccess()) || Utilities.isBlank(response.getData())) {
				return null;
			}

			uom = response.getData().get(0);
		} else {
			uom = uomMap.get(uuid);
		}
		return uom;
	}

	public VariantsResponse getVariants() {
		return (VariantsResponse) httpService.get(
				ossWmsUrl + Constants.VARIANTS_URL, new VariantsResponse(), new HashMap<>());
	}

	public Map<String, VariantDto> getVariantMap(boolean reloadCache) {
		Map<String, VariantDto> variantMap = (Map<String, VariantDto>) redisService.getValue(Constants.REDIS_KEY_VARIANT);
		if (variantMap == null || reloadCache) {
			logger.info("Fetching variants data from OSS");
			variantMap = new HashMap<>();
			List<VariantDto> skuVariantResponse = getVariants().getData();
			for (VariantDto dto : skuVariantResponse) {
				variantMap.put(dto.getId(), dto);
			}
			redisService.setValue(Constants.REDIS_KEY_VARIANT, variantMap,
					Long.parseLong(invConfig.getConfigMap().get(Constants.REDIS_DEFAULT_TIMEOUT)), TimeUnit.MINUTES);
		}
		return variantMap;
	}

	public VariantDto getVariant(String uuid) {
		Map<String, VariantDto> variantMap = getVariantMap(false);

		VariantDto variant;
		if (variantMap == null || variantMap.get(uuid) == null) {
			logger.info("Getting variant from OSS for uuid : {}", uuid);
			VariantResponse response = (VariantResponse) httpService.get(
					ossWmsUrl + Constants.VARIANTS_URL + "/" + uuid,
					new VariantResponse(), new HashMap<>());

			if (Boolean.FALSE.equals(response.getIsSuccess())) {
				return null;
			}

			variant = response.getData();
		} else {
			variant = variantMap.get(uuid);
		}
		return variant;
	}

	public CategoriesResponse getCategories() {
		return (CategoriesResponse) httpService.get(
				ossWmsUrl + Constants.CATEGORIES_URL, new CategoriesResponse(), new HashMap<>());
	}

	public Map<String, CategoryDto> getCategoryMap(boolean reloadCache) {
		Map<String, CategoryDto> categoryMap = (Map<String, CategoryDto>) redisService.getValue(Constants.REDIS_KEY_CATEGORY);
		if (categoryMap == null || reloadCache) {
			logger.info("Fetching categories data from OSS");
			categoryMap = new HashMap<>();
			List<CategoryDto> skuCategoryResponse = getCategories().getData();
			for (CategoryDto dto : skuCategoryResponse) {
				categoryMap.put(dto.getId(), dto);
			}
			redisService.setValue(Constants.REDIS_KEY_CATEGORY, categoryMap,
					Long.parseLong(invConfig.getConfigMap().get(Constants.REDIS_DEFAULT_TIMEOUT)), TimeUnit.MINUTES);
		}
		return categoryMap;
	}

	public List<CategoryDto> getCategoryList() {
		Map<String, CategoryDto> categoryMap = getCategoryMap(false);

		List<CategoryDto> categories = new ArrayList<>();
		for(CategoryDto cat : categoryMap.values()) {
			var categoryDto = new CategoryDto();
			categoryDto.setId(cat.getId());
			categoryDto.setName(cat.getName());

			categories.add(categoryDto);
		}
		return categories;
	}

	public CategoryDto getCategory(String uuid) {
		Map<String, CategoryDto> categoryMap = getCategoryMap(false);

		CategoryDto category;
		if (categoryMap == null || categoryMap.get(uuid) == null) {
			logger.info("Getting category from OSS for uuid : {}", uuid);
			CategoryResponse response = (CategoryResponse) httpService.get(
					ossWmsUrl + Constants.CATEGORIES_URL + "/" + uuid,
					new CategoryResponse(), new HashMap<>());

			if (Boolean.FALSE.equals(response.getIsSuccess())) {
				return null;
			}

			category = response.getData();
		} else {
			category = categoryMap.get(uuid);
		}
		return category;
	}

	public String getCategoryFromVariantId(String variantId) {
		String category = null;
		try {
			var variantDto = this.getVariant(variantId);
			if (variantDto != null) {
				var categoryDto = this.getCategory(variantDto.getCategoryId());
				if (categoryDto != null) {
					category = categoryDto.getName();
				}
			}
		} catch (Exception e) {
			logger.error("Failed to get SKU variant and category.", e);
		}

		return category;
	}

	public List<SkuSummariesDto> searchManySkuid(List<String> listSkuid,Long areaId){
		List<SkuSummariesDto> listSku = (List<SkuSummariesDto>)redisService.getValue(Constants.REDIS_KEY_SKU_AREA+"_"+areaId.toString());
		if(listSku == null || (listSkuid.size() != listSku.size())) {
			listSku = new ArrayList<>();
			for (String sku : listSkuid) {
				SkuByIdResponse skuResponse = this.getSkuForId(sku);
				SkuSummariesDto skuDto = skuResponse.getSkuData();
				listSku.add(skuDto);
			}
			redisService.setValue(Constants.REDIS_KEY_SKU_AREA + "_" + areaId.toString(), listSku,
					Long.parseLong(invConfig.getConfigMap().get(Constants.REDIS_DEFAULT_TIMEOUT)) / 2, TimeUnit.MINUTES);
		}
		return listSku;
	}
}
