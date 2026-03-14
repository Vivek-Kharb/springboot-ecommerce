package com.example.ecommerce.service.product;

import com.example.ecommerce.dto.ImageDto;
import com.example.ecommerce.dto.ProductDto;
import com.example.ecommerce.exceptions.ResourceNotFoundException;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.model.Image;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.CategoryRepository;
import com.example.ecommerce.repository.ImageRepository;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.request.AddProductRequest;
import com.example.ecommerce.request.ProductUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService implements IProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ModelMapper modelMapper;
    private final ImageRepository imageRepository;

    @Override
    public Product addProduct(AddProductRequest request) {

        // get category name from request
        String categoryName = request.getCategory().getName();

        // find category in database
        Category category = categoryRepository.findByName(categoryName);

        // if category does not exist, create and save a new one
        if (category == null) {
            Category newCategory = new Category(categoryName);
            category = categoryRepository.save(newCategory);
        }

        // set category in request
        request.setCategory(category);

        // create product object
        Product product = createProduct(request, category);

        // save product
        Product savedProduct = productRepository.save(product);

        return savedProduct;
    }

    private Product createProduct(AddProductRequest request, Category category) {
        return new Product(
                request.getName(),
                request.getBrand(),
                request.getPrice(),
                request.getInventory(),
                request.getDescription(),
                category
        );
    }

    @Override
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found!"));

    }

    @Override
    public void deleteProductById(Long id) {
        productRepository.findById(id)
                .ifPresentOrElse(productRepository::delete,
                        () -> {
                            throw new ResourceNotFoundException("Product not found!");
                        });
    }

    /*

     @Override
    public void deleteProductById(Long id) {

        Optional<Product> optionalProduct = productRepository.findById(id);

        if (optionalProduct.isPresent()) {
            Product product = optionalProduct.get();
            productRepository.delete(product);
        } else {
            throw new ResourceNotFoundException("Product not found!");
        }
    }
    *
    *
    * */


    @Override
    public Product updateProduct(ProductUpdateRequest request, Long productId) {

        Optional<Product> optionalProduct = productRepository.findById(productId);

        if (optionalProduct.isPresent()) {

            Product existingProduct = optionalProduct.get();

            existingProduct = updateExistingProduct(existingProduct, request);

            Product savedProduct = productRepository.save(existingProduct);

            return savedProduct;

        } else {
            throw new ResourceNotFoundException("Product not found!");
        }
    }

    @Override
    public Product updateExistingProduct(Product existingProduct, ProductUpdateRequest request) {
        existingProduct.setName(request.getName());
        existingProduct.setBrand(request.getBrand());
        existingProduct.setPrice(request.getPrice());
        existingProduct.setInventory(request.getInventory());
        existingProduct.setDescription(request.getDescription());

        Category category = categoryRepository.findByName(request.getCategory().getName());
        existingProduct.setCategory(category);
        return existingProduct;

    }


    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategoryName(category);
    }

    @Override
    public List<Product> getProductsByBrand(String brand) {
        return productRepository.findByBrand(brand);
    }

    @Override
    public List<Product> getProductsByCategoryAndBrand(String category, String brand) {
        return productRepository.findByCategoryNameAndBrand(category, brand);
    }

    @Override
    public List<Product> getProductsByName(String name) {
        return productRepository.findByName(name);
    }

    @Override
    public List<Product> getProductsByBrandAndName(String brand, String name) {
        return productRepository.findByBrandAndName(brand, name);
    }

    @Override
    public Long countProductsByBrandAndName(String brand, String name) {
        return productRepository.countByBrandAndName(brand, name);
    }

    @Override
    public List<ProductDto> getConvertedProducts(List<Product> products) {

        List<ProductDto> productDtos = new ArrayList<>();

        for (Product product : products) {
            ProductDto dto = convertToDto(product);
            productDtos.add(dto);
        }

        return productDtos;
    }

    /*
    * @Override
    public List<ProductDto> getConvertedProducts(List<Product> products) {
      return products.stream().map(this::convertToDto).toList();
    }
    *
    * */

    @Override
    public ProductDto convertToDto(Product product) {

        ProductDto productDto = modelMapper.map(product, ProductDto.class);

        List<Image> images = imageRepository.findByProductId(product.getId());

        List<ImageDto> imageDtos = new ArrayList<>();

        for (Image image : images) {
            ImageDto imageDto = modelMapper.map(image, ImageDto.class);
            imageDtos.add(imageDto);
        }

        productDto.setImages(imageDtos);

        return productDto;
    }

    /*
    *
    *  @Override
    public ProductDto convertToDto(Product product) {
        ProductDto productDto = modelMapper.map(product, ProductDto.class);
        List<Image> images = imageRepository.findByProductId(product.getId());
        List<ImageDto> imageDtos = images.stream()
                .map(image -> modelMapper.map(image, ImageDto.class))
                .toList();
        productDto.setImages(imageDtos);
        return productDto;
    }
    * */
}
