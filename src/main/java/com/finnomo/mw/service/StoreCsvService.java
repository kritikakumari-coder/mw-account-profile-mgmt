/**
 * 
 */
package com.finnomo.mw.service;

import java.io.IOException;
import java.io.StringWriter;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.CustomerAddressDTO;
import com.finnomo.mw.dto.Store;
import com.finnomo.mw.dto.StoreFetch;
import com.opencsv.CSVWriter;
import com.opencsv.ICSVWriter;

import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@Service
@Slf4j
public class StoreCsvService {

	private final String className = this.getClass().getSimpleName();

	public String convertJsonToCSV(List<Store> storeList) {
		try {
			StringWriter stringWriter = new StringWriter();
			CSVWriter csvWriter = new CSVWriter(stringWriter, ICSVWriter.DEFAULT_SEPARATOR,
					ICSVWriter.NO_QUOTE_CHARACTER, ICSVWriter.DEFAULT_ESCAPE_CHARACTER, ICSVWriter.DEFAULT_LINE_END);

			log.info("writing headers class : {}",className);
			csvWriter.writeNext(getHeaders());
			log.info("headers added");

			log.info("writing agents started");
			for (Store store : storeList) {
				if (store != null) {
					csvWriter.writeNext(getValues(store));
				}

			}
			log.info("writing stores comleted");
			// Flush and close resources
			csvWriter.flush();
			csvWriter.close();

			// Return CSV as a string
			return stringWriter.toString();
		} catch (IOException e) {
			log.error(ApplicationConstants.PREFIX_API_ERROR_LOGGER, e.getLocalizedMessage());
		}
		return StringUtils.EMPTY;
	}

	private static String[] getHeaders() {

		return new String[] { "storeId", "storeName", "storeLocation", "storeEmailId", "latitude", "longitude", "idNo",
				"mobile", "organizationId", "organizationName", "status", "storeLevel", "storeType", "storeSubType",
				"zoneNumber", "streetNumber", "buildingNumber", "pinCode", "unitNumber", "isStoreBalaceAlertEnabled",
				"cutoffBalance"
				// Add more headers here if needed
		};
	}

	private static String[] getValues(Store store) {
		StoreFetch storeData = store.getStoreProfile();
		CustomerAddressDTO storeAddress = store.getStoreAddress();

		String storeId = storeData.getStoreId() != null ? String.valueOf(storeData.getStoreId()) : "";
		String storeName = storeData.getStoreName() != null ? storeData.getStoreName() : "";
		String storeEmailId = storeData.getStoreEmailId() != null ? storeData.getStoreEmailId() : "";
		String latitude = storeData.getLatitude() != null ? storeData.getLatitude() : "";
		String longitude = storeData.getLongitude() != null ? storeData.getLongitude() : "";
		String idNo = storeData.getResidentId() != null ? storeData.getResidentId() : "";
		String mobile = storeData.getMobile() != null ? storeData.getMobile() : "";
		String organizationId = storeData.getOrganizationId() != null ? String.valueOf(storeData.getOrganizationId())
				: "";
		String organizationName = storeData.getOrganizationName() != null ? storeData.getOrganizationName() : "";
		String status = getStoreStatus(storeData);
		String storeLevel = storeData.getStoreLevel() != null ? storeData.getStoreLevel() : "";
		String storeType = storeData.getStoreType() != null ? storeData.getStoreType() : "";
		String storeSubType = storeData.getStoreSubType() != null ? storeData.getStoreSubType() : "";
		String zoneNumber = storeAddress.getZoneNumber() != null ? storeAddress.getZoneNumber() : "";
		String streetNumber = storeAddress.getCustomerStreet() != null ? storeAddress.getCustomerStreet() : "";
		String buildingNumber = storeAddress.getBuildingNumber() != null ? storeAddress.getBuildingNumber() : "";
		String pinCode = storeAddress.getCustomerPinCode() != null ? storeAddress.getCustomerPinCode() : "";
		String unitNumber = storeAddress.getUnitNumber() != null ? storeAddress.getCustomerPinCode() : "";
		String storeLocation = storeAddress.getCustomerCity() != null ? storeAddress.getCustomerCity() : "";

		String isStoreBalaceAlertEnabled = "";
		if (storeData.getIsStoreBalaceAlertEnabled() != null) {
			isStoreBalaceAlertEnabled = Boolean.TRUE.equals(storeData.getIsStoreBalaceAlertEnabled()) ? "Yes" : "No";
		}
		String cutoffBalance = storeData.getCutoffBalance() != null ? String.valueOf(storeData.getCutoffBalance()) : "";

		return new String[] { storeId, storeName, storeLocation, storeEmailId, latitude, longitude, idNo, mobile,
				organizationId, organizationName, status, storeLevel, storeType, storeSubType, zoneNumber, streetNumber,
				buildingNumber, pinCode, unitNumber, isStoreBalaceAlertEnabled, cutoffBalance
				// Add more values here if needed
		};
	}

	private static String getStoreStatus(StoreFetch storeProfile) {
		if (Boolean.TRUE.equals(storeProfile.getIsDeleted())) {
			return "DELETED";
		} else if (Boolean.TRUE.equals(storeProfile.getIsActive())) {
			return "ACTIVE";
		} else {
			return "INACTIVE";
		}
	}

}
