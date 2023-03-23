package com.finnomo.mw.dto.xml.registration.record.open;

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
@XmlType(propOrder = {"cstmrId", "cstmrTp", "cstmrNm", "dobOrRegDt"})
@XmlAccessorType(XmlAccessType.FIELD)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CstmrInfo {

    @XmlElement(name = "CstmrId")
    private CstmrId cstmrId;
    @XmlElement(name = "CstmrTp")
    private String cstmrTp;
    @XmlElement(name = "CstmrNm")
    private String cstmrNm;
    @XmlElement(name = "DobOrRegDt")
    private String dobOrRegDt;

}
