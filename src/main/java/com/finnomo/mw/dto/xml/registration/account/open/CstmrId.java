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
@XmlType(propOrder = {"id", "idTp", "idIssngCtryCd"})
@XmlAccessorType(XmlAccessType.FIELD)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CstmrId {

    @XmlElement(name = "Id")
    private String id;
    @XmlElement(name = "IdTp")
    private String idTp;
    @XmlElement(name = "IdIssngCtryCd")
    private String idIssngCtryCd;
    
}
