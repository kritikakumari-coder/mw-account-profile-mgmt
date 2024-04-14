package com.finnomo.mw.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;

import org.apache.commons.lang3.StringUtils;

public interface AmountUtility {

	static Double convertAmount(String amount) {
		return StringUtils.isBlank(amount) ? 0.000
				: BigDecimal.valueOf(Double.valueOf(amount)).setScale(2, RoundingMode.HALF_EVEN).doubleValue();
	}

	static Double convertAmount(Double amount) {
		amount = amount != null ? amount : 0.000;
		return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_EVEN).doubleValue();
	}

	static Boolean compareAmount(Double amount1, Double amount2) {
		amount1 = convertAmount(amount1);
		amount2 = convertAmount(amount2);
		return amount1.equals(amount2);
	}

	static Double convertAmount(String amount, int scale) {
		return StringUtils.isBlank(amount) ? 0.000
				: BigDecimal.valueOf(Double.valueOf(amount)).setScale(scale, RoundingMode.HALF_EVEN).doubleValue();
	}

	static Double convertAmount(Double amount, int scale) {
		amount = amount != null ? amount : 0.000;
		return BigDecimal.valueOf(amount).setScale(scale, RoundingMode.HALF_EVEN).doubleValue();
	}

	static Double calculateTotalAmount(Double actualAmount, Double comissionAmount) {
		actualAmount = actualAmount != null ? actualAmount : 0.000;
		comissionAmount = comissionAmount != null ? comissionAmount : 0.000;
		return BigDecimal.valueOf(actualAmount + comissionAmount).setScale(2, RoundingMode.HALF_EVEN).doubleValue();
	}

	static Double calculateTotalAmount(String actualAmount, String comissionAmount) {
		return BigDecimal.valueOf(convertAmount(actualAmount) + convertAmount(comissionAmount))
				.setScale(2, RoundingMode.HALF_EVEN).doubleValue();
	}

	static Double calculateTotalAmount(Double actualAmount, Double fee, Double tax, Double comissionAmount) {
		return BigDecimal.valueOf(
				convertAmount(actualAmount) + convertAmount(comissionAmount) + convertAmount(fee) + convertAmount(tax))
				.setScale(2, RoundingMode.HALF_EVEN).doubleValue();
	}

	static Double calculateTotalReceivableAmount(Double actualAmount, Double fee, Double tax, Double comissionAmount) {
		return BigDecimal.valueOf(
				convertAmount(actualAmount) - convertAmount(comissionAmount) - convertAmount(fee) - convertAmount(tax))
				.setScale(2, RoundingMode.HALF_EVEN).doubleValue();
	}

	static Double calculateTotalAmount(String actualAmount, String fee, String tax, String comission) {
		return BigDecimal.valueOf(
				convertAmount(actualAmount) + convertAmount(fee) + convertAmount(tax) + convertAmount(comission))
				.setScale(2, RoundingMode.HALF_EVEN).doubleValue();
	}

	static Double calculateTotalAmount(String actualAmount, String fee, String tax) {
		return BigDecimal.valueOf(convertAmount(actualAmount) + convertAmount(fee) + convertAmount(tax))
				.setScale(2, RoundingMode.HALF_EVEN).doubleValue();
	}

	static String stripString(String amount) {
		try {
			amount = amount.substring(0, amount.indexOf("."));
			return amount;
		} catch (Exception e) {
			return "0";
		}
	}

	static String getTrimAmount(int length, String amount) {
		if (amount.indexOf('.') < 0) {
			return amount + ".000";
		}
		String str = amount.substring(amount.indexOf('.'));

		if (Arrays.asList(".0", ".00", ".000").contains(str)) {
			return amount.substring(0, amount.indexOf('.')) + ".000";
		} else if (str.length() == 4) {
			return amount;
		} else if (str.length() == 3) {
			return amount.substring(0, amount.indexOf('.')) + str + '0';
		} else if (str.length() == 2) {
			return amount.substring(0, amount.indexOf('.')) + str + "00";
		} else {
			return amount.substring(0, (amount.indexOf('.') + length));
		}
	}

	static String getPGAmount(Double amount) {
		amount = amount * 100;
		return String.valueOf((amount.longValue()));
	}

	static boolean isDouble(String str) {
		try {
			Double.parseDouble(str);
			return true;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	static boolean isInteger(String s) {
		try {
			Integer.parseInt(s);
			return true;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	static Double calculateRemainingSettlementAmount(Double initiatedSettlementAmount, Double pennyDropAmount) {
		initiatedSettlementAmount = initiatedSettlementAmount != null ? initiatedSettlementAmount : 0.000;
		pennyDropAmount = pennyDropAmount != null ? pennyDropAmount : 0.000;
		return BigDecimal.valueOf(initiatedSettlementAmount - pennyDropAmount).setScale(2, RoundingMode.HALF_EVEN)
				.doubleValue();
	}

	static Double calculateTotalCommission(Double fee, Double tax) {
		return BigDecimal.valueOf(convertAmount(fee) + convertAmount(tax)).setScale(2, RoundingMode.HALF_EVEN)
				.doubleValue();
	}
}