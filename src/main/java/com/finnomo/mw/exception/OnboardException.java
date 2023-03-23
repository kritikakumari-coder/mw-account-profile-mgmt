package com.finnomo.mw.exception;

import lombok.Getter;

@Getter
public class OnboardException extends RuntimeException {

	private static final long serialVersionUID = -6075603800375875443L;
	private final int code;
	private Object data;
	private Object[] args;

	public OnboardException(int code) {
		this.code = code;
	}

}