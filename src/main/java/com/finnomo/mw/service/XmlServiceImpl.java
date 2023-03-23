package com.finnomo.mw.service;

import java.io.StringWriter;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.SignatureException;
import java.time.LocalDateTime;
import java.util.Base64;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.namespace.QName;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.CBConstants;
import com.finnomo.mw.dto.Envelope;
import com.finnomo.mw.dto.XmlRequestDTO;
import com.finnomo.mw.dto.xml.registration.account.close.AcntClsgReq;
import com.finnomo.mw.dto.xml.registration.account.open.AcntOpngReq;
import com.finnomo.mw.dto.xml.registration.record.close.CstmrClsgReq;
import com.finnomo.mw.dto.xml.registration.record.open.CstmrOpngReq;
import com.finnomo.mw.model.RequestResponseLogger;
import com.finnomo.mw.repo.RequestResponseLoggerRepository;

@Service
public class XmlServiceImpl implements XmlService {

	private static final Logger log = LoggerFactory.getLogger("QCBLogs");

	@Autowired
	RequestResponseLoggerRepository mwRequestResponseRepository;
	@Autowired
	private PrivateKey privateKey;

	@Value("${qcb.msisdn.prefix}")
	private String qcbMsisdnPrefix;

	@Override
	public String generateRegistrationRequest(XmlRequestDTO xmlRequestDTO) {

		log.info("Generate Registration Request Id :{}", xmlRequestDTO.getRequestId());

		Object document;
		Object address;
		Object cstmrId;
		Object cstmrInfo;
		Object msgId;
		Object acntInfo;
		Object acntId;
		switch (xmlRequestDTO.getRequestType()) {
		case RECORD_OPENING:
			msgId = com.finnomo.mw.dto.xml.registration.record.open.MsgId.builder()
					.id(xmlRequestDTO.getMessageId()).creDtTm(xmlRequestDTO.getMessageCreateDateTime()).build();
			address = com.finnomo.mw.dto.xml.registration.record.open.Address.builder()
					.mobNb(qcbMsisdnPrefix + xmlRequestDTO.getMobileNumber()).ctryCd(xmlRequestDTO.getCountryCode())
					.build();
			cstmrId = com.finnomo.mw.dto.xml.registration.record.open.CstmrId.builder()
					.id(xmlRequestDTO.getQcbCustomerId()).idTp(xmlRequestDTO.getCustomerIdType())
					.idIssngCtryCd(xmlRequestDTO.getCustomerIdIssuingCountryCode()).build();
			cstmrInfo = com.finnomo.mw.dto.xml.registration.record.open.CstmrInfo.builder()
					.cstmrId((com.finnomo.mw.dto.xml.registration.record.open.CstmrId) cstmrId)
					.cstmrNm(xmlRequestDTO.getCustomerName()).cstmrTp(xmlRequestDTO.getCustomerType())
					.dobOrRegDt(xmlRequestDTO.getCustomerRegDate()).build();
			CstmrOpngReq cstmrOpngReq = CstmrOpngReq.builder()
					.msgId((com.finnomo.mw.dto.xml.registration.record.open.MsgId) msgId)
					.prtcpntId(xmlRequestDTO.getParticipantId())
					.cstmrInfo((com.finnomo.mw.dto.xml.registration.record.open.CstmrInfo) cstmrInfo)
					.address((com.finnomo.mw.dto.xml.registration.record.open.Address) address).build();
			document = com.finnomo.mw.dto.xml.registration.record.open.Document.builder()
					.cstmrOpngReq(cstmrOpngReq).build();
			break;
		case RECORD_CLOSING:
			msgId = com.finnomo.mw.dto.xml.registration.record.close.MsgId.builder().id(xmlRequestDTO.getMessageId())
					.creDtTm(xmlRequestDTO.getMessageCreateDateTime()).build();
			cstmrId = com.finnomo.mw.dto.xml.registration.record.close.CstmrId.builder()
					.id(xmlRequestDTO.getQcbCustomerId()).idTp(xmlRequestDTO.getCustomerIdType())
					.idIssngCtryCd(xmlRequestDTO.getCustomerIdIssuingCountryCode()).build();
			CstmrClsgReq cstmrClsgReq = CstmrClsgReq.builder()
					.msgId((com.finnomo.mw.dto.xml.registration.record.close.MsgId) msgId)
					.cstmrId((com.finnomo.mw.dto.xml.registration.record.close.CstmrId) cstmrId)
					.prtcpntId(xmlRequestDTO.getParticipantId()).build();
			document = com.finnomo.mw.dto.xml.registration.record.close.Document.builder().cstmrClsgReq(cstmrClsgReq)
					.build();
			break;
		case ACCOUNT_OPENING:
			msgId = com.finnomo.mw.dto.xml.registration.account.open.MsgId.builder()
			.id(xmlRequestDTO.getMessageId()).creDtTm(xmlRequestDTO.getMessageCreateDateTime()).build();
			cstmrId = com.finnomo.mw.dto.xml.registration.account.open.CstmrId.builder()
					.id(xmlRequestDTO.getQcbCustomerId()).idTp(xmlRequestDTO.getCustomerIdType())
					.idIssngCtryCd(xmlRequestDTO.getCustomerIdIssuingCountryCode()).build();
			acntId = com.finnomo.mw.dto.xml.registration.account.open.AcntId.builder()
					.mblOrSvc(xmlRequestDTO.getAccountServiceNumber()).acntTp(xmlRequestDTO.getAccountType())
					.rgstrtnCd(xmlRequestDTO.getAccountRegistrationCode()).build();
			acntInfo = com.finnomo.mw.dto.xml.registration.account.open.AcntInfo.builder()
					.acntId((com.finnomo.mw.dto.xml.registration.account.open.AcntId) acntId)
					.acntBnkd(xmlRequestDTO.getAccountIsBanked()).ccy(xmlRequestDTO.getAccountCurrency())
					.dfltAcnt(xmlRequestDTO.getAccountIsDefault()).build();
			AcntOpngReq acntOpngReq = AcntOpngReq.builder()
					.msgId((com.finnomo.mw.dto.xml.registration.account.open.MsgId) msgId)
					.prtcpntId(xmlRequestDTO.getParticipantId())
					.cstmrId((com.finnomo.mw.dto.xml.registration.account.open.CstmrId) cstmrId)
					.acntInfo((com.finnomo.mw.dto.xml.registration.account.open.AcntInfo) acntInfo).build();
			document = com.finnomo.mw.dto.xml.registration.account.open.Document.builder()
					.acntOpngReq(acntOpngReq).build();
			break;
		case ACCOUNT_CLOSING:
			msgId = com.finnomo.mw.dto.xml.registration.account.close.MsgId.builder().id(xmlRequestDTO.getMessageId())
					.creDtTm(xmlRequestDTO.getMessageCreateDateTime()).build();
			acntId = com.finnomo.mw.dto.xml.registration.account.close.AcntId.builder()
					.mblOrSvc(xmlRequestDTO.getAccountServiceNumber()).acntTp(xmlRequestDTO.getAccountType())
					.rgstrtnCd(xmlRequestDTO.getAccountRegistrationCode()).build();
			AcntClsgReq acntClsgReq = AcntClsgReq.builder()
					.msgId((com.finnomo.mw.dto.xml.registration.account.close.MsgId) msgId)
					.prtcpntId(xmlRequestDTO.getParticipantId())
					.acntId((com.finnomo.mw.dto.xml.registration.account.close.AcntId) acntId).build();
			document = com.finnomo.mw.dto.xml.registration.account.close.Document.builder().acntClsgReq(acntClsgReq)
					.build();
			break;
		default:
			return CBConstants.INVALID_REQUEST;

		}

		String xmlData = getXmlData(xmlRequestDTO.getRequestId(), xmlRequestDTO.getRequestType().getValue(),
				CBConstants.QCB_REGISTRATION_FORMAT, document);

		// qcb request logging
		RequestResponseLogger qcbXmlRequestLogger = RequestResponseLogger.builder()
				.customerId(xmlRequestDTO.getCustomerId()).participantId(xmlRequestDTO.getParticipantId())
				.messageId(xmlRequestDTO.getMessageId()).requestBody(xmlData).requestId(xmlRequestDTO.getRequestId())
				.requestType(xmlRequestDTO.getRequestType().getValue()).build();
		try {
			mwRequestResponseRepository.save(qcbXmlRequestLogger);
		} catch (Exception e) {
			log.error("Error occured while logRequest :{}", ExceptionUtils.getStackTrace(e));
		}

		return xmlData;
	}

	private String getXmlData(String id, String type, String format, Object o) {
		try {
			JAXBContext jaxbContext = JAXBContext.newInstance(o.getClass());
			Marshaller m = jaxbContext.createMarshaller();

			// To format XML
			m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
			m.setProperty(Marshaller.JAXB_FRAGMENT, true);

			StringWriter sw = new StringWriter();
			m.marshal(o, sw);

			return getXmlDataEnvelope(id, type, format, sw.toString());

		} catch (JAXBException e) {
			log.error(CBConstants.EXCEPTION_LOG, ExceptionUtils.getStackTrace(e));
		}
		return "";
	}

	private String getXmlDataEnvelope(String id, String type, String format, String content) {
		try {
			LocalDateTime ldt = LocalDateTime.now();
			String time = ldt.withNano(0).toString();

			Envelope envelope = new Envelope();
			envelope.setId(id);
			envelope.setDate(time);
			envelope.setFormat(format);
			envelope.setSignature(generatingMessageHash(content, time));
			envelope.setType(type);
			envelope.setContent("<![CDATA[" + content + "]]>");

			JAXBContext jaxbContext = JAXBContext.newInstance(Envelope.class);
			Marshaller m = jaxbContext.createMarshaller();

			JAXBElement<Envelope> envelopeElement = new JAXBElement<>(
					new QName("urn:ats:mpc:envelope", "envelope", "ps"), Envelope.class, envelope);

			StringWriter sw = new StringWriter();

			// To format XML
			m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
			m.marshal(envelopeElement, sw);

			return sw.toString().replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&").replace("&quot;",
					"\"");

		} catch (Exception e) {
			log.error(CBConstants.EXCEPTION_LOG, ExceptionUtils.getStackTrace(e));
		}
		return "";
	}

	private String generatingMessageHash(String content, String time)
			throws NoSuchAlgorithmException, InvalidKeyException, SignatureException {

		Signature signature = Signature.getInstance("SHA256withRSA");
		signature.initSign(privateKey);
		byte[] messageBytes = (content + time).getBytes();
		signature.update(messageBytes);
		byte[] digitalSignature = signature.sign();
		byte[] dataToSend = Base64.getEncoder().encode(digitalSignature);
		return new String(dataToSend);
	}

}
