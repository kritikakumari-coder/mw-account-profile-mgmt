/**
 * 
 */
package com.finnomo.mw.repo;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SaveCistDTO;
import com.finnomo.mw.dto.SaveTicketResponse;
import com.finnomo.mw.dto.SearchUserTicketDTO;
import com.finnomo.mw.model.TicketDetailsModel;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@Component
@Slf4j
public class TicketDetailsRepository {

	@Autowired
	private WebClientUtility webClient;

	public TicketDetailsModel findByCustomerIdAndTicketNumber(Long customerId, Long ticketNumber) {

		ResponseDTO responseDto = webClient.searchTicketDetailsFromCore(
				CoreAPIConstants.SEARCH_TICKET, SearchUserTicketDTO.builder()
						.customerId(customerId).ticketIdOrMsisdn(String.valueOf(ticketNumber)).build());

		return webClient.getFirstInstance(responseDto, TicketDetailsModel.class);

	}

	public TicketDetailsModel fetchTicketDetails(String ticketNumber, Long customerId, String ticketStatus) {
		ResponseDTO responseDto = webClient.searchTicketDetailsFromCore(
				CoreAPIConstants.SEARCH_TICKET, SearchUserTicketDTO.builder()
						.customerId(customerId).ticketIdOrMsisdn(String.valueOf(ticketNumber))
						.ticketStatus(ticketStatus).build());

		return webClient.getFirstInstance(responseDto, TicketDetailsModel.class);
		
	}
	
	public List<TicketDetailsModel> searchTickets(SearchUserTicketDTO searchUserTicketDTO) {
		ResponseDTO responseDTO = webClient.searchTicketDetailsFromCore(CoreAPIConstants.SEARCH_TICKET,
				searchUserTicketDTO);
		return webClient.getInstances(responseDTO, TicketDetailsModel.class);
	}

	public SaveTicketResponse saveTicket(SaveCistDTO saveCistDTO) {
		ObjectMapper mapper = new ObjectMapper();
    String json = null;
    try {
      json = mapper.writeValueAsString(saveCistDTO);
    } catch (JsonProcessingException e) {
      throw new RuntimeException(e);
    }
		log.info("Ticket creation being sent to core {}",json);
		ResponseDTO responseDTO = webClient.saveTicket(CoreAPIConstants.SAVE_TICKET, saveCistDTO);
		return webClient.getFirstInstance(responseDTO, SaveTicketResponse.class);
	}
	
	public TicketDetailsModel searchExistingTicket(SearchUserTicketDTO searchUserTicketDto) {
		try {
			ResponseDTO responseDTO = webClient.searchTicketDetailsFromCore(CoreAPIConstants.SEARCH_TICKET,
					searchUserTicketDto);

			log.info("ResponseDTO found is : {}", responseDTO);
			List<TicketDetailsModel> ticketList = webClient.getInstances(responseDTO, TicketDetailsModel.class);

			Comparator<TicketDetailsModel> comparator = Comparator
					.comparing(TicketDetailsModel::getRequestDate, Comparator.nullsLast(Comparator.naturalOrder()))
					.reversed();
			Collections.sort(ticketList, comparator);
			if (!ticketList.isEmpty()) {
				return ticketList.get(0);
			} else {
				return null;
			}

		} catch (Exception e) {
			log.error("Exception occured while checking for existing ticket : {}", e.getMessage());
			return null;
		}
	}
}
