package com.asindu.jinadasa_pos.service;

import com.asindu.jinadasa_pos.dto.request.ItemRequest;
import com.asindu.jinadasa_pos.dto.response.ImageFile;
import com.asindu.jinadasa_pos.dto.response.ItemResponse;

import java.util.List;

public interface ItemService {
    List<ItemResponse> list();

    ItemResponse get(Long id);

    ItemResponse create(ItemRequest request);

    ItemResponse update(Long id, ItemRequest request);

    ImageFile getImage(Long id);

    ItemResponse saveImage(Long id, byte[] data);

    ItemResponse deleteImage(Long id);

    ImageFile getVariantImage(Long id);

    ItemResponse.Variant saveVariantImage(Long id, byte[] data);

    ItemResponse.Variant deleteVariantImage(Long id);
}
