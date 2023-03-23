package com.finnomo.mw.service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.dto.CustomerTicketDTO;
import com.finnomo.mw.dto.ImageDTO;
import com.finnomo.mw.dto.OrganizationTicketDetails;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SaveCistDTO;
import com.finnomo.mw.dto.TechUser;
import com.finnomo.mw.dto.TicketAttachmentDTO;
import com.finnomo.mw.dto.UpdateCistDTO;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.enums.ImageType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.ImageRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TicketingServiceImpl implements TicketService {
	@Autowired
	protected WebClientUtility webClient;

	@Autowired
	protected CustomerProfileRepository customerProfileRepository;
	@Autowired
	protected OrganizationDetailsRepository organizationDetailsRepo;
	@Autowired
	private ResponseDTOBuilder responseDtoBuilder;
	@Autowired
	protected ImageRepository imageRepository;

	@Override
	public AgentLevelDataDTO createAutoApprovedL1Data(CustomerProfile profile, BORequestType module) {

		AgentLevelDataDTO agentLevelData = AgentLevelDataDTO.builder().module(module)
				.customerId(profile.getCustomerId()).recordId(String.valueOf(profile.getCustomerProfileId()))
				.creationDateTime(new Timestamp(System.currentTimeMillis()))
				.l1ApproveComment(ApplicationConstants.AUTO_APPROVED)
				.l1ApproveReason(ApplicationConstants.AUTO_APPROVED)
				.l1ApproveStatus(ApplicationConstants.APPROVED_STATUS)
				.l1ApproveDateTime(new Timestamp(System.currentTimeMillis())).build();

		webClient.saveCore(CoreAPIConstants.SAVE_CUSTOMER, agentLevelData);
		return agentLevelData;
	}

	@Override
//	@HystrixCommand(fallbackMethod = "saveCistFallback", commandProperties = {
//			@HystrixProperty(name = "execution.isolation.thread.timeoutInMilliseconds", value = ApplicationConstants.TICKET_TIMEOUT_CONSTANT) })
	public ResponseDTO callTicketingSystem(Long requestId, Long customerId, String api, SaveCistDTO cistDTO) {

		try {
			cistDTO.getCustomer().setCustomerId(customerId);

			CustomerProfile customerProfile = customerProfileRepository.findByCustomerId(customerId);
			if (customerProfile != null && UserType.ORGANIZATION.equals(customerProfile.getUserType())) {
				OrganizationTicketDetails orgTicketDetails = createOrgParam(customerProfile);
				cistDTO.setOrganizationDetails(orgTicketDetails);
			}

			// change end point for saveTicket.
			return webClient.saveCore(CoreAPIConstants.SAVE_CUSTOMER, cistDTO);
		} catch (Exception e) {
//			log.error(ApplicationConstants.LOG_PREFIX + ", SaveCist ERROR: {}", api, requestId, null,
//					ExceptionUtils.getStackTrace(e));
			return responseDtoBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}

	@Override
	public SaveCistDTO createTicketRequest(Long requestId, Long customerId, String ticketCategory,
			String requestSubject, String requestDescription, CustomerProfile profile, String api) {

		try {
			log.info(ApplicationConstants.LOG_PREFIX + ", creating cst request for requestId", api, requestId, null);

			SaveCistDTO cistDTO = new SaveCistDTO();

			CustomerTicketDTO customerDTO = new CustomerTicketDTO();
			customerDTO.setName(profile.getFirstName());
			customerDTO.setEmailId(profile.getEmail());
			customerDTO.setCustomerId(customerId);
			customerDTO.setContactNumber(profile.getMobile());
			cistDTO.setCustomer(customerDTO);
			cistDTO.setRequesterUserType("CUST");
			cistDTO.setTicketCategory(ticketCategory);
			cistDTO.setRequestSubject(requestSubject);
			cistDTO.setRequestDescription(requestDescription);
			cistDTO.setNationality(profile.getCustomerNationality());

			List<TicketAttachmentDTO> ticketList = new ArrayList<>();

			if (profile.getUserType().equals(UserType.ORGANIZATION)) {
//				List<OrganisationImage> imageList = null;
////				List<OrganisationImage> imageList = orgImageRepo
////						.findByOrganisationCode(String.valueOf(profile.getCustomerId()));
//				ticketList = orgTicketAttachmentList(imageList);
//
//				OrganisationTicketDetails orgTicketDetails = createOrgParam(profile);
//				cistDTO.setOrganisationDetails(orgTicketDetails);

			} else if (profile.getUserType().equals(UserType.CUSTOMER)) {

				List<ImageDTO> imageList = imageRepository.findAllByCustomerIdAndActive(profile.getCustomerId(), true);
				ticketList = ticketAttachmentList(imageList);
			}

			if (!ticketList.isEmpty())
				cistDTO.setTicketAttachments(ticketList);
			return cistDTO;

		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " errors occurred creating ticket request:{}", api, requestId,
					null, e.getMessage());
			return null;
		}
	}

	@Override
	public OrganizationTicketDetails createOrgParam(CustomerProfile profile) {

		OrganizationTicketDetails orgTicketDetails = new OrganizationTicketDetails();

		OrganizationDetails orgDetail = organizationDetailsRepo.findByOrgId(profile.getCustomerId());

		orgTicketDetails.setOrgCode(profile.getCustomerId().toString());
		orgTicketDetails.setOrgContactNumber(profile.getMobile());
		orgTicketDetails.setOrgEmail(profile.getEmail());
		orgTicketDetails.setOrgName(profile.getFirstName());
		orgTicketDetails.setOrgNationality(profile.getCustomerNationality());
		if (orgDetail != null) {
			orgTicketDetails.setOrgExpiry(orgDetail.getCrExpiry());
			orgTicketDetails.setOrgId(orgDetail.getId());
			orgTicketDetails.setOrgSubType(orgDetail.getOrgSubType().toString());
			orgTicketDetails.setOrgType(orgDetail.getOrgType().toString());
		}

		return orgTicketDetails;
	}

	@Override
	public UpdateCistDTO getUpdateTicketRequest(Long ticketId, String requesterUserType, String l1Status,
			String l2Status, String nationality, TechUser techUser, String api) {

		if (techUser == null)
			techUser = TechUser.builder().techUserId(0).build();
		try {
			log.info(ApplicationConstants.LOG_PREFIX + ",  getUpdateTicketRequest ticket request for requestId", api,
					null, null);

			return UpdateCistDTO.builder().ticketId(ticketId).requesterUserType(requesterUserType).l1Status(l1Status)
					.l2Status(l2Status).nationality(nationality).techUser(techUser).build();
		} catch (Exception e) {
			log.error(
					ApplicationConstants.LOG_PREFIX
							+ ",  There was some error getUpdateTicketRequest ticket request:{}",
					api, null, null, e.getMessage());

			return null;
		}

	}

	public ResponseDTO callTicketingSystem(Long requestId, Long customerId, String api, UpdateCistDTO cistDTO) {

		try {
			return webClient.saveCore(CoreAPIConstants.SAVE_CUSTOMER, cistDTO);
		} catch (Exception e) {
			return responseDtoBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}

	private List<TicketAttachmentDTO> ticketAttachmentList(List<ImageDTO> imageList) {
		String attachmentCategoryRIDBack = "ResidentIdBackAttachment";
		String attachmentCategoryRIDFront = "ResidentIdFrontAttachment";
		List<TicketAttachmentDTO> ticketList = new ArrayList<>();
		for (ImageDTO image : imageList) {
			if (image.getIsEnabled().booleanValue() && image.getImageType() != null
					&& EnumUtils.isValidEnumIgnoreCase(ImageType.class, image.getImageType().name())
					&& (ImageType.RID_BACK_IMG.equals(image.getImageType())
							|| ImageType.RID_FRONT_IMG.equals(image.getImageType()))) {
//				String base64Encoded = readFile(image);
				String base64Encoded = null;
				if (!StringUtils.isEmpty(base64Encoded)) {
					TicketAttachmentDTO residentIdAttachment = new TicketAttachmentDTO();
					residentIdAttachment.setAttachmentFileName(image.getResourcePath());
					residentIdAttachment.setAttachmentCategory(
							ImageType.RID_FRONT_IMG.equals(image.getImageType()) ? attachmentCategoryRIDFront
									: attachmentCategoryRIDBack);
					residentIdAttachment.setFileContent(base64Encoded);
					residentIdAttachment.setAttachmentType(ApplicationConstants.IMAGE_TEXT);
					ticketList.add(residentIdAttachment);
				}
			}
		}
		return ticketList;
	}

}
