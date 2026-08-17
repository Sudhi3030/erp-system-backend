package com.erp.system.common.util;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.payload.response.ApiResponse;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.text.DecimalFormat;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class CommonUtils {

	private CommonUtils() {

	}

	private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
	private static final SecureRandom random = new SecureRandom();

	private static final String EMAIL_REGEX;

	static {
		EMAIL_REGEX = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
	}
	// Compiling the regex
	private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

	public static boolean isValidEmail(String email) {
		if (email == null) {
			return false;
		}
		Matcher matcher = EMAIL_PATTERN.matcher(email);
		return matcher.matches();
	}
	private static final String MOBILE_NUMBER_REGEX = "^\\d{4,15}$";

	// Compiling the regex
	private static final Pattern MOBILE_NUMBER_PATTERN = Pattern.compile(MOBILE_NUMBER_REGEX);

	public static boolean isValidIndianMobileNumber(String mobileNumber) {
		if (mobileNumber == null) {
			return false;
		}
		Matcher matcher = MOBILE_NUMBER_PATTERN.matcher(mobileNumber);
		return matcher.matches();
	}

	public static <T extends ApiResponse> T buildSuccessResponse(String messageKey, MessageSource messageSource,
	                                                             HttpStatus httpStatus, T response) {
		response.setStatus(true);
		response.setStatusCode(String.valueOf(httpStatus.value()));
		return buildResponse(messageKey, MessageKeyConstants.ERROR_CODE_200, messageSource, response);
	}

	public static <T extends ApiResponse> T buildFailureResponse(String messageKey, MessageSource messageSource,HttpStatus httpStatus, T response) {
		response.setStatus(false);
		response.setStatusCode(String.valueOf(httpStatus.value()));
		return buildResponse(messageKey, MessageKeyConstants.ERROR_CODE_500, messageSource, response);
	}

	public static <T extends ApiResponse> T buildFailureResponseBadRequest(String messageKey, MessageSource messageSource,HttpStatus httpStatus, T response) {
		response.setStatus(false);
		response.setStatusCode(String.valueOf(httpStatus.value()));
		return buildResponse(messageKey, MessageKeyConstants.ERROR_CODE_400, messageSource, response);
	}


	public static <T extends ApiResponse> T buildFailureResponseResourceNotFound(String messageKey, MessageSource messageSource,HttpStatus httpStatus, T response) {
		response.setStatus(false);
		response.setStatusCode(String.valueOf(httpStatus.value()));
		return buildResponse(messageKey, MessageKeyConstants.ERROR_CODE_404, messageSource, response);
	}

	private static <T extends ApiResponse> T buildResponse(String messageKey, String responseCodeKey,
														   MessageSource messageSource, T response) {
		Locale locale = getLocaly();
		response.setMessage(getMessageInfo(locale, messageKey, messageSource));
		response.setStatusCode(getMessageInfo(locale, responseCodeKey, messageSource));
		return response;
	}

	public static String getMessageInfo(Locale locale, String messageKey, MessageSource messageSource) {
		LocalizationMessageUtil instance = LocalizationMessageUtil.getInstance();
		return instance.getMessageInfo(locale, messageKey, messageSource);
	}

	public static <T extends ApiResponse> Mono<T> failureBadRequestMessage(String messageKey, MessageSource messageSource,
																		   T response) {
		return buildResponses(messageKey, MessageKeyConstants.ERROR_CODE_400, messageSource, response);
	}

	public static Locale getLocaly() {
		return Locale.of("en", "US");
	}

	public static String generateToken(int tokenLength) {
		StringBuilder token = new StringBuilder(tokenLength);
		for (int i = 0; i < tokenLength; i++) {
			int index = random.nextInt(CHARACTERS.length());
			token.append(CHARACTERS.charAt(index));
		}
		return token.toString();
	}

	private static <T extends ApiResponse> Mono<T> buildResponses(String messageKey, String responseCodeKey,
																  MessageSource messageSource, T response) {
		return Mono.just(response)
				.flatMap(apiResponse -> getMessageInfos(messageKey, messageSource).doOnNext(apiResponse::setMessage)
						.thenReturn(apiResponse))
				.flatMap(apiResponse -> getMessageInfos(responseCodeKey, messageSource).doOnNext(apiResponse::setStatusCode)
						.thenReturn(apiResponse));
	}
	public static Mono<String> getMessageInfos(String messageKey, MessageSource messageSource) {
		return Mono.just(getLocaly())
				.flatMap(locale -> LocalizationMessageUtil.getInstance()
						.getMessageInfos(locale, messageKey, messageSource));
	}
	public static <T extends ApiResponse> Mono<T> failureResourceNotFoundMessage(String messageKey,
																				 MessageSource messageSource, T response) {
		return buildResponses(messageKey, MessageKeyConstants.ERROR_CODE_404, messageSource, response);
	}
	public static <T extends ApiResponse> Mono<T> failureInternalServerErrorMessage(String messageKey,
																					MessageSource messageSource, T response) {
		return buildResponses(messageKey, MessageKeyConstants.ERROR_CODE_500, messageSource, response);
	}
	public static <T extends ApiResponse> Mono<T> failureCustomExceptionMessage(String message, T response) {
		return Mono.just(response)
				.doOnNext(r -> r.setMessage(message))
				.doOnNext(r -> r.setStatusCode(String.valueOf(HttpStatus.BAD_REQUEST.value())));
	}

	public static <T> Mono<Page<T>> throwResourceNotFoundExceptionIfEmpty(Page<T> page, String errorMessage) {
		return page.getNumberOfElements() == 0
				? Mono.error(new ResourceNotFoundException(errorMessage))
				: Mono.just(page);
	}

	public static Mono<String> getHeaderValue(String headerKey) {
		return Mono.deferContextual(context -> {
			HttpHeaders httpHeaders = context.get(HttpHeaders.class);
			String headerValue = httpHeaders.getFirst(headerKey);
			return Mono.just(Optional.of(headerValue).orElse(""));
		}).onErrorReturn("");
	}

	public static Mono<String> getFormattedFileSize(FilePart filePart) {
		return filePart.content()
				.reduce(0L, (size, dataBuffer) -> size + dataBuffer.readableByteCount()) // Get file size
				.map(bytes -> formatFileSize(bytes)); // Format size in MB
	}

	private static String formatFileSize(long bytes) {
		if (bytes < 999 * 1024) {
			double sizeInKB = bytes / 1024.0;
			DecimalFormat df = new DecimalFormat("0.000");
			return df.format(sizeInKB) + "KB";
		} else {
			double sizeInMB = bytes / (1024.0 * 1024.0);
			DecimalFormat df = new DecimalFormat("0.000");
			return df.format(sizeInMB) + "MB";
		}
	}

	public static Mono<String> getFileFormat(FilePart filePart) {
		return Mono.justOrEmpty(filePart.filename())
				.map(fileName -> extractFileExtension(fileName))
				.defaultIfEmpty("unknown");
	}

	private static String extractFileExtension(String filename) {
		int lastDotIndex = filename.lastIndexOf(".");
		return (lastDotIndex != -1) ? filename.substring(lastDotIndex + 1) : "unknown";
	}

	public static boolean isFilePartListEmpty(List<FilePart> files) {
        return ValidateUtil.isNullEmpty(files) || ValidateUtil.isNullEmpty(files.getFirst().filename());
	}

	public static boolean isFilePartEmpty(FilePart files) {
		return ValidateUtil.isNullEmpty(files) || ValidateUtil.isNullEmpty(files.filename());
	}

	public static BigDecimal roundOff(BigDecimal number) {
		BigDecimal fractionalPart = number.remainder(BigDecimal.ONE);
		BigDecimal threshold = new BigDecimal("0.5");

		if (fractionalPart.compareTo(threshold) > 0) {
			return new BigDecimal(number.intValue() + 1);
		} else {
			return new BigDecimal(number.intValue());
		}
	}

	// Regex pattern to match any of the specified symbols
	private static final Pattern RESTRICTED_SYMBOLS_PATTERN = Pattern.compile("[-'\\\\\";~`|?!“”‘’#^]");

	/**
	 * Returns true if the input contains any restricted symbol
	 */
	public static boolean containsRestrictedSymbols(String input) {
		if (input == null || input.isEmpty()) {
			return false;
		}
		return RESTRICTED_SYMBOLS_PATTERN.matcher(input).find();
	}

	public static String sanitizePhoneNumber(String phoneNumber) {
		if (phoneNumber == null) {
			return "";
		}
		phoneNumber = phoneNumber.trim();
		return phoneNumber.startsWith("+") ? phoneNumber.substring(1) : phoneNumber;
	}

	public static String sanitizeFilePath(String filePath) {
		int lastSlashIndex = filePath.lastIndexOf("/");
		if (lastSlashIndex == -1) return filePath;

		String dirPath = filePath.substring(0, lastSlashIndex + 1);
		String fileName = filePath.substring(lastSlashIndex + 1);

		String sanitizedFileName = Normalizer.normalize(fileName, Normalizer.Form.NFD)
				.replaceAll("[^\\x00-\\x7F]", "")
				.replaceAll("\\s+", "_");

		return dirPath + sanitizedFileName;
	}

}

