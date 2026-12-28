package com.api.aluguelsocial.exceptions;


import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.IOException;
import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorDetails> handleResourceNotFoundException(
            ResourceNotFoundException exception, HttpServletResponse response) {
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        HttpStatus httpStatus = HttpStatus.NOT_FOUND;
        var res = copiarDados(httpStatus, exception.getMessage());
        return ResponseEntity.status(httpStatus).contentType(MediaType.APPLICATION_JSON).body(res);
    }

    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ResponseEntity<ErrorDetails> handleResourceAlreadyExistsException(ResourceAlreadyExistsException exception) {
        HttpStatus httpStatus = HttpStatus.CONFLICT;
        var response = copiarDados(httpStatus, exception.getMessage());
        return ResponseEntity.status(httpStatus).body(response);
    }

    @ExceptionHandler(DataBaseException.class)
    public ResponseEntity<ErrorDetails> handleDataBaseException(DataBaseException exception) {
        HttpStatus httpStatus = HttpStatus.CONFLICT;
        var response = copiarDados(httpStatus, exception.getMessage());
        return ResponseEntity.status(httpStatus).body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorDetails> handleIllegalArgumentException(IllegalArgumentException exception) {
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;
        var response = copiarDados(httpStatus, exception.getMessage());
        return ResponseEntity.status(httpStatus).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorListResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException exception) {
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;
        ErrorListResponse response = new ErrorListResponse();

        response.setStatus(httpStatus);
        response.setMessage("Argumentos inválidos.");
        response.setTimestamp(Instant.now());

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error -> response.getErrors()
                        .add(new ErrorDetails(httpStatus.value(), error.getDefaultMessage())));

        return ResponseEntity.status(httpStatus).body(response);
    }

    @ExceptionHandler(IOException.class)
    public ResponseEntity<ErrorDetails> handleIOException(
            IOException exception, HttpServletResponse response) {
        HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        var res = copiarDados(httpStatus, "Erro ao processar o arquivo.");
        return ResponseEntity.status(httpStatus)
                .contentType(MediaType.APPLICATION_JSON)
                .body(res);
    }

/*
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorDetails> handleBadCredentials(BadCredentialsException e) {
        var response = copiarDados(HttpStatus.UNAUTHORIZED, "Email ou senha inválidos.");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }
*/

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDetails> handleHttpMessageNotReadable(HttpMessageNotReadableException exception) {
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;
        var response = copiarDados(httpStatus, "JSON inválido ou malformado.");
        return ResponseEntity.status(httpStatus).body(response);
    }

    @ExceptionHandler(InternalServiceException.class)
    public ResponseEntity<ErrorDetails> handleInternalServiceException(InternalServiceException exception) {
        HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        var response = copiarDados(httpStatus, exception.getMessage());
        return ResponseEntity.status(httpStatus).body(response);
    }

    private ErrorDetails copiarDados(HttpStatus status, String message) {
        ErrorDetails error = new ErrorDetails();
        error.setCode(status.value());
        error.setMessage(message);
        return error;
    }
}
