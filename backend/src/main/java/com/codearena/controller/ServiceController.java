package com.codearena.controller;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
public class ServiceController {
 @GetMapping("/") public Map<String,String> home(){return Map.of("service","RoadToCode API","health","/actuator/health","application","https://roadtocodebyds.vercel.app");}
}
