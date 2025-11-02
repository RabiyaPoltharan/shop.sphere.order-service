package com.shopsphere.order.listener;

import com.shopshere.order.domain.OrderDetail;
import com.shopsphere.order.model.data.SqsDTO;
import com.shopsphere.order.service.DynamoService;
import com.shopsphere.order.service.ElasticSearchService;
import com.shopsphere.order.service.S3Service;
import com.shopsphere.order.service.SnsService;
import com.shopsphere.order.util.Constants;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.Headers;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Rabiya Poltharan
 * @since 8/12/25
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final S3Service s3Service;
    private final DynamoService dynamoService;
    private final ElasticSearchService elasticSearchService;
    private final SnsService snsService;

    @SqsListener(value = "${aws.config.sqsQueueURL}")
    public void processOrderEvent(@Payload SqsDTO sqsDTO, @Headers Map<String, Object> messageHeaders) throws Exception {
        log.info(Constants.CREATE_ORDER_EVENT + "An order event has been received - s3Key={}",sqsDTO.getFileKey());
        OrderDetail orderDetail = s3Service.downLoadOrder(sqsDTO.getBucketName(), sqsDTO.getFileKey());
        dynamoService.saveOrderMetadata(orderDetail);
        elasticSearchService.indexOrderInElasticsearch(orderDetail);
        snsService.publishOrderEvent(orderDetail);
    }
}
