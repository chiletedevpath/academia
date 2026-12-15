package com.chiletedevpath.comidaperucha.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler({
                        DataAccessException.class,
                        CannotCreateTransactionException.class
        })
        public ResponseEntity<ErrorResponse> manejarFuenteDatosNoDisponible(
                        RuntimeException ex,
                        HttpServletRequest request) {
                ErrorResponse response = new ErrorResponse(
                                LocalDateTime.now(),
                                HttpStatus.SERVICE_UNAVAILABLE.value(),
                                HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase(),
                                "La fuente de datos no está disponible temporalmente.",
                                request.getRequestURI());

                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                                .body(response);
        }

        @ExceptionHandler(RecursoNoEncontradoException.class)
        public ResponseEntity<ErrorResponse> manejarRecursoNoEncontrado(
                        RecursoNoEncontradoException ex,
                        HttpServletRequest request) {
                ErrorResponse response = new ErrorResponse(
                                LocalDateTime.now(),
                                HttpStatus.NOT_FOUND.value(),
                                HttpStatus.NOT_FOUND.getReasonPhrase(),
                                ex.getMessage(),
                                request.getRequestURI());

                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(response);
        }

        @ExceptionHandler(MethodArgumentTypeMismatchException.class)
        public ResponseEntity<ErrorResponse> manejarParametroInvalido(
                        MethodArgumentTypeMismatchException ex,
                        HttpServletRequest request) {
                ErrorResponse response = new ErrorResponse(
                                LocalDateTime.now(),
                                HttpStatus.BAD_REQUEST.value(),
                                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                                "El parámetro proporcionado no es válido.",
                                request.getRequestURI());

                return ResponseEntity.badRequest().body(response);
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> manejarErrorGeneral(
                        Exception ex,
                        HttpServletRequest request) {
                if (ex instanceof org.springframework.web.ErrorResponse error) {
                        int codigo = error.getStatusCode().value();
                        HttpStatus estado = HttpStatus.valueOf(codigo);

                        ErrorResponse response = new ErrorResponse(
                                        LocalDateTime.now(),
                                        codigo,
                                        estado.getReasonPhrase(),
                                        "La solicitud no pudo ser procesada.",
                                        request.getRequestURI());

                        return ResponseEntity.status(error.getStatusCode())
                                        .headers(error.getHeaders())
                                        .body(response);
                }

                ErrorResponse response = new ErrorResponse(
                                LocalDateTime.now(),
                                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                                "Ocurrió un error interno en el servidor.",
                                request.getRequestURI());

                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(response);
        }
}
