package com.asindu.jinadasa_pos.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CostCorrectionResponse(Long id, BigDecimal oldCost, BigDecimal newCost, String reason, String username,
                                     LocalDateTime createdAt) {
}
