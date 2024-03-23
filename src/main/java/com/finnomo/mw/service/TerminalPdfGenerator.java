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
import com.finnomo.mw.dto.TerminalDTO;

@Service(value = ApplicationConstants.DOWNLOAD_TERMINAL+"pdf")
public class TerminalPdfGenerator implements PdfGenerator<TerminalDTO> {

	@Override
	public void generatePdf(List<TerminalDTO> employees, OutputStream outputStream) throws IOException {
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
	public void drawTable(PDPageContentStream contentStream, List<TerminalDTO> terminals, int index)
			throws IOException {
		// Define column widths and positions
		float[] columnWidths = new float[23];
		Arrays.fill(columnWidths, 35.0f);
		float tableTopY = PDRectangle.A4.getHeight() - 50; // Adjust this value as needed
		float margin = 20;
		float rowHeight = 20;
		boolean isEvenPage = index % 2 == 0;
		if (index == 0) {
			// Add title
			contentStream.beginText();
			contentStream.setFont(PDType1Font.HELVETICA_BOLD, 16);
			contentStream.newLineAtOffset(margin, tableTopY + 20); // Adjust position for title
			contentStream.showText("Terminal Details");
			contentStream.endText();
		}
		// Add header row
		addTableRow(contentStream, margin, tableTopY, columnWidths, true, true, getHeaders());

		// Add data rows
		float yPosition = tableTopY - rowHeight;
		for (TerminalDTO terminal : terminals) {
			addTableRow(contentStream, margin, yPosition, columnWidths, false, isEvenPage, getValues(terminal));
			yPosition -= rowHeight;
			isEvenPage = !isEvenPage;
		}

	}

	private static String[] getHeaders() {
		return new String[] { "ORGANIZATION_ID", "ORGANIZATION_NAME", "STORE_ID", "STORE_NAME", "TERMINAL_ID",
				"TERMINAL_NAME", "STATUS", "ADDRESS", "LATITUDE", "LONGITUDE", "SSM_COORDINATES", "CREATED_DATE_TIME",
				"LAST_UPDATED_DATE_TIME", "CREATED_AGENT_NAME", "CREATED_AGENTID", "USER_NAME", "TERMINAL_CATEGORY",
				"POS_MODEL", "MSISDN", "SIM_NUMBER", "POS_DEVICE_ID", "REFUND", "IP_ADDRESS"
				// Add more headers here if needed
		};

	}

	private static String[] getValues(TerminalDTO terminal) {
		String terminalId = terminal.getTerminalId() != null ? String.valueOf(terminal.getTerminalId()) : "";
		String terminalName = terminal.getTerminalName() != null ? terminal.getTerminalName() : "";
		String parentOrganizationId = terminal.getParentOrganizationId() != null
				? String.valueOf(terminal.getParentOrganizationId())
				: "";
		String status = terminal.getStatus() != null ? terminal.getStatus().toString() : "";
		String ssmLatitude = terminal.getSsmLatitude() != null ? terminal.getSsmLatitude() : "";
		String ssmLongitude = terminal.getSsmLongitude() != null ? terminal.getSsmLongitude() : "";
		String ssmAddress = terminal.getSsmAddress() != null ? terminal.getSsmAddress() : "";
		String ssmCoordinates = terminal.getSsmCoordinates() != null ? terminal.getSsmCoordinates() : "";
		String lastUpdatedDate = terminal.getLastUpdatedDate() != null ? terminal.getLastUpdatedDate().toString() : "";
		String createdDate = terminal.getCreatedDate() != null ? terminal.getCreatedDate().toString() : "";
		String createdAgentId = terminal.getCreatedAgentId() != null ? terminal.getCreatedAgentId() : "";
		String createdAgentName = terminal.getCreatedAgentName() != null ? terminal.getCreatedAgentName() : "";
		String terminalCategory = terminal.getTerminalCategory() != null ? terminal.getTerminalCategory().toString()
				: "";
		String userName = terminal.getUserName() != null ? terminal.getUserName() : "";
		String storeId = terminal.getStoreId() != null ? String.valueOf(terminal.getStoreId()) : "";

		String storeName = terminal.getStoreName() != null ? terminal.getStoreName() : "";
		String enableRefund = terminal.getEnableRefund() != null ? terminal.getEnableRefund().toString() : "";
		String posModel = terminal.getPosModel() != null ? terminal.getPosModel().toString() : "";
		String simNumber = terminal.getSimNumber() != null ? terminal.getSimNumber() : "";
		String posDeviceId = terminal.getPosDeviceId() != null ? terminal.getPosDeviceId() : "";
		String msisdn = terminal.getMsisdn() != null ? terminal.getMsisdn() : "";

		return new String[] { parentOrganizationId, "o", storeId, storeName, terminalId, terminalName, status, ssmAddress,
				ssmLatitude, ssmLongitude, ssmCoordinates, createdDate, lastUpdatedDate, createdAgentName,
				createdAgentId, userName, terminalCategory, posModel, msisdn, simNumber, posDeviceId, enableRefund, };
	}

}
