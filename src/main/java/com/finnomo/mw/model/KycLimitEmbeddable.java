package com.finnomo.mw.model;

import java.io.Serializable;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;

import com.finnomo.mw.enums.KycType;
import com.finnomo.mw.enums.TransactionType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@Builder
public class KycLimitEmbeddable implements Serializable {

	private static final long serialVersionUID = -5292087873491729130L;

	@Enumerated(EnumType.STRING)
	@Column(name = "user_type", columnDefinition = "varchar2(30 char) DEFAULT 'CUSTOMER' CONSTRAINT kyc_limit_user_type CHECK (user_type IN ('CUSTOMER','STORE','ORGANIZATION'))", nullable = false)
	private UserType userType;

	@Enumerated(EnumType.STRING)
	@Column(name = "user_sub_type", columnDefinition = "varchar2(30 char) DEFAULT 'SELF')", nullable = false)
	private UserSubType userSubType;

	@Enumerated(EnumType.STRING)
	@Column(name = "kyc_type", columnDefinition = "varchar2(30 char) DEFAULT 'MINI' CONSTRAINT kyc_limit_kyc_type CHECK (kyc_type IN ('MINI' , 'FULL'))", nullable = false)
	private KycType kycType;

	@Enumerated(EnumType.STRING)
	@Column(name = "txn_type")
	private TransactionType transactionType;

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof KycLimitEmbeddable))
			return false;
		KycLimitEmbeddable that = (KycLimitEmbeddable) o;
		return Objects.equals(getUserType(), that.getUserType())
				&& Objects.equals(getUserSubType(), that.getUserSubType())
				&& Objects.equals(getKycType(), that.getKycType())
				&& Objects.equals(getTransactionType(), that.getTransactionType());
	}

	@Override
	public int hashCode() {
		return Objects.hash(getUserType(), getUserSubType(), getKycType(), getTransactionType());
	}

	public KycLimitEmbeddable(UserType userType, UserSubType userSubType, KycType kycType,
			TransactionType transactionType) {
		super();
		this.userType = userType;
		this.userSubType = userSubType;
		this.kycType = kycType;
		this.transactionType = transactionType;
	}

	protected KycLimitEmbeddable() {
	}

}
