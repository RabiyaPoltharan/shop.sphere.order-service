package com.shopsphere.order.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopshere.order.domain.OrderDetail;
import com.shopsphere.order.configuration.AWSProperties;
import com.shopsphere.order.model.data.OrderResponse;
import com.shopsphere.order.model.data.SqsDTO;
import com.shopsphere.order.util.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author Rabiya Poltharan
 * @since 8/11/25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final S3Service s3Service;
    private final ObjectMapper objectMapper;
    private final SqsService sqsService;
    private final AWSProperties awsProperties;


    public List<OrderResponse> createOrders(List<OrderDetail> orderDetails) {
        List<OrderResponse> orderResponseList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(orderDetails)) {
            try {
                orderDetails.forEach(orderDetail -> {
                    log.info(Constants.CREATE_ORDER_API + "Processing orderNumber={}", orderDetail.getOrderNumber());
                    createOrder(orderDetail);
                    orderResponseList.add(OrderResponse.builder().orderNumber(orderDetail.getOrderNumber()).status("PENDING").message("Order Accepted").build());
                    log.info(Constants.CREATE_ORDER_API + "Successfully initiated creation of order with orderNumber={}", orderDetail.getOrderNumber());
                });
            } catch (Exception exception) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Order Creation Failed, Please try later");
            }
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order Details are required to proceed with order creation");
        }

        return orderResponseList;
    }

    public void createOrder(OrderDetail orderDetail) {
        try {
            // Convert order details to JSON
            log.info(Constants.CREATE_ORDER_API + "Starting to process orderNumber={}", orderDetail.getOrderNumber());
            String json = objectMapper.writeValueAsString(orderDetail);
            log.info(Constants.CREATE_ORDER_API + "Order converted to JSON={} for orderNumber={}", json, orderDetail.getOrderNumber());


            // Generate unique file key
            String fileKey = "orders_"+ orderDetail.getOrderNumber() + "_" + UUID.randomUUID() + ".json";

            // Save to S3
            log.info(Constants.CREATE_ORDER_API + "Starting to save the order content to S3 for orderNumber={}", orderDetail.getOrderNumber());
            s3Service.uploadOrder(awsProperties.getS3BucketName(), fileKey, json);
            log.info(Constants.CREATE_ORDER_API + "Successfully uploaded the order content to S3 for orderNumber={} with S3 Key={}", orderDetail.getOrderNumber(), fileKey);


            // Create SQS message
            SqsDTO sqsDTO = new SqsDTO();
            sqsDTO.setBucketName(awsProperties.getS3BucketName());
            sqsDTO.setFileKey(fileKey);
            String jsonForSQS = objectMapper.writeValueAsString(sqsDTO);

            // Send to SQS
            sqsService.sendMessage(awsProperties.getSqsQueueURL(), jsonForSQS);
            log.info(Constants.CREATE_ORDER_API + "Successfully sent the message to SQS for orderNumber={}, message={}", orderDetail.getOrderNumber(), jsonForSQS);

        } catch (Exception exception) {
            log.error(Constants.CREATE_ORDER_API + "Exception while processing the orderNumber={}, errorMessage={}", orderDetail.getOrderNumber(), exception.getMessage(), exception);
            throw new RuntimeException(exception);
        }
    }

}
