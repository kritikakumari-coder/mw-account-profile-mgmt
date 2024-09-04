package com.finnomo.mw.repo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.AddressDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.AddressUserType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.Address.AddressTypeEnum;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

@Component
public class AddressRepository {

	@Autowired
	private WebClientUtility webClient;

	public static final String CITY = "city";
	public static final String ZONE_NUMBER = "zoneNumber";
	public static final String STREET_NUMBER = "streetNumber";
	public static final String UNIT_NUMBER = "unitNumber";
	public static final String HOUSE_NO = "houseNo";
	public static final String PIN_CODE = "pinCode";
	public static final String COUNTRY = "country";
	
	private static final String ADDRESS_TYPE = "addressType";
	private static final String USER_TYPE = "userType";

	private static final String SIGNATORY_ID = "signatoryId";



	public List<Address> findAllByCustomerId(Long customerId) {

		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_ADDRESS, criterias,
				null);

		return webClient.getInstances(responseDto, Address.class);

	}
	public List<Address> findAllByCustomerIdAndUserType(Long customerId,UserType userType) {

		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
						new SearchCriteria(ApplicationConstants.USER_TYPE, userType, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_ADDRESS, criterias,
				null);

		return webClient.getInstances(responseDto, Address.class);

	}

	public Address findFirstByCustomerId(Long customerId) {

		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_ADDRESS, criterias,
				null);

		return webClient.getFirstInstance(responseDto, Address.class);
	}

	public AddressDTO findFirstByCustomerIdAndAddressType(Long customerId, AddressTypeEnum addressType) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(ApplicationConstants.ADDRESS_TYPE, addressType, SearchOperation.EQUAL));
		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_ADDRESS, criterias,
				null);

		return webClient.getFirstInstance(responseDto, AddressDTO.class);

	}

	public Address findByCustomerIdAndAddressType(Long customerId, AddressTypeEnum addressType) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(ApplicationConstants.ADDRESS_TYPE, addressType, SearchOperation.EQUAL));
		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_ADDRESS, criterias,
				null);

		return webClient.getFirstInstance(responseDto, Address.class);

	}

	public Address save(Address address) {
		return webClient.saveCore(CoreAPIConstants.ADDRESS, address, Address.class);
	}
	public Address update(Map<String, Object> addressMap ,Long id) {
		return webClient.updateCore(CoreAPIConstants.CUSTOMER_ADDRESS + id, addressMap, Address.class);

	}
	
	public Address findFirstByCustomerIdAndCustomerAddressTypeAndUserType(Long signatoryId, AddressTypeEnum addressType, AddressUserType userType) {

		List<SearchCriteria> params = new ArrayList<>();
		params.add(new SearchCriteria(ApplicationConstants.CUSTOMER_ID, signatoryId, SearchOperation.EQUAL));
		params.add(new SearchCriteria(ADDRESS_TYPE, addressType, SearchOperation.EQUAL));
		params.add(new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL));
		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_ADDRESS , params, null);
		return webClient.getFirstInstance(responseDTO, Address.class);
	}
	
	public Address findFirstByCustomerIdAndCustomerAddressType(Long signatoryId, AddressTypeEnum addressType) {

		List<SearchCriteria> params = new ArrayList<>();
		params.add(new SearchCriteria(ApplicationConstants.CUSTOMER_ID, signatoryId, SearchOperation.EQUAL));
		params.add(new SearchCriteria(ADDRESS_TYPE, addressType, SearchOperation.EQUAL));
		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_ADDRESS , params, null);
		return webClient.getFirstInstance(responseDTO, Address.class);
	}
	
	public List<Address> findFirstByAgentIdAndUserType(Long signatoryId, AddressUserType userType) {

		List<SearchCriteria> params = new ArrayList<>();
		params.add(new SearchCriteria(SIGNATORY_ID, signatoryId, SearchOperation.EQUAL));
		params.add(new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL));
		
		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_ADDRESS , params, null);
		return webClient.getInstances(responseDTO, Address.class);
	}
	public Address findFirstByAgentIdAndUserTypeAndAddressType(Long signatoryId, AddressTypeEnum addressType, AddressUserType userType) {

		List<SearchCriteria> params = new ArrayList<>();
		params.add(new SearchCriteria(SIGNATORY_ID, signatoryId, SearchOperation.EQUAL));
		params.add(new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL));
		params.add(new SearchCriteria(ADDRESS_TYPE, addressType, SearchOperation.EQUAL));
		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_ADDRESS , params, null);
		return webClient.getFirstInstance(responseDTO, Address.class);
	}


}
