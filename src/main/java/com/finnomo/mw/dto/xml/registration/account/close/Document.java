package com.finnomo.mw.dto.xml.registration.account.close;

import java.util.Date;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@XmlRootElement(name = "Document")
@XmlAccessorType(XmlAccessType.FIELD)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Document {

	@XmlElement(name = "AcntClsgReq")
	private AcntClsgReq acntClsgReq;

	public Document(String msgId, Date msgCreDtTm, String prtcpntId, String mblOrSvc, String acntTp, String rgstrtnCd) {

		this.acntClsgReq = new AcntClsgReq(new MsgId(msgId, msgCreDtTm), prtcpntId,
				new AcntId(mblOrSvc, acntTp, rgstrtnCd));
	}

}
