package com.shopsphere.order.model.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

/**
 * @author Rabiya Poltharan
 * @since 8/18/25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderEvent {
    private String orderNumber;
    private ZonedDateTime modificationDate;
    private String status;
    private String url;
}
