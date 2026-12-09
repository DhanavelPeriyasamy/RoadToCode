package com.codearena.exception;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
public final class ApiException {
 private ApiException(){}
 public static ResponseStatusException missing(String message){return new ResponseStatusException(HttpStatus.NOT_FOUND,message);}
 public static ResponseStatusException conflict(String message){return new ResponseStatusException(HttpStatus.CONFLICT,message);}
 public static ResponseStatusException bad(String message){return new ResponseStatusException(HttpStatus.BAD_REQUEST,message);}
 public static ResponseStatusException denied(){return new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials or session");}
}
