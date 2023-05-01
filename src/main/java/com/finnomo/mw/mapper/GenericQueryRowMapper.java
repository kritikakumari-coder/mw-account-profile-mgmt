package com.finnomo.mw.mapper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.util.CollectionUtils;

import com.finnomo.mw.dto.SearchOrganisationDataDTO;
import com.finnomo.mw.enums.MerchantType;
import com.finnomo.mw.enums.UserSubType;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access= AccessLevel.PRIVATE)
public class GenericQueryRowMapper {

	public static List<SearchOrganisationDataDTO> map(List<Object[]> rowList) {
		List<SearchOrganisationDataDTO> organisationDataList = new ArrayList<>();

		if (rowList == null || CollectionUtils.isEmpty(rowList)) {
			return Collections.emptyList();
		}
		for (Object[] row : rowList) {
			SearchOrganisationDataDTO searchOrganisationDataDTO = SearchOrganisationDataDTO.builder()
					.name(row[0] == null ? null : row[0].toString())
					.organisationCode(row[1] == null ? null : (Long) row[1])
					.merchantType(row[2] == null ? null : MerchantType.valueOf(row[2].toString()))
					.userSubType(row[3] == null ? null : UserSubType.valueOf(row[3].toString()))
					.creatorMerchantCode(row[4] == null ? null : row[4].toString()).build();
			organisationDataList.add(searchOrganisationDataDTO);
		}
		return organisationDataList;
	}
}
