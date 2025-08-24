package com.sayurbox.backend.util;

public class Constants {


    private Constants() {
		throw new IllegalStateException("Utility class");
	}

	public static final String WIB = "Asia/Jakarta";
	public static final String VALID_EMAIL_SUFFIX = "@sayurbox.com";
	public static final String REDIS_USER_SESSION_KEY_PREFIX = "usersession_";
	public static final String REDIS_USER_EMAIL_KEY_PREFIX = "useremail_";
	public static final String REDIS_USER_INFO_KEY_PREFIX = "userinfo_";
	public static final Long DEFAULT_SESSION_TIMEOUT_MIN = 12 * 60L;	// half day
	public static final Long ALLDAY_SESSION_TIMEOUT_MIN = 23 * 60L;
	public static final Long ANHOUR_SESSION_TIMEOUT_MIN = 60L;
	public static final Long DEFAULT_WMS_USER_TIMEOUT_MIN = 30L;
	public static final Integer DEFAULT_INV_USER_MAX_LIMIT = 100;
	public static final int COOKIE_TIMEOUT_IN_SEC = 12 * 3600;
	public static final String EMAIL_PATTERN = "^[_A-Za-z0-9-\\+]+(\\.[_A-Za-z0-9-]+)*@"
			+ "[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$";
	public static final String STOCK_GAP_TEXT = "STOCK_GAP";
	public static final String UPLOAD_TEXT = "upload";
	public static final String OPERATOR_TEXT = "operator";

	public static final String VALUE_SEPARATOR = "##";
	public static final String USER_AGENT1 = "user-agent";
	public static final String USER_AGENT2 = "User-Agent";
	public static final String SESSION_ID = "Session-Id";
	public static final String USER_EMAIL = "emailId";
	public static final String USER_ROLE = "role";
	public static final String USER_WAREHOUSE_ID = "warehouse_id";
	public static final String WMS_SESSION_ID = "sessionId";

	public static final String CODE_TRANSACTION_OUTBOUND = "outbound";
	public static final String CODE_TRANSACTION_INBOUND = "inbound";
	public static final String CODE_TRANSACTION_STOCK_TAKE = "stock_take";
	public static final String CODE_TRANSACTION_STOCK_TRANSFER = "stock_transfer";
	public static final String CODE_TRANSACTION_STOCK_MOVEMENT = "stock_movement";
	public static final String CODE_TRANSACTION_WASTE = "waste";
	public static final String CODE_TRANSACTION_REPACK = "repack";
	public static final String CODE_TRANSACTION_SYNC_ALL = "sync_all";
	public static final String CODE_TRANSACTION_MOVEMENT_SCAN = "movement_scan";


	public static final String CODE_GRADE_WASTE = "waste";
	public static final String CODE_GRADE_SEMI_WASTE = "semi_waste";

	public static final Integer WAREHOUSE_AREA_PRODUCTION_TYPE_ID = 2;
	public static final Integer WAREHOUSE_AREA_STAGING_TYPE_ID = 3;
	public static final Integer WAREHOUSE_AREA_WASTE_TYPE_ID = 5;
	public static final Integer WAREHOUSE_AREA_STORAGE_TYPE_ID = 1;

	public static final String OSS_CONTROLLER_URL = "/oss";
	public static final String INVENTORY_CONTROLLER_URL = "/inventory";
	public static final String STOCKMOVEMENT_CONTROLLER_URL = "/stockmovement";
	public static final String STOCKTAKE_CONTROLLER_URL = "/stocktake";
	public static final String STOCKTTRANSFER_CONTROLLER_URL = "/stocktransfer";
	public static final String WASTE_CONTROLLER_URL = "/waste";
	public static final String OUTBOUND_CONTROLLER_URL = "/outbound";
	public static final String REPACK_CONTROLLER_URL = "/repack";
	public static final String INBOUND_CONTROLLER_URL = "/inbound";
	public static final String STORAGECONTAINER_CONTROLLER_URL = "/container";
	public static final String STORAGEPALLET_CONTROLLER_URL = "/pallet";
	public static final String STORAGESHELF_CONTROLLER_URL = "/shelf";
	public static final String SLACK_CONTROLLER_URL = "/slack";
	public static final String ASSET_CONTROLLER_URL = "/asset";
	public static final String MOVEMENT_SCAN_CONTROLLER_URL = "/movement-scan";
	public static final String USERMANAGEMENT_CONTROLLER_URL = "/usermanagement";

	public static final String USER_SESSION_TIMEOUT = "user_session_timeout_min";
	public static final String REDIS_DEFAULT_TIMEOUT = "redis_default_timeout_min";
	public static final String REDIS_KEY_SKU = "sku_map";
	public static final String REDIS_KEY_VARIANT = "variant_map";
	public static final String REDIS_KEY_CATEGORY = "category_map";
	public static final String REDIS_KEY_PACK_SIZE = "pack_size_map";
	public static final String REDIS_KEY_UOM = "uom_map";
	public static final String REDIS_KEY_WAREHOUSE = "warehouse_map";
	public static final String REDIS_KEY_WAREHOUSE_AREA = "warehouse_area_map";
	public static final String REDIS_KEY_WMS_USER = "wmsuser_map";
	public static final String REDIS_KEY_INV_MENU = "menu_map";
	public static final String REDIS_KEY_INV_MENU_MAP = "invmenu_map";
	public static final String REDIS_KEY_INV_USER = "invuser_map";
	public static final String REDIS_KEY_INV_USER_CATEGORIES = "invusercategories_map";
	public static final String REDIS_KEY_INV_USER_ACCESS = "invuseraccess_map";
	public static final String REDIS_KEY_STORAGE_CONTAINER = "redis_storage_container" ;
	public static final String REDIS_KEY_STORAGE_PALLET = "redis_storage_pallet" ;
	public static final String REDIS_KEY_STORAGE_SHELF = "redis_storage_shelf" ;

	public static final String SYNC_SKU_URL = "/inventory/bulk";
	public static final String POSUMMARIES_URL = "/v2/po-summaries";
	public static final String OSS_OMS_CONNECTION_CHK = "/v2/farmers?limit=1";
	public static final String OSS_WMS_CONNECTION_CHK = "/v2/warehouse?limit=1";
	public static final String PO_SUMMARIES_URL = "/v2/po-summaries?warehouseId={warehouseId}&poNumber={poNumber}&status={status}&startEtaDate={startEtaDate}&endEtaDate={endEtaDate}&sortBy={sortBy}&direction={direction}";
	public static final String PO_SUMMARIES_URL_V2 = "/v2/po-summaries?poNumberList={poNumberList}";
	public static final String PO_FILTER_URL = "/v2/po-summaries/filter/{filter}";
	public static final String PO_ITEMS_URL = "/v2/po-items/parent/{id}";
	public static final String PO_GR_UPDATE = "/v2/po-items/update";
	public static final String PO_GRN_SUMMARIES_URL = "/v2/po-gr-histories?fromDate={fromDate}&toDate={toDate}";
	public static final String FARMERS_URL = "/v2/farmers";
	public static final String WAREHOUSES_URL = "/v2/warehouse?sortBy=code";
	public static final String SKU_SUMMARIES_URL_WITH_LIMIT = "/v2/sku-summaries?limit=10000";
	public static final String SKU_SUMMARIES_PAGINATED_URL = "/v2/sku-summaries?page={page}&limit={limit}";
	public static final String SKU_SUMMARIES_PAGINATED_URL_SORTBY_SKUDESC = "/v2/sku-summaries?page={page}&limit={limit}&sortBy=skuDescription";
	public static final String SKU_SUMMARIES_URL = "/v2/sku-summaries";
	public static final String SKU_SUMMARIES_URL_FILTER_DESC = "/v2/sku-summaries/filter?skuDescription={skuDescription}&limit={limit}";
	public static final String SKU_SUMMARIES_FILTER_URL = "/v2/sku-summaries/filter?skuNumber={skuNumber}";
	public static final Integer DEFAULT_SKU_LIMIT_SEARCH = 1000;
	public static final String PACK_SIZE_URL = "/v2/pack-size";
	public static final String STORAGE_TYPES_URL = "/v2/storage-types";
	public static final String LABELS_URL = "/v2/labels";
	public static final String UOMS_URL = "/v2/uoms";
	public static final String CATEGORIES_URL = "/v2/categories";
	public static final String SUBCATEGORIES_URL = "/v2/subcategories";
	public static final String VARIANTS_URL = "/v2/variants";
	public static final String SUBVARIANTS_URL = "/v2/subvariants?limit=10000";
	public static final String WMS_USER_VALIDATE_SESSION_URL = "/user/validate/session";
	public static final String WMS_USER_SIGNOUT_URL = "/user/signOut?email={email}";
	public static final String WMS_STOCK_TRANSFER = "/v2/po-summaries/transfer";
	public static final String WMS_WAREHOUSE_URL = "/v2/warehouse";

	public static final Integer CODE_INVENTORY_SUMMARIES_NOT_FOUND = 1;
	public static final Integer CODE_WEIGHT_EXCEED_INITIAL_WEIGHT = 2;
	public static final Integer CODE_WEIGHT_TOTAL_EXCEED_STOCK_TOTAL = 3;

	public static final String MESSAGE_SESSIONID_NOT_FOUND = "Session id not found in header.";
	public static final String MESSAGE_SESSIONID_EXPIRED = "Session id expired.";
	public static final String MESSAGE_SESSIONID_UNAUTHORIZED = "Unauthorized.";
	public static final String MESSAGE_WAREHOUSEID_NOTFOUND = "Warehouse uuid not found";
	public static final String MESSAGE_SESSIONID_PROVIDE = "Please provide 'sessionId' parameter.";
	public static final String MESSAGE_EMAIL_PROVIDE = "Please provide 'email' parameter.";
	public static final String MESSAGE_USER_ALREADY_LOGGED_IN = "User already logged in from another browser.";
	public static final String MESSAGE_INVALID_WAREHOUSE_CODE = "Invalid warehouse code mapped with user.";
	public static final String MESSAGE_INVENTORY_SUMMARIES_SAVED = "Inventory Summaries successfully saved.";
	public static final String MESSAGE_AREA_DESTINATION_REQUIRED = "Area destination required.";
	public static final String MESSAGE_AREA_SOURCE_REQUIRED = "Area source required.";
	public static final String MESSAGE_AREA_NOT_FOUND = "Area %s not found.";
	public static final String MESSAGE_INVENTORY_SUMMARIES_NOT_FOUND = "Inputted data doesn't match with current database.";
	public static final String MESSAGE_CODE_TRANSACTION_NOT_SUPPORTED = "Code transaction '%s' not supported.";
	public static final String MESSAGE_STOCK_TAKE_JOB_SUCCESSFULLY_DISCARDED = "Stock take job id %s successfully discarded.";
	public static final String MESSAGE_STOCK_TAKE_JOB_NOT_FOUND = "Stock take job id %s not found.";
	public static final String MESSAGE_STOCK_TAKE_JOB_ALREADY_SUBMITTED = "Stock take job id %s already submitted.";
	public static final String MESSAGE_OUTBOUND_JOB_SUCCESSFULLY_DISCARDED = "Outbound job id %s successfully discarded.";
	public static final String MESSAGE_OUTBOUND_JOB_NOT_FOUND = "Outbound job id %s not found.";
	public static final String MESSAGE_OUTBOUND_JOB_ALREADY_SUBMITTED = "Outbound job id %s already submitted.";
	public static final String MESSAGE_WASTE_JOB_SUCCESSFULLY_DISCARDED = "Waste job id %s successfully discarded.";
	public static final String MESSAGE_WASTE_JOB_NOT_FOUND = "Waste job id %s not found.";
	public static final String MESSAGE_WASTE_JOB_ALREADY_SUBMITTED = "Waste job id %s already submitted.";
	public static final String MESSAGE_REPACK_JOB_NOT_FOUND = "Repack job id %s not found.";
	public static final String MESSAGE_REPACK_JOB_ALREADY_SUBMITTED = "Repack job id %s already submitted.";
	public static final String MESSAGE_REPACK_JOB_SUCCESSFULLY_DISCARDED = "Repack job id %s successfully discarded.";
	public static final String MESSAGE_INBOUND_JOB_NOT_FOUND = "Inbound job id %s not found.";
	public static final String MESSAGE_INBOUND_JOB_ALREADY_SUBMITTED = "Inbound job id %s already submitted.";
	public static final String MESSAGE_INBOUND_JOB_SUCCESSFULLY_DISCARDED = "Inbound job id %s successfully discarded.";
	public static final String MESSAGE_INBOUND_CREATE_PO_SUCCESSFULLY = "Inbound job id %s CREATE PO successfully saved.";
	public static final String MESSAGE_STOCK_MOVEMENT_JOB_SUCCESSFULLY_DISCARDED = "Stock movement job id %s successfully discarded.";
	public static final String MESSAGE_STOCK_MOVEMENT_JOB_NOT_FOUND = "Stock movement job id %s not found.";
	public static final String MESSAGE_STOCK_MOVEMENT_JOB_ALREADY_SUBMITTED = "Stock movement job id %s already submitted.";
	public static final String MESSAGE_STOCK_TRANSFER_JOB_SUCCESSFULLY_DISCARDED = "Stock transfer job id %s successfully discarded.";
	public static final String MESSAGE_STOCK_TRANSFER_JOB_NOT_FOUND = "Stock transfer job id %s not found.";
	public static final String MESSAGE_STOCK_TRANSFER_JOB_ALREADY_SUBMITTED = "Stock transfer job id %s already submitted.";
	public static final String MESSAGE_WEIGHT_EXCEED_INITIAL_WEIGHT = "Total Inputted weight for PO Code {poCode} should not exceed initial weight {initialWeight}.";
	public static final String MESSAGE_TARGET_MOVEMENTS_SAVED = "%s target movements successfully saved.";
	public static final String MESSAGE_TARGET_REPACKS_SAVED = "%s target repacks successfully saved.";
	public static final String MESSAGE_USER_IS_NOT_REGISTERED = "User %s is not registered.";
	public static final String MESSAGE_SUBMIT_FAIL = "Submit fail";
	public static final String MESSAGE_WMS_USER_UPDATED = "Wms user updated";
	public static final String MESSAGE_EMPTY_DATA = "Empty data";


	public static final String SKU_STOCK_V1 = "/v1/inventories/stock";
	public static final String RIPENESS_LEVEL_END_POINT = "/wms/ripeness";
	public static final String CODE_DESCRIPTION_OUTBOUND = "outbound";
	public static final String CODE_DESCRIPTION_GRADE = "grade";
	public static final String CODE_DESCRIPTION_INBOUND = "inbound";
	public static final String CODE_DESCRIPTION_WASTE_REASON = "waste_reason";
	public static final String CODE_DESCRIPTION_MODULE = "module";
	public static final String CODE_DESCRIPTION_USER_ROLE = "user_role";

	public static final String S3_BUCKET_NAME_KEY = "s3_bucket";
	public static final int RETRY_COUNT = 3;
	public static final String S3_WASTE_FOLDER = "waste";
	public static final String S3_STOCKTAKE_FOLDER = "stocktake";
	public static final String REDIS_KEY_SKU_AREA = "sku_by_area";
	public static  final String SCHEDULER_MOVEMENT = "scheduler_movement";
	public static  final String SCHEDULER_ADD_OUTBOUND = "scheduler_add_outbound";
    public static final String SCHEDULER_WASTE = "scheduler_waste";
	public static final String SCHEDULER_WAREHOUSE_UUID = "warehouse_uuid_scheduler";

	public static final String CREATED_BY_SYSTEM = "SYSTEM";
	public static final String LOG_STOCK_TAKE_SUMMARIES = "Attempting to insert stock take summaries poSkuCode : {}";
	public static final String FAILED_GET_SKU_VARIANT = "Failed to get SKU variant or category.";
	public static final String FAILED_GET_SKU_PACK_SIZE = "Failed to get SKU pack size.";
	public static final String REPACK_LIST_UPDATE_SUMMARIES = "Repack listUpdate summaries : {}";
	public static final String REPACK_LIST_UPDATE = "Repack listUpdate : {}";
	public static final String INV_INVENTORY_SUMMARIES = "InvInventorySummaries : {}";
	public static final String SUMMARY_KEY = "summariesKey : {}";
	public static final String UPDATING_NON_EXISTING = "Updating non exists original stock take summariesKey : {}";
	public static final String REPACK_HISTORY = "Repack History: {}";
	public static final String ATTEMPTING_UPDATE_STOCK_TAKE_SUMMARIES = "Attempting to update existing stock take summaries poSkuCode : {}";
	public static final String EXISTING_STOKE_STAKE_SUMMARIES_FOUND = "Existing stock take summariesKey found : {}";
	public static final String EXISTING_STOKE_STAKE_SUMMARIES_NOT_FOUND = "Existing stock take summariesKey not found : {}";
	public static final String UPDATE_EXISTING_ORIGINAL_STOCK_TAKE_QTY = "Updating existing original stock take quantity : {}";
	public static final String UPDATE_EXISTING_STOCK_TAKE_QTY = "Updating existing stock take quantity : {}";
	public static final String NEW_STOCK_TAKE_SUMMARIES_FOUND = "New stock take summariesKey found : {}";
	public static final String NEW_STOCK_TAKE_SUMMARIES_NOT_FOUND = "New stock take summariesKey not found : {}";
	public static final String STOCK_TAKE_LIST_UPDATE_SUMMARIES = "Stock take listUpdate summaries: {}";
	public static final String INITIAL_WEIGHT_PO_SKU_CODE = "initialWeight for poSkuCode {} : {}";
	public static final String TOTAL_QTY_PO_SKU_CODE= "totalQty for poSkuCode {} : {}";
	public static final String STOCK_TAKE_LIST_UPDATE = "Stock take listUpdate: {}";
	public static final String INV_INVENTORY_SUMMARIES_ORI = "InvInventorySummaries ORI : {}";
	public static final String SUMMARY_KEY_ORI = "summariesKey ORI : {}";
	public static final String TOTAL_QTY_EQUAL_INITIAL_WEIGHT_FOR_STOKE_TAKE = "Total quantity equals initial weight for stock take summariesKey : {}";
	public static final String GAP_QTY_IS_FOR_STOCK_TAKE_SUMMARY_KEY = "Gap quantity is {} for stock take summariesKey : {}";
	public static final String LIST_SKU_SIZE = "list sku size: {}";
	public static final String ERROR_RESPONSE_NULL = "Error Response is Null";
	public static final String SYNC_RESULT_MESSAGE = "sync result :{}, message:{}";
	public static final String RESPONSE_STATUS = "response status :";
	public static final String SKU_DESCRIPTION = "skuDescription";
	public static final String LIMIT = "limit";
	public static final String RESPONSE_STATUS_SYNC = "response status : sync ";
	public static final Integer DEFAULT_LIMIT = 10000;
	public static final String DEFAULT_ROLE = "operator";
	public static final Integer REDIS_DEFAULT_SUBMIT_SESSION = 30;
	public static final String SUBMIT_KEY_REQUIRED = "submit key required";
	public static final String SUBMIT_KEY_EXISTS = "submit key already saved";
	public static final String SUBMIT_KEY_NOTEXISTS = "submit key expired";
	public static final String ISACTIVE = "isActive";
	public static final String ISSUBMITTED = "isSubmitted";
	public static final String STATUS = "status";
	public static final String STATUS_NEW = "new";
	public static final String STATUS_INPROGRESS = "inprogress";
	public static final String STATUS_COMPLETED = "completed";
	public static final String RESPONSES = "responses";
	public static final String NOT_ENOUGH_QTY = "not enough quantity";
	public static final String NOT_VALID_QTY = "not valid quantity";
	public static final String NOT_VALID_SKU = "not valid sku";
	public static final String NOT_VALID_AREA = "not valid area";
	public static final String NOT_VALID_WAREHOUSE = "not valid warehouse";
	public static final String NOT_VALID_PAYLOAD_REQ = "not valid payload request";

	public static final String MOVEMENT_PAYLOAD = "mevement payload";
	public static final String MOVEMENT_STOCKBALANCE = "movement stockbalance";
	public static final String STORAGE_CONDITION = "storage_condition";
	public static final String STORAGE_CONDITION_GOOD = "good";
	public static final String STORAGE_CONDITION_BAD = "bad";
	public static final String STORAGE_USAGE_STATUS = "storage_usage_status";
	public static final String STORAGE_USAGE_STATUS_FREE = "free";
	public static final String STORAGE_USAGE_STATUS_USED = "used";
	public static final String STORAGE_USAGE_STATUS_IN_TRANSIT = "in_transit";
	public static final String STORAGE_BRANDCODE = "T";
	public static final String STORAGE_BRANDTYPE = "T";
	public static final String STORAGE_TYPE_CONTAINER = "CONTAINER";
	public static final String STORAGE_TYPE_PALLET = "PALLET";
	public static final String STORAGE_TYPE_SHELF = "SHELF";
	public static final String STORAGE_PALLET_TYPE = "PALLET";
	public static final Integer ASSETS_ROWS_PER_PAGE = 20;

	public static final String LOCATION_SKU_ITEM_TYPE = "sku";
	public static final String LOCATION_CONTAINER_ITEM_TYPE = "container";
	public static final String LOCATION_PALLET_ITEM_TYPE = "pallet";
	public static final String LOCATION_SHELF_ITEM_TYPE = "shelf";

	public static final String MOVEMENT_SCAN_STATUS_BREAK = "break";

}
