package com.devconnect.DevConnect.exception;

public class BusinessRuleViolationException extends RuntimeException {
    private  final String  violationCode;

    public BusinessRuleViolationException(String violationCode) {
        super(violationCode);
        this.violationCode = violationCode;
    }
    
}
