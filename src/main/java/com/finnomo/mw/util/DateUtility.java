package com.finnomo.mw.util;

import java.security.SecureRandom;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DateUtility {

	private static final Logger log = LoggerFactory.getLogger("API_Log");

	static SecureRandom rnd = new SecureRandom();
	public static final String DDMMYYYYHHMMSS = "ddMMyyyyHHmmss";
	public static final String DD_MM_YYYY_HHMMSS = "dd-MM-yyyy HH:mm:ss";
	public static final String DD_MM_YYYY = "dd-MM-yyyy";
	public static final String YYYY_MM_DD = "yyyy-MM-dd";
	public static final String YYYYMMDD = "YYYYMMDD";
	public static final String HH_MM_SS = "HHmmss";
	public static final String DDMMYYYY_HHMMSS = "dd/MM/yyyy HH:mm:ss";
	public static final String YYYY_MM_DD_HHMMSS = "yyyy-MM-dd HH:mm:ss";
	public static final String YYYY_MM_DD_T_HHMMSS = "yyyy-MM-dd'T'HH:mm:ss";
	public static final String YYYY_MM_DD_T_HHMMSS_SSS_Z = "YYYY-MM-DD'T'HH:mm:ss.SSS'Z'";
	public static final String YYYY_MM_DD_T_HHMMSS_SSS_XXX = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX";
	public static final String DD_MM_YYYY_HH_MM_SS_AA = "dd-MM-yyyy hh:mm:ss aa";

	private DateUtility() {
	}

	public static String getDateByPattern(String pattern) {
		SimpleDateFormat myDateFormat = new SimpleDateFormat(pattern);
		return myDateFormat.format(new Date());
	}

	public static Timestamp addDays(Timestamp date, int days) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);// w ww. j ava 2 s .co m
		cal.add(Calendar.DATE, days); // minus number would decrement the days return
		return new Timestamp(cal.getTime().getTime());
	}

	/** Date Time Methods **/
	public static String changeDateFormat(Date date) {
		String pattern = DD_MM_YYYY;
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
		return simpleDateFormat.format(date);
	}

	public static String getDateTimeFromPattern(Date date, String pattern) {
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
		return simpleDateFormat.format(date);
	}

	public static String getMysqlDateFromTimestamp(Long longDate) {
		String dateString = null;
		try {
			Date d = new Date(longDate);
			SimpleDateFormat format = new SimpleDateFormat(DD_MM_YYYY_HHMMSS);
			dateString = format.format(d);
		} catch (Exception ex) {
			log.info("Unable to Parse getMysqlDateFromTimestamp :{}", longDate);
		}
		return dateString;
	}
	

	public static String getDateFromLong(Long longDate, String pattern) {
		String dateString = null;
		try {
			Date d = new Date(longDate);
			SimpleDateFormat format = new SimpleDateFormat(pattern);
			dateString = format.format(d);
		} catch (Exception ex) {
			log.info("Unable to Parse getDateFromLong :{}", longDate);
		}
		return dateString;
	}

	public static Date getDateFromString(String dateString) {
		try {
			return new SimpleDateFormat(DD_MM_YYYY).parse(dateString);
		} catch (Exception e) {
			log.info("Unable to Parse getDateFromString :{}", dateString);
		}
		return null;
	}

	public static java.sql.Date getSqlDateFromUtilDate(Date date) {
		return new java.sql.Date(date.getTime());
	}

	public static Timestamp getTimestampFromLong(Long date) {
		try {
			Date d = new Date(date);
			return new Timestamp(d.getTime());
		} catch (Exception e) {
			log.info("Unable to Parse getTimestampFromLong :{}", date);
		}
		return null;
	}

	public static Timestamp getTimestampFromDate(Date date) {
		try {
			return new Timestamp(date.getTime());
		} catch (Exception e) {
			log.info("Unable to Parse getTimestampFromDate :{}", date);
		}
		return null;
	}

	public static Timestamp getTimeStamp(String dateString, String pattern) {
		Timestamp timestamp = null;
		try {
			SimpleDateFormat formatter = new SimpleDateFormat(pattern);
			Date date = formatter.parse(dateString);
			timestamp = new Timestamp(date.getTime());
		} catch (Exception ex) {
			log.info("Unable to Parse getTimeStamp :{}", ExceptionUtils.getStackTrace(ex));
		}
		return timestamp;
	}

	public static String getGEDateFromTimestamp(Long longDate) {
		String dateString = null;
		try {
			Date d = new Date(longDate);
			dateString = new SimpleDateFormat(YYYY_MM_DD).format(d);
		} catch (Exception ex) {
			log.info("Unable to Parse getGEDateFromTimestamp :{}", longDate);
		}
		return dateString;
	}

	public static long getTimestampfromMysqlDate(String mysqlDate) {
		long dateLong = 0;
		try {
			Date d = new SimpleDateFormat(YYYY_MM_DD).parse(mysqlDate);
			dateLong = d.getTime();
		} catch (Exception ex) {
			log.info("Unable to Parse Time Stamp from Date :{}", mysqlDate);
		}
		return dateLong;
	}

	public static Long getTimefromMysqlDate(String mysqlDate, String pattern) {
		long dateLong = 0;
		try {
			Date d = new SimpleDateFormat(pattern).parse(mysqlDate);
			dateLong = d.getTime();
		} catch (Exception ex) {
			log.info("Unable to Parse Time Stamp from Date :{}", mysqlDate);
		}
		return dateLong;
	}

	public static String getTimefromTimestamp(Timestamp timestamp, String pattern) {
		try {
			return new SimpleDateFormat(pattern).format(timestamp);
		} catch (Exception ex) {
			log.info("Time Stamp to string error :{}", timestamp);
		}
		return null;
	}

	public static String getPreviousDayBasedOnDayCount(int dayDiff) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(new Date());
		cal.add(Calendar.DATE, -dayDiff);
		Date dateBeforeXDays = cal.getTime();
		return new SimpleDateFormat(YYYY_MM_DD).format(dateBeforeXDays);

	}

	public static Timestamp getCurrentTimeStamp() {
		java.sql.Date currentDate = new java.sql.Date(System.currentTimeMillis());
		return new Timestamp(currentDate.getTime());
	}

	public static Timestamp getTimeStampFromDayCount(Integer days) {
		Timestamp currentStamp = getCurrentTimeStamp();
		return addDaysToTimeStamp(days, currentStamp);
	}

	public static Timestamp addDaysToTimeStamp(Integer days, Timestamp timestamp) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(timestamp);
		if (days < 0) {
			cal.set(Calendar.SECOND, 59);
			cal.set(Calendar.MINUTE, 59);
			cal.set(Calendar.HOUR_OF_DAY, 23);
		} else {
			cal.set(Calendar.SECOND, 00);
			cal.set(Calendar.MINUTE, 00);
			cal.set(Calendar.HOUR_OF_DAY, 00);
			cal.set(Calendar.MILLISECOND, 00);
		}
		cal.add(Calendar.DAY_OF_WEEK, days);
		timestamp = new Timestamp(cal.getTime().getTime());
		return timestamp;
	}
	public static Long getUTCTimefromStringDate(String mysqlDate, String pattern) {
		try {
			SimpleDateFormat formatter = new SimpleDateFormat(pattern, Locale.US);
			formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
			Date date = formatter.parse(mysqlDate);
			return date.getTime();
		} catch (Exception ex) {
			log.info("Unable to Parse Time Stamp from Date :{}", mysqlDate);
			return 0L;
		}
	}

	public static String getCurrentTxnDateTimeStr() {
		SimpleDateFormat myDateFormat = new SimpleDateFormat(DD_MM_YYYY_HHMMSS);
		return myDateFormat.format(new Date());
	}

	public static String getCurrentTxnDateStr() {
		SimpleDateFormat myDateFormat = new SimpleDateFormat("ddMMyyyy");
		return myDateFormat.format(new Date());
	}

	public static String getCurrentTxnTimeStr() {
		SimpleDateFormat myDateFormat = new SimpleDateFormat("HHmmssHHH");
		return myDateFormat.format(new Date());
	}

	public static String getCurrentTxnTimeStrHHMM() {
		SimpleDateFormat myDateFormat = new SimpleDateFormat("HHmm");
		return myDateFormat.format(new Date());
	}

	public static Timestamp getTimestampBeforeMinutes(int timeInMinutes) {
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.MINUTE, -timeInMinutes);
		return new Timestamp(cal.getTime().getTime());
	}

	public static String getDateBeforeMinutes(int timeInMinutes) {
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.MINUTE, -timeInMinutes);
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DD_MM_YYYY_HH_MM_SS_AA);
		return simpleDateFormat.format(cal.getTime());
	}

	public static long getDaysDifference(Long oldDateStamp, Long newDateStamp) {
		try {
			LocalDate oldDate = new Timestamp(oldDateStamp).toLocalDateTime().toLocalDate();
			LocalDate newDate = new Timestamp(newDateStamp).toLocalDateTime().toLocalDate();
			long daysDiff = ChronoUnit.DAYS.between(oldDate, newDate);
			log.info("DAYS difference between olddate :{} and new date :{} is --> :{}", oldDate, newDate, daysDiff);
			return daysDiff;
		} catch (Exception e) {
			log.info("Error in getDaysDifference :{}", ExceptionUtils.getStackTrace(e));
			return 0L;
		}

	}

	public static boolean isCurrentDate(Timestamp createdOn, Timestamp currentTimeStamp) {

		try {
			LocalDate createOnLcl = createdOn.toLocalDateTime().toLocalDate();
			LocalDate currentTimeLcl = currentTimeStamp.toLocalDateTime().toLocalDate();
			long daysDiff = ChronoUnit.DAYS.between(createOnLcl, currentTimeLcl);
			log.debug("createOnLcl:{}, currentTimeLcl:{}, days:{}", createOnLcl, currentTimeLcl, daysDiff);

			if (createOnLcl.getYear() == currentTimeLcl.getYear() && createOnLcl.getMonth() == currentTimeLcl.getMonth()
					&& (createOnLcl.getDayOfMonth() == currentTimeLcl.getDayOfMonth()))
				return true;

		} catch (Exception e) {
			log.info("Error in isCurrentDate :{}", ExceptionUtils.getStackTrace(e));
		}

		return false;
	}

	public static boolean isCurrentMonth(Timestamp createdOn, Timestamp currentTimeStamp) {

		try {
			LocalDate createOnLcl = createdOn.toLocalDateTime().toLocalDate();
			LocalDate currentTimeLcl = currentTimeStamp.toLocalDateTime().toLocalDate();
			long monthsDiff = ChronoUnit.MONTHS.between(createOnLcl, currentTimeLcl);
			log.debug("createOnLcl:{}, currentTimeLcl:{}, monthsDiff:{}", createOnLcl, currentTimeLcl, monthsDiff);

			if (createOnLcl.getYear() == currentTimeLcl.getYear()
					&& createOnLcl.getMonth() == currentTimeLcl.getMonth())
				return true;
		} catch (Exception e) {
			log.info("Error in isCurrentMonth :{}", ExceptionUtils.getStackTrace(e));
		}

		return false;
	}

	public static boolean isCurrentYr(Timestamp createdOn, Timestamp currentTimeStamp) {

		try {
			LocalDate createOnLcl = createdOn.toLocalDateTime().toLocalDate();
			LocalDate currentTimeLcl = currentTimeStamp.toLocalDateTime().toLocalDate();
			long diffInYears = ChronoUnit.YEARS.between(createOnLcl, currentTimeLcl);
			log.debug("createOnLcl:{}, currentTimeLcl:{}, yrDiff:{}", createOnLcl, currentTimeLcl, diffInYears);

			if (createOnLcl.getYear() == currentTimeLcl.getYear())
				return true;
		} catch (Exception e) {
			log.info("Error in isCurrentYr :{}", ExceptionUtils.getStackTrace(e));
		}

		return false;
	}

	public static long getDiffInYear(Long beforeTimeStamp, Long afterTimeStamp) {

		try {
			LocalDate beforeLocal = new Timestamp(beforeTimeStamp).toLocalDateTime().toLocalDate();
			LocalDate afterLocal = new Timestamp(afterTimeStamp).toLocalDateTime().toLocalDate();
			long diffInYears = ChronoUnit.YEARS.between(beforeLocal, afterLocal);
			log.debug("beforeTimeStamp:{}, afterTimeStamp:{}, yrDiff:{}", beforeLocal, afterLocal, diffInYears);

			return diffInYears;
		} catch (Exception e) {
			log.info("Error in getDiffInYear :{}", ExceptionUtils.getStackTrace(e));
		}

		return -1;
	}

	public static Long getLongFromSQLDate(java.sql.Date sqlDate) {

		try {
			if (sqlDate != null) {
				return sqlDate.getTime();
			} else
				return null;
		} catch (Exception e) {
			log.info("<<<--- UTILITY ERROR while fetching long value of sql date :{} ",
					ExceptionUtils.getStackTrace(e));
			return null;
		}

	}

	public static Long getLongFromTimestamp(Timestamp stamp) {

		try {
			if (stamp != null) {
				return stamp.getTime();
			} else
				return null;
		} catch (Exception e) {
			log.info("<<<--- UTILITY ERROR while fetching long value of TimeStamp :{} ",
					ExceptionUtils.getStackTrace(e));
			return null;
		}

	}

	public static Long getMinuteDiff(Timestamp olderTimeStamp, Timestamp newTimeStamp) {

		try {
			Long timeDiff = ChronoUnit.MINUTES.between(olderTimeStamp.toLocalDateTime(),
					newTimeStamp.toLocalDateTime());
			log.debug("olderTimeStamp:{}, newTimeStamp:{}, timeDiff:{}", olderTimeStamp, newTimeStamp, timeDiff);
			return timeDiff;

		} catch (Exception e) {
			log.info("Error in getMinuteDiff :{}", ExceptionUtils.getStackTrace(e));
		}
		return null;
	}

	public static Timestamp addDaysInTimestamp(long expiryTime, int kycLimitDays) {

		Timestamp expiryTimeStamp = new Timestamp(expiryTime);
		Calendar cal = Calendar.getInstance();
		cal.setTimeInMillis(expiryTimeStamp.getTime());
		cal.add(Calendar.DATE, +kycLimitDays);
		expiryTimeStamp = new Timestamp(cal.getTime().getTime());

		return expiryTimeStamp;
	}

	public static String getReportFileNameTime(String dateFormat, Integer beforeDays) {

		Calendar cal = Calendar.getInstance();
		cal.setTimeInMillis(System.currentTimeMillis());
		cal.add(Calendar.DATE, -beforeDays);

		SimpleDateFormat simpleDateFormat = new SimpleDateFormat(dateFormat);
		return simpleDateFormat.format(cal.getTime());
	}

	public static long getDaysDifference(Timestamp oldDateStamp, Timestamp newDateStamp) {
		try {
			LocalDate oldDate = oldDateStamp.toLocalDateTime().toLocalDate();
			LocalDate newDate = newDateStamp.toLocalDateTime().toLocalDate();
			long daysDiff = ChronoUnit.DAYS.between(oldDate, newDate);
			log.info("DAYS difference between olddate :{} and new date :{} is --> :{}", oldDate, newDate, daysDiff);
			return daysDiff;
		} catch (Exception e) {
			log.info("Error in getDaysDifference :{}", ExceptionUtils.getStackTrace(e));
			return 0L;
		}

	}

	public static long getHourDifference(Long oldDateStamp, Long newDateStamp) {
		try {
			long timeDiff = newDateStamp - oldDateStamp;
			long hourDiff = (timeDiff / (1000 * 60 * 60));
			log.info("HOUR difference between olddate :{} and new date :{} is --> :{}", oldDateStamp, newDateStamp,
					hourDiff);
			return hourDiff;
		} catch (Exception e) {
			log.info("Error in getHourDifference :{}", ExceptionUtils.getStackTrace(e));
			return 0L;
		}

	}

	public static Timestamp getMonthBeginning() {

		Calendar calendar = getCalendarForNow();
		calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMinimum(Calendar.DAY_OF_MONTH));
		setTimeToBeginningOfDay(calendar);
		return new Timestamp(calendar.getTime().getTime());
	}

	public static Timestamp getWeekBeginning() {

		Calendar calendar = getCalendarForNow();
		calendar.set(Calendar.DAY_OF_WEEK, calendar.getActualMinimum(Calendar.DAY_OF_WEEK));
		setTimeToBeginningOfDay(calendar);
		return new Timestamp(calendar.getTime().getTime());
	}

	public static Timestamp getMonthEnd() {

		Calendar calendar = getCalendarForNow();
		calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
		setTimeToEndofDay(calendar);
		return new Timestamp(calendar.getTime().getTime());
	}

	private static Calendar getCalendarForNow() {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(new Date());
		return calendar;
	}

	private static void setTimeToBeginningOfDay(Calendar calendar) {
		calendar.set(Calendar.HOUR_OF_DAY, 0);
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);
	}

	private static void setTimeToEndofDay(Calendar calendar) {
		calendar.set(Calendar.HOUR_OF_DAY, 23);
		calendar.set(Calendar.MINUTE, 59);
		calendar.set(Calendar.SECOND, 59);
		calendar.set(Calendar.MILLISECOND, 999);
	}

	public static String notificationDateTime() {
		Date todayDate = new Date();
		return DateUtility.getDateTimeFromPattern(todayDate, DD_MM_YYYY_HH_MM_SS_AA);
	}

	public static String notificationDateTimeWithDate(Date date) {
		return DateUtility.getDateTimeFromPattern(date, DD_MM_YYYY_HH_MM_SS_AA);
	}

	public static Timestamp getTxnStartDateTimestamp(Long startDateLong) {
		Calendar cal = Calendar.getInstance();
		Date startDate = new Date(startDateLong);
		cal.setTime(startDate);
		cal.set(Calendar.HOUR_OF_DAY, 00);
		cal.set(Calendar.MINUTE, 00);
		cal.set(Calendar.SECOND, 00);
		cal.set(Calendar.MILLISECOND, 00);
		startDate = new Date(cal.getTime().getTime());
		return new Timestamp(startDate.getTime());
	}

	public static Timestamp getTxnEndTimestamp(Long endDateLong) {
		Calendar calendar = Calendar.getInstance();
		Date endDate = new Date(endDateLong);
		calendar.setTime(endDate);
		calendar.set(Calendar.HOUR_OF_DAY, 23);
		calendar.set(Calendar.MINUTE, 59);
		calendar.set(Calendar.SECOND, 59);
		calendar.set(Calendar.MILLISECOND, 59);
		endDate = new Date(calendar.getTime().getTime());
		return new Timestamp(endDate.getTime());
	}

//	public static Date getDateAfterOrBeforeInterval(Date date, Integer interval, TimeUnits timeUnit) {
//		Calendar cal = Calendar.getInstance();
//		cal.setTime(date);
//		switch (timeUnit) {
//		case SECOND:
//			cal.add(Calendar.SECOND, interval);
//			break;
//		case MINUTE:
//			cal.add(Calendar.MINUTE, interval);
//			break;
//		case HOUR:
//			cal.add(Calendar.HOUR, interval);
//			break;
//		case DATE:
//			cal.add(Calendar.DATE, interval);
//			break;
//		case MONTH:
//			cal.add(Calendar.MONTH, interval);
//			break;
//		case YEAR:
//			cal.add(Calendar.YEAR, interval);
//			break;
//		}
//
//		return cal.getTime();
//	}

	public static boolean txnTimeValid(Timestamp transactionDateTime, long thresholdTimeValue) {

		if (transactionDateTime == null)
			return false;

		Long hourDiff = DateUtility.getHourDifference(transactionDateTime.getTime(), System.currentTimeMillis());
		return hourDiff <= thresholdTimeValue;
	}

//	public static DateDetailsDTO startEndDateFind(DateFilter dateFilter) {
//
//		DateDetailsDTO dateDetailsDTO = new DateDetailsDTO();
//
//		if (dateFilter.equals(DateFilter.MONTH)) {
//			dateDetailsDTO.setStartDate(Timestamp.valueOf(
//					LocalDate.now().with(LocalDate.now().with(TemporalAdjusters.firstDayOfMonth())).atStartOfDay()));
//			dateDetailsDTO.setEndDate(Timestamp.valueOf(LocalDateTime.now()));
//		} else if (dateFilter.equals(DateFilter.WEEK)) {
//			dateDetailsDTO.setStartDate(Timestamp
//					.valueOf(LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY)).atStartOfDay()));
//			dateDetailsDTO.setEndDate(Timestamp.valueOf(LocalDateTime.now()));
//		} else if (dateFilter.equals(DateFilter.LAST_MONTH)) {
//			dateDetailsDTO.setStartDate(Timestamp
//					.valueOf(LocalDate.now().minusMonths(1).with(TemporalAdjusters.firstDayOfMonth()).atStartOfDay()));
//			dateDetailsDTO.setEndDate(Timestamp.valueOf(
//					LocalDate.now().minusMonths(1).with(TemporalAdjusters.lastDayOfMonth()).atTime(23, 59, 59, 999)));
//		} else {
//			dateDetailsDTO.setStartDate(Timestamp.valueOf(LocalDate.now().atStartOfDay()));
//			dateDetailsDTO.setEndDate(Timestamp.valueOf(LocalDateTime.now()));
//		}
//		return dateDetailsDTO;
//	}

	public static String getDayOfCurrentMonth() {
		try {
			Date date = new Date();
			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("EEEE");
			return simpleDateFormat.format(date).toUpperCase();
		} catch (Exception ex) {
			log.info("getDayOfCurrentMonth error :{}", ex.getMessage());
		}
		return null;
	}

	public static String getMonthOfCurrentYear() {
		try {
			Date date = new Date();
			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MMMM");
			return simpleDateFormat.format(date).toUpperCase();
		} catch (Exception ex) {
			log.info("getMonthOfCurrentYear error :{}", ex.getMessage());
		}
		return null;

	}

	public static String getCurrentYear() {
		String yearFormat = "YYYY";
		try {
			Date date = new Date();
			SimpleDateFormat simpleDateFormat = new SimpleDateFormat(yearFormat);
			return simpleDateFormat.format(date).toUpperCase();
		} catch (Exception ex) {
			log.info("getCurrentYear error :{}", ex.getMessage());
		}
		return null;
	}

	public static Integer getDateOfCurrentMonth() {
		try {
			Date date = new Date();

			LocalDate localDate = LocalDate.parse(getDateTimeFromPattern(date, YYYY_MM_DD));
			return localDate.getDayOfMonth();
		} catch (Exception ex) {
			log.info("getDateOfCurrentMonth error :{}", ex.getMessage());
		}
		return null;
	}

	public static Timestamp getMaxTimestamp() {
		Calendar cal = Calendar.getInstance();
		cal.setTimeInMillis((new Timestamp(0)).getTime());
		cal.add(Calendar.YEAR, +8029);
		return new Timestamp(cal.getTime().getTime());
	}

	public static String getStringFormatDateFromDate(Date date, String pattern) {
		String dateString = null;
		try {
			SimpleDateFormat format = new SimpleDateFormat(pattern);
			dateString = format.format(date);
		} catch (Exception ex) {
			log.info("Unable to Parse getDateFromLong :{}", date);
		}
		return dateString;
	}
	
	public static boolean isOlderDate(Long time) {
		try {
			Calendar cal = Calendar.getInstance();
			cal.setTime(new Date());
			cal.set(Calendar.HOUR_OF_DAY, 00);
			cal.set(Calendar.MINUTE, 00);
			cal.set(Calendar.SECOND, 00);
			cal.set(Calendar.MILLISECOND, 00);
			Long todayStartTime = cal.getTime().getTime();

			if (time < todayStartTime)
				return true;

			return false;
		} catch (Exception ex) {
			log.info("isOlderDate error :{}", ex.getMessage());
		}
		return false;
	}
	
	
	/*
	 * public static Long getLongFromSQLDate(java.sql.Date sqlDate) {
	 * 
	 * try { if (sqlDate != null) { return sqlDate.getTime(); } else return null; }
	 * catch (Exception e) {
	 * log.info("<<<--- UTILITY ERROR while fetching long value of sql date :{} ",
	 * ExceptionUtils.getStackTrace(e)); return null; }
	 * 
	 * }
	 */
}
