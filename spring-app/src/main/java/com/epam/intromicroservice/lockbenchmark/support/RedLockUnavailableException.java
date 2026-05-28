package com.epam.intromicroservice.lockbenchmark.support;

public class RedLockUnavailableException extends RuntimeException {

    public RedLockUnavailableException(String message) {
        super(message);
    }

    public RedLockUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}

