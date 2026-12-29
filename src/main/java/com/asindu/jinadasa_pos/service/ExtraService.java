package com.asindu.jinadasa_pos.service;

import com.asindu.jinadasa_pos.dto.request.ExtraRequest;
import com.asindu.jinadasa_pos.dto.response.ExtraResponse;

import java.util.List;

public interface ExtraService {
    List<ExtraResponse> list();

    ExtraResponse create(ExtraRequest request);

    ExtraResponse update(Long id, ExtraRequest request);
}
