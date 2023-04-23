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
@XmlType(propOrder = {"mobNb", "ctryCd"})
@XmlAccessorType(XmlAccessType.FIELD)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Address {

    @XmlElement(name = "CtryCd")
    private String ctryCd;
    @XmlElement(name = "MobNb")
    private String mobNb;

}
