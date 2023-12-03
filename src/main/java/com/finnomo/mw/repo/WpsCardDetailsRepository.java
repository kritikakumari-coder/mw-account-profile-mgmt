package com.finnomo.mw.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.enums.CardStatus;
import com.finnomo.mw.enums.WpsCardType;
import com.finnomo.mw.model.WpsCardDetailsModel;

@Repository
public interface WpsCardDetailsRepository extends JpaRepository<WpsCardDetailsModel, Long>{

    List<WpsCardDetailsModel> findAllByCustomerIdAndKitNo(Long customerId, String kitNo);
    List<WpsCardDetailsModel> findAllByCustomerIdAndKitNoAndStatus(Long customerId, String kitNo, String status);
	WpsCardDetailsModel findFirstByCustomerIdAndKitNoAndStatus(Long customerId, String kitNo, String status);
	WpsCardDetailsModel findFirstByCustomerIdAndKitNo(Long customerId, String kitNo);
	WpsCardDetailsModel findFirstByCustomerIdAndStatusAndCardType(Long customerId, CardStatus status, WpsCardType cardType);
	List<WpsCardDetailsModel> findAllByCustomerId(Long valueOf);
	List<WpsCardDetailsModel> findAllByCustomerIdAndCardTypeAndStatus(Long customerId, WpsCardType cardType, CardStatus status);
	WpsCardDetailsModel findFirstByMaskedCardNoAndKitNo(String maskedCardNo, String kitNo);
	WpsCardDetailsModel findFirstByCustomerIdAndCardType(Long requestId, WpsCardType wps);
	WpsCardDetailsModel findFirstByKitNo(String kitNo);
	WpsCardDetailsModel findFirstByKitNoAndCardType(String kitNo, WpsCardType cardType);
	List<WpsCardDetailsModel> findAllByCustomerIdAndStatus(Long customerId, CardStatus status);
	List<WpsCardDetailsModel> findAllByCustomerIdAndCardTypeAndStatusIn(Long customerId, WpsCardType debit,
			CardStatus[] statusArr);
	WpsCardDetailsModel findFirstByCustomerIdAndStatusInAndCardType(Long customerId, CardStatus[] statusArr, WpsCardType cardType);
	List<WpsCardDetailsModel> findAllByCustomerIdAndStatusIn(Long customerId, CardStatus[] statusArr);
}
