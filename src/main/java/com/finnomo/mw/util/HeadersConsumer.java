package com.finnomo.mw.util;

import java.util.Collections;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.springframework.http.HttpHeaders;

public class HeadersConsumer implements Consumer<HttpHeaders> {

	@Override
	public void accept(HttpHeaders t) {
		HttpServletRequest request = Utility.getRequest();
		Map<String, String> headers = Collections.list(request.getHeaderNames()).stream()
				.collect(Collectors.toMap(h -> h, request::getHeader));
		t.setAll(headers);
	}

}