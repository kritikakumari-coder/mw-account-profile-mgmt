/**
 * 
 */
package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.data.domain.Pageable;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

/**
 * @author shiv1.pandey
 *
 */

public interface DownloadService {

	void download(HttpServletRequest request, String encryptedString, HttpServletResponse response, Pageable pageable);

	default void executeCsvRequest(String csvString, HttpServletResponse responseObject, String fileName) {

		try {
			responseObject.setContentType("text/csv");
			responseObject.setHeader("Content-Disposition", "attachment; filename=" + fileName);
			responseObject.setHeader("Access-Control-Allow-Headers", "*");
			responseObject.setHeader("Access-Control-Expose-Headers",
					"Access-Control-Allow-Origin, Vary, Set-Cookie, Content-Type, Transfer-Encoding, Connection, Content-Disposition");
			responseObject.getWriter().write(csvString);

		} catch (Exception e) {
		}

	}

	default void executePdfRequest(String contentString, HttpServletResponse responseObject, String fileName) {
		try {
			responseObject.setContentType("application/pdf");
			responseObject.setHeader("Content-Disposition", "attachment; filename=" + fileName);
			responseObject.setHeader("Access-Control-Allow-Headers", "*");
			responseObject.setHeader("Access-Control-Expose-Headers",
					"Access-Control-Allow-Origin, Vary, Set-Cookie, Content-Type, Transfer-Encoding, Connection, Content-Disposition");

			// Create PDF document
			Document document = new Document();
			PdfWriter.getInstance(document, responseObject.getOutputStream());
			document.open();

			// Add contentString as a paragraph to the PDF
			document.add(new Paragraph(contentString));

			// Close the document
			document.close();
		} catch (Exception e) {

		}
	}

}
