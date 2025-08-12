package com.finnomo.mw.repo;


import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.TransactionConfiguration;
import com.finnomo.mw.util.WebClientUtility;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;

@Service
@Slf4j
@RequiredArgsConstructor
public class TransactionConfigurationRepository {

    @Value("${core.velocity.url}")
    private String coreVelocityUrl;

    private final WebClientUtility webClient;

    public TransactionConfiguration findFirstByCustomerID(Long customerId) {
        try {
            log.info("Checking fc_transaction_configuration for customerId: {}", customerId);

            // Build the URL for core-velocity service
            String url = coreVelocityUrl + "/v1/transaction-configuration/customer/" + customerId;

            // Make REST call to core-velocity service using RestTemplate as fallback
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));

            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<ResponseDTO> responseEntity = restTemplate.exchange(
                    url, HttpMethod.GET, entity, ResponseDTO.class);

            ResponseDTO responseDTO = responseEntity.getBody();

            if (responseDTO != null && responseDTO.getStatus() != null &&
                    ApplicationConstants.SUCCESS.equalsIgnoreCase(responseDTO.getStatus())) {
                log.info("Customer {} found in fc_transaction_configuration, skipping lock check", customerId);
                return webClient.getFirstInstance(responseDTO, TransactionConfiguration.class);
            }

            log.info("Customer {} not found in fc_transaction_configuration, proceeding with lock check", customerId);
            return null;

        } catch (Exception e) {
            log.error("Error checking fc_transaction_configuration for customerId: {}. Error: {}",
                    customerId, e.getMessage());
            log.debug("Full stack trace: ", e);
            // In case of error, proceed with normal lock check (fail-safe approach)
            return null;
        }
    }
}
