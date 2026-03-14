package com.example.ecommerce.service.category;

import com.example.ecommerce.exceptions.AlreadyExistsException;
import com.example.ecommerce.exceptions.ResourceNotFoundException;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class CategoryService implements ICategoryService{

    private final CategoryRepository categoryRepository;

    @Override
    public Category getCategoryById(Long id) {

        Optional<Category> optionalCategory = categoryRepository.findById(id);

        if (optionalCategory.isPresent()) {
            return optionalCategory.get();
        } else {
            throw new ResourceNotFoundException("Category not found!");
        }
    }

    @Override
    public Category getCategoryByName(String name) {
        return categoryRepository.findByName(name);
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }


    @Override
    public Category addCategory(Category category) {

        boolean exists = categoryRepository.existsByName(category.getName());

        if (exists) {
            throw new AlreadyExistsException(category.getName() + " already exists");
        }

        return categoryRepository.save(category);
    }
    @Override
    public Category updateCategory(Category category, Long id) {

        Category oldCategory = getCategoryById(id);
        if (oldCategory == null) {
            throw new ResourceNotFoundException("Category not found!");
        }
        oldCategory.setName(category.getName());

        return categoryRepository.save(oldCategory);
    }

    @Override
    public void deleteCategoryById(Long id) {
        categoryRepository.findById(id)
                .ifPresentOrElse(categoryRepository::delete, () -> {
                    throw new ResourceNotFoundException("Category not found!");
                });

    }

    /*
    *
    * @Override
    public void deleteCategoryById(Long id) {

        Optional<Category> optionalCategory = categoryRepository.findById(id);

        if (optionalCategory.isPresent()) {
            Category category = optionalCategory.get();
            categoryRepository.delete(category);
        } else {
            throw new ResourceNotFoundException("Category not found!");
        }
    }
    * */
}
