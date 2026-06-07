package com.example.lambdainvoke.integration;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.localstack.LocalStackContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.lambda.LambdaClient;
import software.amazon.awssdk.services.lambda.model.CreateFunctionRequest;
import software.amazon.awssdk.services.lambda.model.FunctionCode;
import software.amazon.awssdk.services.lambda.model.InvokeRequest;
import software.amazon.awssdk.services.lambda.model.InvokeResponse;
import software.amazon.awssdk.services.lambda.model.Runtime;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Testcontainers
class LocalStackLambdaIntegrationTest {

    @Container
    static LocalStackContainer localstack =
            new LocalStackContainer(DockerImageName.parse("localstack/localstack:3.5"))
                    .withServices(LocalStackContainer.Service.LAMBDA);

    @Test
    void invokeLambdaOnLocalStack() throws IOException {
        AwsBasicCredentials credentials = AwsBasicCredentials.create(
                localstack.getAccessKey(),
                localstack.getSecretKey()
        );

        LambdaClient lambdaClient = LambdaClient.builder()
                .endpointOverride(localstack.getEndpointOverride(LocalStackContainer.Service.LAMBDA))
                .region(Region.of(localstack.getRegion()))
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .httpClientBuilder(UrlConnectionHttpClient.builder())
                .build();

        byte[] zipBytes = createSimplePythonLambdaZip();

        CreateFunctionRequest createRequest = CreateFunctionRequest.builder()
                .functionName("my-target-lambda")
                .runtime(Runtime.PYTHON3_12)
                .handler("lambda_function.handler")
                .role("arn:aws:iam::000000000000:role/lambda-role")
                .code(FunctionCode.builder().zipFile(SdkBytes.fromByteArray(zipBytes)).build())
                .build();

        lambdaClient.createFunction(createRequest);

        InvokeResponse response = lambdaClient.invoke(InvokeRequest.builder()
                .functionName("my-target-lambda")
                .payload(SdkBytes.fromString("{\"message\":\"hello\"}", StandardCharsets.UTF_8))
                .build());

        assertEquals(200, response.statusCode());
        assertEquals("{\"message\":\"hello\"}", response.payload().asUtf8String());
    }

    private byte[] createSimplePythonLambdaZip() throws IOException {
        String source = "import json\\n"
                + "def handler(event, context):\\n"
                + "    return {\"message\": event.get(\"message\", \"unknown\")}\\n";

        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try (ZipOutputStream zipOutputStream = new ZipOutputStream(byteArrayOutputStream)) {
            zipOutputStream.putNextEntry(new ZipEntry("lambda_function.py"));
            zipOutputStream.write(source.getBytes(StandardCharsets.UTF_8));
            zipOutputStream.closeEntry();
        }
        return byteArrayOutputStream.toByteArray();
    }
}
