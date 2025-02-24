package com.finnomo.mw.repo;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.dto.MaintenanceDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.MWBaseUrlType;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;

@Slf4j
@Component
public class CustomerWalletMaintenanceRepository {

    @Value("${mw.registration.url}")
    private String url;

    @Autowired
    private Utility utility;
    @Autowired
    private WebClientUtility webClient;

    public static final String SET_DEFAULT_WALLET = "/customer-profile-association/set-default-wallet";
    public static final String GET_PROFILE = "/customer-profile-association/get-profile";

    public ResponseDTO save(HttpServletRequest request, MaintenanceDto dto) {
        try {
            log.info("Request is initiated from CustomerWalletMaintenanceRepository.save() to {}",MWBaseUrlType.ACC_REG+
                     APIConstants.API_VERSIONING + APIConstants.MAINTENANCE + SET_DEFAULT_WALLET);
            ResponseDTO responseDTO = webClient.callMwViaPostAPI(MWBaseUrlType.ACC_REG,
                                                                 APIConstants.API_VERSIONING + APIConstants.MAINTENANCE + SET_DEFAULT_WALLET, dto, webClient.getHeaders(request));
            log.info("save response from acc-reg : {} ", responseDTO);
            return responseDTO;
        } catch (Exception e) {
            log.error("Error occured while setting customer default : {}", e.getLocalizedMessage());
            return null;
        }
    }

    public ResponseDTO findCustomerAssociateByFcCustomerId(HttpServletRequest request,  MaintenanceDto dto) {
        try {
            log.info(" URI {}, fc customer id {}",MWBaseUrlType.ACC_REG+
                    APIConstants.API_VERSIONING + APIConstants.MAINTENANCE + GET_PROFILE,dto.getCustomerId());
            ResponseDTO responseDTO = webClient.callMwViaPostAPI(MWBaseUrlType.ACC_REG,
                                                                 APIConstants.API_VERSIONING + APIConstants.MAINTENANCE + GET_PROFILE, dto, webClient.getHeaders(request));
            log.info("findCustomerAssociateByFcCustomerId response from registration: {} ", responseDTO);
            log.info("findCustomerAssociateByFcCustomerId response status code from acc-reg : {} ", responseDTO.getStatusCode());
            return responseDTO;
        } catch (Exception e) {
            log.error("Error occured while setting customer default : {}", e.getLocalizedMessage());
            return null;
        }
    }
}
