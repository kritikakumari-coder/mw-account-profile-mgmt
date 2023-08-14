package com.finnomo.mw.util;

import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public interface AmountUtility {

    static Double convertAmount(String amount) {
        //MM-3410 fix
        amount = StringUtils.isBlank(amount) ? "0.000":amount;
        amount = amount.replaceAll("\"", "").replaceAll(",", "").trim();
        return StringUtils.isBlank(amount) ? 0.000
                : BigDecimal.valueOf(Double.valueOf(amount)).setScale(2, RoundingMode.HALF_EVEN).doubleValue();
    }
}