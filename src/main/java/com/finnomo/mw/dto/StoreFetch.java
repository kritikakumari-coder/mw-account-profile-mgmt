package com.finnomo.mw.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.finnomo.mw.dto.Store.StoreBuilder;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.CustomerProfile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder(toBuilder = true)
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StoreFetch {
	private Long storeId;
	private String storeType;
	private String storeName;
	private String storeLocation;
	private String storeEmailId;
	private String mobile;
	private Boolean isActive;
	private String level;
	private Boolean isDeleted;
}
