package com.pharmacy.inventory.service.exception;

public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message){
        super(message);

    }
}
