package com.devsu.hackerearth.backend.client.exception;

import java.util.stream.Collector;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(NotFoundException.class)
  public  ResponseEntity<String> handleNotFound(NotFoundException ex){
    return text(HttpStatus.NOT_FOUND, ex.getMessage());
  }


  @ExceptionHandler(MethodArgumentNotValidException.class)
  public  ResponseEntity<String> handleValidation(MethodArgumentNotValidException ex){
    String message = ex.getBindingResult().getFieldErrors().stream()
    .map(error -> error.getDefaultMessage())
    .collect(Collectors.joining(", "));
    return text(HttpStatus.BAD_REQUEST, message);
  }


  @ExceptionHandler(IllegalArgumentException.class)
  public  ResponseEntity<String> handleBadrequest(IllegalArgumentException ex){
    return text(HttpStatus.BAD_REQUEST, ex.getMessage());
  }



  @ExceptionHandler(Exception.class)
  public  ResponseEntity<String> handleUnexpected(Exception ex, HttpServletRequest request){
    log.error("Error no controlado en el servicio client, flujo {}",flow(request), ex);
    return text(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno");
  }


  private String flow(HttpServletRequest request){
    String path = request.getRequestURI();
    String query = request.getQueryString();
    if(query == null || query.isEmpty()){
      return request.getMethod() + " " + path;
    }
    return request.getMethod() + " " + path + "?" + query;
  }


  private ResponseEntity<String> text(HttpStatus status, String message){
    return ResponseEntity.status(status).contentType(MediaType.TEXT_PLAIN).body(message);
  }

}
