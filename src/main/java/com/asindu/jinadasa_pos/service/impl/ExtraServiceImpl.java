package com.asindu.jinadasa_pos.service.impl;

import com.asindu.jinadasa_pos.dto.request.ExtraRequest;
import com.asindu.jinadasa_pos.dto.response.ExtraResponse;
import com.asindu.jinadasa_pos.entity.Extra;
import com.asindu.jinadasa_pos.exception.DuplicateResourceException;
import com.asindu.jinadasa_pos.exception.ResourceNotFoundException;
import com.asindu.jinadasa_pos.mapper.MenuMapper;
import com.asindu.jinadasa_pos.repository.ExtraRepository;
import com.asindu.jinadasa_pos.repository.RecipeLineRepository;
import com.asindu.jinadasa_pos.service.ExtraService;
import com.asindu.jinadasa_pos.util.MoneyUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ExtraServiceImpl implements ExtraService {
    private final ExtraRepository extras;
    private final RecipeLineRepository recipes;
    private final MenuMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<ExtraResponse> list() {
        Set<Long> withRecipe = recipes.findExtraIdsWithRecipe();
        return extras.findAllByOrderByName().stream().map(e -> mapper.toResponse(e, withRecipe)).toList();
    }

    @Override
    @Transactional
    public ExtraResponse create(ExtraRequest request) {
        return save(new Extra(), request);
    }

    @Override
    @Transactional
    public ExtraResponse update(Long id, ExtraRequest request) {
        return save(extras.findById(id).orElseThrow(() -> new ResourceNotFoundException("Extra")), request);
    }

    private ExtraResponse save(Extra extra, ExtraRequest request) {
        String name = request.name().trim();
        if (extras.findByName(name).filter(other -> other != extra).isPresent()) {
            throw new DuplicateResourceException("An extra with this name already exists.");
        }
        extra.setName(name);
        extra.setPrice(MoneyUtil.money(request.price()));
        extra.setActive(request.active());
        return mapper.toResponse(extras.save(extra), recipes.findExtraIdsWithRecipe());
    }
}
