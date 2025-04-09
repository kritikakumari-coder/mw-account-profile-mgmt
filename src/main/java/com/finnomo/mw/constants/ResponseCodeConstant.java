package com.finnomo.mw.constants;

public final class ResponseCodeConstant {

    private ResponseCodeConstant() {
    }

    public static final int INVALID_RID_CODE = 8017;
    public static final int SIGNUP_SUCCESS_CODE = 20000;
    public static final int CLAIM_SUCCESS_CODE = 28028;
    public static final int CUSTOMER_KYC_CODE = 2001;
    public static final int CUSTOMER_WALLET_CODE = 2002;
    public static final int CUSTOMER_WALLET_SUB_CODE = 2003;
    public static final int MODULE_DROP_DOWN_CODE = 2004;
    public static final int NOTIFICATION_MSG_MASTER_CODE = 2005;
    public static final int NO_ACTIVE_CUSTOMER_FOUND_CODE = 903;
    public static final int ADDRESS_CODE = 2006;
    public static final int AGENT_CODE = 2007;
    public static final int ORG_BANK_CODE = 2008;
    public static final int ORG_COMMISSION_CODE = 2009;
    public static final int REPORTS_CODE = 2010;
    public static final int REPORTS_QUERY_CODE = 2011;
    public static final int SUB_KYC_CODE = 2012;
    public static final int WALLET_HISTORY_CODE = 2013;
    public static final int IMAGES_CODE = 2014;
    public static final int ORG_SERVICES_CONFIG_CODE = 2015;
    public static final int LESS_CORRECT_ANSWERS = 1122;
    public static final int COUNTRY_MASTER_CODE = 2021;
    public static final int COUNTRY_PAYMENT_CODE = 2022;
    public static final int COUNTRY_VENDOR_CODE = 2023;
    public static final int COUNTRY_BANK_DETAILS_CODE = 2024;
    public static final int CUSTOMER_RFI_FIELDS_CODE = 2025;
    public static final int EMAIL_CONFIG_CODE = 2026;
    public static final int TERMINAL_DETAILS_CODE = 2027;
    public static final int USER_DETAILS_CODE = 2028;
    public static final int ORG_UTILITY_CODE = 2029;
    public static final int TEMP_IMAGES_CODE = 2030;
    public static final int COUNTRY_NATIONALITY_CODE = 2031;
    public static final int CUSTOMER_PROFILE_CODE = 2032;
    public static final int ROLE_ACCESS_CODE = 2033;
    public static final int SESSION_MGMT_CODE = 2034;

    public static final int ORGANISATION_DETAILS_CODE = 3000;
    public static final int PREVIOUS_PASSWORD_CODE = 3001;
    public static final int ORGANISATION_SECTOR_CODE = 3002;
    public static final int AUTH_DETAILS_CODE = 3003;
    public static final int EXCEPTION_CODE = 5000;

    public static final int UPDATE_MOBILE_EMAIL_FAILURE = 1236;
    public static final int MISSING_CUSTOMER_ID = 3035;
    public static final int FAILURE_CODE = 4007;
    public static final int INACTIVE_ACCOUNT = 4002;
    public static final int INVALID_MSISDN_CODE = 4200;
    public static final int INVALID_EMAIL_CODE = 4025;
    public static final int MOBILE_LINKED_TO_OTHER_ACCOUNT = 4034;
    public static final int EMAIL_ALREDY_EXISTS_CODE = 4006;
    public static final int INVALID_REQUEST_CODE = 4000;
    public static final int VERIFY_REQUEST_EXCEED = 9010;
    public static final int USER_ALREDY_EXISTS_CODE = 4005;
    public static final int INVALID_ORGANIZATION_CODE = 4500;
    public static final int INVALID_ADDRESS_CODE = 2045;

    public static final int NO_DATA_FOUND_CODE = 4001;

    public static final int SUCCESS_CODE = 20000;

    public static final int UNAUTHORIZED_ACCESS = 404;

    public static final int CUSTOMER_ALREADY_LOCKED = 2042;

    public static final String REQID = "reqId";

    public static final int PROFILE_ALREADY_EXISTS_DELINKED = 4111;
    public static final int MODULE_DISABLED = 1212;
    public static final int CUSTOMER_DELINK_FAILED = 4902;
    public static final String BRAND_NAME = "10";
    public static final int PENDING_CODE = 1111;
    public static final int PENDING_CUSTOMER_DELINK = 52042;

    public static final int DELINK_CODE = 9887;

    public static final int UPDATE_SUCCESS_CODE = 30000;
    public static final int KYC_NOT_REJECTED_CODE = 8009;
    public static final int KYC_NOT_APPROVED = 8008;
    public static final int RID_MISMATCH = 8005;
    public static final int REGISTRATION_EXCEPTION = 9013;
    public static final int RESUBMIT_SUCCESS_CODE = 21040;
    public static final int RJECTED_KYC_RESUBMIT_SUCCESS_CODE = 21041;
    public static final int KYC_EXTENSION_SUCCESS_CODE = 21042;

    public static final int AGENT_ID_NOT_PRESENT = 11111;
    public static final int AGENT_UPDATE_SUCCESS = 40000;
    public static final int EMPTY_USER_LIST = 4012;
    public static final int TICKET_UPDATE_FAILURE = 4011;
    public static final int AGENT_BULK_UPDATE_SUCCESS = 20500;
    public static final int NO_CUSTOMER_FOUND_CODE = 902;
    public static final int ADDRESS_NOT_FOUND = 1034;
    public static final int INVALID_ORG_SUB_ACC_TYPE = 4009;
    public static final int INVALID_AGENT_CODE = 19105;
    public static final int INVALID_AGENT_DETAILS = 8004;

    public static final int BIOMETRIC_DISABLE_SUCCESS_CODE = 20104;
    public static final int L1_L2_MISMATCH_CODE = 8003;
    public static final int REJECTION_CODE = 81460;
    public static final int INVALID_TICKET_NUMBER = 1235;
    public static final int INVALID_CRN_DATE_CODE = 4403;
    public static final int KYC_PENDING_CODE = 4027;
    public static final int KYC_ALREADY_APPROVED_CODE = 8002;
    public static final String RFI_MESSAGE = "5255";

    public static final Integer JOURNEY_CODE_INVALID = 1098;
    public static final Integer JOURNEY_CODE_NOT_ACTIVE = 1099;
    public static final int BIOMETRIC_SUCCESS_CODE = 20101;

    public static final Integer DATES_MISMATCH_CODE = 1100;
    public static final int EMAIL_ALREADY_VERIFY_CODE = 4425;
    public static final int EMAIL_UPDATE_VERIFY_LINK_SUCCESS = 20002;
    public static final int VERIFY_EMAIL_REQUEST_EXCEED = 9014;

    public static final String EXPIRING = "9999";
    public static final String EXPIRED = "9998";
    public static final String REJECTED_KYC_CANNOT_BE_RESUBMITTED_VIA_APP = "16001";
    public static final String REJECTED_KYC_CAN_BE_RESUBMITTED_VIA_APP = "16000";

    public static final String ID_IS_EXPIRED = "16003";
    public static final String ID_IS_ABOUT_EXPIRE = "16004";
    public static final String KYC_STATUS = "16005";

    public static final Integer ERROR_CREATION_AT_TICKETING_SYSTEM = 4017;

    public static final int INVALID_NATIONALITY = 8024;
    public static final int INVALID_AGENT_ID = 6420;
    public static final int INVALID_AGENT_ACCESS_RIGHTS = 6421;
    public static final int TICKET_ALREADY_PRESENT = 5749;

    public static final int PROFILE_DOES_NOT_EXIST_CODE = 4102;
    public static final int MERCHANT_UPGRADE_SUCCESS = 20022;

    public static final String RFI_MESSAGE_ORG = "5256";
    public static final String RFI_ORG_MESSAGE_TITLE = "19051";
    public static final String RFI_AGENT_MESSAGE_TITLE = "19052";

    public static final int PROVIDE_IMAGES = 1234;
    public static final int ATTACHMENT_IMAGE_DOESNT_EXISTS = 4026;
    public static final int TICKET_SUCCESS_RESPONSE = 20003;
    public static final int NO_ACTIVE_TERMINAL_FOUND_CODE = 912;
    public static final int INVALID_HEADERS = 789;

    public static final int CANNOT_DELETE_ADMIN_AGENT = 4789;
    public static final int MOBILE_NUMBER_ALREADY_REGISTERED = 1237;

    //QR Code
    public static final int KYC_NOT_EXIST_CODE = 4105;
    public static final int KYC_DISABLED_CODE = 4106;
    public static final int INCOMPLETE_PROFILE = 484;
    public static final int ALREADY_USED_QR_CODE = 1302;
    public static final int INVALID_QR_CODE = 4201;
    public static final int NO_ACTIVE_CUSTOMER_PROFILE_FOUND_CODE = 905;
    public static final int CANNOT_DELETE_AGENT = 4790;

    public static final int INVALID_KARAWA_QR_CODE = 8880;

    // CR189.1
    public static final int INVALID_GALLERY_QR_CODE = 4205;

    public static final int NUMBER_NOT_VALID = 4440;

    public static final int MIN_TXN_AMOUNT_BREACHED = 5925;
    public static final int MAX_TXN_AMOUNT_REACHED = 5525;
    public static final int INVALID_PAYMENT_LINK = 4251;
    public static final int SHAREHOLDER_LIMIT_EXCEEDED = 10000;
    public static final String REKYC_MESSAGE = "9997";
    public static final int MAX_CC_LIMIT_BREACHED = 1225;
    public static final int AGENT_DELETE_IN_PROCESS = 45001;
}
