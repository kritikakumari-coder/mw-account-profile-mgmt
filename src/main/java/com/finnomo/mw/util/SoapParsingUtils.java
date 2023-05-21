package com.finnomo.mw.util;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.util.Date;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.finnomo.mw.constants.CustomerPartyConstants;
import com.finnomo.mw.dto.RidDetailsDTO;
import com.finnomo.mw.model.ServiceResponseAndDataModel;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SoapParsingUtils {

	private static final String SND_NAME = "sndName";
	private static final String TRD_NAME = "trdName";
	private static final String FRT_NAME = "frtName";
	private static final String CHARACTERISTIC_TAG = "v12:CharacteristicsValue";
	private static final String CHARACTERISTIC_ATTR = "characteristicName";
	private static final String VALUE_TAG = "v12:Value";

	public static ServiceResponseAndDataModel parseResponse(String responseSoapHeader) {

		ServiceResponseAndDataModel responseHeaderModel = new ServiceResponseAndDataModel();

		try {
			String reasonCode = getValueFromHeader(responseSoapHeader, "v11:ReasonCode");
			reasonCode = StringUtils.isBlank(reasonCode) ? getValueFromHeader(responseSoapHeader, "v14:ReasonCode")
					: reasonCode;

			String message = getValueFromHeader(responseSoapHeader, "v11:Message");
			message = StringUtils.isBlank(message) ? getValueFromHeader(responseSoapHeader, "v14:Message") : message;

			String cid = getValueFromHeader(responseSoapHeader, "v1:ConversationID");
			cid = StringUtils.isBlank(cid) ? getValueFromHeader(responseSoapHeader, "v14:ConversationID") : cid;
			cid = StringUtils.isBlank(cid) ? getValueFromHeader(responseSoapHeader, "v12:ID") : cid;
			responseHeaderModel.setReasonCode(reasonCode);
			responseHeaderModel.setMessage(message);
			responseHeaderModel.setCorrelation(cid);
		} catch (Exception ex) {
			responseHeaderModel.setReasonCode(CustomerPartyConstants.FAIL_REASON_CODE);
			responseHeaderModel.setMessage(CustomerPartyConstants.FAIL_REASON_DESCRIPTION);
		}
		return responseHeaderModel;

	}

	public static String getValueFromHeader(String str, String key) {
		if (StringUtils.containsNone(str, key))
			return null;
		int first = str.indexOf(key);
		int start = str.indexOf('>', first);
		int end = str.indexOf('<', first);
		if (start < 0 || end < 0 || start > end)
			return null;
		return str.substring(start + 1, end);
	}

	private static void setOtherNames(String characteristicsXml, RidDetailsDTO qidDetails) {
		try {
			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			DocumentBuilder builder = factory.newDocumentBuilder();
			ByteArrayInputStream input = new ByteArrayInputStream(characteristicsXml.getBytes(StandardCharsets.UTF_8));
			Document document = builder.parse(input);

			NodeList nList = document.getElementsByTagName(CHARACTERISTIC_TAG);

			for (int temp = 0; temp < nList.getLength(); temp++) {
				Node nNode = nList.item(temp);
				Element eElement = (Element) nNode;
				if (Boolean.TRUE.equals(eElement.hasAttribute(CHARACTERISTIC_ATTR))) {
					if (eElement.getAttribute(CHARACTERISTIC_ATTR).equalsIgnoreCase(SND_NAME)) {
						qidDetails.setSndName(eElement.getElementsByTagName(VALUE_TAG).item(0).getTextContent());
					} else if (eElement.getAttribute(CHARACTERISTIC_ATTR).equalsIgnoreCase(TRD_NAME)) {
						qidDetails.setTrdName(eElement.getElementsByTagName(VALUE_TAG).item(0).getTextContent());
					} else if (eElement.getAttribute(CHARACTERISTIC_ATTR).equalsIgnoreCase(FRT_NAME)) {
						qidDetails.setFrtName(eElement.getElementsByTagName(VALUE_TAG).item(0).getTextContent());
					}
				}
			}
		} catch (Exception e) {
			log.info("OtherNames not available for qid : {} ", qidDetails.getId());
		}
	}

	private static Date getTimeFromDateString(String date) {
		String[] acceptedFormats = { "MM/dd/yyyy", "dd/MM/yyyy", "dd/MM/yyyy HH:mm", "dd/MM/yyyy HH:mm:ss" };
		Date date1 = null;
		try {
			date1 = DateUtils.parseDate(date, acceptedFormats);
		} catch (ParseException e) {
			e.printStackTrace();
		}
		return date1;
	}

}