package dev.practice.banking.common;

import java.sql.SQLException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static org.springframework.http.HttpStatus.*;

@RestControllerAdvice
class ApiErrors {
    @ExceptionHandler(Problems.Missing.class)
    ProblemDetail missing(Problems.Missing e) {
        return ProblemDetail.forStatusAndDetail(NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(Problems.Forbidden.class)
    ProblemDetail forbidden(Problems.Forbidden e) {
        return ProblemDetail.forStatusAndDetail(FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler(Problems.Conflict.class)
    ProblemDetail conflict(Problems.Conflict e) {
        return ProblemDetail.forStatusAndDetail(CONFLICT, e.getMessage());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ProblemDetail concurrentWrite() {
        return ProblemDetail.forStatusAndDetail(CONFLICT, "Record changed. Read it again before retrying.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail duplicate(DataIntegrityViolationException e) {
        // H2 uses 23505 for a unique key conflict. Other failures need separate diagnosis.
        if (e.getMostSpecificCause() instanceof SQLException sql && "23505".equals(sql.getSQLState())) {
            return ProblemDetail.forStatusAndDetail(CONFLICT, "A record with this key already exists.");
        }
        throw e;
    }
}
