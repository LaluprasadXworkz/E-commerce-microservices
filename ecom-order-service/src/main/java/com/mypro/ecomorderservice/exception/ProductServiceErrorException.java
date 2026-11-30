package com.mypro.ecomorderservice.exception;

public class ProductServiceErrorException extends RuntimeException {

    public ProductServiceErrorException(String message, Throwable cause) {
        super(message, cause);
    }
}
