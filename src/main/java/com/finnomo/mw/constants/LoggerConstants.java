package com.finnomo.mw.constants;

public class LoggerConstants {

	private LoggerConstants() {

	}

	public static final String USER_DETAILS_DOES_NOT_EXIST = "Customer Id {} , Customer user details does not exist";

	public static final String PROFILE_INSTANCE = ", Profile Instance";
	public static final String AUTH_INSTANCE = ", Auth Instance : {}";
	public static final String ERROR_OCCURED = ", error occured: {}";
	public static final String ENTRY_INTO = "Entry into : ";
	public static final String EXIT_FROM = "Exit from : ";
	public static final String ERORR_FETCHING_AGENTS_BY_ORGCODE = "error while Fetching All Agent By OrgCode :{} ";
	public static final String MISMATCH_NATIONALITY_REQUEST_CUSTOMER = ", MISMATCH NATIONALITY, REQUEST:{} , CUSTOMER :{} ";
	public static final String FETCH_BALANCE_ENCOUNTERED_ERRORS = ", Fetch balance encountered errors: {}";

	public static final String WEBCLIENT_EXCEPTION = "Exception caught in saveCore(), exception: {}";
	public static final String LOG_PREFIX = "ServiceAPIName : {} , Request ID:{}, Customer ID :{} -->>";
	public static final String ERROR_CREATING_TICKET_REQUEST = ",  There was some error creating ticket request:{}";
	public static final String CREATING_CST_REQUEST_FOR_REQUEST_ID = ",  Creating cst request for requestId";
	public static final String AGENT_LEVEL_DATA = "agentLevelData:{}";
	public static final String TICKET_CLOSED = "Ticket  closed for this user : {}, data:{}";
	public static final String SAVE_SOAP_REQUEST_RESPONSE = "saveSoapRequestResponse {}";

	public static final String REQUEST_LOG_SAVED_FOR_MOBILE = ", Request log saved for mobile : {}";

	public static final String UPDATING_KYC_DATA_ENCOUNTERED_ERRORS = ", updating Kyc Data encountered errors: {}";

	public static final String GRPC_RESPONSE_STATUS = "Received status from grpc as : {}";
}
