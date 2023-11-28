package com.finnomo.mw.util;


import java.util.Base64;
import java.util.Collections;
import java.util.UUID;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.AndroidPackageInfoRQDTO;
import com.finnomo.mw.dto.DynamicLinkInfo;
import com.finnomo.mw.dto.IOSBundleInfoRQDTO;
import com.finnomo.mw.dto.ShortPaymentLinkRQDTO;
import com.finnomo.mw.dto.ShortUrlDAO;
import com.finnomo.mw.enums.BankServiceName;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.model.RestServiceConfig;
import com.finnomo.mw.model.ThirdPartyRequestResponseLogger;
import com.finnomo.mw.repo.MerchantPaymentLinkRepository;
import com.finnomo.mw.repo.RestServiceConfigRepository;
import com.finnomo.mw.repo.ThirdPartyRequestResponseRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class MerchantPaymentLinkUtil {

	@Value("${merchant.firebase.key}")
	private String firebaseKey;

	@Value("${merchant.domain.uri.prefix}")
	private String uriPrefix;

	@Value("${merchant.payment.link}")
	private String paymentLink;

	@Value("${firebase.android.package.name}")
	private String packageName;

	@Value("${firebase.ios.bundle.id}")
	private String bundleId;

	@Value("${firebase.ios.appstore.id}")
	private String appStoreId;

	@Autowired
	@Qualifier(ApplicationConstants.MPL_REST_TEMPLATE)
	private RestTemplate restTemplate;

	@Autowired
	MerchantPaymentLinkRepository merchantpaymentLinkrepo;

	@Autowired
	ThirdPartyRequestResponseRepository thirdPartyLogger;


	@Autowired
	private RestServiceConfigRepository restServiceConfigRepository;

	
	public String generatePaymentLink(String paymentCode, HttpServletRequest req) {
		RestServiceConfig restConfig = null;
		Long requestId = 0L;
		Channel channel = null;
		Long customerId = 0L;
		ShortPaymentLinkRQDTO shortLink = null;
		ResponseEntity<ShortUrlDAO> response = null;
		try {
			log.info("Hitting firebase API for URL shortning");
			customerId = (Long) req.getAttribute(ApplicationConstants.CUSTOMER_ID);
			requestId = Utility.getRequestId(req);
			channel = Utility.getChannel(req);
			restConfig = restServiceConfigRepository.findByServiceName(BankServiceName.MERCHANT_PAYMENT_LINK);
			if (restConfig == null) {
				log.info(ApplicationConstants.REST_LOG_PREFIX, requestId, BankServiceName.MERCHANT_PAYMENT_LINK);
				return null;
			}
			String url = Base64.getEncoder()
					.encodeToString((restConfig.getServiceURI() + "key=" + firebaseKey).getBytes());

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
			headers.set("extUrl", url);

			DynamicLinkInfo post = new DynamicLinkInfo();
			AndroidPackageInfoRQDTO androidPackage = new AndroidPackageInfoRQDTO();
			androidPackage.setAndroidPackageName(packageName);
			IOSBundleInfoRQDTO iosPackage = new IOSBundleInfoRQDTO();

			StringBuilder originalUrl = new StringBuilder();
			originalUrl.append(paymentLink);
			originalUrl.append("s=" + paymentCode);
			iosPackage.setIosAppStoreId(appStoreId);
			iosPackage.setIosBundleId(bundleId);
			post.setDomainUriPrefix(uriPrefix);
			post.setLink(originalUrl.toString());
			post.setAndroidInfo(androidPackage);
			post.setIosInfo(iosPackage);
			shortLink = new ShortPaymentLinkRQDTO();
			shortLink.setDynamicLinkInfo(post);

			url = restServiceConfigRepository.findByServiceName(BankServiceName.GATEWAY_EXTERNAL_ROUTING_URL)
					.getServiceURI();

			logRequest(url, HttpMethod.POST, headers, shortLink);
			HttpEntity<ShortPaymentLinkRQDTO> request = new HttpEntity<>(shortLink, headers);

			response = restTemplate.exchange(url, HttpMethod.POST, request,
					new ParameterizedTypeReference<ShortUrlDAO>() {
					});
			logResponse(response);

			int statusCode = response.getStatusCodeValue();
			if (statusCode != 200) {
				log.error("Error while generating short URL");
				return null;
			}
			ShortUrlDAO firebaseResponse = response.getBody();
			if (firebaseResponse != null) {
				return firebaseResponse.getShortLink();
			}
			return null;
		} catch (Exception e) {
			log.info("API Encountered an error {}", ExceptionUtils.getStackTrace(e));
			return null;
		} finally {
			if(null != response) {
			String jsonRequest = Utility.getJsonFromObject(BankServiceName.MERCHANT_PAYMENT_LINK.toString(), shortLink);
			String jsonResponse = Utility.getJsonFromObject(BankServiceName.MERCHANT_PAYMENT_LINK.toString(),
					response.getBody());
			ThirdPartyRequestResponseLogger thirdPartyResponse = ThirdPartyRequestResponseLogger.builder()
					.apiName(BankServiceName.MERCHANT_PAYMENT_LINK.toString()).apiURL(restConfig.getServiceURI())
					.channel(channel.toString()).customerId(customerId).requestBody(jsonRequest)
					.requestDateTime(DateUtility.getCurrentTimeStamp()).corelationId(Utility.getCorrelationId())
					.responseBody(jsonResponse).requestId(requestId).responseCode(response.getStatusCode().toString())
					.build();
			thirdPartyLogger.save(thirdPartyResponse);
			log.info("Request and response saved in third party request response log table");
			}
		}
	}
	
	private static void logRequest(String url, HttpMethod method, HttpHeaders headers, Object requestBody) {
        log.info("Request URL: {}", url);
        log.info("Request Method: {}", method);
        log.info("Request Headers: {}", headers);
        log.info("Request Body: {}", requestBody);
    }

    private static void logResponse(ResponseEntity<?> responseEntity) {
        log.info("Response: {}", responseEntity.getBody());
    }
	
	public String generatePaymentCode() {
		return UUID.randomUUID().toString();
	}
}
