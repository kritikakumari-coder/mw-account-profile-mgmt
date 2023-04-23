package com.finnomo.mw.exception;

public class BaseException extends RuntimeException {

	private static final long serialVersionUID = -6883187316269575699L;

	public BaseException() {
		super();
	}

	public BaseException(String message, Throwable cause) {
		super(message, cause);
	}

	public BaseException(String message) {
		super(message);
	}
}
