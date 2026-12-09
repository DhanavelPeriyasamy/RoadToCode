package com.codearena.exception;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.Map;
@RestControllerAdvice
public class ApiErrors {
 @ExceptionHandler(ResponseStatusException.class)
 ResponseEntity<Map<String,String>> status(ResponseStatusException e){return ResponseEntity.status(e.getStatusCode()).body(Map.of("message",e.getReason()==null?"Request failed":e.getReason()));}
 @ExceptionHandler(MethodArgumentNotValidException.class)
 ResponseEntity<Map<String,String>> validation(MethodArgumentNotValidException e){var f=e.getBindingResult().getFieldError();return ResponseEntity.badRequest().body(Map.of("message",f==null?"Invalid request":f.getField()+": "+f.getDefaultMessage()));}
 @ExceptionHandler(HttpMessageNotReadableException.class)
 ResponseEntity<Map<String,String>> malformed(){return ResponseEntity.badRequest().body(Map.of("message","Invalid request body"));}
 @ExceptionHandler(DataIntegrityViolationException.class)
 ResponseEntity<Map<String,String>> constraint(){return ResponseEntity.status(409).body(Map.of("message","Request conflicts with existing data or constraints"));}
}
