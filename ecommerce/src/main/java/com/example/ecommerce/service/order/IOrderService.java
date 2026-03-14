package com.example.ecommerce.service.order;

import com.example.ecommerce.dto.OrderDto;
import com.example.ecommerce.model.Order;

import java.util.List;

public interface IOrderService {
    Order placeOrder(Long userId);
    OrderDto getOrder(Long orderId);
    List<OrderDto> getUserOrders(Long userId);
}