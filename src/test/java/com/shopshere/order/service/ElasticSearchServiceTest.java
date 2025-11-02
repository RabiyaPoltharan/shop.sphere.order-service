package com.shopshere.order.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopshere.order.domain.OrderDetail;
import com.shopsphere.order.model.elasticsearch.OrderSummaryDocument;
import com.shopsphere.order.repository.OrderDocumentRepository;
import com.shopsphere.order.service.ElasticSearchService;
import com.shopsphere.order.util.OrderMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;

import static org.mockito.Mockito.*;

/**
 * @author Rabiya Poltharan
 * @since 8/18/25
 */
@ExtendWith(MockitoExtension.class)
public class ElasticSearchServiceTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    @Mock
    private OrderDocumentRepository orderDocumentRepository;

    @Spy
    private OrderMapper orderMapper;

    @InjectMocks
    private ElasticSearchService elasticSearchService;

    private OrderDetail orderDetail;
    @Captor
    private ArgumentCaptor<OrderSummaryDocument> orderSummaryArgumentCaptor;

    @BeforeEach
    public void setUp() throws IOException {
        orderDetail = objectMapper.readValue(new ClassPathResource("order_detail.json").getInputStream(), OrderDetail.class);
    }

    @Test
    public void test_successful_indexOrderInElasticsearch() {
        // Act
        elasticSearchService.indexOrderInElasticsearch(orderDetail);
        // Assert
        Mockito.verify(orderDocumentRepository, times(1)).save(orderSummaryArgumentCaptor.capture());
        Assertions.assertEquals(orderDetail.getOrderNumber(), orderSummaryArgumentCaptor.getValue().getOrderNumber());
    }

    @Test
    public void test_exception_indexOrderInElasticsearch() {
        // Arrange - repository throws exception
        doThrow(new RuntimeException("Elasticsearch not responding")).when(orderDocumentRepository).save(any(OrderSummaryDocument.class));

        // Act & Assert
        RuntimeException thrown = Assertions.assertThrows(RuntimeException.class, () -> {
            elasticSearchService.indexOrderInElasticsearch(orderDetail);
        });

        Assertions.assertEquals("Elasticsearch not responding", thrown.getMessage());

        // Verify save was called
        verify(orderDocumentRepository, times(1)).save(any(OrderSummaryDocument.class));
    }
}
