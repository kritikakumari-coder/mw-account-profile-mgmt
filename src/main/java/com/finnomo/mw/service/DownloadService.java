/**
 * 
 */
package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.data.domain.Pageable;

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

			
		} catch (Exception e) {

		}
	}

}
