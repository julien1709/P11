package com.ci.medhead.config;

import java.io.UncheckedIOException;
import java.util.LinkedHashMap;
import java.util.Map;
import com.ci.medhead.exception.AppException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class ExceptionConfig extends ResponseEntityExceptionHandler {

	private static final Logger LOGGER = LoggerFactory.getLogger(ExceptionConfig.class);

	private static final ObjectMapper jsonMapper = newObjectMapper();

	private static Map<String, Object> buildErrorDetails(Throwable e, Map<String, Object> buffer) {
		buffer.put("message", e.getMessage());
		buffer.put("class_name", e.getClass().getName());
		buffer.put("stack_trace", e.getStackTrace());
		if(e.getCause() != null) {
			buffer.put("caused_by", buildErrorDetails(e.getCause(), new LinkedHashMap<String, Object>()));
		}
		return buffer;
	}

	private static ObjectMapper newObjectMapper() {
		ObjectMapper objectMapper = new ObjectMapper();
		objectMapper.findAndRegisterModules();
		return objectMapper;
	}

	@ExceptionHandler(AppException.class)
	protected ResponseEntity<Object> handleException(AppException e, WebRequest request) {
		return doHandleException(e, request, e.getErrorCode(), e.getStatus(), null);
	}

	protected ResponseEntity<Object> handleExceptionInternal(Exception e, Object body, HttpHeaders headers, HttpStatus status,
		WebRequest request) {
		LOGGER.warn(String.format("Raising error, status: %s, message: %s", status, e.getMessage()), e);
		return super.handleExceptionInternal(e, body, headers, status, request);
	}

	private ResponseEntity<Object> doHandleException(Exception requestError, WebRequest request, String errorCode, HttpStatus statusCode,
		Map<String, Object> additional) {
		final Map<String, Object> buffer = new LinkedHashMap<>();
		buffer.put("error_code", errorCode);
		buildErrorDetails(requestError, buffer);
		if(additional != null) {
			buffer.putAll(additional);
		}
		try {
			LOGGER.warn(
				String.format("Raising error: %s, status: %s, details: %s, object: %s", errorCode, statusCode, buffer, requestError));
			return handleExceptionInternal(requestError, jsonMapper.writeValueAsString(buffer), new HttpHeaders(), statusCode, request);
		} catch(JsonProcessingException e) {
			UncheckedIOException e1 = new UncheckedIOException(e);
			LOGGER.error(String.valueOf(e1));
			throw e1;
		}
	}

}
