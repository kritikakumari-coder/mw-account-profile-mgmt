package com.finnomo.mw;



import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import javax.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.finnomo.mw.dto.AMLRequestDTO;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.service.AmlService;
import com.finnomo.mw.service.impl.AmlCallServiceImpl;

class AmlCallServiceImplTest {

@InjectMocks
private AmlCallServiceImpl amlCallService;

@Mock
private CustomerProfileRepository customerProfileRepository;

@Mock
private AmlService amlService;

@BeforeEach
void setUp() {
    MockitoAnnotations.openMocks(this);
}

	@Test
	void sendStatusChangeAmlNotification_CustomerUserType_Success() {
		HttpServletRequest request = mock(HttpServletRequest.class);
		Long requestId = 1L;
		Long customerId = 2L;
		String updatedStatus = "ACTIVE";

		CustomerProfile customerProfile = new CustomerProfile();
		customerProfile.setUserType(UserType.CUSTOMER);

		when(customerProfileRepository.findByCustomerId(customerId)).thenReturn(customerProfile);

		amlCallService.sendStatusChangeAmlNotification(request, requestId, customerId, updatedStatus);

		verify(amlService).sendAmlRequest(any(AMLRequestDTO.class));
	}

	@Test
	void sendStatusChangeAmlNotification_OrganizationUserType_Success() {
		HttpServletRequest request = mock(HttpServletRequest.class);
		Long requestId = 1L;
		Long customerId = 2L;
		String updatedStatus = "ACTIVE";

		CustomerProfile customerProfile = new CustomerProfile();
		customerProfile.setUserType(UserType.ORGANIZATION);

		when(customerProfileRepository.findByCustomerId(customerId)).thenReturn(customerProfile);

		amlCallService.sendStatusChangeAmlNotification(request, requestId, customerId, updatedStatus);

		verify(amlService).sendAmlRequest(any(AMLRequestDTO.class));
	}

	@Test
	void sendStatusChangeAmlNotification_UnknownUserType_NoActionTaken() {
		HttpServletRequest request = mock(HttpServletRequest.class);
		Long requestId = 1L;
		Long customerId = 2L;
		String updatedStatus = "ACTIVE";

		CustomerProfile customerProfile = new CustomerProfile();

		when(customerProfileRepository.findByCustomerId(customerId)).thenReturn(customerProfile);

		amlCallService.sendStatusChangeAmlNotification(request, requestId, customerId, updatedStatus);

		verify(amlService, never()).sendAmlRequest(any(AMLRequestDTO.class));
	}
}