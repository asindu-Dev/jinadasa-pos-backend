package com.asindu.jinadasa_pos.service;

import com.asindu.jinadasa_pos.dto.request.PurchaseRequest;
import com.asindu.jinadasa_pos.dto.response.PurchaseResponse;
import com.asindu.jinadasa_pos.security.AuthUser;

import java.util.List;

public interface PurchaseService {
    /** The latest 200 purchases, newest first. */
    List<PurchaseResponse> list();

    PurchaseResponse create(PurchaseRequest request, AuthUser user);
}
