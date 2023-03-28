/**
 * 
 */
package com.finnomo.mw.repo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.model.TicketDetailsModel;
import com.finnomo.mw.util.WebClientUtility;

/**
 * @author shiv1.pandey
 *
 */
@Component
public class TicketDetailsRepository {
	
	@Autowired
	private WebClientUtility webClient;

	public TicketDetailsModel findByCustomerIdAndTicketNumber(Long customerId, Long ticketNumber){
		
//		List<SearchCriteria> criterias = Arrays.asList(
//				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
//				new SearchCriteria(ApplicationConstants.TICKET_ID, ticketNumber, SearchOperation.EQUAL));
//
//		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
//				null);
//
//		return webClient.getFirstInstance(responseDto, TicketDetailsModel.class);
		
		return new TicketDetailsModel();
	}
}
