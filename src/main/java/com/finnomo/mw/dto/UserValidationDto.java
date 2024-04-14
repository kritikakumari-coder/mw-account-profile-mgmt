package com.finnomo.mw.dto;



import com.finnomo.mw.enums.ImtPartner;
import com.finnomo.mw.enums.TransactionAction;
import com.finnomo.mw.enums.TransactionType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserValidationDto {

	private String identifier;
	private Double actualAmount;
	private Double totalAmount;
	private TransactionAction txnAction;
	private TransactionType txnType;
	private UserTypeDetailsForVelocity userTypeDetails;
	private ImtPartner vendorCode;
	private String senderMobileNumber;
	String receiverMobileNumber;
	String fee;
	UserType senderUserType;
	UserType receiverUserType;
	UserSubType senderUserSubType;
	UserSubType receiverUserSubType;
	
}
