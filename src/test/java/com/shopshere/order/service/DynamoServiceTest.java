package com.shopshere.order.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopshere.order.domain.OrderDetail;
import com.shopsphere.order.model.dynamodb.OrderMetadata;
import com.shopsphere.order.service.DynamoService;
import com.shopsphere.order.util.CompressionUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ClassPathResource;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

/**
 * @author Rabiya Poltharan
 * @since 8/18/25
 */
@ExtendWith(MockitoExtension.class)
public class DynamoServiceTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private DynamoService dynamoService;
    @Mock
    private DynamoDbEnhancedClient enhancedClient;
    @Spy
    private CompressionUtil compressionUtil;
    @Mock
    private DynamoDbTable<OrderMetadata> orderTable;
    @Captor
    private ArgumentCaptor<OrderMetadata> orderMetadataArgumentCaptor;
    private OrderDetail orderDetail;

    @BeforeEach
    public void setUp() throws Exception {
        // Tell enhancedClient.table() to return our mock orderTable
        Mockito.when(enhancedClient.table(Mockito.eq("order_metadata"), Mockito.any(TableSchema.class))).thenReturn(orderTable);
        // Instantiate service with mocks
        dynamoService = new DynamoService(enhancedClient, objectMapper, compressionUtil);
        // Get Test data ready
        orderDetail = objectMapper.readValue(new ClassPathResource("order_detail.json").getInputStream(), OrderDetail.class);
    }

    @Test
    public void test_successful_saveOrderMetadata() throws Exception {
        dynamoService.saveOrderMetadata(orderDetail);
        // Verify orderTable call happened once and capture what was passed to DynamoDB
        Mockito.verify(orderTable, Mockito.times(1)).putItem(orderMetadataArgumentCaptor.capture());
        OrderMetadata capturedOrderMetadata = orderMetadataArgumentCaptor.getValue();
        Assertions.assertEquals(orderDetail.getOrderNumber(), capturedOrderMetadata.getOrderNumber());
    }

    @Test
    public void test_exception_saveOrderMetadata() {
        // Tell orderTable to throw exception when putting item
        Mockito.doThrow(new RuntimeException("DynamoDB Amazon Not responding")).when(orderTable).putItem(Mockito.any(OrderMetadata.class));
        // Assert that an exception was thrown when save orderMetadata is called.
        Assertions.assertThrows(RuntimeException.class, () -> dynamoService.saveOrderMetadata(orderDetail));
    }
}
