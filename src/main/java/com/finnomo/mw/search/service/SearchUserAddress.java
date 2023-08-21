package com.finnomo.mw.search.service;

import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.CustomerAddressDTO;
import com.finnomo.mw.dto.CustomerSearchMasterDataObject;
import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.AddressRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@Service
@Slf4j
public class SearchUserAddress implements SearchUserService {

	@Autowired
	private AddressRepository addressRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {

		List<Address> addresses = addressRepository.findAllByCustomerIdAndUserType(profile.getCustomerId(),
				profile.getUserType());
		List<CustomerAddressDTO> customerAddress = addresses.stream().map(this::buildCustomerAddress)
				.collect(Collectors.toList());
		if (profile.getUserType().equals(UserType.ORGANIZATION)) {
			OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
					.getOrganizationMasterDataObject(masterData);
			setOrgAddress(customerAddress, organizationSearchMasterDataObject);
		} else {
			CustomerSearchMasterDataObject customerSearchMasterDataObject = SearchMasterDataObject
					.getCustomerMasterDataObject(masterData);
			customerSearchMasterDataObject.setCustomerAddresses(customerAddress);
		}
		log.info("address setted for customerId: {}", profile.getCustomerId());
	}

	public CustomerAddressDTO buildCustomerAddress(Address address) {

		return CustomerAddressDTO.builder().country(address.getCountry()).customerAddressType(address.getAddressType())
				.customerBuildingName(address.getHouseNo()).customerCity(address.getCity())
				.customerTown(address.getCity()).customerPinCode(address.getPinCode())
				.customerStreet(address.getStreetNumber()).unitNumber(address.getUnitNumber())
				.zoneNumber(address.getZoneNumber()).buildingNumber(address.getHouseNo()).build();

	}

	private void setOrgAddress(List<CustomerAddressDTO> customerAddress,
			OrganizationSearchMasterDataObject masterData) {
		for (CustomerAddressDTO address : customerAddress) {
			switch (address.getCustomerAddressType()) {
			case PRIMARY:
				masterData.setAddressOfEst(address);
				break;
			case SECONDARY:
				masterData.setAddressOfHQ(address);
				break;
			case DELIVERY:
				masterData.setCardDeliveryAddress(address);
				break;
			default:
				log.info("Invalid Address Type : {}",address.getCustomerAddressType());
				break;

			}

		}
	}

}
