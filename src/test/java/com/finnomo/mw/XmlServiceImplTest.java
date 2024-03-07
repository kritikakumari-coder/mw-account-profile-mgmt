package com.finnomo.mw;

import java.security.PrivateKey;
import java.time.LocalDateTime;
import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Value;

import com.finnomo.mw.dto.XmlRequestDTO;
import com.finnomo.mw.enums.RequestType;
import com.finnomo.mw.repo.RequestResponseLoggerRepository;
import com.finnomo.mw.service.XmlServiceImpl;

public class XmlServiceImplTest {

	@InjectMocks
	private XmlServiceImpl xmlService;

	@Mock
	private RequestResponseLoggerRepository mwRequestResponseRepository;

	@Mock
	private PrivateKey privateKey;

	@Value("${qcb.msisdn.prefix}")
	private String qcbMsisdnPrefix;

	@BeforeEach
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	@Test
	public void testGenerateRegistrationRequest_RecordClosing() throws Exception {
		// Arrange
		XmlRequestDTO xmlRequestDTO = XmlRequestDTO.builder().build();
		xmlRequestDTO.setRequestType(RequestType.RECORD_CLOSING);
		xmlRequestDTO.setRequestId("123");
		xmlRequestDTO.setMessageId("456");
		xmlRequestDTO.setMessageCreateDateTime(new Date());
		xmlRequestDTO.setQcbCustomerId("789");
		xmlRequestDTO.setCustomerIdType("type");
		xmlRequestDTO.setCustomerIdIssuingCountryCode("country");
		xmlRequestDTO.setParticipantId("participant");

		// Act
		String result = xmlService.generateRegistrationRequest(xmlRequestDTO);

		// Assert
		// Add your assertions here
	}

	@Test
	public void testGenerateRegistrationRequest_AccountClosing() throws Exception {
		// Arrange
		XmlRequestDTO xmlRequestDTO = XmlRequestDTO.builder().build();
		xmlRequestDTO.setRequestType(RequestType.ACCOUNT_CLOSING);
		xmlRequestDTO.setRequestId("123");
		xmlRequestDTO.setMessageId("456");
		xmlRequestDTO.setMessageCreateDateTime(new Date());
		xmlRequestDTO.setAccountServiceNumber("789");
		xmlRequestDTO.setAccountType("type");
		xmlRequestDTO.setAccountRegistrationCode("code");
		xmlRequestDTO.setParticipantId("participant");

		// Act
		String result = xmlService.generateRegistrationRequest(xmlRequestDTO);

		// Assert
		// Add your assertions here
	}

	// Add more test cases as needed

}