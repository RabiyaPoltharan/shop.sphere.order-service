package com.shopsphere.order.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopshere.order.domain.OrderDetail;
import com.shopsphere.order.model.dynamodb.OrderMetadata;
import com.shopsphere.order.util.CompressionUtil;
import com.shopsphere.order.util.Constants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.nio.ByteBuffer;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

/**
 * @author Rabiya Poltharan
 * @since 8/13/25
 */
@Slf4j
@Service
public class DynamoService {

    private final DynamoDbTable<OrderMetadata> orderTable;
    private final ObjectMapper objectMapper;
    private final CompressionUtil compressionUtil;

    public DynamoService(DynamoDbEnhancedClient enhancedClient, ObjectMapper objectMapper, CompressionUtil compressionUtil) {
        this.orderTable = enhancedClient.table("order_metadata", TableSchema.fromBean(OrderMetadata.class));
        this.objectMapper = objectMapper;
        this.compressionUtil = compressionUtil;
    }

    public void saveOrderMetadata(OrderDetail orderDetail) throws Exception {
        try{
            OrderMetadata orderMetadata = new OrderMetadata();
            orderMetadata.setOrderNumber(orderDetail.getOrderNumber());
            orderMetadata.setCustomerProfileReference(orderDetail.getCustomerProfileReference());
            String jsonOrderMetadata = objectMapper.writeValueAsString(orderDetail);
            ByteBuffer orderDetailPayLoad = compressionUtil.compressString(jsonOrderMetadata);
            orderMetadata.setPayLoad(orderDetailPayLoad);
            orderMetadata.setCompressionAlgorithm("GZIP");
            orderMetadata.setOrderModificationDate(ZonedDateTime.now(ZoneOffset.UTC));
            orderTable.putItem(orderMetadata);
            log.info(Constants.CREATE_ORDER_EVENT + "Successfully saved Order Metadata to DynamoDB for order number={}", orderDetail.getOrderNumber());
        } catch (Exception exception) {
            log.error(Constants.CREATE_ORDER_EVENT + "Error Saving Order Metadata to Dynamo DB for order number={}, errorMessage={}", orderDetail.getOrderNumber(), exception.getMessage(), exception);
            throw exception;
        }
    }
}
