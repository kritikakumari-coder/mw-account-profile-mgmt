package com.finnomo.mw.constants;

/**
 *
 * @author biswa.sahoo
 *
 */
public final class APIConstants {

    private APIConstants() {
        // no-op
    }

    public static final String SIGNUP = "/signup";
    public static final String API_VERSIONING = "/v1";
    public static final String ACCOUNT = "/account";
    public static final String CLAIM_QUESTIONS = "/claim-questions";
    public static final String CLAIM_ANSWERS = "/claim-answers";
    public static final String CLAIM_ACCOUNT = "/claim";
    public static final String SEARCH = "/search";
    public static final String UPDATE = "/update";
    public static final String DELETE = "/delete";
    public static final String CUSTOMER = "/customer";
    public static final String ORGANIZATION = "/organization";
    public static final String STORE = "/store";
    public static final String PROFILE = "/profile";
    public static final String KYC = "/kyc";
    public static final String ADDRESS = "/address";
    public static final String RFI = "/rfi";
    public static final String LOCK = "/lock";
    public static final String ORG_DETAIL = "/org-detail";
    public static final String SUB_KYC = "/sub-kyc";
    public static final String SIGNATORY = "/signatory";
    public static final String BANK = "/bank";
    public static final String FUNCTIONALITY = "/functionality";

    public static final String UPDATE_MOBILE_EMAIL = "/update-mobile-email";

    public static final String PROFILE_UPDATE = "/profile-update";

    public static final String LANGUAGE = "/language";
    public static final String NOTIFICATION_ENABLED = "/notification-enabled";
    public static final String SOURCE_OF_FUNDS = "/source-of-funds";
    public static final String PROFESSION = "/profession";
    public static final String AGENT_CODE = "/agent-code";
    public static final String ADDITIONAL_NAME = "/additional-name";

    public static final String DELINK_CUSTOMER_ACCOUNT = "/delink-customer-account";
    public static final String AGENT = "/agent";
    public static final String BULK_ACTIVATE = "bulk-activate";
    public static final String BULK_DEACTIVATE = "bulk-deactivate";

    public static final String AGENT_LIST = "/agent-list";
    public static final String UPDATED_ORG_DETAILS = "/updated-org-details";
    public static final String UPDATED_ORG_BANK_DETAILS = "/updated-org-bank-details";
    public static final String BALANCE = "/balance";
    public static final String AML_RFI = "/aml-rfi";
    public static final String ACCESS_ROLES = "/access-roles";
    public static final String ORG_ACCESS_FUNC = "/org-access-func";
    public static final String FETCH = "/fetch";
    public static final String USER_SIGNUP = "/signUp";

    public static final String ORG_DETAIL_UPDATE = "/detail";
    public static final String ORG_BANK_UPDATE = "/bank";
    public static final String ORG_FUNCTIONALITY_UPDATE = "/functionality";
    public static final String ORG_KYC_EXPIRY = "/kyc-expiry";
    public static final String ORG_KYC_RESUBMIT = "/kyc-resubmit";
    public static final String GET_CUSTOMER_AGENT_CODE_LIST = "/agents";
    public static final String WALLET = "/wallet";
    public static final String AGENTS = "/agents";
    public static final String DATA = "/data";
    public static final String ADDITIONAL_FIELDS = "/additional-fields";
    public static final String ENABLE_DISABLE_BIO_DETAILS = "/biometric";

    public static final String WALLET_DETAILS = "/wallet-details";
    public static final String KYC_LIST = "/kyc-list";
    public static final String EMAIL_MOBILE = "/email-mobile";
    public static final String EMAIL = "/email";

    public static final String STORES = "/store";
    public static final String SAVE = "/save";

    public static final String TYPE = "/type";
    public static final String UPDATE_AGENT_DETAILS = "/updateAgentDetails";
    public static final String BULK_UPDATE_AGENT_DETAILS = "/updateTicketAndDeleteAgent";
    public static final String SLASH = "/";
    public static final String PATH_VARIABLE_ID = "{id}";
    public static final String ACCESS_RIGHTS = "/access-rights";

    public static final String TERMINAL = "/terminal";
    public static final String REGULATORY_REQUEST = "/regulatoryRequest/";

    public static final String LOCK_STATUS = "/lock-status";

    public static final String COMPARE = "/compare/{ticketId}";
    public static final String AGENT_ID = "/{agentId}";
    public static final String SAMPLE = "/sample";
    public static final String UPLOAD = "/upload";

    // QR Code
    public static final String QR = "/qr";
    public static final String GENERATE = "/generate";
    public static final String PARSE = "/parse";

    public static final String CUSTOMER_WALLET_TO_SYSTEM_WALLET = "/customerWalletToSystemWalletTransaction";

    public static final String CREATE_PAYMENT_LINK = "/create-payment-link";
    public static final String UPDATE_MERCHANT_PAYMENT_LINK_FAVOURITE = "/update-merchant-paymentlink-favourite";
    public static final String FETCH_PREVIOUS_LINKS = "/fetch-previous-links";
    public static final String DELETE_MERCHANT_PAYMENT_LINK = "/delete-merchant-paymentlink";
    public static final String GET_MERCHANT_PAYMENT_LINK_TRANSACTION_HISTORY = "/get-merchant-paymentlink-transactionHistory";
    public static final String FETCH_PAYMENT_LINK_BY_COMMENT = "/fetch-paymentlink-by-comment";
    public static final String PAYMENT_LINK_EXPIRY = "/expire-paymentlink";
    public static final String DECODE_PAYMENT_CODE = "/decode-payment-code";

    public static final String INFO = "/info";
    public static final String FETCH_ORG_SUB_TYPES = "/orgSubTypes";

    public static final String PARSE_QRCODE_V2 = "/parseV2";
    public static final String VELOCITY = "/velocity";
    public static final String MAX_WALLET_BALANCE_LIMIT = "/max-wallet-balance-limit";
    public static final String GET_CUST_BY_AGENT = "/getCustomerByAgent";
    public static final String DOWNLOAD = "/download";
    //rekyc
    public static final String REKYC_CHECK = "/v1/reKycCheck";
    public static final String MAINTENANCE = "/maintenance";
    public static final String MANUAL_WPS_SUBMIT = "/manualWpsSubmit";
    public static final String API_WEB_VERSIONING = "/bo";
    public static final String UPDATE_M2P_ENTITIES = "/checkAndUpdateM2PEntities";

    public static final String GENERATE_R2P_PAYMENT_LINK = "/generate-r2p-payment-link";
    public static final String UPDATE_R2P_PAYMENT_LINK_STATUS = "/update-r2p-payment-link-status";
    public static final String TRANSACTION_CONFIGURATION_GET_BY_ID = "/transaction-configuration-get-by-id";
    public static final String TRANSACTION_CONFIGURATION_GET_BY_TYPE = "/transaction-configuration-get-by-type";
    public static final String TRANSACTION_CONFIGURATION_UPDATE_BY_TYPE = "/transaction-configuration-update-by-type";
    public static final String R2P_DECODE_PAYMENT_LINK = "/r2p-decode-payment-link";
    public static final String R2P_GET_ALL_PAYMENT_LINKS_BY_CUSTOMER_ID = "/r2p-payment-link-by-customer-id";
    public static final String R2P_GET_ALL_PAYMENT_LINKS_BY_PAYMENT_UNIQUE_CODE = "/r2p-payment-link-by-payment-unique-code";
    public static final String R2P_GET_ALL_PAYMENT_LINKS_BY_CUSTOMER_ID_FILTER = "/r2p-payment-link-by-customer-id-filter";
    public static final String R2P_EXPIRE_PAYMENT_LINK = "/r2p-expire-payment-link";
    public static final String R2P_PAYMENT_LINK_CREATION_STATUS = "/r2p-payment-link-creation-status";
	public static final String R2P_PAYMENT_LINK_BY_TRANSACTION_ID = "/r2p-payment-link-by-transaction-id";
	public static final String R2P_PAYMENT_LINK_BY_REQUEST_ID = "/r2p-payment-link-by-request-id";

	// this is in the core-payment
//	public static final String GET_TRANSACTION_BY_ID = "/transaction-by-id";


	//used to update the latest transaction status
	public static final String  UPDATE_TRANSACTION_STATUS_IN_R2P = "/r2p-update-transaction-status";


    public static final String GENERATE_R2P_PAYMENT_LINK = "/generate-r2p-payment-link";
    public static final String UPDATE_R2P_PAYMENT_LINK_STATUS = "/update-r2p-payment-link-status";
    public static final String TRANSACTION_CONFIGURATION_GET_BY_ID = "/transaction-configuration-get-by-id";
    public static final String TRANSACTION_CONFIGURATION_GET_BY_TYPE = "/transaction-configuration-get-by-type";
    public static final String TRANSACTION_CONFIGURATION_UPDATE_BY_TYPE = "/transaction-configuration-update-by-type";
    public static final String R2P_DECODE_PAYMENT_LINK = "/r2p-decode-payment-link";
    public static final String R2P_GET_ALL_PAYMENT_LINKS_BY_CUSTOMER_ID = "/r2p-payment-link-by-customer-id";
    public static final String R2P_GET_ALL_PAYMENT_LINKS_BY_PAYMENT_UNIQUE_CODE = "/r2p-payment-link-by-payment-unique-code";
    public static final String R2P_GET_ALL_PAYMENT_LINKS_BY_CUSTOMER_ID_FILTER = "/r2p-payment-link-by-customer-id-filter";
    public static final String R2P_EXPIRE_PAYMENT_LINK = "/r2p-expire-payment-link";
    public static final String R2P_PAYMENT_LINK_CREATION_STATUS = "/r2p-payment-link-creation-status";
	public static final String R2P_PAYMENT_LINK_BY_TRANSACTION_ID = "/r2p-payment-link-by-transaction-id";
	public static final String R2P_PAYMENT_LINK_BY_REQUEST_ID = "/r2p-payment-link-by-request-id";

	// this is in the core-payment
//	public static final String GET_TRANSACTION_BY_ID = "/transaction-by-id";


	//used to update the latest transaction status
	public static final String  UPDATE_TRANSACTION_STATUS_IN_R2P = "/r2p-update-transaction-status";


}
