package io.github.nitbravoa92.carerelay.web;

import io.github.nitbravoa92.carerelay.shared.CareDeskException;
import io.github.nitbravoa92.carerelay.shared.DeskAccessDeniedException;
import io.github.nitbravoa92.carerelay.shared.DeskNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler(CareDeskException.class)
    ProblemDetail handleCareDesk(CareDeskException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, exception.getMessage());
        problemDetail.setTitle("Business rule violated");
        problemDetail.setProperty("code", exception.getCode());
        return problemDetail;
    }

    @ExceptionHandler(DeskNotFoundException.class)
    ProblemDetail handleNotFound(DeskNotFoundException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        problemDetail.setTitle("Resource not found");
        return problemDetail;
    }

    @ExceptionHandler(DeskAccessDeniedException.class)
    ProblemDetail handleAccessDenied(DeskAccessDeniedException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
        problemDetail.setTitle("Access denied");
        return problemDetail;
    }
}
