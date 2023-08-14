package com.finnomo.mw.util;

import java.net.InetSocketAddress;
import java.net.Proxy;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import com.finnomo.mw.constants.ApplicationConstants;


@Configuration
public class MerchantPaymentLinkConfiguration {

	@Value("${merchant.payment.link.proxy.enabled}")
	private boolean isMerchantPaymentLinkProxyEnabled;

	@Value("${proxy.url}")
	private String proxyURL;
	
	@Value("${proxy.port}")
	private int proxyPort;

	@Bean
	@Qualifier(ApplicationConstants.MPL_REST_TEMPLATE)
	public RestTemplate restTemplate() {
		if (isMerchantPaymentLinkProxyEnabled) {
			Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(proxyURL, proxyPort));
			SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
			requestFactory.setProxy(proxy);
			return new RestTemplate(requestFactory);
		} else {
			return new RestTemplate();
		}
	}
}
