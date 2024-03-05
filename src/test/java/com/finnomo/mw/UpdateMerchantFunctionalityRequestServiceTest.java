package com.finnomo.mw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;

import javax.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.OrgUpdateDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.RolesAccessMapping;
import com.finnomo.mw.repo.RolesAccessMappingRepository;
import com.finnomo.mw.service.UpdateMerchantFunctionalityRequestService;

public class UpdateMerchantFunctionalityRequestServiceTest {

	@InjectMocks
	private UpdateMerchantFunctionalityRequestService updateMerchantFunctionalityRequestService;

	@Mock
	private HttpServletRequest request;

	@Mock
	private RolesAccessMappingRepository rolesAccessMappingRepository;

	@BeforeEach
	public void setup() {
		MockitoAnnotations.openMocks(this);
	}

	@Test
	public void testPerformAction() {
		// Setup
		OrgUpdateDto orgUpdateDto = new OrgUpdateDto();
		// Set up other required objects

		// Mock rolesAccessMappingRepository.save() method
		doNothing().when(rolesAccessMappingRepository).save(any(RolesAccessMapping.class));

		// Mock organizationDetailsRepo.update() method
		// Mock customerProfileRepository.findByCustomerIdAndUserType() method
		// Mock agentDetailRepo.findAdminAgent() method
		// Mock sendSuccessCommForUpdateFunctionality() method

		// Call the method under test
		ResponseDTO response = updateMerchantFunctionalityRequestService.performAction(request, orgUpdateDto);

		// Verify the expected behavior
		// Add assertions for response and any other expected behavior

		// Example assertion
		assertEquals(ResponseCodeConstant.SUCCESS_CODE, response.getStatusCode());
	}
}