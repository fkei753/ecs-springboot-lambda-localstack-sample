package com.example.lambdainvoke.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.lambda.LambdaClient;
import software.amazon.awssdk.services.lambda.model.InvocationType;
import software.amazon.awssdk.services.lambda.model.InvokeRequest;
import software.amazon.awssdk.services.lambda.model.InvokeResponse;
import software.amazon.awssdk.services.lambda.model.LambdaException;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@Service
public class LambdaInvokeService {

    private final LambdaClient lambdaClient;
    private final ObjectMapper objectMapper;
    private final String functionName;

    public LambdaInvokeService(
            LambdaClient lambdaClient,
            ObjectMapper objectMapper,
            @Value("${aws.lambda.function-name}") String functionName
    ) {
        this.lambdaClient = lambdaClient;
        this.objectMapper = objectMapper;
        this.functionName = functionName;
    }

    public String invokeSync(Map<String, Object> payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);

            InvokeRequest request = InvokeRequest.builder()
                    .functionName(functionName)
                    .invocationType(InvocationType.REQUEST_RESPONSE)
                    .payload(SdkBytes.fromString(json, StandardCharsets.UTF_8))
                    .build();

            InvokeResponse response = lambdaClient.invoke(request);
            int statusCode = response.statusCode();

            if (statusCode < 200 || statusCode >= 300) {
                throw new IllegalStateException("Lambda invoke failed. statusCode=" + statusCode);
            }

            if (response.functionError() != null && !response.functionError().isBlank()) {
                throw new IllegalStateException("Lambda functionError=" + response.functionError());
            }

            return response.payload().asUtf8String();
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Payload serialize failed", e);
        } catch (LambdaException e) {
            String message = e.awsErrorDetails() != null ? e.awsErrorDetails().errorMessage() : e.getMessage();
            throw new IllegalStateException("AWS Lambda call failed: " + message, e);
        }
    }

    public void invokeAsync(Map<String, Object> payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);

            InvokeRequest request = InvokeRequest.builder()
                    .functionName(functionName)
                    .invocationType(InvocationType.EVENT)
                    .payload(SdkBytes.fromString(json, StandardCharsets.UTF_8))
                    .build();

            InvokeResponse response = lambdaClient.invoke(request);
            if (response.statusCode() != 202) {
                throw new IllegalStateException("Async invoke failed. statusCode=" + response.statusCode());
            }
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Payload serialize failed", e);
        } catch (LambdaException e) {
            String message = e.awsErrorDetails() != null ? e.awsErrorDetails().errorMessage() : e.getMessage();
            throw new IllegalStateException("AWS Lambda async call failed: " + message, e);
        }
    }
}
