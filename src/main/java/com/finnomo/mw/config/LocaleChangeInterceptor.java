package com.finnomo.mw.config;

import java.util.Locale;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.lang.Nullable;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;
import org.springframework.web.servlet.support.RequestContextUtils;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.util.Utility;


public class LocaleChangeInterceptor extends HandlerInterceptorAdapter{
	
	private final Logger logger = LoggerFactory.getLogger("API_Log");

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws ServletException {

		String newLocale = request.getHeader(ApplicationConstants.LANGUAGE_NAME);
		Long requestId = null;
		try {
			
			requestId = Utility.getRequestId(request);
		} catch (Exception ex) {
			logger.debug("Request Id error : {}", ex.getLocalizedMessage());
		}
		logger.info("RequestId {} ,Locale sent {}",requestId,newLocale);
		if (newLocale != null) {
				LocaleResolver localeResolver = RequestContextUtils.getLocaleResolver(request);
				if (localeResolver == null) {
					throw new IllegalStateException(
							"No LocaleResolver found: not in a DispatcherServlet request?");
				}
				try {
					localeResolver.setLocale(request, response, parseLocaleValue(newLocale));
				}
				catch (IllegalArgumentException ex) {
							logger.debug("Ignoring invalid locale value [' {} ']: {}" ,newLocale, ex.getMessage());
				}
			}
		return true;
	}
	
	@Nullable
	protected Locale parseLocaleValue(String localeValue) {
		return StringUtils.parseLocale(localeValue);
	}

}
