package com.shopsphere.order.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.endpoints.internal.Value;

/**
 * @author Rabiya Poltharan
 * @since 8/11/25
 */
@Data
@Component
@ConfigurationProperties("aws.config")
public class AWSProperties {
    private String region;
    private String accessKeyId;
    private String secretAccessKey;
    private String s3Endpoint;
    private String sqsEndpoint;
    private String s3BucketName;
    private String sqsQueueURL;
    private String ddbURL;
    private String ddbTable;
    private String snsEndPoint;
    private String snsTopic;
}
