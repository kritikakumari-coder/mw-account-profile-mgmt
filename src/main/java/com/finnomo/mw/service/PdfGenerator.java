package com.finnomo.mw.service;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.color.PDColor;
import org.apache.pdfbox.pdmodel.graphics.color.PDDeviceRGB;

public interface PdfGenerator<T> {

	static final int MAX_ROWS_PER_PAGE = 2; // Adjust as needed

	public void generatePdf(List<T> employees, OutputStream outputStream) throws IOException;

	public void drawTable(PDPageContentStream contentStream, List<T> employees, int index) throws IOException;

	default void addTableRow(PDPageContentStream contentStream, float margin, float yPosition, float[] columnWidths,
			boolean isHeader, boolean isEvenRow, String[] rowData) throws IOException {
		float xPosition = margin;
		float rowHeight = 20;
		xPosition = margin;
		for (int i = 0; i < rowData.length; i++) {
			// Define colors
			PDColor headerColor = new PDColor(new float[] { 41 / 255f, 128 / 255f, 186 / 255f }, PDDeviceRGB.INSTANCE);
			PDColor evenBackgroundColor = new PDColor(new float[] { 245 / 255f, 245 / 255f, 245 / 255f },
					PDDeviceRGB.INSTANCE);
			PDColor rowTextColor = new PDColor(new float[] { 83 / 255f, 83 / 255f, 83 / 255f }, PDDeviceRGB.INSTANCE);
			PDColor backgroundColor = new PDColor(new float[] { 255 / 255f, 255 / 255f, 255 / 255f },
					PDDeviceRGB.INSTANCE);
			// Set background color to blue for header cells
			if (isHeader) {
				contentStream.setNonStrokingColor(headerColor);
				contentStream.addRect(xPosition, yPosition - rowHeight, columnWidths[i], rowHeight);
				contentStream.fill();
			} else {
				// Alternate background color for non-header rows

				contentStream.setNonStrokingColor(isEvenRow ? evenBackgroundColor : backgroundColor);

				contentStream.addRect(xPosition, yPosition - rowHeight, columnWidths[i], rowHeight);
				contentStream.fill();
			}
			contentStream.setNonStrokingColor(isHeader ? backgroundColor : rowTextColor);

			contentStream.beginText();
			contentStream.setFont(PDType1Font.HELVETICA, 4);
			contentStream.newLineAtOffset(xPosition + 2, yPosition - 12); // Adjust text offset for better alignment
			contentStream.showText(rowData[i]);
			contentStream.endText();
			xPosition += columnWidths[i];
		}
	}

}
