package com.finnomo.mw.service;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.CustomerAddressDTO;
import com.finnomo.mw.dto.Store;
import com.finnomo.mw.dto.StoreFetch;

@Service(value = ApplicationConstants.DOWNLOAD_STORE+"pdf")
public class StorePdfGenerator implements PdfGenerator<Store> {

	@Override
	public void generatePdf(List<Store> employees, OutputStream outputStream) throws IOException {
		try (PDDocument document = new PDDocument()) {
			int pageCount = (int) Math.ceil((double) employees.size() / MAX_ROWS_PER_PAGE);
			for (int i = 0; i < pageCount; i++) {
				PDPage page = new PDPage(PDRectangle.A4);
				document.addPage(page);
				PDPageContentStream contentStream = new PDPageContentStream(document, page);

				int startIndex = i * MAX_ROWS_PER_PAGE;
				int endIndex = Math.min((i + 1) * MAX_ROWS_PER_PAGE, employees.size());

				drawTable(contentStream, employees.subList(startIndex, endIndex), i);

				contentStream.close();
			}

			document.save(outputStream);
		}

	}

	@Override
	public void drawTable(PDPageContentStream contentStream, List<Store> stores, int index) throws IOException {
		// Define column widths and positions
		float[] columnWidths = new float[15];
		Arrays.fill(columnWidths, 35.0f);
//		float[] columnWidths = { 150, 100, 100, 100 };
		float tableTopY = PDRectangle.A4.getHeight() - 30; // Adjust this value as needed
		float margin = 20;
		float rowHeight = 20;
		boolean isEvenPage = index % 2 == 0;
		if (index == 0) {
			// Add title
			contentStream.beginText();
			contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
			contentStream.newLineAtOffset(margin, tableTopY + 20); // Adjust position for title
			contentStream.showText("Store Details");
			contentStream.endText();
		}
		// Add header row
		addTableRow(contentStream, margin, tableTopY, columnWidths, true, true, getHeaders());

		// Add data rows
		float yPosition = tableTopY - rowHeight;
		for (Store store : stores) {
			addTableRow(contentStream, margin, yPosition, columnWidths, false, isEvenPage, getValues(store));
			yPosition -= rowHeight;
			isEvenPage = !isEvenPage;
		}

	}

	private static String[] getHeaders() {

		return new String[] { "storeId", "storeName", "Location", "Email Id", "Id Number", "Mobile Number",
				"organization Name", "Status", "Outlet Level", "Outlet Type", "Zone Number", "Street Number",
				"Building Number", "PO Box", "Unit Number"
				// Add more headers here if needed
		};
	}

	private static String[] getValues(Store store) {
		StoreFetch storeData = store.getStoreProfile();
		CustomerAddressDTO storeAddress = store.getStoreAddress();

		String storeId = storeData.getStoreId() != null ? String.valueOf(storeData.getStoreId()) : "";
		String storeName = storeData.getStoreName() != null ? storeData.getStoreName() : "";
		String storeEmailId = storeData.getStoreEmailId() != null ? storeData.getStoreEmailId() : "";
		String idNo = storeData.getResidentId() != null ? storeData.getResidentId() : "";
		String mobile = storeData.getMobile() != null ? storeData.getMobile() : "";
		String organizationName = storeData.getOrganizationName() != null ? storeData.getOrganizationName() : "";
		String status = getStoreStatus(storeData);
		String storeLevel = storeData.getStoreLevel() != null ? storeData.getStoreLevel() : "";
		String storeType = storeData.getStoreType() != null ? storeData.getStoreType() : "";
		String zoneNumber = storeAddress.getZoneNumber() != null ? storeAddress.getZoneNumber() : "";
		String streetNumber = storeAddress.getCustomerStreet() != null ? storeAddress.getCustomerStreet() : "";
		String buildingNumber = storeAddress.getBuildingNumber() != null ? storeAddress.getBuildingNumber() : "";
		String pinCode = storeAddress.getCustomerPinCode() != null ? storeAddress.getCustomerPinCode() : "";
		String unitNumber = storeAddress.getUnitNumber() != null ? storeAddress.getCustomerPinCode() : "";
		String storeLocation = storeAddress.getCustomerCity() != null ? storeAddress.getCustomerCity() : "";
		return new String[] { storeId, storeName, storeLocation, storeEmailId, idNo, mobile, organizationName, status,
				storeLevel, storeType, zoneNumber, streetNumber, buildingNumber, pinCode, unitNumber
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
