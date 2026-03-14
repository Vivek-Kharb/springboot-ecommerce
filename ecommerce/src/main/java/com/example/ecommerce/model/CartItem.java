package com.example.ecommerce.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long  id;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;


    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne (cascade = CascadeType.ALL)
    @JoinColumn(name = "cart_id")
    private Cart cart;

    public void setTotalPrice() {
        if (this.unitPrice == null) {
            this.totalPrice = BigDecimal.ZERO;
            return;
        }

        BigDecimal quantityValue = new BigDecimal(this.quantity);
        this.totalPrice = this.unitPrice.multiply(quantityValue);
    }
}
