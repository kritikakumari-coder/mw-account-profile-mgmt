package com.finnomo.mw.search.service;

import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.dto.SearchOrganizationDetailDto;
import com.finnomo.mw.dto.SearchRFIResponseDto;
import com.finnomo.mw.enums.LanguagesEnum;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerRFIFields.RFIField;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.util.MessageService;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@Service
@Slf4j
public class SearchUserRFI implements SearchUserService {

	@Autowired
	private SearchRfiService searchRfiService;

	@Autowired
	private MessageService messageService;

	@Value("${brand.name}")
	private String brandName;

	@Autowired
	private OrganizationDetailsRepository organizationDetailsRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		log.info("finding rfi fields for customerId: {}", profile.getCustomerId());

		SearchRFIResponseDto rfiDetails = searchRfiService.getRfiDetails(profile.getCustomerId());
		if (rfiDetails != null && CollectionUtils.isNotEmpty(rfiDetails.getFields())) {
			log.info("fields are not empty, so getting message");
			rfiDetails.setRfiMessage(getMessage(request, profile, masterData, rfiDetails.getFields()));
		}

		masterData.setRfiDetails(rfiDetails);
		log.info("RFI setted for customerId: ", profile.getCustomerId());
	}

	private String getMessage(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData,
			List<RFIField> fields) {
		StringBuilder sb = new StringBuilder();
		for (RFIField rfiField : fields) {
			sb.append(rfiField);
			sb.append(", ");
		}
		String rfiMessage = null;
		if (UserType.CUSTOMER.equals(profile.getUserType()))
			rfiMessage = messageService.getMessage(String.valueOf(ResponseCodeConstant.RFI_MESSAGE),
					new Object[] { profile.getResidentIdType(), profile.getResidentId(), profile.getMobile(),
							sb.substring(0, sb.length() - 2), brandName },
					Utility.getLocale(Utility.getRequestLang(request)));
		else {
			String crNo = getCrNo(profile, masterData);
			String appLang = Optional.ofNullable(profile.getAppLanguage()).orElse(LanguagesEnum.en.name());
			String title = messageService.getMessage(ResponseCodeConstant.RFI_ORG_MESSAGE_TITLE,
					Utility.getLocale(appLang));
			String banner = messageService.getMessage(ResponseCodeConstant.RFI_MESSAGE_ORG,
					new Object[] { crNo, profile.getMobile(), sb.substring(0, sb.length() - 2), brandName }, Utility.getLocale(appLang));
			rfiMessage = title + ApplicationConstants.Delimiters.EQUALS_TO + banner;
		}

		return rfiMessage;
	}

	private String getCrNo(CustomerProfile profile, SearchMasterDataObject masterData) {
		OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
				.getOrganizationMasterDataObject(masterData);
		SearchOrganizationDetailDto orgDetails = organizationSearchMasterDataObject.getOrgDetails();
		if (orgDetails != null) {
			log.info("getCrNo from already searched");
			return orgDetails.getCrNo();
		}
		OrganizationDetails organizationDetails = organizationDetailsRepository.findByOrgId(profile.getCustomerId());
		if (organizationDetails != null)
			return organizationDetails.getCrNo();
		return null;
	}

}
