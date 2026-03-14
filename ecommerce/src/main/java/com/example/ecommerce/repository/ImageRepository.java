package com.example.ecommerce.repository;

import com.example.ecommerce.model.Image;
import com.example.ecommerce.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ImageRepository  extends JpaRepository<Image, Long> {
    List<Image> findByProductId(Long id);
}
