package com.example.ecommerce.service.cart;

import com.example.ecommerce.exceptions.ResourceNotFoundException;
import com.example.ecommerce.model.Cart;
import com.example.ecommerce.repository.CartItemRepository;
import com.example.ecommerce.repository.CartRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CartService implements ICartService{
    private  final CartRepository cartRepository;
    private final CartItemRepository    cartItemRepository;


    @Override
    public Cart getCart(Long id) {
      return cartRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

    }


    @Transactional
    @Override
    public void clearCart(Long id) {
        Cart cart = getCart(id);
        cartItemRepository.deleteAllByCartId(id);
        cart.getItems().clear();
        cartRepository.deleteById(id);
       // cart.updateTotalAmount();

    }
    @Override
    public BigDecimal getTotalPrice(Long id) {
        Cart cart = getCart(id);
        return cart.getTotalAmount();
    }

    public Long initializeNewCart() {
        Cart newCart = new Cart();
        return cartRepository.save(newCart).getId();
    }
    @Override
    public Cart getCartByUserId(Long userId) {
        return cartRepository.findByUserId(userId);
    }
}
