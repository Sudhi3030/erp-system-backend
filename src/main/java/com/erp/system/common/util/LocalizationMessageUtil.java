package com.erp.system.common.util;

import org.springframework.context.MessageSource;
import reactor.core.publisher.Mono;

import java.util.Locale;

public class LocalizationMessageUtil {

	private LocalizationMessageUtil() {
	}

	public static LocalizationMessageUtil getInstance() {
		return new LocalizationMessageUtil();
	}

	public String getMessageInfo(Locale locale, String messageKey, MessageSource messageSource) {
		return messageSource.getMessage(messageKey, null, locale);
	}

	public Mono<String> getMessageInfos(Locale locale, String messageKey, MessageSource messageSource) {
		return Mono.just(messageSource.getMessage(messageKey, null, locale));
	}

}
