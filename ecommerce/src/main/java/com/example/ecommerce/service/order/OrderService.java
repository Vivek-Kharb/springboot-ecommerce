package com.example.ecommerce.service.order;

import com.example.ecommerce.dto.OrderDto;
import com.example.ecommerce.enums.OrderStatus;
import com.example.ecommerce.exceptions.ResourceNotFoundException;
import com.example.ecommerce.model.*;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.service.cart.CartService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService implements IOrderService{

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CartService cartService;
    private final ModelMapper modelMapper;

    @Override
    public Order placeOrder(Long userId) {
        Cart cart = cartService.getCartByUserId(userId);
        Order order = createOrder(cart);

        List<OrderItem> orderItemList = createOrderItems(order, cart);
        order.setOrderItems(new HashSet<>(orderItemList));

        order.setTotalAmount(calculateTotalAmount(orderItemList));
        order.setOrderItems(new HashSet<>(orderItemList));
        order.setTotalAmount(calculateTotalAmount(orderItemList));
        Order savedOrder = orderRepository.save(order);
        cartService.clearCart(cart.getId());

        return savedOrder;

    }

    private Order createOrder(Cart cart){
        Order order = new Order();
        order.setOrderDate(LocalDate.now());
        order.setUser(cart.getUser());
        order.setOrderStatus(OrderStatus.PENDING);
        return  order;
    }

    private BigDecimal calculateTotalAmount(List<OrderItem> orderItemList) {
        // 1. Initialize total amount to zero
        BigDecimal totalAmount = BigDecimal.ZERO;

        // 2. Loop through each OrderItem in the list
        for (OrderItem item : orderItemList) {
            // 3. Get the price and quantity
            BigDecimal price = item.getUnitPrice();
            int quantity = item.getQuantity();

            // 4. Multiply price by quantity to get total for this item
            BigDecimal itemTotal = price.multiply(new BigDecimal(quantity));

            // 5. Add this item's total to the totalAmount
            totalAmount = totalAmount.add(itemTotal);
        }

        // 6. Return the total amount
        return totalAmount;
    }

    private List<OrderItem> createOrderItems(Order order, Cart cart) {
        // 1. Create a list to hold OrderItems
        List<OrderItem> orderItemList = new ArrayList<>();

        // 2. Loop through each CartItem in the cart
        for (CartItem cartItem : cart.getItems()) {
            // 3. Get the product from the CartItem
            Product product = cartItem.getProduct();

            // 4. Reduce the inventory by the quantity purchased
            int currentInventory = product.getInventory();
            int quantityPurchased = cartItem.getQuantity();
            product.setInventory(currentInventory - quantityPurchased);

            // 5. Save the updated product inventory to the database
            productRepository.save(product);

            // 6. Create a new OrderItem for this CartItem
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(cartItem.getUnitPrice());

            // 7. Add the OrderItem to the list
            orderItemList.add(orderItem);
        }

        // 8. Return the list of OrderItems
        return orderItemList;
    }

    @Override
    public OrderDto getOrder(Long orderId) {
        // 1. Find the order by ID
        Optional<Order> optionalOrder = orderRepository.findById(orderId);

        // 2. Check if the order exists
        if (!optionalOrder.isPresent()) {
            throw new ResourceNotFoundException("Order not found");
        }

        // 3. Get the Order object
        Order order = optionalOrder.get();

        // 4. Convert Order to OrderDto
        OrderDto orderDto = convertToDto(order);

        // 5. Return the DTO
        return orderDto;
    }

    @Override
    public List<OrderDto> getUserOrders(Long userId) {
        // 1. Fetch all orders for the user
        List<Order> orders = orderRepository.findByUserId(userId);

        // 2. Create a list to hold OrderDto objects
        List<OrderDto> orderDtoList = new ArrayList<>();

        // 3. Loop through each Order and convert it to OrderDto
        for (Order order : orders) {
            OrderDto dto = convertToDto(order); // use your plain Java convertToDto method
            orderDtoList.add(dto);
        }

        // 4. Return the list of OrderDto
        return orderDtoList;
    }

    /*
    *  @Override
    public List<OrderDto> getUserOrders(Long userId) {
        List<Order> orders = orderRepository.findByUserId(userId);
        return  orders.stream().map(this :: convertToDto).toList();
    }
    * */

    private OrderDto convertToDto(Order order) {
        return modelMapper.map(order, OrderDto.class);
    }

    /*
    *
    * private OrderDto convertToDto(Order order) {
    // 1. Create a new DTO object
    OrderDto orderDto = new OrderDto();

    // 2. Copy basic order details
    orderDto.setId(order.getId());
    orderDto.setUserId(order.getUser().getId());
    orderDto.setOrderDate(order.getOrderDate());
    orderDto.setTotalAmount(order.getTotalAmount());

    // 3. Copy order items
    Set<OrderItem> orderItems = order.getOrderItems();
    List<OrderItemDto> orderItemDtoList = new ArrayList<>();

    for (OrderItem item : orderItems) {
        OrderItemDto itemDto = new OrderItemDto();
        itemDto.setProductId(item.getProduct().getId());
        itemDto.setProductName(item.getProduct().getName());
        itemDto.setQuantity(item.getQuantity());
        itemDto.setUnitPrice(item.getPrice());
        orderItemDtoList.add(itemDto);
    }

    // 4. Set the items list in the DTO
    orderDto.setOrderItems(orderItemDtoList);

    // 5. Return the DTO
    return orderDto;
}
    * */
}
