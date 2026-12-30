package com.asindu.jinadasa_pos.service;

import com.asindu.jinadasa_pos.dto.request.CategoryRequest;
import com.asindu.jinadasa_pos.dto.response.CategoryResponse;

import java.util.List;

public interface CategoryService {
    List<CategoryResponse> list();

    CategoryResponse create(CategoryRequest request);

    CategoryResponse update(Long id, CategoryRequest request);
}
