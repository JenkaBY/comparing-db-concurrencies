package com.epam.intromicroservice.lockbenchmark.support;

public class SerializableTransferFailedException extends RuntimeException {

    public SerializableTransferFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}

