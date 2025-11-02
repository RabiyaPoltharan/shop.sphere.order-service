package com.shopsphere.order.controller;

import com.shopshere.order.domain.OrderDetail;
import com.shopsphere.order.model.data.OrderResponse;
import com.shopsphere.order.service.OrderService;
import com.shopsphere.order.util.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author Rabiya Poltharan
 * @since 8/11/25
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/order_management/api")
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/orders")
    public List<OrderResponse> createOrders(@RequestBody List<OrderDetail> orderDetails){
        log.info(Constants.CREATE_ORDER_API + "Incoming order payload={}", orderDetails);
        return orderService.createOrders(orderDetails);
    }
}

