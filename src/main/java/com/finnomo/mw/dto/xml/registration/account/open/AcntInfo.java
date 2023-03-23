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
@XmlType(propOrder = {"acntId", "acntBnkd", "ccy", "dfltAcnt"})
@XmlAccessorType(XmlAccessType.FIELD)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AcntInfo {

    @XmlElement(name = "AcntId")
    private AcntId acntId;
    @XmlElement(name = "AcntBnkd")
    private Boolean acntBnkd;
    @XmlElement(name = "Ccy")
    private String ccy;
    @XmlElement(name = "DfltAcnt")
    private Boolean dfltAcnt;

}
