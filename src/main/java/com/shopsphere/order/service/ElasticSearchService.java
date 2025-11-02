package com.shopsphere.order.service;

import com.shopshere.order.domain.OrderDetail;
import com.shopsphere.order.model.elasticsearch.OrderSummaryDocument;
import com.shopsphere.order.repository.OrderDocumentRepository;
import com.shopsphere.order.util.Constants;
import com.shopsphere.order.util.OrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author Rabiya Poltharan
 * @since 8/17/25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ElasticSearchService {

    private final OrderDocumentRepository orderDocumentRepository;
    private final OrderMapper orderMapper;

    public void indexOrderInElasticsearch(OrderDetail orderDetail) {
        try {
            OrderSummaryDocument orderSummaryDocument = orderMapper.getOrderSummary(orderDetail);
            orderDocumentRepository.save(orderSummaryDocument);
            log.info(Constants.CREATE_ORDER_EVENT + "Successfully indexed Order Summary in Elasticsearch for order number={}", orderDetail.getOrderNumber());
        } catch (Exception exception) {
            log.error(Constants.CREATE_ORDER_EVENT + "Error indexing Order Summary in Elasticsearch for order number={}, errorMessage={}", orderDetail.getOrderNumber(), exception.getMessage(), exception);
            throw exception;
        }

    }
}
