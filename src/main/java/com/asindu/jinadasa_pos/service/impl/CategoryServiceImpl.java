package com.asindu.jinadasa_pos.service.impl;

import com.asindu.jinadasa_pos.dto.request.CategoryRequest;
import com.asindu.jinadasa_pos.dto.response.CategoryResponse;
import com.asindu.jinadasa_pos.entity.Category;
import com.asindu.jinadasa_pos.exception.DuplicateResourceException;
import com.asindu.jinadasa_pos.exception.ResourceNotFoundException;
import com.asindu.jinadasa_pos.mapper.MenuMapper;
import com.asindu.jinadasa_pos.repository.CategoryRepository;
import com.asindu.jinadasa_pos.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categories;
    private final MenuMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> list() {
        return categories.findAllByOrderByName().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        return save(new Category(), request);
    }

    @Override
    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        return save(categories.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category")), request);
    }

    private CategoryResponse save(Category category, CategoryRequest request) {
        String name = request.name().trim();
        if (categories.findByName(name).filter(other -> other != category).isPresent()) {
            throw new DuplicateResourceException("A category with this name already exists.");
        }
        category.setName(name);
        category.setActive(request.active());
        return mapper.toResponse(categories.save(category));
    }
}
