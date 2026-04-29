package com.finnomo.mw.util;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentActionDto;
import com.finnomo.mw.dto.EcrRegistration;
import com.finnomo.mw.dto.OrgBankUpdateDTO;
import com.finnomo.mw.dto.OrgDetailUpdateDTO;
import com.finnomo.mw.dto.OrgFunctionalityUpdateDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.LanguagesEnum;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class Utility {

	@Value("${registration.url}")
	private String registrationUrl;

	@Autowired
	private RestTemplate restTemplate;

	private Utility() {
	}

	private static ObjectMapper objectMapper = new ObjectMapper()
			.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

	public static Channel getChannel(HttpServletRequest request) {
		try {
			return Channel.getChannel(request.getHeader(ApplicationConstants.CHANNEL));
		} catch (Exception e) {
			return null;
		}
	}

	public static String getString(Object object) {
		try {
			if (object == null)
				return "";
			return objectMapper.writeValueAsString(object);
		} catch (Exception e) {
			log.error("error while getString method : {}", e.getMessage());
		}
		return null;
	}

	public static String getLanguage(HttpServletRequest request) {
		if (StringUtils.isBlank(request.getHeader(ApplicationConstants.LANGUAGE_NAME)))
			return ApplicationConstants.Language.ENGLISH;
		return request.getHeader(ApplicationConstants.LANGUAGE_NAME);
	}

	public static String getServerId() {
		try {
			String ip = InetAddress.getLocalHost().getHostAddress();
			return ip.substring(ip.lastIndexOf(".") + 1);
		} catch (Exception e) {
			return "";
		}
	}

	public static String getJsonFromObject(String requestType, Object data) {
		String jsonString = null;
		try {
			ObjectMapper objMapper = new ObjectMapper();
			jsonString = objMapper.writeValueAsString(data);
		} catch (JsonProcessingException jpe) {
			log.info("Error in parsing JSON from Object  Request Type:{}, Error :{}", requestType, jpe.getMessage());
		}
		return jsonString;
	}

	public static String getCustomerIdFromRequest(HttpServletRequest request) {
		try {
			return String.valueOf(request.getAttribute(ApplicationConstants.CUSTOMER_ID));
		} catch (Exception e) {
			log.error("Error while retreiving customerId from Request  attribute {}", e.getMessage());
		}
		return null;
	}

	public static UserSubType getUserSubType(HttpServletRequest request) {
		try {
			if (Channel.WEB.equals(getChannel(request)))
				return UserSubType.SELF;
			String userSubType = request.getHeader(ApplicationConstants.USER_SUB_TYPE);
			if (userSubType != null && !userSubType.isEmpty())
				return UserSubType.valueOf(userSubType);

			return UserSubType.SELF;
		} catch (Exception e) {
			log.info("Errors while processing getUserSubType : {}", e.getMessage());
			return null;
		}
	}

	public static UserType getUserType(HttpServletRequest request) {
		try {
			if (Channel.WEB.equals(getChannel(request)))
				return UserType.CUSTOMER;
			String userType = request.getHeader(ApplicationConstants.USER_TYPE);
			if (userType != null && !userType.isEmpty())
				return UserType.valueOf(userType);

			return UserType.CUSTOMER;
		} catch (Exception e) {
			log.info("Errors while processing getUserType : {}", e.getMessage());
			return null;
		}
	}

	public static String fetchUserName(HttpServletRequest request) {
		String username = "";
		try {
			if (request.getAttribute(ApplicationConstants.USERNAME) != null) {
				username = String.valueOf(request.getAttribute(ApplicationConstants.USERNAME));
			}
			if (StringUtils.isEmpty(username)) {
				username = request.getHeader(ApplicationConstants.USERNAME);
			}
		} catch (Exception e) {
			log.error("Error while retreiving username from Request  attribute {}", e.getMessage());
		}
		return username;
	}

	public static void setUserType(HttpServletRequest request, UserType userType) {
		request.setAttribute(ApplicationConstants.USER_TYPE, userType);
	}

	public static Long getCustomerId(HttpServletRequest request) {

		if (request.getAttribute(ApplicationConstants.CUSTOMER_ID) == null) {
			String customerId = request.getHeader(ApplicationConstants.CUSTOMER_ID);
			if (StringUtils.isNotEmpty(customerId) && !" ".equals(customerId))
				return Long.valueOf(customerId);
			return null;
		}

		return (Long) request.getAttribute(ApplicationConstants.CUSTOMER_ID);
	}

	public static void setCustomerId(HttpServletRequest request, Long customerId) {
		request.setAttribute(ApplicationConstants.CUSTOMER_ID, customerId);
	}

	public static String fetchUserNameFromCurrentReqSession() {
		String username = "";
		try {
			HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
					.getRequest();
			if (request.getAttribute(ApplicationConstants.USERNAME) != null) {
				username = String.valueOf(request.getAttribute(ApplicationConstants.USERNAME));
			}
			if (StringUtils.isEmpty(username)) {
				username = request.getHeader(ApplicationConstants.USERNAME);
			}
		} catch (Exception e) {
			log.error("Error while retreiving username from Request  attribute {}", e.getMessage());
		}
		return username;
	}

	public static Long getRequestId(HttpServletRequest request) {
		Long requestId = null;
		try {
			requestId = Optional.ofNullable(request.getAttribute(ApplicationConstants.REQUEST_ID)).map(String::valueOf)
					.map(Long::parseLong).orElse(IdGeneration.getRequestId());
		} catch (Exception e) {
			requestId = IdGeneration.getRequestId();
		}
		request.setAttribute(ApplicationConstants.REQUEST_ID, requestId);
		return requestId;
	}

	public static HttpServletRequest getRequest() {
		return ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
	}

	public static List<String> getSorting(Sort sort) {
		List<String> sorts = new ArrayList<>();
		Iterator<Order> itr = sort.iterator();
		while (itr.hasNext()) {
			Order order = itr.next();
			sorts.add(order.getProperty() + "," + order.getDirection());
		}
		return sorts;
	}

	public static String getRequestLang(HttpServletRequest request) {
		try {
			String lang = request.getHeader(ApplicationConstants.LANGUAGE_NAME);
			return StringUtils.isBlank(lang) ? LanguagesEnum.en.toString() : lang;
		} catch (Exception e) {
			log.info("Error in getRequestLang:{}", e.getMessage());
			return "en";
		}
	}

	public static Locale getLocale(String language) {
		Locale locale = null;
		try {
			locale = org.springframework.util.StringUtils.parseLocale(language);
		} catch (Exception ex) {
			log.debug("Ignoring invalid language value [" + language + "]: " + ex.getMessage());
		}
		return locale;
	}

	public static Map<String, Object> getSortParam(String columnName, Sort.Direction direction) {
		Map<String, Object> params = new HashMap<>();
		params.put(WebClientUtility.SORT, columnName + "," + direction);
		return params;
	}

	public static Map<String, Object> getPageableParams(Pageable pageable) {
		Map<String, Object> params = new HashMap<>();
		params.put(WebClientUtility.PAGE, pageable.getPageNumber());
		params.put(WebClientUtility.SIZE, pageable.getPageSize());
		params.put(WebClientUtility.SORT, Utility.getSorting(pageable.getSort()));

		return params;
	}

	public static String getDeviceId(HttpServletRequest request) {
		return request.getHeader(ApplicationConstants.DEVICE_ID);
	}

	public static String getAppVersion(HttpServletRequest request) {
		return request.getHeader(ApplicationConstants.APP_VERSION);
	}

	public static String getLocation(HttpServletRequest request) {
		return request.getHeader(ApplicationConstants.DEVICE_LOCATION);
	}

	public static String getDeviceType(HttpServletRequest request) {
		return request.getHeader(ApplicationConstants.DEVICE_TYPE);
	}

	public static byte[] getByteArrFromBase64EncodedStr(String encodedStr) {

		try {
			if (StringUtils.isBlank(encodedStr))
				return new byte[0];
			return Base64.getDecoder().decode(encodedStr);
		} catch (Exception e) {
			log.info("error converting encodedStr : {}", e);
			return new byte[0];
		}

	}

	public static String getAgentType(HttpServletRequest request) {
		try {
			return String.valueOf(request.getAttribute(ApplicationConstants.BO_AGENT_TYPE));
		} catch (Exception e) {
			log.error("Error while retreiving agentType from Request  attribute {}", e.getMessage());
		}
		return null;
	}

	public static Long getAgentId(HttpServletRequest request) {
		String agentId = null;
		try {
			agentId = (String) Optional.ofNullable(request.getAttribute(ApplicationConstants.AGENT_ID)).orElse(null);
			if (agentId == null) {
				agentId = request.getHeader(ApplicationConstants.AGENT_ID);
			}
		} catch (Exception e) {
			log.error("Error while retreiving customerId from Request  attribute {}", e.getMessage());
		}
		return agentId == null ? null : Long.valueOf(agentId);
	}

	public static boolean isAllNull(final Object... values) {
		if (values == null)
			return true;
		if (values.length == 0)
			return true;

		for (final Object val : values) {
			if (val != null) {
				return false;
			}
		}

		return true;
	}

	public static OrgBankUpdateDTO getOrgBankUpdateDTO(AgentActionDto agentActionDto) {
		return (OrgBankUpdateDTO) agentActionDto;
	}

	public static OrgDetailUpdateDTO getOrgDetailUpdateDTO(AgentActionDto agentActionDto) {
		return (OrgDetailUpdateDTO) agentActionDto;
	}

	public static OrgFunctionalityUpdateDTO getOrgFunctionalityUpdateDTO(AgentActionDto agentActionDto) {
		return (OrgFunctionalityUpdateDTO) agentActionDto;
	}

	// ticket data will be Web Encrypted by Core:
	public static String createTicketData(Object o) {
		try {
			return objectMapper.writeValueAsString(o);
		} catch (JsonProcessingException e) {
			log.info("error while converting object to String, reason: {}", e.getMessage());
		}
		return null;
	}

	public static <T> T getObjectFromTicketData(String data, Class<T> elementClass) {
		try {
			byte[] decordedData = One97PayWalletWebEncription.decrypt(data).getBytes();
			return objectMapper.readValue(decordedData, elementClass);
		} catch (IOException e) {
			log.info("error while converting String to Object, reason: {}", e.getMessage());
		}
		return null;
	}

	@SuppressWarnings("unchecked")
	public static Map<String, Object> getMapOfObject(Object data) {
		return objectMapper.convertValue(data, Map.class);
	}

	public static String generateToken(String customerId, String secretKey, int tokenValidity) {
		Map<String, Object> claims = new HashMap<>();
		return createToken(claims, customerId, secretKey, tokenValidity);
	}

	private static String createToken(Map<String, Object> claims, String subject, String secretKey, int tokenValidity) {

		return Jwts.builder().setClaims(claims).setSubject(subject).setIssuedAt(new Date(System.currentTimeMillis()))
				.setExpiration(new Date(System.currentTimeMillis() + tokenValidity * 1000 * 60))
				.signWith(SignatureAlgorithm.HS512, secretKey).compact();
	}

	public static String valueOf(Object o) {
		return o == null ? null : String.valueOf(o);
	}

	public static String getCorrelationId() {
		return UUID.randomUUID().toString().toUpperCase();
	}

	public static String getSystemHostName() {
		InetAddress ip;
		String hostname = null;
		try {
			ip = InetAddress.getLocalHost();
			hostname = ip.getHostName();
		} catch (UnknownHostException e) {
			log.error("Unable to Get HostName {}", e.getMessage());
		}
		return hostname;
	}

	public String getCorrelationIdForNextCall(String microServiceName) {
		String token = MDC.get(ApplicationConstants.CORRELATION_ID);
		if (token == null) {
			token = UUID.randomUUID().toString();
			MDC.put(ApplicationConstants.CORRELATION_ID, token);
		}
		log.info("microservice called is : {} with correlation id to pass  in next call is : {}", microServiceName,
				token);
		return token;
	}

	// password should be plain text
	public static String getEncodedPassword(HttpServletRequest request, String password) {
		if (StringUtils.isBlank(password))
			return null;
		Channel channel = getChannel(request);
		if (Channel.APP.equals(channel)) {
			return password;
		} else {
			String tempPass = One97PayWalletWebEncription.decrypt(password);
			return One97PayWalletEncription.encrypt(tempPass);
		}
	}

	public EcrRegistration fetchEcrRegistration(Long customerId) {
		try {

			String url = registrationUrl + APIConstants.ECR_REGISTRATION + "?customerId=" + customerId;
			log.info("URL: {}", url);

			ResponseEntity<ResponseDTO> fetchEcrRegistrationResponse = restTemplate.getForEntity(url,
					ResponseDTO.class);
			log.info("fetchEcrRegistrationResponse response: {}", fetchEcrRegistrationResponse);
			if (fetchEcrRegistrationResponse == null || fetchEcrRegistrationResponse.getBody() == null
					|| fetchEcrRegistrationResponse.getBody().getStatusCode() != ResponseCodeConstant.SUCCESS_CODE) {
				return null;
			}
			EcrRegistration ecrRegistration = objectMapper
					.convertValue(fetchEcrRegistrationResponse.getBody().getData(), EcrRegistration.class);
			log.info("ecrRegistration: {}", ecrRegistration);
			return ecrRegistration;

		} catch (Exception e) {
			log.error("Exception in getting ECR registration: {}", ExceptionUtils.getStackTrace(e));
			return null;
		}
	}
}
