package com.shopsphere.order.model.elasticsearch;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

/**
 * @author Rabiya Poltharan
 * @since 8/17/25
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Document(indexName = "order_summaries")
public class OrderSummaryDocument {
    @Id
    private String orderNumber;
    private String channel;
    private String orderVersion;
    private String resourceType;
    private String status;
    private String currency;
    private String locale;
    private String customerProfileReference;
}
