package com.shopsphere.order.repository;

import com.shopsphere.order.model.elasticsearch.OrderSummaryDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

/**
 * @author Rabiya Poltharan
 * @since 8/17/25
 */
@Repository
public interface OrderDocumentRepository extends ElasticsearchRepository<OrderSummaryDocument, String> {
}
