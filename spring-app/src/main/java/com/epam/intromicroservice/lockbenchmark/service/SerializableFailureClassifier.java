package com.epam.intromicroservice.lockbenchmark.service;

import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.Locale;

@Component
public class SerializableFailureClassifier {

    public boolean isRetryable(Throwable throwable) {
        Throwable current = throwable;
        while (current != null) {
            if (current instanceof ConcurrencyFailureException || current instanceof TransientDataAccessException) {
                return true;
            }
            if (current instanceof SQLException sqlException && "40001".equals(sqlException.getSQLState())) {
                return true;
            }
            String message = current.getMessage();
            if (message != null && message.toLowerCase(Locale.ROOT).contains("could not serialize access")) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}


