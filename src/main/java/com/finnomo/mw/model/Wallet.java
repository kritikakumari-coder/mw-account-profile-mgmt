package com.finnomo.mw.model;

import java.io.Serializable;
import java.sql.Timestamp;

import javax.persistence.MappedSuperclass;

import lombok.Getter;
import lombok.Setter;

@MappedSuperclass
@Getter
@Setter
public class Wallet implements Serializable {

	private static final long serialVersionUID = -7547832198460438315L;
	Double balance;
	Double lastDayBalance;
	Timestamp lastDayBalanceDateTime;
	Double lastMonthBalance;
	Timestamp lastMonthBalanceDateTime;
	Timestamp updatedTime;
	Timestamp creationTime;

}