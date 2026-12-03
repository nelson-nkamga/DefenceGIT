package com.enspd.soutenances.common.domain;

import org.springframework.http.HttpStatus;

public class BusinessRuleException extends RuntimeException {
    private final String code;
    private final HttpStatus status;

    public BusinessRuleException(String code, String message) {
        this(code, message, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    public BusinessRuleException(String code, String message, HttpStatus status) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public String getCode() {
        return code;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
