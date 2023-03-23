package com.finnomo.mw.constants;

public class QCBParameter {
	private QCBParameter() {
	}

	public enum CustomerType {
		PERSON("PER"), BUSINESS("BUSI"), GOVERNMENT_ENTITY("GOV"), PUBLIC_UTILITIES("PU"), MERCHANT("MER"),
		MINOR("MIN"), VISITOR("VIS"), TELLER("TELLER"), VISGCC("VISGCC"),
		VISNONGCC("VISNONGCC")/* forgccid and passport */;

		private String value;

		private CustomerType(String value) {
			this.value = value;
		}

		public String getValue() {
			return value;
		}
	}

	public enum IdentificationType {
		QID("NIDN"), PASSPORT("PPT"), COMMERCIAL_REGISTRATION_NUMBER("CRNO"), GCCID("GCCI");// eKYC

		private String value;

		private IdentificationType(String value) {
			this.value = value;
		}

		public String getValue() {
			return value;
		}
	}




	public enum AccountType {
		MOBILE_NUMBER("M"), SERVICE_NUMBER("C");

		private String value;

		private AccountType(String value) {
			this.value = value;
		}

		public String getValue() {
			return value;
		}
	}

}
