package com.asindu.jinadasa_pos.mapper;

import com.asindu.jinadasa_pos.dto.response.CategoryResponse;
import com.asindu.jinadasa_pos.dto.response.ExtraResponse;
import com.asindu.jinadasa_pos.dto.response.ItemResponse;
import com.asindu.jinadasa_pos.entity.Category;
import com.asindu.jinadasa_pos.entity.Extra;
import com.asindu.jinadasa_pos.entity.Item;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.Set;

@Component
public class MenuMapper {
    public CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.isActive());
    }

    public ExtraResponse toResponse(Extra e, Set<Long> extrasWithRecipe) {
        return new ExtraResponse(e.getId(), e.getName(), e.getPrice(), e.isActive(), extrasWithRecipe.contains(e.getId()));
    }

    public ItemResponse toResponse(Item i, Set<Long> variantsWithRecipe, Set<Long> extrasWithRecipe) {
        return new ItemResponse(i.getId(), i.getName(), i.isActive(), i.isFullPortion(), i.isChooseInOrder(),
                i.getImageVersion(), toResponse(i.getCategory()),
                i.getVariants().stream().map(v -> new ItemResponse.Variant(v.getId(), v.getName(), v.getPrice(),
                        v.isActive(), variantsWithRecipe.contains(v.getId()))).toList(),
                i.getExtras().stream().sorted(Comparator.comparing(Extra::getName))
                        .map(e -> toResponse(e, extrasWithRecipe)).toList());
    }
}
