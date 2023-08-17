package com.finnomo.mw.util;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@Service
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class IdGeneration {

	private static final SecureRandom rnd = new SecureRandom();
	private static final String SERVER_ID = Utility.getServerId();
	private static Long lastRequestIdRandomTime = System.currentTimeMillis() / 1000;
	private static List<Integer> lastRequestIdListInTime = new ArrayList<>();

	public static long getRequestId() {
		try {
			Long currTime = System.currentTimeMillis() / 1000;
			if (currTime > lastRequestIdRandomTime) {
				lastRequestIdRandomTime = currTime;
				lastRequestIdListInTime.clear();
			}
			boolean loopFlag = true;
			Integer random = null;
			while (loopFlag) {
				random = rnd.nextInt(10000);
				loopFlag = lastRequestIdListInTime.contains(random);
			}
			lastRequestIdListInTime.add(random);
			StringBuilder s = new StringBuilder("");
			s = s.append(currTime);
			s = s.append(SERVER_ID);
			s = s.append(random);
			return Long.valueOf(s.toString());
		} catch (Exception e) {
			return 0l;
		}
	}

	public static String getTransactionCodeId() {
		char[] digits = new char[32];
		digits[0] = (char) (rnd.nextInt(8) + '1');
		for (int i = 1; i < digits.length; i++) {
			digits[i] = (char) (rnd.nextInt(10) + '0');
		}
		return new String(digits);
	}

	public static String getEightDigitRandomNumber() {
		char[] digits = new char[8];
		digits[0] = (char) (rnd.nextInt(9) + '1');
		for (int i = 1; i < digits.length; i++) {
			digits[i] = (char) (rnd.nextInt(10) + '0');
		}
		return new String(digits);
	}

	public static String getTenDigitRandomNumber() {
		char[] digits = new char[10];
		digits[0] = (char) (rnd.nextInt(9) + '1');
		for (int i = 1; i < digits.length; i++) {
			digits[i] = (char) (rnd.nextInt(10) + '0');
		}
		return new String(digits);
	}

}
