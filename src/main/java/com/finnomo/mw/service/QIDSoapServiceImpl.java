package com.finnomo.mw.service;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.axiom.om.OMAbstractFactory;
import org.apache.axiom.om.OMElement;
import org.apache.axiom.soap.SOAPFactory;
import org.apache.axis2.client.Options;
import org.apache.axis2.client.ServiceClient;
import org.apache.axis2.context.NamedValue;
import org.apache.axis2.transport.http.HTTPConstants;
import org.apache.commons.httpclient.DefaultHttpMethodRetryHandler;
import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.MultiThreadedHttpConnectionManager;
import org.apache.commons.httpclient.params.HttpConnectionManagerParams;
import org.apache.commons.httpclient.params.HttpMethodParams;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CustomerPartyConstants;
import com.finnomo.mw.dto.CustomerPartyList;
import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.model.ApiConfig;
import com.finnomo.mw.model.ServiceResponseAndDataModel;
import com.finnomo.mw.repo.ApiConfigRepository;
import com.finnomo.mw.repo.RequestResponseLoggerRepository;
import com.finnomo.mw.util.IdGeneration;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class QIDSoapServiceImpl implements QIDSoapService {

	@Autowired
	private ApiConfigRepository soapHeaderRepo;
	@Autowired
	private RequestResponseLoggerRepository mwRequestResponseRepository;

	@Override
	public ResponseEntity<Object> getQidDetails(HttpServletRequest request, String qid, ResidentIdType ridType) {

		log.info("Fetch QID Details");
		request.setAttribute(ApplicationConstants.REQUEST_ID, 123456789);
		ServiceResponseAndDataModel serviceResponseAndDataModel = null;
		ApiConfig soapHeader = soapHeaderRepo.findByType(ActionType.VERIFY_QID);
		if (soapHeader == null)
			return new ResponseEntity<>(serviceResponseAndDataModel, HttpStatus.OK);

		String deviceID = request.getHeader(ApplicationConstants.DEVICE_ID);
		String channel = request.getHeader(ApplicationConstants.CHANNEL);
		String requestIp = request.getRemoteAddr();
		Long requestId = Utility.getRequestId(request);
		String cvnId = String.valueOf(IdGeneration.getRequestId());

		if (ridType.equals(ResidentIdType.QID))
			ridType = ResidentIdType.QatarID;
		CustomerPartyList requestVO = CustomerPartyList.builder().chargingURL(soapHeader.getUrl())
				.routeKey(soapHeader.getRouteKey()).sourceSystem(soapHeader.getSourceSystem()).requestId(requestId)
				.requestIp(requestIp).requestType(ActionType.VERIFY_QID.name()).channel(channel)
				.deviceIdentifier(deviceID).conversationID(cvnId).rid(qid).ridType(ridType).build();

		//serviceResponseAndDataModel = getMoiDetails(requestVO);
		return new ResponseEntity<>(serviceResponseAndDataModel, HttpStatus.OK);

	}

	private static void setCustomerPartyRequestOptions(CustomerPartyList requestVO, ServiceClient sc) {
		int httpMaxTotConn = 20;
		int httpTimeOut = 60000;
		int httpRetryCnt = 1;
		Options opts = sc.getOptions();

		MultiThreadedHttpConnectionManager connectionManager = new MultiThreadedHttpConnectionManager();
		HttpConnectionManagerParams params = new HttpConnectionManagerParams();
		params.setMaxTotalConnections(httpMaxTotConn);
		params.setDefaultMaxConnectionsPerHost(httpMaxTotConn);
		connectionManager.setParams(params);

		org.apache.commons.httpclient.HttpClient httpClient = new HttpClient(connectionManager);
		DefaultHttpMethodRetryHandler retryhandler = new DefaultHttpMethodRetryHandler(httpRetryCnt, false);
		httpClient.getParams().setParameter(HttpMethodParams.RETRY_HANDLER, retryhandler);
		httpClient.getParams().setAuthenticationPreemptive(true);
		httpClient.getParams().setParameter(HttpMethodParams.SO_TIMEOUT, httpTimeOut);

		opts.setProperty(HTTPConstants.CACHED_HTTP_CLIENT, httpClient);
		opts.setProperty(HTTPConstants.HTTP_PROTOCOL_VERSION, HTTPConstants.HEADER_PROTOCOL_11);
		opts.getProperty(HTTPConstants.HTTP_HEADERS);

		@SuppressWarnings("unchecked")
		List<NamedValue> headers = (List<NamedValue>) opts.getProperty(HTTPConstants.HTTP_HEADERS);
		if (headers == null) {
			headers = new ArrayList<>();
		}
		String oAuthToken = requestVO.getOuthToken();
		if (!(StringUtils.isEmpty(oAuthToken))) {
			String authtoken = (CustomerPartyConstants.CHARGING_ALGO_TYPE + " " + oAuthToken);
			headers.add(new NamedValue(CustomerPartyConstants.AUTHORIZATION, authtoken));
		}

		opts.setProperty(HTTPConstants.HTTP_HEADERS, headers);

		sc.setOptions(opts);

	}

	private static void createCustomerPartyVBMSoapHeader(CustomerPartyList requestVO, ServiceClient sc) {
		SOAPFactory omFactory = OMAbstractFactory.getSOAP11Factory();

		OMElement routeNode = omFactory.createOMElement("v1:RouteInfo", null);
		OMElement routeChild = omFactory.createOMElement("v1:Route", null);
		OMElement childKeys = omFactory.createOMElement("v1:Keys", null);
		OMElement childKey = omFactory.createOMElement("v1:Key", null);
		childKey.setText(requestVO.getRouteKey());
		childKeys.addChild(childKey);
		routeChild.addChild(childKeys);
		routeNode.addChild(routeChild);
		sc.addHeader(routeNode);

		OMElement corlRoot = omFactory.createOMElement("v1:Correlation", null);
		OMElement corlChild = omFactory.createOMElement("v1:ConversationID", null);
		corlChild.setText(requestVO.getConversationID());
		corlRoot.addChild(corlChild);
		sc.addHeader(corlRoot);

		OMElement sourceRoot = omFactory.createOMElement("v1:Source", null);
		OMElement sourceChild1 = omFactory.createOMElement("v1:System", null);
		OMElement sourceChild2 = omFactory.createOMElement("v1:LanguageCode", null);
		sourceChild2.setText("EN");
		sourceChild1.setText(requestVO.getSourceSystem());
		sourceRoot.addChild(sourceChild1);
		sourceRoot.addChild(sourceChild2);
		sc.addHeader(sourceRoot);

	}

}