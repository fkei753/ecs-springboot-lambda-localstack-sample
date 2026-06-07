package com.example.lambdainvoke.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.lambda.LambdaClient;
import software.amazon.awssdk.services.lambda.model.InvokeRequest;
import software.amazon.awssdk.services.lambda.model.InvokeResponse;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LambdaInvokeServiceTest {

    @Mock
    private LambdaClient lambdaClient;

    private LambdaInvokeService service;

    @BeforeEach
    void setUp() {
        service = new LambdaInvokeService(lambdaClient, new ObjectMapper(), "my-target-lambda");
    }

    @Test
    void invokeSync_returnsPayloadWhenStatus200() {
        InvokeResponse mockResponse = InvokeResponse.builder()
                .statusCode(200)
                .payload(SdkBytes.fromString("{\"result\":\"ok\"}", StandardCharsets.UTF_8))
                .build();

        when(lambdaClient.invoke(any(InvokeRequest.class))).thenReturn(mockResponse);

        String response = service.invokeSync(Map.of("id", "123"));
        assertEquals("{\"result\":\"ok\"}", response);
    }

    @Test
    void invokeSync_throwsWhenStatus500() {
        InvokeResponse mockResponse = InvokeResponse.builder().statusCode(500).build();
        when(lambdaClient.invoke(any(InvokeRequest.class))).thenReturn(mockResponse);

        assertThrows(IllegalStateException.class, () -> service.invokeSync(Map.of("id", "123")));
    }

    @Test
    void invokeAsync_throwsWhenNot202() {
        InvokeResponse mockResponse = InvokeResponse.builder().statusCode(200).build();
        when(lambdaClient.invoke(any(InvokeRequest.class))).thenReturn(mockResponse);

        assertThrows(IllegalStateException.class, () -> service.invokeAsync(Map.of("id", "123")));
    }
}
