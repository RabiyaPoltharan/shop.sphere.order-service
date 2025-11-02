package com.shopsphere.order.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopshere.order.domain.OrderDetail;
import com.shopsphere.order.util.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Slf4j
@Service
@RequiredArgsConstructor
public class S3Service {
    private final S3Client s3Client;
    private final ObjectMapper objectMapper;

    public void uploadOrder(String bucketName, String keyName, String content) {
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(keyName)
                .contentType("application/json")
                .build();
        s3Client.putObject(request, RequestBody.fromString(content));
    }

    public OrderDetail downLoadOrder(String bucketName, String keyName) throws Exception {
        GetObjectRequest request = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(keyName)
                    .build();
        OrderDetail orderDetail = null;
        try (ResponseInputStream<GetObjectResponse> s3Object = s3Client.getObject(request)) {
            log.info(Constants.CREATE_ORDER_EVENT + "Successfully fetched order details from bucketName={}, s3Content={}", bucketName , s3Object);
            orderDetail = objectMapper.readValue(s3Object , OrderDetail.class);
        } catch (Exception exception) {
            log.error(Constants.CREATE_ORDER_EVENT + "Exception while getting order details from bucketName={}, errorMessage={}", bucketName , exception.getMessage(), exception);
            throw exception;
        }
        return orderDetail;
    }
}
