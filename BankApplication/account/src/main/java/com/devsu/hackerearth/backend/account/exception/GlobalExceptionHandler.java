package com.devsu.hackerearth.backend.account.exception;



import javax.naming.InsufficientResourcesException;
import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);



  @ExceptionHandler(InsufficientFundsException.class)
  public  ResponseEntity<String> handleInsufficientFunds(InsufficientFundsException ex){
    return text(HttpStatus.BAD_REQUEST, ex.getMessage());
  }

  @ExceptionHandler(NotFoundException.class)
  public  ResponseEntity<String> handleNotFound(NotFoundException ex){
    return text(HttpStatus.NOT_FOUND, ex.getMessage());
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public  ResponseEntity<String> handleBadrequest(IllegalArgumentException ex){
    return text(HttpStatus.BAD_REQUEST, ex.getMessage());
  }

  @ExceptionHandler(Exception.class)
  public  ResponseEntity<String> handleUnexpected(Exception ex, HttpServletRequest request){
    log.error("Error no controlado en el servicio account, flujo {}",flow(request), ex);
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
