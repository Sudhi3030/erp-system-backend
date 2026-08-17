package com.erp.system.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class FileTypeNotSupportException extends RuntimeException{
    public FileTypeNotSupportException(String sequenceNumber) {
        super("File type not supported for preview: " + sequenceNumber);
    }

    public FileTypeNotSupportException(List<String> sequenceNumber) {
        super("File type not supported for preview: " + sequenceNumber);
    }
}
