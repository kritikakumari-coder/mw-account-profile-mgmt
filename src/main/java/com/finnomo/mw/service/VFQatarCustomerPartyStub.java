package com.finnomo.mw.service;

import org.apache.axis2.AxisFault;
import org.apache.commons.lang3.StringUtils;

import com.one97.mobilemoney.soap.data.objects.CustomerPartyInterfaceSOAP11HTTPBindingQSServiceStub;

public class VFQatarCustomerPartyStub {
	private VFQatarCustomerPartyStub() {
	}

	private static VFQatarCustomerPartyStub accountAdjstub_ = null;

	public static VFQatarCustomerPartyStub getInstance() {
		if (accountAdjstub_ == null)
			return accountAdjstub_ = createStub();
		return accountAdjstub_;
	}

	private static synchronized VFQatarCustomerPartyStub createStub() {
		if (accountAdjstub_ == null)
			accountAdjstub_ = new VFQatarCustomerPartyStub();
		return accountAdjstub_;
	}

	public CustomerPartyInterfaceSOAP11HTTPBindingQSServiceStub geCustomerPartyStub(String url) {
		return getAdjustmentStub(url);
	}

	private CustomerPartyInterfaceSOAP11HTTPBindingQSServiceStub getAdjustmentStub(String url) {
		CustomerPartyInterfaceSOAP11HTTPBindingQSServiceStub authenticationStub = null;
		if (!StringUtils.isEmpty(url)) {
			try {
				authenticationStub = new CustomerPartyInterfaceSOAP11HTTPBindingQSServiceStub(url);
				return authenticationStub;
			} catch (AxisFault e) {
				e.printStackTrace();
			}
		}
		return authenticationStub;
	}

}
