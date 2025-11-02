package com.shopsphere.order.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopshere.order.domain.OrderDetail;
import com.shopsphere.order.configuration.AWSProperties;
import com.shopsphere.order.model.data.OrderEvent;
import com.shopsphere.order.util.Constants;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;

/**
 * @author Rabiya Poltharan
 * @since 8/18/25
 */
@Slf4j
@Service
@AllArgsConstructor
public class SnsService {

    private final SnsClient snsClient;
    private final AWSProperties awsProperties;
    private final ObjectMapper objectMapper;

    public void publishOrderEvent(OrderDetail orderDetail) throws Exception {
        try{
            OrderEvent orderEvent = new OrderEvent();
            orderEvent.setOrderNumber(orderDetail.getOrderNumber());
            orderEvent.setStatus(orderDetail.getStatus());
            orderEvent.setModificationDate(orderDetail.getModificationDate());
            orderEvent.setUrl(String.format("https://order-service.shopshere.com/order_management/api/orders/%s", orderDetail.getOrderNumber()));
            String jsonOrderEvent = objectMapper.writeValueAsString(orderEvent);
            PublishRequest request = PublishRequest.builder()
                    .topicArn(awsProperties.getSnsTopic())
                    .message(jsonOrderEvent)
                    .build();

            snsClient.publish(request);
            log.info(Constants.CREATE_ORDER_EVENT + "Successfully published Order Event to SNS Topic for order number={}", orderDetail.getOrderNumber());
        }catch (Exception exception) {
            log.error(Constants.CREATE_ORDER_EVENT + "Error publishing Order Event to SNS Topic  for order number={}, errorMessage={}", orderDetail.getOrderNumber(), exception.getMessage(), exception);
            throw exception;
        }

    }
}
