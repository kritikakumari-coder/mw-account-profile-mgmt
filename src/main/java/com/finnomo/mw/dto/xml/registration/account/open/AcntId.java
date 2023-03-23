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
@XmlType(propOrder = {"mblOrSvc", "acntTp", "rgstrtnCd"})
@XmlAccessorType(XmlAccessType.FIELD)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AcntId {

    @XmlElement(name = "MblOrSvc")
    private String mblOrSvc;
    @XmlElement(name = "AcntTp")
    private String acntTp;
    @XmlElement(name = "RgstrtnCd")
    private String rgstrtnCd;

}
