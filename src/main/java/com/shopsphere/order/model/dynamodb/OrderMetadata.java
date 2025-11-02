package com.shopsphere.order.model.dynamodb;

import lombok.Data;
import lombok.Getter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import java.nio.ByteBuffer;
import java.time.ZonedDateTime;

/**
 * @author Rabiya Poltharan
 * @since 8/13/25
 */
@Data
@DynamoDbBean
public class OrderMetadata {
    @Getter(onMethod = @__(@DynamoDbPartitionKey))
    private String orderNumber;
    @Getter(onMethod = @__(@DynamoDbSortKey))
    private String customerProfileReference;
    private ZonedDateTime orderModificationDate;
    private ByteBuffer payLoad;
    private String compressionAlgorithm;
}
