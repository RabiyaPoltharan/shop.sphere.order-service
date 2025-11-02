package com.shopsphere.order.model.data;

import lombok.Data;

/**
 * @author Rabiya Poltharan
 * @since 8/11/25
 */
@Data
public class SqsDTO {
    private String bucketName;
    private String fileKey;
}
