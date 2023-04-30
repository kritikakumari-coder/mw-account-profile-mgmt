package com.finnomo.mw.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access= AccessLevel.PRIVATE)
public class SwaggerConstants {
	public static final String SAVE_ADDRESS_OPEN_API = "Save AddressDTO in DB";
	public static final String SAVE_AGENT_OPEN_API = "Save AgentDTO in DB";
	public static final String SAVE_ORG_BANK_OPEN_API = "Save OrgBankDTO in DB";
	public static final String SAVE_ORG_COMMISSION_OPEN_API = "Save OrgCommissionDTO in DB";
	public static final String SAVE_REPORTS_OPEN_API = "Save ReportsDTO in DB";
	public static final String SAVE_REPORTS_QUERY_OPEN_API = "Save ReportsQueryDTO in DB";
	public static final String SAVE_SUB_KYC_OPEN_API = "Save SubKycDTO in DB";
	public static final String SAVE_IMAGES_OPEN_API = "Save ImagesDTO in DB";
	public static final String SAVE_WALLET_HISTORY_OPEN_API = "Save WalletHistoryDTO in DB";
	public static final String SAVE_ORG_SERVICES_CONFIG_OPEN_API = "Save OrgServicesConfigDTO in DB";
	public static final String SAVE_COUNTRY_MASTER_OPEN_API = "Save Country Master in DB";
	public static final String SAVE_COUNTRY_NATIONALITY_MAPPING_OPEN_API = "Save Country Nationality Mapping in DB";
	public static final String SAVE_COUNTRY_PAYMENT_MODE_OPEN_API = "Save Country Payment Mode in DB";
	public static final String SAVE_COUNTRY_VENDOR_MASTER_OPEN_API = "Save country vendor master in DB";
	public static final String SAVE_CUSTOMER_AUTH_OPEN_API = "Save CustomerAuthDTO in DB";
	public static final String SAVE_CUSTOMER_BANK_DETAIL_OPEN_API = "Save Customer Bank Detail in DB";
	public static final String SAVE_ORG_UTILITY_MAP_OPEN_API = "Save OrgUtilityMap in DB";
	public static final String SAVE_USER_DETAIL_OPEN_API = "Save User Detail in DB";
	public static final String SAVE_TERMINAL_DETAILS_OPEN_API = "Save Terminal Details in DB";
	public static final String SAVE_PASSWORD_HISTORY_OPEN_API = "Save PasswordHistoryDTO in DB";
	public static final String SAVE_ORGANISATION_SECTOR_OPEN_API = "Save OrganisationSectorDTO in DB";
	public static final String SAVE_ORGANISATION_DATAILS_OPEN_API = "Save OrganisationDetailsDTO in DB";
	public static final String SAVE_RFI_FIELDS_OPEN_API = "Save rfi fields in DB";
	public static final String SAVE_EMAIL_CONFIG_OPEN_API = "Save Email Configuration in DB";
	public static final String SAVE_SUCCESS_DESCRIPTION = "Saved the object successfully";
	public static final String SAVE_FAILURE_DESCRIPTION = "Some error occurred";
	public static final String FAILURE_CODE = "1800";
	public static final String SUCCESS_CODE = "2500";
	public static final String CLAIM_ANSWER_OPEN_API = "Submit answer";
	public static final String CLAIM_QUESTIONS_OPEN_API = "Produces list of question details";
	public static final String CLAIM_ACCOUNT_OPEN_API = "This API is used to claim its account in case of number changed and number lost";
	public static final String SAVE_CUSTOMER_KYC_OPEN_API = "Save CustomekycDTO in DB";
	public static final String SAVE_WALLET_OPEN_API = "Save CustomeWalletDTO in DB";
	public static final String SAVE_WALLET_SUB_TYPE_OPEN_API = "Save CustomeWalletSubTypeDTO in DB";
	public static final String SAVE_MODULE_DROP_DOWN_OPEN_API = "Save ModuleDropDownDTO in DB";
	public static final String SAVE_NOTIFICATION_MSG_MASTER_OPEN_API = "Save NotificationMessageMasterDTO in DB";
	public static final String SAVE_TEMPORARY_IMAGE_OPEN_API = "Save TemporaryImageDTO in DB";
	public static final String SAVE_CUSTOMER_PROFILE_OPEN_API = "Save CustomeProfileDTO in DB";
	public static final String SAVE_SESSION_MANAGEMENT_OPEN_API = "Save SessionManagementDTO in DB";
	public static final String SAVE_ROLE_ACCESS_OPEN_API = "Save RoleAccessMappingDTO in DB";

	public static final String MERCHANT_SIGNUP_OPEN_API = "save MerchantCoreMasterData in DB";

	public static final String DELINK_CUSTOMER_SUCCESS_DESCRIPTION = "Customer account delink successful";
	public static final String DELINK_CUSTOMER_FAILURE_DESCRIPTION = "Customer account delink failure";
	
	public static final String GET_AGENT_LIST_OPEN_API = "This API is used to fetch agents";
	public static final String FETCHED_AGENT_LIST_SUCCESSFULLY = "SuccessFully Fetched  Agent!";
	public static final String FETCHED_AGENT_LIST_FAILURE = "error while Fetching All Agent By OrgCode";
	
	public static final String BULK_ACTIVATE_AGENT_SUCCESS_DESCRIPTION = "Bulk agent activation success";
	public static final String BULK_DEACTIVATE_AGENT_SUCCESS_DESCRIPTION = "Bulk agent deactivation success";
	public static final String GET_CUSTOMER_AGENT_CODE_LIST = "This API is to get Customer Agents codes";
}
