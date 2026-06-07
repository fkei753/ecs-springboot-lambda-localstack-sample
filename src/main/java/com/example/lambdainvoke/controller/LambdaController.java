package com.example.lambdainvoke.controller;

import com.example.lambdainvoke.service.LambdaInvokeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/lambda")
public class LambdaController {

    private final LambdaInvokeService lambdaInvokeService;

    public LambdaController(LambdaInvokeService lambdaInvokeService) {
        this.lambdaInvokeService = lambdaInvokeService;
    }

    @PostMapping("/sync")
    public ResponseEntity<String> invokeSync(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(lambdaInvokeService.invokeSync(body));
    }

    @PostMapping("/async")
    public ResponseEntity<Void> invokeAsync(@RequestBody Map<String, Object> body) {
        lambdaInvokeService.invokeAsync(body);
        return ResponseEntity.accepted().build();
    }
}
