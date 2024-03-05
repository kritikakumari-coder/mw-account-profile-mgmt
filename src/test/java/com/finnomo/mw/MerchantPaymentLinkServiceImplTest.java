package com.finnomo.mw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import javax.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.GetPaymentLinksDTO;
import com.finnomo.mw.dto.MerchantRQDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.service.MerchantPaymentLinkServiceImpl;

public class MerchantPaymentLinkServiceImplTest {

    @InjectMocks
    private MerchantPaymentLinkServiceImpl merchantPaymentLinkService;

    @Mock
    private HttpServletRequest request;

    @BeforeEach
    public void setup() {
        request = mock(HttpServletRequest.class);
    }

    @Test
    void createPaymentLink_ValidRequest_ReturnsSuccessResponse() {
        // Arrange
        MerchantRQDTO paymentDTO = new MerchantRQDTO();
        // Set up the paymentDTO object with necessary data

        // Act
        ResponseEntity<Object> response = merchantPaymentLinkService.createPaymentLink("api", request, paymentDTO);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        ResponseDTO responseDTO = (ResponseDTO) response.getBody();
        assertEquals(ResponseCodeConstant.SUCCESS_CODE, responseDTO.getStatusCode());
        // Add more assertions to verify the response data
    }

    @Test
    void fetchPreviousLinks_ValidRequest_ReturnsSuccessResponse() {
        // Arrange
        GetPaymentLinksDTO getPaymentLinksDTO = new GetPaymentLinksDTO();
        // Set up the getPaymentLinksDTO object with necessary data

        // Act
        ResponseEntity<Object> response = merchantPaymentLinkService.fetchPreviousLinks("api", request, getPaymentLinksDTO);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        ResponseDTO responseDTO = (ResponseDTO) response.getBody();
        assertEquals(ResponseCodeConstant.SUCCESS_CODE, responseDTO.getStatusCode());
        // Add more assertions to verify the response data
    }
}