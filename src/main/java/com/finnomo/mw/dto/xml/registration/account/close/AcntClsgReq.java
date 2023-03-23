package com.finnomo.mw.dto.xml.registration.account.close;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@XmlType(propOrder = { "msgId", "prtcpntId", "acntId" })
@XmlAccessorType(XmlAccessType.FIELD)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AcntClsgReq {

	@XmlElement(name = "MsgId")
	private MsgId msgId;
	@XmlElement(name = "PrtcpntId")
	private String prtcpntId;
	@XmlElement(name = "AcntId")
	private AcntId acntId;

}
