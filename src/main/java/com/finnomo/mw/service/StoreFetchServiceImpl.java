package com.finnomo.mw.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.CustomerAddressDTO;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.dto.OrganizationFetchMasterDataObject;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.Store;
import com.finnomo.mw.dto.StoreFetch;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.OrganizationType;
import com.finnomo.mw.enums.Status;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.fetch.service.FetchUserService;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerWallet;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.AddressRepository;
import com.finnomo.mw.repo.AgentLevelDataRepository;
import com.finnomo.mw.repo.AlertConfigRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.CustomerWalletRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class StoreFetchServiceImpl implements FetchUserService {

	@Autowired
	private CustomerProfileRepository customerProfileRepo;
	@Autowired
	private AddressRepository customerAddressRepository;
	@Autowired
	CustomerWalletRepository customerWalletRepository;
	@Autowired
	AgentLevelDataRepository agentLevelDataRepository;
	@Autowired
	private AlertConfigRepository alertConfigRepo;
	@Autowired
	private OrganizationDetailsRepository organizationDetailsRepository;
	@Autowired
	private WebClientUtility webClient;

	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	@Override
	public void fetch(HttpServletRequest request, FetchDto fetchDto, FetchMasterDataObject masterData,
			Pageable pageable) {

		Long requestId = Utility.getRequestId(request);
		ResponseDTO response = null;
		log.info("Fetching store details for requestId : {}, org mobile : {}, and userType : {} , customerId : {} ",
				requestId, fetchDto.getMobile(), fetchDto.getUserType(), fetchDto.getOrganizationId());

		List<Store> allStores = new ArrayList<>();
		OrganizationFetchMasterDataObject orgMasterDataObject = FetchMasterDataObject
				.getOrganizationMasterDataObject(masterData);
		CustomerProfile orgProfile = null;
		if (fetchDto.getOrganizationId() != null) {
			orgProfile = customerProfileRepo.findByCustomerId(Long.valueOf(fetchDto.getOrganizationId()));
		} else if (fetchDto.getMobile() != null) {
			orgProfile = customerProfileRepo.findByMobile(fetchDto.getMobile());
		}

		response = validateProfile(orgProfile);
		if (orgProfile != null && response.getStatusCode() != ResponseCodeConstant.SUCCESS_CODE) {
			orgMasterDataObject.setStoreList(null);
			throw new ValidationException(ResponseCodeConstant.NO_ACTIVE_CUSTOMER_FOUND_CODE);
		}
		ResponseDTO responseDto = null;
		List<CustomerProfile> storeList = new ArrayList<>();
		if (fetchDto.getOrganizationId() == null) {
			if (StringUtils.isNotBlank(fetchDto.getSearchText())) {
				responseDto = customerProfileRepo.findAllStoresBySearchText(fetchDto.getSearchText(), pageable);
				storeList = webClient.getInstances(responseDto, CustomerProfile.class);
			} else {
				responseDto = customerProfileRepo.findAllByUserType(UserType.STORE, pageable);
				storeList = webClient.getInstances(responseDto, CustomerProfile.class);
			}
			if (storeList.isEmpty()) {
				orgMasterDataObject.setStoreList(null);
				throw new ValidationException(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}
		} else {
			log.error("No organization found with org id : {}", fetchDto.getOrganizationId());

		}

		if (orgProfile != null) {
			log.info("RequestId :{} , Organization Id : {} ", requestId, orgProfile.getReferenceId());
			Channel channel = Utility.getChannel(request);
			if (StringUtils.isBlank(fetchDto.getSearchText())
					&& fetchDto.getIsStoreActive().equals(Status.ACTIVE)
					&& Channel.WEB.equals(channel)) {
				responseDto = customerProfileRepo.findAllByParentCustomerIdAndUserTypeAndIsActive(
						orgProfile.getCustomerId(), UserType.STORE, pageable);
			}
			else if (StringUtils.isBlank(fetchDto.getSearchText())) {
				responseDto = customerProfileRepo.findAllByParentCustomerIdAndUserType(orgProfile.getCustomerId(),
						UserType.STORE, pageable);
			} else {
				responseDto = customerProfileRepo.findAllStoresBySearchTextAndOrgId(fetchDto.getSearchText(),
						fetchDto.getOrganizationId(), pageable);
			}
			storeList = webClient.getInstances(responseDto, CustomerProfile.class);
		}
		log.info("RequestId :{} , Store List : {} ", requestId, storeList.size());

		try {
			if (StringUtils.isNoneBlank(fetchDto.getStoreMobileNo()))
				storeList = storeList.stream()
						.filter(x -> x != null && fetchDto.getStoreMobileNo().equalsIgnoreCase(x.getMobile()))
						.collect(Collectors.toList());

			if (StringUtils.isNoneBlank(fetchDto.getStoreUniqueId()))
				storeList = storeList.stream()
						.filter(x -> x != null && fetchDto.getStoreUniqueId().equalsIgnoreCase(x.getReferenceId()))
						.collect(Collectors.toList());
			if (Channel.APP.equals(Utility.getChannel(request))) {
				log.info("RequestId:{} , OrganizationId: {}, channel {} ", requestId, orgProfile!=null?orgProfile.getCustomerId():null,
						Channel.APP.name());
				allStores = storeList.stream()
						.map(x -> Store.builder().storeName(x.getFullName()).storeId(x.getReferenceId()).build())
						.collect(Collectors.toList());
			} else {
				for (CustomerProfile profile : storeList) {

					Address address = customerAddressRepository.findFirstByCustomerId(profile.getCustomerId());
					if (address == null) {
						log.info(ApplicationConstants.LOG_PREFIX + "address not found for id {}",
								profile.getCustomerId());
					}
					String location = address == null ? null : address.getCity();
					orgProfile = customerProfileRepo.findByCustomerId(profile.getParentCustomerId());
					StoreFetch store = buildStoreResponse(profile, orgProfile);
					CustomerWallet wallet = customerWalletRepository.findByCustomerId(profile.getCustomerId());
					if (wallet != null)
						store.setBalance(wallet.getBalance());
					store.setStoreLocation(location);
					allStores.add(Store.builder().storeProfile(store).storeAddress(buildStoreAddress(address)).build());

				}
			}

			log.info("RequestId:{} , OrganizationId: {}, Fetched Store List {} ", requestId, orgProfile!=null?orgProfile.getCustomerId():null,
					allStores);

		} catch (Exception e) {
			log.info(
					"Error encountered in fetchOrganisationAccessFunctionalities for organisation Mobile number : {} , exception :{} ",
					fetchDto.getMobile(), e.getMessage());
		}

		if (allStores.isEmpty()) {
			orgMasterDataObject.setStoreList(allStores);
			throw new ValidationException(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		} else {
			orgMasterDataObject.setStoreList(allStores);
			orgMasterDataObject.setPageData(responseDto != null ? responseDto.getPageData() : null);
			log.info("RequestId:{} , Fetched Store List, Response :{} ", requestId, orgMasterDataObject);
		}

	}

	private StoreFetch buildStoreResponse(CustomerProfile profile, CustomerProfile orgProfile) {

		StoreFetch store = StoreFetch.builder().isActive(profile.getIsEnabled()).isDeleted(profile.getIsDeleted())
				.level(null).mobile(profile.getMobile()).storeEmailId(profile.getEmail())
				.storeId(profile.getCustomerId()).storeName(profile.getFullName())
				.organizationId(profile.getParentCustomerId()).residentId(profile.getResidentId())
				.longitude(profile.getLongitude()).latitude(profile.getLatitude())
				.organizationName(orgProfile.getFullName()).storeSubType(profile.getUserSubType().name())
				.storeType(profile.getUserType().name()).storeLevel(profile.getStoreType())
				.createdagentId(profile.getCreatedBy()).build();

		OrganizationDetails orgDetails = organizationDetailsRepository.findByOrgId(orgProfile.getCustomerId());

		if (orgDetails.getOrgType() == OrganizationType.LFR_MERCHANT) {
			Optional.ofNullable(customerWalletRepository.findByCustomerId(profile.getCustomerId()))
					.ifPresent(wallet -> {
						Optional.ofNullable(alertConfigRepo.findByWalletId(wallet.getCustomerWalletId()))
								.ifPresent(alert -> {
									store.setIsStoreBalaceAlertEnabled(alert.getIsActive());
									store.setCutoffBalance(alert.getMinAmount());
								});
					});

		}
		Optional.ofNullable(agentLevelDataRepository.findAllByCustomerIdAndRecordIdAndModuleOrderByCreationDateTimeDesc(
				orgProfile.getCustomerId(), String.valueOf(profile.getCustomerId()),
				BORequestType.STORE_REGISTRATION_BO_AGENT)).ifPresent(leveldata -> {
					store.setCreatedagentName(leveldata.getL1AgentName());
				});
		return store;

	}

	public CustomerAddressDTO buildStoreAddress(Address address) {
		log.info("fetched address for store");
		if (address == null)
			address = Address.builder().build();
		return CustomerAddressDTO.builder().country(address.getCountry()).customerAddressType(address.getAddressType())
				.customerBuildingName(address.getHouseNo()).customerCity(address.getCity())
				.buildingNumber(address.getHouseNo()).customerPinCode(address.getPinCode())
				.customerStreet(address.getStreetNumber()).unitNumber(address.getUnitNumber())
				.zoneNumber(address.getZoneNumber()).build();

	}

	private ResponseDTO validateProfile(CustomerProfile profile) {
		if (profile != null && profile.getIsEnabled())
			return ResponseDTO.builder().statusCode(ResponseCodeConstant.SUCCESS_CODE).data(profile).build();
		else
			return ResponseDTO.builder().statusCode(ResponseCodeConstant.NO_ACTIVE_CUSTOMER_FOUND_CODE).build();
	}

	public ResponseDTO fetchStoreById(Long id) {
		CustomerProfile profile = customerProfileRepo.findByCustomerId(id);
		if (profile == null) {
			log.info(ApplicationConstants.LOG_PREFIX + "store not found for id {}", id);
			return ResponseDTO.builder().statusCode(ResponseCodeConstant.NO_DATA_FOUND_CODE).build();
		}
		Address address = customerAddressRepository.findFirstByCustomerId(profile.getCustomerId());
		if (address == null) {
			log.info(ApplicationConstants.LOG_PREFIX + "address not found for id {}", profile.getCustomerId());
		}
		String location = address == null ? null : address.getCity();
		CustomerProfile orgProfile = customerProfileRepo.findByCustomerId(profile.getParentCustomerId());
		StoreFetch store = buildStoreResponse(profile, orgProfile);
		store.setStoreLocation(location);

		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, store);
	}

}
