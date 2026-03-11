package com.finnomo.mw.util;

import java.lang.reflect.InvocationTargetException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient.Builder;
import org.springframework.web.util.DefaultUriBuilderFactory;
import org.springframework.web.util.UriBuilder;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.ManualWpsSubmitReqDTO;
import com.finnomo.mw.dto.OrgCC;
import com.finnomo.mw.dto.QrCoreDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SaveCistDTO;
import com.finnomo.mw.dto.SearchUserTicketDTO;
import com.finnomo.mw.dto.TicketDTO;
import com.finnomo.mw.dto.UpdateAndSaveCCDTO;
import com.finnomo.mw.dto.UpdateAssignedTicketList;
import com.finnomo.mw.dto.VelocityDTO;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.MWBaseUrlType;
import com.finnomo.mw.exception.BaseException;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.exception.WebClientException;
import com.finnomo.mw.repo.BulkUpdateTicketDTO;
import com.netflix.hystrix.contrib.javanica.annotation.DefaultProperties;
import com.netflix.hystrix.contrib.javanica.annotation.HystrixCommand;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@DefaultProperties
@Service
@Slf4j
public class WebClientUtility {

    @Autowired
    private Builder webClientBuilder;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${core.profile.url}")
    private String coreProfileBaseUrl;

    @Value("${core.common.url}")
    private String coreCommonBaseUrl;

    @Value("${core.onboard.url}")
    private String coreOnboardBaseUrl;

    @Value("${core.velocity.url}")
    private String coreVelocityBaseUrl;

    @Value("${core.ticket.url}")
    private String coreTicketBaseUrl;
    @Value("${auth.base.url}")
    private String authBaseUrl;
    @Value("${core.ticket.url}")
    private String ticketingSystemUrl;
    @Value("${mw.wps.base.url}")
    private String mwWpsBaseUrl;
    @Value("${registration.url}")
    private String mwRegBaseUrl;

    @Value("${core.report.download.url}")
    private String coreReportBaseUrl;

    @Autowired
    private ResponseDTOBuilder responseDTOBuilder;

    public static final String PAGE = "page";
    public static final String SIZE = "size";
    public static final String SORT = "sort";
    public static final String ASC = "asc";
    public static final String DESC = "desc";

    @HystrixCommand(fallbackMethod = "coreServiceFallback")
    public ResponseDTO getDataFromCoreWithCriteria(String url, List<SearchCriteria> criteria,
            Map<String, Object> params) {

        URI uri = buildCoreUrl(url, params);
        log.info("getDataFromCoreWithCriteria(), uri: {}", uri);
        ResponseDTO responseDTO = webClientBuilder.build().post().uri(uri).bodyValue(criteria).retrieve()
                .bodyToMono(ResponseDTO.class).block();
        checkCoreException(responseDTO);
        return responseDTO;

    }

    @HystrixCommand(fallbackMethod = "coreServiceFallback")
    public ResponseDTO saveCore(String url, Object data) {

        URI uri = new DefaultUriBuilderFactory(coreOnboardBaseUrl).builder().path(url).build();
        log.info("saveCore()  , uri: {}", uri);

        ResponseDTO responseDTO = webClientBuilder.build().post().uri(uri).bodyValue(data).retrieve()
                .bodyToMono(ResponseDTO.class).block();
        checkCoreException(responseDTO);
        return responseDTO;

    }

    @HystrixCommand(fallbackMethod = "coreServiceFallback")
    @SuppressWarnings("unchecked")
    public <T> T saveCore(String url, Object data, Class<T> elementClass) {
        try {
            URI uri = new DefaultUriBuilderFactory(coreOnboardBaseUrl).builder().path(url).build();
            log.info("saveCore(), uri: {}", uri);

            ResponseDTO responseDTO = webClientBuilder.build().post().uri(uri).bodyValue(data).retrieve()
                    .bodyToMono(ResponseDTO.class).block();
            checkCoreException(responseDTO);

            if (responseDTO == null) {
                throw new BaseException("CORE SERVICE is not working, uri: " + uri);
            }

            Map<String, Object> map = (Map<String, Object>) responseDTO.getData();
            return getAnInstance(map, elementClass);
        } catch (Exception e) {
            log.info("Exception caught in saveCore, exception: {}", e.getMessage());
            throw new BaseException(e.getMessage());
        }
    }

    @HystrixCommand(fallbackMethod = "coreServiceFallback")
    public ResponseDTO updateCore(String url, Map<String, Object> map) {

        URI uri = buildCoreUrl(url, null);
        log.info("updateCore(), uri: {}", uri);

        ResponseDTO responseDTO = webClientBuilder.build().patch().uri(uri).bodyValue(map).retrieve()
                .bodyToMono(ResponseDTO.class).block();
        checkCoreException(responseDTO);
        return responseDTO;

    }

    @HystrixCommand(fallbackMethod = "coreServiceFallback")
    @SuppressWarnings("unchecked")
    public <T> T updateCore(String url, Map<String, Object> updateParams, Class<T> elementClass) {
        try {
            URI uri = buildCoreUrl(url, null);
            log.info("updateCore(), uri: {}", uri);

            ResponseDTO responseDTO = webClientBuilder.build().patch().uri(uri).bodyValue(updateParams).retrieve()
                    .bodyToMono(ResponseDTO.class).block();
            checkCoreException(responseDTO);
            if (responseDTO == null) {
                throw new BaseException("CORE SERVICE is not working, uri: " + uri);
            }
            if (responseDTO.getStatusCode() != ResponseCodeConstant.UPDATE_SUCCESS_CODE
                    || responseDTO.getData() == null) {
                return null;
            }

            Map<String, Object> map = (Map<String, Object>) responseDTO.getData();
            return getAnInstance(map, elementClass);

        } catch (Exception e) {
            log.info("Exception caught in updateCore(), exception: {}", e.getMessage());
            throw new BaseException(e.getMessage());
        }
    }

    @HystrixCommand(fallbackMethod = "coreServiceFallback")
    public ResponseDTO deleteCore(String url) {

        URI uri = buildCoreUrl(url, null);
        log.info("deleteCore(), uri: {}", uri);

        ResponseDTO responseDTO = webClientBuilder.build().delete().uri(uri).retrieve().bodyToMono(ResponseDTO.class)
                .block();
        checkCoreException(responseDTO);
        return responseDTO;

    }

    @SuppressWarnings("rawtypes")
    private URI buildCoreUrl(String url, Map<String, Object> queryParams) {
        UriBuilder uriBuilder = new DefaultUriBuilderFactory(coreProfileBaseUrl).builder().path(url);
        if (queryParams == null) {
            return uriBuilder.build();
        }
        for (Entry<String, Object> queryParam : queryParams.entrySet()) {
            if (queryParam.getValue() instanceof Collection) {
                uriBuilder.queryParam(queryParam.getKey(), (Collection) queryParam.getValue());
            }else {
                uriBuilder.queryParam(queryParam.getKey(), queryParam.getValue());
            }
        }
        return uriBuilder.build();
    }

    @HystrixCommand(fallbackMethod = "coreServiceFallback")
    public ResponseDTO saveTicket(String url, SaveCistDTO data) {

        URI uri = new DefaultUriBuilderFactory(coreTicketBaseUrl).builder().path(url).build();

        ResponseDTO responseDTO = webClientBuilder.build().post().uri(uri).bodyValue(data).retrieve()
                .bodyToMono(ResponseDTO.class).block();
        checkCoreException(responseDTO);
        return responseDTO;

    }

    public <T> T getAnInstance(Map<String, Object> map, Class<T> elementClass)
            throws InstantiationException, IllegalAccessException, IllegalArgumentException, InvocationTargetException,
            NoSuchMethodException, SecurityException, JsonMappingException {
        T t = elementClass.getDeclaredConstructor().newInstance();
        objectMapper.updateValue(t, map);
        log.info("converting to class : {}", elementClass.getSimpleName());
        return t;
    }

    @SuppressWarnings("unchecked")
    public <T> T getFirstInstance(ResponseDTO responseDTO, Class<T> elementClass) {
        try {
            if (responseDTO.getData() == null) {
                return null;
            }
            if (responseDTO.getData() instanceof List) {
                List<Map<String, Object>> list = (List<Map<String, Object>>) responseDTO.getData();
                if (CollectionUtils.isEmpty(list)) {
                    return null;
                }
                return getAnInstance(list.get(0), elementClass);
            }
            Map<String, Object> map = (Map<String, Object>) responseDTO.getData();
            return getAnInstance(map, elementClass);
        } catch (Exception e) {
            log.info("Exception caught in getInstance(), exception: {}", e.getMessage());
            throw new BaseException(e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public <T> List<T> getInstances(ResponseDTO responseDTO, Class<T> elementClass) {
        try {
            if (responseDTO.getData() == null) {
                return Collections.emptyList();
            }
            if (responseDTO.getData() instanceof List) {
                List<Map<String, Object>> list = (List<Map<String, Object>>) responseDTO.getData();
                List<T> result = new ArrayList<>();
                for (Map<String, Object> map : list) {
                    result.add(getAnInstance(map, elementClass));
                }
                return result;
            }
        } catch (Exception e) {
            log.info("Exception caught in getInstance(), exception: {}", e.getMessage());
            throw new BaseException(e.getMessage());
        }
        log.info("CORE response is not in List");
        throw new ValidationException(ResponseCodeConstant.EXCEPTION_CODE);
    }

    public void checkCoreException(ResponseDTO responseDTO) {
        if (responseDTO != null && responseDTO.getStatusCode() != null
                && (responseDTO.getStatusCode() == ResponseCodeConstant.EXCEPTION_CODE
                || responseDTO.getStatusCode() == 500)) {
            log.info("Exception in CORE: {}", responseDTO.getMessage());
            throw new BaseException(responseDTO.getMessage());
        }
    }

    @HystrixCommand(fallbackMethod = "coreServiceFallback")
    public ResponseDTO searchTicketDetailsFromCore(String url, SearchUserTicketDTO searchUserTicketDTO) {
        try {
            URI uri = new DefaultUriBuilderFactory(coreTicketBaseUrl).builder().path(url).build();
            log.info("searchTicketDetailsFromCore(), uri: {}", uri);
            ResponseDTO responseDTO = webClientBuilder.build().post().uri(uri).bodyValue(searchUserTicketDTO).retrieve()
                    .bodyToMono(ResponseDTO.class).block();

            checkCoreException(responseDTO);
            return responseDTO;
        } catch (Exception e) {
            return null;
        }
    }

    @Async
    public void revokeToken() {
//		try {
//			HeadersConsumer headersConsumer = new HeadersConsumer();
//			webClientBuilder.build().post().uri(authBaseUrl.concat(MSConstants.REVOKE_TOKEN)).headers(headersConsumer)
//					.retrieve().bodyToMono(ResponseDTO.class).toFuture();
//
//		} catch (Exception e) {
//			log.info("Exception caught in getDataFromCoreAsList(), exception: {}", e.getMessage());
//			throw new WebClientException(e.getMessage());
//		}
    }

    @HystrixCommand(fallbackMethod = "coreServiceFallback")
    public ResponseDTO saveTicket(String url, TicketDTO data) {

        ResponseDTO responseDTO = webClientBuilder.build().post().uri(coreTicketBaseUrl.concat(url)).bodyValue(data)
                .retrieve().bodyToMono(ResponseDTO.class).block();
        checkCoreException(responseDTO);
        return responseDTO;

    }

    @HystrixCommand(fallbackMethod = "coreServiceFallback")
    @SuppressWarnings("unchecked")
    public <T> T getTicketDetails(String url, Long ticketId, Class<T> elementClass) {
        try {
            URI uri = new DefaultUriBuilderFactory(coreTicketBaseUrl).builder().path(url).build(ticketId);
            ResponseDTO responseDTO = webClientBuilder.build().get().uri(uri).retrieve().bodyToMono(ResponseDTO.class)
                    .block();
            checkCoreException(responseDTO);
            if (responseDTO == null || responseDTO.getData() == null) {
                return null;
            }
            Map<String, Object> map = (Map<String, Object>) responseDTO.getData();
            return getAnInstance(map, elementClass);

        } catch (Exception e) {
            log.info("Exception caught in getTicketDetails(), exception: {}", e.getMessage());
            throw new WebClientException(e.getMessage());
        }
    }

    @HystrixCommand(fallbackMethod = "coreServiceFallback")
    public ResponseDTO updateBulkTicketDetails(String url, BulkUpdateTicketDTO ticket) {
        try {
            URI uri = buildCoreUrl(ticketingSystemUrl, url, null);
            ResponseDTO responseDTO = webClientBuilder.build().put().uri(uri).bodyValue(ticket).retrieve()
                    .bodyToMono(ResponseDTO.class).block();
            checkCoreException(responseDTO);
            return responseDTO;

		} catch (Exception e) {
			log.info("Exception caught in updateTicketDetails(), exception: {}", e.getMessage());
			throw new WebClientException(e.getMessage());
		}
	}

	//@HystrixCommand(fallbackMethod = "coreServiceFallback")
	public ResponseDTO reassignTickets(String url, UpdateAssignedTicketList agentUpdateDto) {
		try {
			URI uri = buildCoreUrl(ticketingSystemUrl, url, null);
			ResponseDTO responseDTO = webClientBuilder.build().post().uri(uri).bodyValue(agentUpdateDto).retrieve()
					.bodyToMono(ResponseDTO.class).block();
			checkCoreException(responseDTO);
			return responseDTO;

        } catch (Exception e) {
            log.info("Exception caught in updateTicketDetails(), exception: {}", e.getMessage());
            throw new WebClientException(e.getMessage());
        }
    }

    @SuppressWarnings("rawtypes")
    private URI buildCoreUrl(String baseUrl, String url, Map<String, Object> queryParams) {
        UriBuilder uriBuilder = new DefaultUriBuilderFactory(baseUrl).builder().path(url);
        if (queryParams == null) {
            return uriBuilder.build();
        }
        for (Entry<String, Object> queryParam : queryParams.entrySet()) {
            if (queryParam.getValue() instanceof Collection) {
                uriBuilder.queryParam(queryParam.getKey(), (Collection) queryParam.getValue());
            }else {
                uriBuilder.queryParam(queryParam.getKey(), queryParam.getValue());
            }
        }
        return uriBuilder.build();
    }

    public ResponseDTO getDataFromCoreWithCriteriaWebclient(String url, List<SearchCriteria> criteria,
            Map<String, Object> params) {

        URI uri = buildCoreUrl(url, params);
        ResponseDTO responseDTO = webClientBuilder.build().post().uri(uri).bodyValue(criteria).retrieve()
                .bodyToMono(ResponseDTO.class).block();
        log.info("getDataFromCoreWithCriteria(), uri: {}", uri);
        checkCoreException(responseDTO);
        return responseDTO;
    }

    public ResponseDTO coreServiceFallback(String url, BulkUpdateTicketDTO ticket) {
        log.info(ApplicationConstants.HYSTRIX_FALLBACK_LOGGER + "criteria: {}, params: {}", url, ticket);
        return null;

    }

    public ResponseDTO coreServiceFallback(String url, List<SearchCriteria> criteria, Map<String, Object> params) {
        log.info(ApplicationConstants.HYSTRIX_FALLBACK_LOGGER + "criteria: {}, params: {}", url, criteria, params);
        return null;

    }

    public <T> T coreServiceFallback(String url, Long ticketId, Class<T> elementClass) {
        log.info(ApplicationConstants.HYSTRIX_FALLBACK_LOGGER + "ticketId : {}, element class: {}", url, ticketId, elementClass);
        return null;

    }

    public ResponseDTO coreServiceFallback(String url, Object data) {
        log.info(ApplicationConstants.HYSTRIX_FALLBACK_LOGGER + "data : {}", url, data);
        return null;

    }

    public <T> T coreServiceFallback(String url, Object data, Class<T> elementClass) {
        log.info(ApplicationConstants.HYSTRIX_FALLBACK_LOGGER + "data :{}, element class: {}", url, data, elementClass);
        return null;

    }

    public ResponseDTO coreServiceFallback(String url, Map<String, Object> map) {
        log.info(ApplicationConstants.HYSTRIX_FALLBACK_LOGGER + "map : {}", url, map);
        return null;

    }

    public <T> T coreServiceFallback(String url, Map<String, Object> updateParams, Class<T> elementClass) {
        log.info(ApplicationConstants.HYSTRIX_FALLBACK_LOGGER + "update params : {}, element class : {}", url, updateParams, elementClass);
        return null;

    }

    public ResponseDTO coreServiceFallback(String url) {
        log.info(ApplicationConstants.HYSTRIX_FALLBACK_LOGGER, url);
        return null;

    }

    public ResponseDTO coreServiceFallback(String url, SaveCistDTO data) {
        log.info(ApplicationConstants.HYSTRIX_FALLBACK_LOGGER + "data : {}", url, data);
        return null;

    }

    public ResponseDTO coreServiceFallback(String url, SearchUserTicketDTO searchTicketDto) {
        log.info(ApplicationConstants.HYSTRIX_FALLBACK_LOGGER + "search ticket dto : {}", url, searchTicketDto);
        return null;

    }

    public ResponseDTO coreServiceFallback(String url, TicketDTO ticketDTO) {
        log.info(ApplicationConstants.HYSTRIX_FALLBACK_LOGGER + "ticket dto : {}", url, ticketDTO);
        return null;

    }

    public ResponseDTO validateUser(String url, VelocityDTO velocityDTO) {

        URI uri = new DefaultUriBuilderFactory(coreVelocityBaseUrl).builder().path(url).build();
        log.info("validateUser(), uri: {}", uri);
        ResponseDTO responseDTO = webClientBuilder.build().post().uri(uri).bodyValue(velocityDTO).retrieve()
                .bodyToMono(ResponseDTO.class).block();

        checkCoreException(responseDTO);
        return responseDTO;

    }

    public ResponseDTO saveQR(String url, QrCoreDTO qrCodeObject) {

        URI uri = new DefaultUriBuilderFactory(coreProfileBaseUrl).builder().path(url).build();
        log.info("saveCore(), uri: {}", uri);

        ResponseDTO responseDTO = webClientBuilder.build().post().uri(uri).bodyValue(qrCodeObject).retrieve()
                .bodyToMono(ResponseDTO.class).block();
        checkCoreException(responseDTO);
        return responseDTO;

    }

    public ResponseDTO getDataFromCore(String url, Object data) {
        try {
            URI uri = new DefaultUriBuilderFactory(coreProfileBaseUrl).builder().path(url).build();
            log.info("viewReport(), uri: {}", uri);
            ResponseDTO responseDTO = webClientBuilder.build().post().uri(uri).bodyValue(data).retrieve()
                    .bodyToMono(ResponseDTO.class).block();
            checkCoreReportException(responseDTO);
            return responseDTO;
        } catch (Exception e) {
            log.error("Exception cought in viewReport(), exception: {}", e.getMessage());
            throw new WebClientException(e.getMessage());
        }
    }

    private void checkCoreReportException(ResponseDTO responseDTO) {
        if (responseDTO.getStatusCode() != null && responseDTO.getStatusCode() == ResponseCodeConstant.EXCEPTION_CODE) {
            log.error("Exception in CORE REPORT: {}", responseDTO.getMessage());
            throw new WebClientException(responseDTO.getMessage());
        }
    }

    public ResponseDTO callMwViaGetAPI(MWBaseUrlType urlType, String url, HttpHeaders allHeaders) {
        try {
            log.info("callMwViaGetAPI() with urlType :: {} and url :: {}", urlType, url);
            URI uri = (new DefaultUriBuilderFactory(getMWWBaseUrl(urlType)).builder().path(url)).build();
            log.info("callMwViaGetAPI() uri formed :: {}", uri);
            ResponseDTO responseDTO = webClientBuilder.build().get().uri(uri)
                    .headers(httpHeaders -> httpHeaders.addAll(allHeaders == null ? new HttpHeaders() : allHeaders))
                    .retrieve().bodyToMono(ResponseDTO.class).block();
            checkCoreException(responseDTO);
            return responseDTO;
        } catch (Exception e) {
            log.info("Exception caught in callMwViaGetAPI() with urlType :: {} and url :: {}, exception: {}", urlType,
                    url, e.getMessage());
        }
        return null;
    }

    private String getMWWBaseUrl(MWBaseUrlType urlType) {
        switch (urlType) {
            case WPS:
                return mwWpsBaseUrl;
            case ACC_REG:
                return mwRegBaseUrl;
            default:
                return null;
        }
    }

    public ResponseDTO callMwViaPostAPI(MWBaseUrlType urlType, String url, Object requestBody,
            HttpHeaders allHeaders) {
        try {
            log.info("callMwViaPostAPI() with urlType :: {}, url :: {} & requestBody :: {}", urlType, url, requestBody);
            URI uri = (new DefaultUriBuilderFactory(getMWWBaseUrl(urlType)).builder().path(url)).build();
            log.info("callMwViaPostAPI() uri formed :: {}", uri);
            ResponseDTO responseDTO = webClientBuilder.build().post().uri(uri).bodyValue(requestBody)
                    .headers(httpHeaders -> httpHeaders.addAll(allHeaders == null ? new HttpHeaders() : allHeaders))
                    .retrieve().bodyToMono(ResponseDTO.class).block();
            checkCoreException(responseDTO);
            return responseDTO;
        } catch (Exception e) {
            log.info(
                    "Exception caught in callMwViaGetAPI() with urlType :: {}, url :: {} & requestBody :: {}, exception: {}",
                    urlType, url, requestBody, e.getMessage());
            return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
        }
    }

    public HttpHeaders getHeaders(HttpServletRequest request) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.add(ApplicationConstants.REQUEST_ID, String.valueOf(Utility.getRequestId(request)));
            headers.add(ApplicationConstants.CUSTOMER_ID, String.valueOf(Utility.getCustomerId(request)));
            headers.add(ApplicationConstants.CHANNEL,
                    Utility.getChannel(request) == null ? Channel.APP.name() : Utility.getChannel(request).name());
            headers.add(ApplicationConstants.LANGUAGE_NAME, Utility.getRequestLang(request));
            return headers;
        } catch (Exception e) {
            log.info("Exception caught in getHeaders(). Exception: {}", e.getMessage());
            return null;
        }
    }

    public ResponseDTO getAgentReportData(String url, FetchDto fetchDto) {

        URI uri = new DefaultUriBuilderFactory(coreReportBaseUrl).builder().path(url).build();
        log.info("getDataFromCoreWithCriteria(), uri: {}", uri);
        ResponseDTO responseDTO = webClientBuilder.build().post().uri(uri).bodyValue(fetchDto).retrieve()
                .bodyToMono(ResponseDTO.class).block();
        checkCoreException(responseDTO);
        return responseDTO;

    }

    public List<OrgCC> getActiveCCDetails(OrgCC orgCC) {

        try {
            String uri = mwRegBaseUrl + "/v1/orgCC";
            log.info("Inside getActiveCCDetails, calling reg with url : {}", uri);
			ResponseDTO responseDTO = webClientBuilder.build().post().uri(uri).bodyValue(orgCC).retrieve()
					.bodyToMono(ResponseDTO.class).block();
            if (ResponseCodeConstant.SUCCESS_CODE != responseDTO.getStatusCode()) {
                log.info("Inside getActiveCCDetails, no active CC found.");
                return null;
            }
            List<OrgCC> orgCCList = objectMapper.convertValue(responseDTO.getData(), new TypeReference<List<OrgCC>>() {
            });
            if (CollectionUtils.isEmpty(orgCCList)) {
                log.info("Inside getActiveCCDetails, no active CC found.");
                return null;
            }
            log.info("Inside getActiveCCDetails, active CC found : {}", orgCCList);
            return orgCCList;

        } catch (Exception e) {
            log.error("Exception caught in getActiveCCDetails(), exception: {}", ExceptionUtils.getStackTrace(e));
            return null;
        }
    }

    public List<OrgCC> checkForDuplicateCC(List<String> ccNos, String userSubType) {

        try {
            String uri = mwRegBaseUrl + "/v1/checkForDuplicateCC"+"?userSubType="+userSubType;
            log.info("Inside checkForDuplicateCC, calling reg with url : {} and userSubType : {}", uri, userSubType);
            ResponseDTO responseDTO = webClientBuilder.build().post().uri(uri).bodyValue(ccNos).retrieve().bodyToMono(ResponseDTO.class).block();
            log.info("response from reg's checkForDuplicateCC : {}", responseDTO);
            if (ResponseCodeConstant.SUCCESS_CODE != responseDTO.getStatusCode()) {
                log.info("Inside checkForDuplicateCC, no duplicate CC found.");
                return null;
            }
            List<OrgCC> orgCCList = objectMapper.convertValue(responseDTO.getData(), new TypeReference<List<OrgCC>>() {
            });
            log.info("orgCCList : {}", orgCCList);
            return orgCCList;

        } catch (Exception e) {
            log.error("Exception caught in checkForDuplicateCC(), exception: {}", ExceptionUtils.getStackTrace(e));
            return null;
        }
    }

    public ResponseDTO updateAndSaveCC(List<OrgCC> orgCCListToUpdate, List<OrgCC> existingOrgCCList) {
        try {
            UpdateAndSaveCCDTO updateAndSaveCCDTO = UpdateAndSaveCCDTO.builder()
                    .existingOrgCCList(existingOrgCCList)
                    .orgCCListToUpdate(orgCCListToUpdate)
                    .build();
            String uri = mwRegBaseUrl + "/v1/updateAndSaveCC";
            log.info("Inside updateAndSaveCC, calling reg with url : {}", uri);
            ResponseDTO responseDTO = webClientBuilder.build().post().uri(uri).bodyValue(updateAndSaveCCDTO).retrieve().bodyToMono(ResponseDTO.class).block();
            log.info("responseDTO : {}", responseDTO);
            if (ResponseCodeConstant.SUCCESS_CODE != responseDTO.getStatusCode()) {
                log.info("unable to updateAndSaveCC.");
                return responseDTO;
            }
            log.info("update successfull.");
            return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);

        } catch (Exception e) {
            log.error("Exception caught in updateAndSaveCC(), exception: {}", ExceptionUtils.getStackTrace(e));
            return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
        }
    }

    @Async
    public void manualWpsSubmit(HttpServletRequest request, OrgCC orgCC) {
        Long requestId = Utility.getRequestId(request);
        try {
            ManualWpsSubmitReqDTO manualWpsSubmitReqDTO = ManualWpsSubmitReqDTO.builder().ccNo(orgCC.getCcNo()).build();
            log.info("Inside WpsUtility's manualWpsSubmit with requestId : {} and ManualWpsSubmitReqDTO : {]", requestId, manualWpsSubmitReqDTO);
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
            headers.add("Channel", "WEB");
            HttpEntity<Object> entity = new HttpEntity<>(manualWpsSubmitReqDTO, headers);
            String url = mwRegBaseUrl + APIConstants.API_VERSIONING + APIConstants.API_WEB_VERSIONING + APIConstants.MANUAL_WPS_SUBMIT;
            log.info("Hitting registration's manualWpsSubmit with url : {} and request : {}", url, entity);
            ResponseEntity<ResponseDTO> responseEntity = restTemplate.postForEntity(url, entity, ResponseDTO.class);
            log.info("response from registration's manualWpsSubmit : {}", responseEntity);
        } catch (Exception e) {
            log.error("Inside WpsUtility's manualWpsSubmit with requestId : {} . Exception occurred : {}", requestId, ExceptionUtils.getStackTrace(e));

        }

    }

    @Async
    public void checkAndUpdateM2PEntities(HttpServletRequest request, Long customerId) {
        try {
            ManualWpsSubmitReqDTO manualWpsSubmitReqDTO = ManualWpsSubmitReqDTO.builder().orgId(customerId).build();
            log.info("Inside WpsUtility's checkAndUpdateM2PEntities with ManualWpsSubmitReqDTO : {}", manualWpsSubmitReqDTO);
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
            headers.add("Channel", "WEB");
            HttpEntity<Object> entity = new HttpEntity<>(manualWpsSubmitReqDTO, headers);
            String url = mwRegBaseUrl + APIConstants.API_VERSIONING + APIConstants.UPDATE_M2P_ENTITIES;
            log.info("Hitting registration's checkAndUpdateM2PEntities with url : {} and request : {}", url, entity);
            ResponseEntity<ResponseDTO> responseEntity = restTemplate.postForEntity(url, entity, ResponseDTO.class);
            log.info("response from registration's checkAndUpdateM2PEntities : {}", responseEntity);
        } catch (Exception e) {
            log.error("Inside WpsUtility's checkAndUpdateM2PEntities, Exception occurred : {}", ExceptionUtils.getStackTrace(e));
        }

    }

	public ResponseDTO getAgentDetails(String url, String agentDetailId, String requiredRights) {
		log.info("Url: {}, agentDetailId: {}, requiredRights: {}", url, agentDetailId, requiredRights);
		try {
			URI uri = new DefaultUriBuilderFactory(coreTicketBaseUrl).builder().path(url)
					.queryParam(ApplicationConstants.AGENT_DETAIL_ID, agentDetailId)
					.queryParam(ApplicationConstants.RIGHT_NAME, requiredRights)
					.build();
			log.info("Final uri: {}", uri);
			ResponseDTO responseDTO = webClientBuilder.build().get().uri(uri).retrieve().bodyToMono(ResponseDTO.class)
					.block();
			checkCoreException(responseDTO);
			return responseDTO;
        } catch (Exception e) {
            log.info("Exception caught in getTicketDetails(), exception: {}", e.getMessage());
            throw new WebClientException(e.getMessage());
        }
    }

    public ResponseDTO callNotificationService(String uri) {
        ResponseDTO responseDTO = webClientBuilder.build().get().uri(uri)
                .retrieve().bodyToMono(ResponseDTO.class).block();
        checkCoreException(responseDTO);
        return responseDTO;
    }

}
