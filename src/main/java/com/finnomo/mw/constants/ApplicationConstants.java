package com.finnomo.mw.constants;

import org.apache.commons.lang3.StringUtils;

/**
 * 
 * @author biswa.sahoo
 *
 */
public class ApplicationConstants {

	private ApplicationConstants() {
		// no-op
	}

	public static class Status {
		private Status() {
		}

		public static final String ACTIVE = "ACTIVE";
		public static final String INACTIVE = "INACTIVE";
		public static final String CLOSED = "CLOSED";
		public static final String APPROVED = "APPROVED";
		public static final String NA = "NA";
	}

	public static class Delimiters {
		private Delimiters() {
		}

		public static final String FORWARD_SLASH = "/";
		public static final String UNDERSCORE = "_";
		public static final String SEMI_COLON = ";";
		public static final String BLANK = "";
		public static final String PIPE = "|";
		public static final String COMMA = ",";
		public static final String NEW_LINE = "\n";
		public static final String EQUALS_TO = "=";
		public static final String SPACE = StringUtils.SPACE;
		public static final String DOT = ".";
		public static final String QUESTION = "?";
		public static final String AND = "&";
	}

	public static final String CUSTOMER_PROFILE_SERVICE = "customerProfileService";
	public static final String CUSTOMER_KYC_SERVICE = "customerKycService";
	public static final String CUSTOMER_WALLET_SERVICE = "customerWalletService";
	public static final String CUSTOMER_WALLET_SUB_TYPE_SERVICE = "customerWalletSubTypeService";
	public static final String MODULE_DROP_DOWN_SERVICE = "moduleDropDownService";
	public static final String NOTIFICATION_MSG_MASTER_SERVICE = "notificationMessageMasterService";
	public static final String TEMPORARY_IMAGES_SERVICE = "temporaryImagesService";
	public static final String ROLE_ACCESS_MAPPING_SERVICE = "roleAccessMappingService";
	public static final String SESSION_MGMT_SERVICE = "sessionManagementService";
	public static final String MOBILE = "mobile";
	public static final String NEW_MOBILE = "newMobile";
	public static final String IS_CLAIMED = "isClaimed";
	public static final String ADDRESS_SERVICE = "AddressService";
	public static final String AGENT_SERVICE = "AgentService";
	public static final String ORG_BANK_SERVICE = "OrgBankService";
	public static final String ORG_COMMISSION_SERVICE = "OrgCommissionService";
	public static final String REPORTS_SERVICE = "ReportsService";
	public static final String REPORTS_QUERY_SERVICE = "ReportsQueryService";
	public static final String SUB_KYC_SERVICE = "SubKycService";
	public static final String WALLET_HISTORY_SERVICE = "WalletHistoryService";
	public static final String IMAGES_SERVICE = "ImagesService";
	public static final String ORG_SERVICES_CONFIG_SERVICE = "OrgServicesConfigService";

	public static final String PREFIX_API_CREATE_LOGGER = "API to create ";
	public static final String PREFIX_API_ERROR_LOGGER = "Unable to save !!! cause :: {}";

	public static final String LOG_PREFIX = "ServiceAPIName : {} , Request ID:{}, Customer ID :{} -->>";
	public static final String ORGANISATION_DETAILS_SERVICE = "OrganisationDetailsService";
	public static final String PASSWORD_HISTORY_SERVICE = "PasswordHistoryService";

	public static final String COUNTRY_NATIONALITY_SERVICE = "countryNationalityMappingService";
	public static final String COUNTRY_MASTER_SERVICE = "countryMasterService";
	public static final String COUNTRY_PAYMENT_MODE_SERVICE = "countryPaymentModeService";
	public static final String COUNTRY_VENDOR_MASTER_SERVICE = "countryVendorMasterService";
	public static final String CUSTOMER_BANK_DETAIL_SERVICE = "customerBankDetailService";
	public static final String CUSTOMER_RFI_FIELD_SERVICE = "customerRFIFieldsService";
	public static final String EMAIL_CONFIGURATION_SERVICE = "emailConfigurationService";
	public static final String TERMINAL_DETAIL_SERVICE = "terminalDetailsService";
	public static final String USER_DETAIL_SERVICE = "userDetailService";
	public static final String ORG_UTILITY_MAP_SERVICE = "orgUtilityMapService";

	public static final String CUSTOMER_AUTH_SERVICE = "customerAuthService";
	public static final String ORG_SECTOR_SERVICE = "organisationSectorService";

	public static final String MERCHANT_SIGNUP_SERVICE = "merchantSignUpService";

	public static final String SAVE_SUCCESS_STATUS = "Succesully Saved";

	public static final String CHANNEL = "channel";
	public static final String CUSTOMER_ID = "customerId";
	public static final String USER_TYPE = "userType";
	public static final String USER_SUB_TYPE = "userSubType";
	public static final String ADDRESS_TYPE = "addressType";
	public static final String COMPLETED_LOG_PREFIX = ", completed : {}";
	public static final String NON_QATARI = "NON-QATARI";
	public static final String NULL_AS_STRING = "null";
	public static final String USERNAME = "username";
	public static final String P2P_COMMISSION_SETTLEMENT = "P2P Commission settlement";
	public static final String CICO_COMMISSION_SETTLEMENT = "CICO Commission settlement";
	public static final String GE_COMMISSION_SETTLEMENT = "GE Commission settlement";
	public static final String ADD_MONEY_COMMISSION_SETTLEMENT = "ADD MONEY Commission settlement";
	public static final String SERVICE_TYPE_REST = "REST";
	public static final String REQUEST_ID = "requestId";
	public static final int DEFAULT_PAGE_SIZE = 20;
	public static final int DEFAULT_PAGE_NUMBER = 0;
	public static final String REQUESTID_CUSTOMER_PROFILE_LOG_PREFIX = "RequestId:{} , CustomerProfile :{} ";
	public static final String EMAIL = "email";
	public static final String IS_PASSWORD_TEMPORARY = "isPasswordTemporary";
	public static final String AUTHORIZATION = "Authorization";
	public static final String APPLICATION_NAME = "appName";
	public static final String APP_VERSION = "appVersion";
	public static final String LANGUAGE_NAME = "appLanguage";
	public static final String DEVICE_ID = "deviceId";
	public static final String DEVICE_TYPE = "deviceType";
	public static final String DEVICE_LOCATION = "deviceLocation";
	public static final String ID = "id";
	public static final String BIO_ENABLE = "E";
	public static final String BIO_DISABLE = "D";

	public static final String EXCEPTION_IN_GETTING_LOCALE_FROM_LOCALE_CONTEXT_HOLDER = "Exception in getting locale from LocaleContextHolder {}";
	public static final String NOTIFICATION_WRAPPER_LOG_PREFIX = "Request Id : {} , notification wrapper :{}";
	public static final String SMS_ADDED_QUEUE_LOG_PREFIX = "RequestId:{} , SMS Code: {}, SMS Text:{}, SMS Added to Queue ";
	public static final String ENGAGEMENT_ERROR_LOG_PREFIX = "RequestId:{}, fetchEngagementText Error : {}";

	public static final Integer PASSPORT_EXPIRY_DAY_COUNT = 90;
	public static final String RESUBMIT_KYC = "RESUBMIT";
	public static final String ORGANISATION_ID = "organizationId";
	public static final String AGENT_NAME = "agentName";
	public static final String AGENT_ROLE = "agentRole";
	public static final String AGENT_LEVEL = "agentLevel";
	public static final String AGENT_ADDITIONAL_NAME = "additionalName";
	public static final String STORE_ID = "storeId";
	public static final String CREATED_BY = "createdBy";
	public static final String TOTAL_COUNT = "totalCount";
	public static final String NO_DATA_FOUND = "No Data Found";
	public static final String START_DATE = "created_on";
	public static final String APPROVED_STATUS = "SUCCESS";
	public static final String ORGANIZATION_ID = "organizationId";
	public static final String ORG_TYPE = "orgType";
	public static final String BO_AGENT_TYPE = "agentType";
	public static final String IS_ACTIVE = "isActive";
	public static final String MERCHANT_SUB_TYPE = "merchantSubType";
	public static final String ORG_SUB_TYPE = "orgSubType";
	public static final String AUTO_APPROVED = "SYSTEM APPROVED";
	public static final String AGENT_CODE = "agentCode";
	public static final String IMAGE_TEXT = "image";
	public static final String SLAB3 = "SLAB3";
	public static final String TICKET_ID = "ticketId";

	public static final String AML_DESCRIPTION_FOR_CUSTOMER_ON_BOARD = "creating customer onboarding ticket";
	public static final String AGENT_ID = "agentId";
	public static final String IS_BIOMETRIC_ENABLED = "isBiometricEnabled";
	public static final String AML_PENDING_FOR_CUSTOMER_ON_BOARD = "AML_PENDING_FOR_CUSTOMER_ON_BOARD";
	public static final String AML_TICKET_SUBJECT = "AML Tickets";
	public static final String AUTO_REJECTED = "SYSTEM REJECTED";
	public static final String SUCCESS = "SUCCESS";
	public static final String IS_ENABLED = "isEnabled";
	public static final String IS_DELETED = "isDeleted";
	public static final String LOG_PREFIX_EXCEPTION = "ServiceAPIName : {} , Request ID:{}, Customer ID :{} -->> exception occured at ";
	public static final String MODULE = "module";
	public static final String RECORD_ID = "recordId";
	public static final String AML_PENDING_FOR_ORGANIZATION_ON_BOARD = "AML_PENDING_FOR_ORGANIZATION_ON_BOARD";

	public static final String AML_DESCRIPTION_FOR_ORGANIZATION_ON_BOARD = "creating organization onboarding ticket";
	public static final String CLAIM_ACCOUNT = "claim_account";

	public static class Language {
		private Language() {
		}

		public static final String ENGLISH = "en";
		public static final String HINDI = "hi";
		public static final String ARABIC = "ar";
	}

	public static final Integer ZERO = 0;
	public static final String UPDATE_PERIOD = "updatePeriod";
	public static final String CUSTOMER_COUNT = "CUSTOMER ACCOUNT";
	public static final String NO_MC = "no_mc";
	public static final String DELINK_ACCOUNT = "delink_account";

	public static final String PARENT_CUSTOMER_ID = "parentCustomerId";
	public static final String ORG_UPDATE_BO_MODULE = "org_update_profile";
	public static final String PENDING_STATUS = "PENDING";
	public static final String L1_USER_TYPE = "MAKER";
	public static final String L2_USER_TYPE = "CHECKER";

	public static final String KYC_TICKET_ID = "kycTicketId";
	public static final String FIRST_NAME = "firstName";

	// Terminal Update
	public static final String STATUS = "status";
	public static final String TERMINAL_NAME = "terminalName";
	public static final String TERMINAL_USERNAME = "userName";
	public static final String TERMINAL_CATEGORY = "terminalCategory";
	public static final String SSM_ADDRESS = "ssmAddress";
	public static final String SSM_COORDINATES = "ssmCoordinates";
	public static final String SSM_LATITUDE = "ssmLatitude";
	public static final String SSM_LONGITUDE = "ssmLongitude";
	public static final String LAST_UPDATED_DATE = "lastUpdatedDate";
	//CR179A - terminal update
	public static final String ENABLE_REFUND = "enableRefund";
	public static final String POS_MODEL = "posModel";
	public static final String SIM_NUMBER = "simNumber";
	public static final String POS_DEVICE_ID = "posDeviceId";
	public static final String MSISDN = "msisdn";

	// CustomerAuth Update
	public static final String UPDATE_TIMESTAMP = "updateTimestamp";
	public static final String FAILED_ATTEMPT_COUNTER = "failedAttemptCounter";
	public static final String TEMP_LOCK_TIMESTAMP = "tempLockTimeStamp";
	public static final String TEMP_LOCK_COUNTER = "tempLockCounter";
	public static final String PERMANENT_LOCK_TIMESTAMP = "permanentLockTimeStamp";
	public static final String ACCOUNT_LOCK_TYPE = "accountLockType";

	public static final String TEMPORARY_LOCK_TYPE = "TEMPORARY";
	public static final String PERMANENT_LOCK_TYPE = "PERMANENT";
	public static final String PASSWORD = "password";
	public static final String ORGANIZATION_NAME = "organizationName";
	public static final String OLD_MOBILE = "oldMobile";

	public static final String LOCK_STATUS_MAPPING_LOG = "lockStatusMapping found : {}, for Request: {}";
	public static final String DELINK_ACTION_TYPE = "DELINK MOBILE WITH %s %s-%s";
	public static final String VAT_STATUS = "vatStatus";
	public static final String HYSTRIX_FALLBACK_LOGGER = "HYSTRIX fallBack method called for url: {} ";
	public static final String CREATOR_MERCHANT_CODE = "creatorMerchantCode";
	
	public static final String AGENT_CODE_LIST = "agentCodeList";
	public static final String CUSTOMER_AGENT_CODE_HEADERS = "AGENT_CODE,AGENT_CHANNEL,DISTRIBUTOR";
	public static final int NUMBER_OF_COLUMNS_CUSTOMER_AGENT = 3;
	public static final String MERCHANT_AGENT_CODE_HEADERS = "AGENT_CODE,DISTRIBUTOR,MOBILE_NUM,AGENT_CHANNEL";
	public static final int NUMBER_OF_COLUMNS_MERCHANT_AGENT = 4;
	
	public static final String GRPC_RESPONSE_STATUS = "Received status from grpc as : {}";
	public static final String CSV = "csv";
	public static final String FORWARD_SLASH = "/";
	
	public static final String INACTIVE_TEMP_LOCK = "Inactive_Templock";
	public static final String KYC_STATUS = "kycStatus";
	public static final String MPL_REST_TEMPLATE = "RestTemplate";
	public static final String REST_LOG_PREFIX = "RequestID {}, Rest service config not defined for service : {}";
	public static final String AES_CBC_PKCS5PADDING = "AES/CBC/PKCS5PADDING";
	public static final String CR_EXPIRY_RESUBMIT_MODULE = "org_resubmit_kyc";

	public static final String KARWA_QRCODE_URL_CHECK = "karwatechnologies.com";
	public static final String CORRELATION_ID = "X-CorrelationID";
	
	public static final String TRANSACTION_VELOCITY_LIMIT = "/transaction/velocity-limit";
	public static final String CONSENTED  = "CONSENTED";

	public static final String ACTIVE = "ACTIVE";
	public static final String INACTIVE = "INACTIVE";
	public static final Object DEFAULT_MAKSED_BITS = "X";
	public static final String ECR_AGENT_NAME = "ecrAgentName";
	public static final String ID_TYPE = "idType";
	public static final String ID_NUMBER = "idNumber";
	public static final String CASH_IN_POS = "cashInPOS";
	public static final String CUSTOMER_PAYMENT_POS = "customerPaymentPOS";
	public static final String DOWNLOAD_STORE = "DOWNLOAD_STORE";
	public static final String DOWNLOAD_AGENT = "DOWNLOAD_AGENT";
	public static final String DOWNLOAD_TERMINAL = "DOWNLOAD_TERMINAL";
	public static final String BLANK = "";
	public static final String AGENTS = "agents";
	public static final String MW_ACCOUNT_PROFILE_MGMT = "mw-account-profile-mgmt";
	public static final String MERCHANT_FUN_MODIDICATION_MODULE = "enable_disable_cico";
	
	public static final String TOTAL_ELEMENTS = "totalElements";
	public static final String TOTAL_PAGES = "totalPages";
	public static final String PAGE_DATA = "pageData";
	public static final String SIGNATORY_SHAREHOLDER_ADDITION = "SIGNATORY_SHAREHOLDER_ADDITION";
    public static final String ORG_CC = "/v1/orgCC/";
    public static final String AGENT_DETAIL_ID = "agentDetailId";
    public static final String RIGHT_NAME = "rightName";
    public static final String MOENGAGE_USER_TIMEZONE_OFFSET = "19800000";

	public static final String R2P_PAYMENT = "R2P_PAYMENT";
	public static final String TRANSACTION_CONFIGURATION_NOT_FOUND = "Transaction configuration not found for type: {}";
	public static final String TRANSACTION_TYPE = "transactionType";
	public static final String MOENGAGE_PII_EVENT = "MOENGAGE_PII_EVENT";


}
