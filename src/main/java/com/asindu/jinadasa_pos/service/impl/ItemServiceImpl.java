package com.asindu.jinadasa_pos.service.impl;

import com.asindu.jinadasa_pos.dto.request.ItemRequest;
import com.asindu.jinadasa_pos.dto.response.ImageFile;
import com.asindu.jinadasa_pos.dto.response.ItemResponse;
import com.asindu.jinadasa_pos.entity.Extra;
import com.asindu.jinadasa_pos.entity.Item;
import com.asindu.jinadasa_pos.entity.ItemImage;
import com.asindu.jinadasa_pos.entity.ItemVariant;
import com.asindu.jinadasa_pos.entity.VariantImage;
import com.asindu.jinadasa_pos.exception.BusinessRuleException;
import com.asindu.jinadasa_pos.exception.DuplicateResourceException;
import com.asindu.jinadasa_pos.exception.ResourceNotFoundException;
import com.asindu.jinadasa_pos.mapper.MenuMapper;
import com.asindu.jinadasa_pos.repository.CategoryRepository;
import com.asindu.jinadasa_pos.repository.ExtraRepository;
import com.asindu.jinadasa_pos.repository.ItemImageRepository;
import com.asindu.jinadasa_pos.repository.ItemRepository;
import com.asindu.jinadasa_pos.repository.ItemVariantRepository;
import com.asindu.jinadasa_pos.repository.RecipeLineRepository;
import com.asindu.jinadasa_pos.repository.VariantImageRepository;
import com.asindu.jinadasa_pos.service.ItemService;
import com.asindu.jinadasa_pos.util.ImageUtil;
import com.asindu.jinadasa_pos.util.MoneyUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private static final int MAX_IMAGE_BYTES = 1024 * 1024;

    private final ItemRepository items;
    private final ItemImageRepository images;
    private final ItemVariantRepository variants;
    private final VariantImageRepository variantImages;
    private final CategoryRepository categories;
    private final ExtraRepository extras;
    private final RecipeLineRepository recipes;
    private final MenuMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<ItemResponse> list() {
        Set<Long> variantRecipes = recipes.findVariantIdsWithRecipe();
        Set<Long> extraRecipes = recipes.findExtraIdsWithRecipe();
        return items.findAllWithCategory().stream()
                .map(i -> mapper.toResponse(i, variantRecipes, extraRecipes)).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ItemResponse get(Long id) {
        return respond(find(id));
    }

    @Override
    @Transactional
    public ItemResponse create(ItemRequest request) {
        return save(new Item(), request);
    }

    @Override
    @Transactional
    public ItemResponse update(Long id, ItemRequest request) {
        return save(find(id), request);
    }

    @Override
    @Transactional(readOnly = true)
    public ImageFile getImage(Long id) {
        return images.findById(id).map(i -> new ImageFile(i.getContentType(), i.getData()))
                .orElseThrow(() -> new ResourceNotFoundException("Photo"));
    }

    @Override
    @Transactional
    public ItemResponse saveImage(Long id, byte[] data) {
        Item item = find(id);
        images.save(new ItemImage(id, checkImage(data), data));
        item.setImageVersion(UUID.randomUUID().toString());
        return respond(item);
    }

    @Override
    @Transactional
    public ItemResponse deleteImage(Long id) {
        Item item = find(id);
        images.deleteById(id);
        item.setImageVersion(null);
        return respond(item);
    }

    @Override
    @Transactional(readOnly = true)
    public ImageFile getVariantImage(Long id) {
        return variantImages.findById(id).map(i -> new ImageFile(i.getContentType(), i.getData()))
                .orElseThrow(() -> new ResourceNotFoundException("Photo"));
    }

    @Override
    @Transactional
    public ItemResponse.Variant saveVariantImage(Long id, byte[] data) {
        ItemVariant variant = findVariant(id);
        variantImages.save(new VariantImage(id, checkImage(data), data));
        variant.setImageVersion(UUID.randomUUID().toString());
        return mapper.toResponse(variant, recipes.findVariantIdsWithRecipe());
    }

    @Override
    @Transactional
    public ItemResponse.Variant deleteVariantImage(Long id) {
        ItemVariant variant = findVariant(id);
        variantImages.deleteById(id);
        variant.setImageVersion(null);
        return mapper.toResponse(variant, recipes.findVariantIdsWithRecipe());
    }

    /** Returns the content type of a photo that may be saved. */
    private static String checkImage(byte[] data) {
        if (data.length > MAX_IMAGE_BYTES) {
            throw new BusinessRuleException("The photo must be smaller than 1 MB.");
        }
        return ImageUtil.contentType(data)
                .orElseThrow(() -> new BusinessRuleException("Choose a JPEG, PNG or WebP photo."));
    }

    private ItemResponse save(Item item, ItemRequest request) {
        String name = request.name().trim();
        if (items.findByName(name).filter(other -> other != item).isPresent()) {
            throw new DuplicateResourceException("An item with this name already exists.");
        }
        List<Extra> chosen = extras.findAllById(request.extraIds());
        if (chosen.size() != request.extraIds().size()) {
            throw new ResourceNotFoundException("Extra");
        }
        item.setCategory(categories.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category")));
        item.setName(name);
        item.setActive(request.active());
        item.setFullPortion(request.fullPortion());
        item.setChooseInOrder(request.chooseInOrder());
        item.getExtras().retainAll(chosen);
        item.getExtras().addAll(chosen);
        saveVariants(item, request.variants());
        return respond(items.saveAndFlush(item));
    }

    private void saveVariants(Item item, List<ItemRequest.VariantRequest> requests) {
        Set<String> names = new HashSet<>();
        Map<Long, ItemVariant> existing = item.getVariants().stream()
                .collect(Collectors.toMap(ItemVariant::getId, Function.identity()));
        for (ItemRequest.VariantRequest r : requests) {
            if (!names.add(r.name().trim().toLowerCase(Locale.ROOT))) {
                throw new BusinessRuleException("Two variants have the same name.");
            }
            ItemVariant variant;
            if (r.id() == null) {
                variant = new ItemVariant();
                variant.setItem(item);
                item.getVariants().add(variant);
            } else {
                variant = existing.remove(r.id());
                if (variant == null) {
                    throw new ResourceNotFoundException("Variant");
                }
            }
            variant.setName(r.name().trim());
            variant.setPrice(MoneyUtil.money(r.price()));
            variant.setActive(r.active());
        }
        if (!existing.isEmpty()) {
            throw new BusinessRuleException("Variants cannot be deleted. Make them inactive instead.");
        }
    }

    private ItemResponse respond(Item item) {
        return mapper.toResponse(item, recipes.findVariantIdsWithRecipe(), recipes.findExtraIdsWithRecipe());
    }

    private ItemVariant findVariant(Long id) {
        return variants.findById(id).orElseThrow(() -> new ResourceNotFoundException("Variant"));
    }

    private Item find(Long id) {
        return items.findById(id).orElseThrow(() -> new ResourceNotFoundException("Item"));
    }
}
