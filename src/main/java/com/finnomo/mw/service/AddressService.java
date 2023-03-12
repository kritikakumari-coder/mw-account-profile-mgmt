package com.finnomo.mw.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AddressDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.Address.AddressTypeEnum;
import com.finnomo.mw.repo.AddressRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AddressService {
	@Autowired
	private AddressRepository addressRepository;

	public ResponseDTO validateCustomerPinCode(Long requestId, Long customerId, String pinCode) {

		log.info("RequestId:{} , validateCustomerPinCode :{}", requestId, customerId);
		AddressDTO address = addressRepository.findFirstByCustomerIdAndAddressType(customerId, AddressTypeEnum.PRIMARY);
		log.info("RequestId:{} , Address :{} ", requestId, address);

		if (address != null && address.getPinCode().equalsIgnoreCase(pinCode))
			return ResponseDTO.builder().statusCode(ResponseCodeConstant.SUCCESS_CODE).build();
		else
			return ResponseDTO.builder().statusCode(ResponseCodeConstant.FAILURE_CODE).build();
	}

}
