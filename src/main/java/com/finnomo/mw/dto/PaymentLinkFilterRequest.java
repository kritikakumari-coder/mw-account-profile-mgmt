package com.finnomo.mw.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.ToString;

import java.util.Calendar;
import java.util.Date;

@Data
public class PaymentLinkFilterRequest {
    private String status;

    private String requestType;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "UTC")
    private Date startDate;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "UTC")
    private Date endDate;

    // Validation method
    public void validate() {
        if (hasDateFilter() && startDate.after(endDate)) {
            throw new IllegalArgumentException("Start date must be before end date");
        }
    }


    public boolean hasStatusFilter() {
        return status != null && !status.trim().isEmpty();
    }

    public boolean hasRequestTypeFilter() {
        return requestType != null && !requestType.trim().isEmpty();
    }

    public boolean hasDateFilter() {
        return startDate != null && endDate != null;
    }

    public Date getEndDateWithTime() {
        if(endDate == null) return null;
        Calendar cal = Calendar.getInstance();
        cal.setTime(endDate);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        return cal.getTime();
    }
}