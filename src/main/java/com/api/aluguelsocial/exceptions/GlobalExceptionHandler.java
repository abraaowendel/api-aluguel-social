package com.api.aluguelsocial.exceptions;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.io.IOException;
import java.time.Instant;

@Slf4j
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

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorDetails> handleDataIntegrityViolation(DataIntegrityViolationException exception) {
        log.warn("Violação de integridade no banco de dados.", exception);
        HttpStatus httpStatus = HttpStatus.CONFLICT;
        return ResponseEntity.status(httpStatus)
                .body(copiarDados(httpStatus, "Dados inválidos ou conflitantes."));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorDetails> handleIllegalArgumentException(IllegalArgumentException exception) {
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;
        var response = copiarDados(httpStatus, exception.getMessage());
        return ResponseEntity.status(httpStatus).body(response);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorDetails> handleUnauthorizedException(UnauthorizedException exception) {
        HttpStatus httpStatus = HttpStatus.UNAUTHORIZED;
        return ResponseEntity.status(httpStatus)
                .cacheControl(org.springframework.http.CacheControl.noStore())
                .body(copiarDados(httpStatus, exception.getMessage()));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorDetails> handleAuthenticationException(AuthenticationException exception) {
        HttpStatus httpStatus = HttpStatus.UNAUTHORIZED;
        return ResponseEntity.status(httpStatus)
                .cacheControl(org.springframework.http.CacheControl.noStore())
                .body(copiarDados(httpStatus, "Autenticação necessária."));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorDetails> handleAccessDeniedException(AccessDeniedException exception) {
        HttpStatus httpStatus = HttpStatus.FORBIDDEN;
        return ResponseEntity.status(httpStatus)
                .body(copiarDados(httpStatus, "Acesso negado."));
    }

    @ExceptionHandler(TooManyRequestsException.class)
    public ResponseEntity<ErrorDetails> handleTooManyRequestsException(TooManyRequestsException exception) {
        HttpStatus httpStatus = HttpStatus.TOO_MANY_REQUESTS;
        return ResponseEntity.status(httpStatus)
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(exception.getRetryAfterSeconds()))
                .body(copiarDados(httpStatus, exception.getMessage()));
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

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorDetails> handleConstraintViolation(ConstraintViolationException exception) {
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(httpStatus)
                .body(copiarDados(httpStatus, "Argumentos inválidos."));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorDetails> handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException exception) {
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(httpStatus)
                .body(copiarDados(httpStatus, "Parâmetro inválido."));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorDetails> handleMissingParameter(MissingServletRequestParameterException exception) {
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(httpStatus)
                .body(copiarDados(httpStatus, "Parâmetro obrigatório ausente."));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorDetails> handleMethodNotSupported(HttpRequestMethodNotSupportedException exception) {
        HttpStatus httpStatus = HttpStatus.METHOD_NOT_ALLOWED;
        return ResponseEntity.status(httpStatus)
                .body(copiarDados(httpStatus, "Método não permitido."));
    }

    @ExceptionHandler(IOException.class)
    public ResponseEntity<ErrorDetails> handleIOException(
            IOException exception, HttpServletResponse response) {
        log.error("Erro ao processar arquivo.", exception);
        HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        var res = copiarDados(httpStatus, "Erro ao processar o arquivo.");
        return ResponseEntity.status(httpStatus)
                .contentType(MediaType.APPLICATION_JSON)
                .body(res);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDetails> handleHttpMessageNotReadable(HttpMessageNotReadableException exception) {
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;
        var response = copiarDados(httpStatus, "JSON inválido ou malformado.");
        return ResponseEntity.status(httpStatus).body(response);
    }

    @ExceptionHandler(InternalServiceException.class)
    public ResponseEntity<ErrorDetails> handleInternalServiceException(InternalServiceException exception) {
        log.error("Erro interno de serviço.", exception);
        HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        var response = copiarDados(httpStatus, "Erro interno do servidor.");
        return ResponseEntity.status(httpStatus).body(response);
    }

    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<ErrorDetails> handleNoResourceFound(Exception exception) {
        HttpStatus httpStatus = HttpStatus.NOT_FOUND;
        return ResponseEntity.status(httpStatus)
                .body(copiarDados(httpStatus, "Recurso não encontrado."));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorDetails> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException exception) {
        HttpStatus httpStatus = HttpStatus.UNSUPPORTED_MEDIA_TYPE;
        return ResponseEntity.status(httpStatus)
                .body(copiarDados(httpStatus, "Tipo de conteúdo não suportado."));
    }

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ErrorDetails> handleMediaTypeNotAcceptable(HttpMediaTypeNotAcceptableException exception) {
        HttpStatus httpStatus = HttpStatus.NOT_ACCEPTABLE;
        return ResponseEntity.status(httpStatus)
                .body(copiarDados(httpStatus, "Tipo de conteúdo não aceito."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDetails> handleException(Exception exception) {
        log.error("Erro não tratado.", exception);
        HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        var response = copiarDados(httpStatus, "Erro interno do servidor.");
        return ResponseEntity.status(httpStatus).body(response);
    }

    private ErrorDetails copiarDados(HttpStatus status, String message) {
        ErrorDetails error = new ErrorDetails();
        error.setCode(status.value());
        error.setMessage(message);
        return error;
    }
}