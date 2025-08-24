package com.sayurbox.backend.service;

import com.sayurbox.backend.config.InvConfig;
import com.sayurbox.backend.dto.DropdownValueDto;
import com.sayurbox.backend.dto.InvUserDto;
import com.sayurbox.backend.dto.WarehousesDto;
import com.sayurbox.backend.dto.WmsUserDto;
import com.sayurbox.backend.persistence.dao.InvMenuAccessDao;
import com.sayurbox.backend.persistence.dao.InvMenuDao;
import com.sayurbox.backend.persistence.dao.InvUserCategoriesDao;
import com.sayurbox.backend.persistence.dao.InvUserDao;
import com.sayurbox.backend.persistence.domain.InvMenu;
import com.sayurbox.backend.persistence.domain.InvMenuAccess;
import com.sayurbox.backend.persistence.domain.InvUser;
import com.sayurbox.backend.persistence.domain.InvUserCategory;
import com.sayurbox.backend.request.InvUserRequest;
import com.sayurbox.backend.response.*;
import com.sayurbox.backend.util.Constants;
import com.sayurbox.backend.util.Utilities;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.sayurbox.backend.util.Constants.*;

@Service
public class UserService extends BaseService {
	@Autowired
	private UserSessionServiceV2 userSessionService;

	@Autowired
	private OssService ossService;

	@Autowired
	private HttpService httpService;

	@Autowired
	private InvConfig invConfig;

	@Autowired
	private InvUserDao invUserDao;

	@Autowired
	private InvUserCategoriesDao invUserCategoriesDao;

	@Autowired
	private InvMenuAccessDao invMenuAccessDao;

	@Autowired
	private InvMenuDao invMenuDao;
	@Autowired
	private InventoryService inventoryService;

	@Autowired
	private RedisService redisService;


	public ValidateUserResponse validateUserSessionWms(String sessionId) {
		Map<String, String> headerParams = new HashMap<>();
		if(Utilities.isBlank(sessionId)) {
			throw new IllegalArgumentException(MESSAGE_SESSIONID_PROVIDE);
		}
		headerParams.put(WMS_SESSION_ID, sessionId);

		return (ValidateUserResponse) httpService.get(wmsApiUrl + WMS_USER_VALIDATE_SESSION_URL,
				ValidateUserResponse.class, new HashMap<>(), headerParams);
	}

	public GenericResponse signOutUserWms(String email) {
		if(Utilities.isBlank(email)) {
			throw new IllegalArgumentException(MESSAGE_EMAIL_PROVIDE);
		}

		Map<String, Object> params = new HashMap<>();
		params.put("email", email);

		return (GenericResponse) httpService.get(wmsApiUrl + WMS_USER_SIGNOUT_URL,
				new GenericResponse(), params);
	}

	public InvUser isUserExist(String email){
		  var userMap = ossService.getCacheInvUser(false);
		  var invUser = userMap.values().stream().filter(x -> x.getEmail().equalsIgnoreCase(email)).findAny().orElse(null);
		  logger.info("user exist : {}", invUser);
		return invUser;
	}

	private List<DropdownValueDto> getListUserCategory(String email){

		if(Utilities.isBlank(email))
			return null;

		List<DropdownValueDto> listCategoriesDTO = new ArrayList<>();
			var userCategories = invUserCategoriesDao.findByUserMail(email);
			logger.info("user categories:{}",userCategories);
			if (Utilities.isNotBlank(userCategories)) {

				for (InvUserCategory categories : userCategories) {
					DropdownValueDto userCategory = new DropdownValueDto(categories.getCategoryName(),categories.getCategoryUuid());
					listCategoriesDTO.add(userCategory);
				}

			}
		return listCategoriesDTO;
	}

	private List<DropdownValueDto> getListUserAccess(Long id){

		if(Utilities.isBlank(id))
			return null;

		List<DropdownValueDto> listAccessMenuDTO = new ArrayList<>();
		var userAccess = invMenuAccessDao.findByUser(id);
		logger.info("user menu access:{}",userAccess);
		if (Utilities.isNotBlank(userAccess)) {
			var listMenucode = userAccess.stream().map(x -> x.getMenuCode()).collect(Collectors.toList());
			var menuList = inventoryService.getInvMenuListByCode(listMenucode);

			for (InvMenu userMenu : menuList) {
				DropdownValueDto userMenuAccess = new DropdownValueDto(userMenu.getMenuName(),userMenu.getMenuCode());
				listAccessMenuDTO.add(userMenuAccess);
			}
		}
		return listAccessMenuDTO;
	}

	public InvUserDto getInvUserDto(InvUser user){

		if(Utilities.isBlank(user))
			return null;

		String email = user.getEmail();
		var userMenu = this.getListUserAccess(user.getId());
		var categories = this.getListUserCategory(user.getEmail());

		InvUserDto userDto = new InvUserDto();
		userDto.setEmail(email);
		userDto.setModules(userMenu);
		userDto.setCategories(categories);
		userDto.setCreatedAt(user.getCreatedAt());
		userDto.setRole(user.getRole());
		return userDto;
	}

	public Map<String,InvUserDto> getListInvUserDto(){
		var invUserMap = ossService.getCacheInvUser(false);
		Map<String,InvUserDto> invUserMapDto = new HashMap<>();

		if(Utilities.isNotBlank(invUserMap)){
			var invUserList = invUserMap.values();
			for (InvUser user : invUserList) {
				String email = user.getEmail();
				var userMenu = this.getListUserAccess(user.getId());
				var categories = this.getListUserCategory(user.getEmail());

				InvUserDto userDto = new InvUserDto();
				userDto.setEmail(email);
				userDto.setModules(userMenu);
				userDto.setCategories(categories);
				userDto.setCreatedAt(user.getCreatedAt());
				userDto.setRole(user.getRole());

				invUserMapDto.put(email,userDto);
			}
		}
		return invUserMapDto;
	}

	public List<InvUserCategory> getUserCategories(String email){
		InvUser userInfo = invUserDao.getByEmail(email);
		return invUserCategoriesDao.findByUser(userInfo);
	}


	public PaginationResponse getUser(String email, Integer page){

		Integer limit = Constants.ASSETS_ROWS_PER_PAGE;
		 Map<String,Object> userMap = null;
		List<WmsUserDto> userList = null;

		if(page > 0)
			page -= 1;

		   if(Utilities.isNotBlank(email)){
		   	    userMap = ossService.getWmsUserSearchingPaging(email,page,limit);
			   userList = (List<WmsUserDto>) userMap.get("data");

		   }else {

		   	   userMap =  ossService.getWmsUserPaging(page,limit);  //ossService.getWmsUser(false);
			   userList = (List<WmsUserDto>) userMap.get("data");
		   }


			 if(Utilities.isNotBlank(userMap) && Utilities.isNotBlank(userList)) {
			 	 Long totaEntries = (Long)userMap.get("totalRecord");
				 var invUserMap = getListInvUserDto();

				 List<InvUserDto> listInvUserDto = new ArrayList<>();
				 if (Utilities.isNotBlank(userList)) {
					 for (WmsUserDto wmsUser : userList) {
						 String emailUser = wmsUser.getEmail().trim();
						 var user = getInvUserDto(isUserExist(emailUser));
						 String whsCode = wmsUser.getWarehouseCode().trim();
						 WarehousesDto warehouse = ossService.getWarehouseByCode(whsCode);

						 InvUserDto userDto = new InvUserDto();
						 if (Utilities.isNotBlank(user)) {
							 userDto.setRole(user.getRole());
							 userDto.setModules(user.getModules());
							 userDto.setCategories(user.getCategories());
						 } else {
							 userDto.setRole("");
							 List<DropdownValueDto> listMenuDto = new ArrayList<>();
							 userDto.setModules(listMenuDto);
							 List<DropdownValueDto> listUserCategory = new ArrayList<>();
							 userDto.setCategories(listUserCategory);
						 }
						 userDto.setEmail(emailUser);
						 userDto.setWarehouse(warehouse);
						 userDto.setIsActive(wmsUser.getIsActive());
						 listInvUserDto.add(userDto);

					 }
				 }
				 return new PaginationResponse(true, listInvUserDto, totaEntries);
			 }
			 else{
				 return new PaginationResponse(false, null, 0L);
			 }



	}

	public WmsUserResponse getUserByEmailWms(String email){
		Map<String,Object> uriVariable = new HashMap<>();
		uriVariable.put("email",email.trim());

		Map<String,String> header = new HashMap<>();
		header.put("client","inventory");

		return (WmsUserResponse) httpService.get( wmsApiUrl+ "/user?email={email}", WmsUserResponse.class,uriVariable,header);
	}

	public List<DropdownValueDto> modifyMenuAccess(InvUserRequest userRequest,Long userId,String createdBy){
		List<InvMenuAccess> accessMenu = invMenuAccessDao.findByUser(userId);
		List<DropdownValueDto> menuDtos = new ArrayList<>();
		if(Utilities.isNotBlank(accessMenu)){

			var moduleReq = userRequest.getModules();
			List<InvMenuAccess> menuAccess = new ArrayList<>();
			List<InvMenuAccess> deletedMenus = new ArrayList<>();

			for(DropdownValueDto moduleReqItem:moduleReq){
				var reqModule = moduleReqItem.getValue();
				var existModule = accessMenu.stream().filter(x -> x.getMenuCode().equalsIgnoreCase(reqModule)).findFirst().orElse(null);

				if(Utilities.isBlank(existModule)){
					InvMenuAccess menu = new InvMenuAccess();
					menu.setMenuCode(reqModule);
					menu.setUserId(userId);
					menu.setUpdatedAt(Utilities.getCurrentDateTime());
					menu.setUpdatedBy(createdBy);
					menuAccess.add(menu);
				}

			}

			for(InvMenuAccess menuItem:accessMenu){
				var menuCode = menuItem.getMenuCode();
				var deletedMenu = moduleReq.stream().filter( x -> x.getValue().equalsIgnoreCase(menuCode)).findFirst().orElse(null);

				if(Utilities.isBlank(deletedMenu)){
					deletedMenus.add(menuItem);
				}
			}

			if(Boolean.FALSE.equals(deletedMenus.isEmpty())) {
				invMenuAccessDao.deleteAll(deletedMenus);
			}

			if(Boolean.FALSE.equals(menuAccess.isEmpty())) {
				var resultMenuAccess = invMenuAccessDao.save(menuAccess);

			}

			if(Boolean.FALSE.equals(menuAccess.isEmpty()) || Boolean.FALSE.equals(deletedMenus.isEmpty()))
				accessMenu = invMenuAccessDao.findByUser(userId);

			var listMenucode = accessMenu.stream().map(InvMenuAccess::getMenuCode).collect(Collectors.toList());
			var listMenus = inventoryService.getInvMenuListByCode(listMenucode);

			for (InvMenu menu : listMenus) {
				DropdownValueDto itemMenu = new DropdownValueDto(menu.getMenuName().trim(), menu.getMenuCode().trim());
				menuDtos.add(itemMenu);
			}
		}
		return menuDtos;
	}

	public List<DropdownValueDto> modifyCategoryAccess(InvUserRequest userRequest,InvUser user,String createdBy){
		List<InvUserCategory> categories = invUserCategoriesDao.findByUser(user);
		List<DropdownValueDto> invUserCategoryDtoList = new ArrayList<>();

		if(Utilities.isNotBlank(categories)){

			var categoriesReq = userRequest.getCategories();
			List<InvUserCategory> categoriesAccess = new ArrayList<>();
			List<InvUserCategory> deletedCategories = new ArrayList<>();

			for(DropdownValueDto categoryReqItem:categoriesReq){
				var reqCategory = categoryReqItem.getValue();
				var reqCategoryName = categoryReqItem.getLabel();
				var existCategory = categories.stream().filter(x -> x.getCategoryUuid().equalsIgnoreCase(reqCategory)).findFirst().orElse(null);

				if(Utilities.isBlank(existCategory)){
					InvUserCategory category = new InvUserCategory();
					category.setCategoryUuid(reqCategory);
					category.setCategoryName(reqCategoryName);
					category.setUser(user);
					category.setUpdatedAt(Utilities.getCurrentDateTime());
					category.setUpdatedBy(createdBy);
					categoriesAccess.add(category);
				}

			}

			for(InvUserCategory item:categories){
				var categoryUuid = item.getCategoryUuid();
				var deletedCategory = categoriesReq.stream().filter( x -> x.getValue().equalsIgnoreCase(categoryUuid)).findFirst().orElse(null);

				if(Utilities.isBlank(deletedCategory)){
					deletedCategories.add(item);
				}
			}


			if(Boolean.FALSE.equals(deletedCategories.isEmpty())) {
				invUserCategoriesDao.deleteAll(deletedCategories);
			}

			if(Boolean.FALSE.equals(categoriesAccess.isEmpty())) {
				var resultUserCategories = invUserCategoriesDao.save(categoriesAccess);

			}

			if(Boolean.FALSE.equals(categoriesAccess.isEmpty()) || Boolean.FALSE.equals(deletedCategories.isEmpty())) {
				categories = invUserCategoriesDao.findByUser(user);
			}

			for (InvUserCategory userCategory : categories) {
				DropdownValueDto userCategoryDto = new DropdownValueDto(userCategory.getCategoryName(), userCategory.getCategoryUuid());
				invUserCategoryDtoList.add(userCategoryDto);
			}
		}
		return invUserCategoryDtoList;
	}

	public DataResponse saveUser(InvUserRequest userRequest, String createdBy){

		try {
			boolean result = Boolean.FALSE;
			InvUserDto userDto = null;
			var userExist = isUserExist(userRequest.getEmail());
            logger.info("is user exist:{}",userExist);
			userDto = new InvUserDto();

			if (Utilities.isNotBlank(userExist)) {

				result = true;

				// exist user
				var listMenuDto = modifyMenuAccess(userRequest, userExist.getId(), createdBy);
				var listCategoryDto = modifyCategoryAccess(userRequest, userExist, createdBy);

				userDto.setEmail(userExist.getEmail());
				userDto.setModules(listMenuDto);
				userDto.setCategories(listCategoryDto);

				// update role if changes
				if(!userExist.getRole().equalsIgnoreCase(userRequest.getRole().toString())) {
					userExist.setRole(userRequest.getRole().getValue());
					var updateUser = invUserDao.save(userExist);
					userDto.setRole(updateUser.getRole());
				}

			}
			else {
				// new user
				InvUser newUser = new InvUser();
				newUser.setEmail(userRequest.getEmail());
				newUser.setRole(Utilities.isBlank(userRequest.getRole().getValue()) ? DEFAULT_ROLE : userRequest.getRole().getValue());

				newUser.setCreatedAt(new Date());
				newUser.setCreatedBy(createdBy);

				var resultUser = invUserDao.save(newUser);


				if (Utilities.isNotBlank(resultUser)) {

					result = true;
					userDto.setEmail(resultUser.getEmail());
					userDto.setRole(resultUser.getRole());


					List<InvMenuAccess> menuAccess = new ArrayList<>();
					for (DropdownValueDto itemMenu : userRequest.getModules()) {
						InvMenuAccess menu = new InvMenuAccess();
						if (Utilities.isNotBlank(itemMenu.getValue())) {
							menu.setMenuCode(itemMenu.getValue());
							menu.setUserId(resultUser.getId());
							menuAccess.add(menu);
						}
					}

					if (menuAccess.size() > 0) {
						var resultMenuAccess = invMenuAccessDao.save(menuAccess);
						if (Utilities.isNotBlank(resultMenuAccess)) {
							var listMenucode = resultMenuAccess.stream().map(x -> x.getMenuCode()).collect(Collectors.toList());
							var listMenus = inventoryService.getInvMenuListByCode(listMenucode);
							List<DropdownValueDto> menuDtos = new ArrayList<>();
							for (InvMenu menu : listMenus) {
								DropdownValueDto itemMenu = new DropdownValueDto(menu.getMenuName(), menu.getMenuCode());
								menuDtos.add(itemMenu);
							}
							userDto.setModules(menuDtos);
						}
					}


					List<InvUserCategory> userCategories = new ArrayList<>();
					for (DropdownValueDto category : userRequest.getCategories()) {
						InvUserCategory categories = new InvUserCategory();
						if (Utilities.isNotBlank(category.getValue())) {
							categories.setUser(resultUser);
							categories.setCategoryUuid(category.getValue());
							categories.setCategoryName(category.getLabel());
							categories.setCreatedAt(new Date());
							categories.setCreatedBy(createdBy);
							userCategories.add(categories);
						}
					}

					if (userCategories.size() > 0) {
						var resultUserCategories = invUserCategoriesDao.save(userCategories);
						if (Utilities.isNotBlank(resultUserCategories)) {
							List<DropdownValueDto> invUserCategoryDtoList = new ArrayList<>();
							for (InvUserCategory userCategory : resultUserCategories) {
								DropdownValueDto userCategoryDto = new DropdownValueDto(userCategory.getCategoryName(), userCategory.getCategoryUuid());
								invUserCategoryDtoList.add(userCategoryDto);
							}
							userDto.setCategories(invUserCategoryDtoList);
						}
					}
				}

			}

			reloadCacheInvUser();
			return new DataResponse(result, userDto, null);
		}
		catch (Exception e){
			return new DataResponse(false, null, MESSAGE_SUBMIT_FAIL);
		}

	}

	public List<InvMenuAccess> getUserMenus(InvUser invUser) {
		return invMenuAccessDao.findByUser(invUser.getId());
	}

	public List<InvUserCategory> getUserCategories(InvUser invUser) {

		return invUserCategoriesDao.findByUser(invUser);
	}

	public void reloadCacheInvUser(){
		ossService.getCacheInvUser(true);
	}

}
