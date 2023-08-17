package com.finnomo.mw.dto;

import java.io.Serializable;

import com.finnomo.mw.enums.TransactionAction;
import com.finnomo.mw.enums.TransactionType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VelocityDTO implements Serializable {

	private static final long serialVersionUID = -6799391340018357841L;
	private String identifier;
	private Double actualAmount;
	private Double totalAmount;
	private TransactionAction txnAction;
	private TransactionType txnType;

}

