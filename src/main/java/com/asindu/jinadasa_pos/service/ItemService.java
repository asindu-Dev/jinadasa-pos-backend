package com.asindu.jinadasa_pos.service;

import com.asindu.jinadasa_pos.dto.request.ItemRequest;
import com.asindu.jinadasa_pos.dto.response.ItemResponse;

import java.util.List;

public interface ItemService {
    List<ItemResponse> list();

    ItemResponse get(Long id);

    ItemResponse create(ItemRequest request);

    ItemResponse update(Long id, ItemRequest request);
}
