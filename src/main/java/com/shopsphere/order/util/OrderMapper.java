package com.shopsphere.order.util;

import com.shopshere.order.domain.OrderDetail;
import com.shopsphere.order.model.elasticsearch.OrderSummaryDocument;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author Rabiya Poltharan
 * @since 8/17/25
 */
@Slf4j
@Component
public class OrderMapper {
    public OrderSummaryDocument getOrderSummary(OrderDetail orderDetail){
        OrderSummaryDocument orderSummaryDocument = new OrderSummaryDocument();
        orderSummaryDocument.setOrderNumber(orderDetail.getOrderNumber());
        orderSummaryDocument.setChannel(orderDetail.getChannel());
        orderSummaryDocument.setOrderVersion(orderDetail.getOrderVersion());
        orderSummaryDocument.setResourceType(orderDetail.getResourceType());
        orderSummaryDocument.setStatus(orderDetail.getStatus());
        orderSummaryDocument.setCurrency(orderDetail.getCurrency());
        orderSummaryDocument.setLocale(orderDetail.getLocale());
        orderSummaryDocument.setCustomerProfileReference(orderDetail.getCustomerProfileReference());
        return orderSummaryDocument;
    }
}
