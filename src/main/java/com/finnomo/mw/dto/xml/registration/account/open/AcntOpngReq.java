package com.finnomo.mw.dto.xml.registration.account.open;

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
@XmlType(propOrder = {"msgId", "prtcpntId", "cstmrId", "acntInfo"})
@XmlAccessorType(XmlAccessType.FIELD)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AcntOpngReq {

    @XmlElement(name = "MsgId")
    private MsgId msgId;
    @XmlElement(name = "PrtcpntId")
    private String prtcpntId;
    @XmlElement(name = "CstmrId")
    private CstmrId cstmrId;
    @XmlElement(name = "AcntInfo")
    private AcntInfo acntInfo;

}
