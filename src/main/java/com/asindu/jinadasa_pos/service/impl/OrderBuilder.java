package com.asindu.jinadasa_pos.service.impl;

import com.asindu.jinadasa_pos.dto.request.OrderLineRequest;
import com.asindu.jinadasa_pos.entity.*;
import com.asindu.jinadasa_pos.exception.BusinessRuleException;
import com.asindu.jinadasa_pos.repository.ExtraRepository;
import com.asindu.jinadasa_pos.repository.ItemVariantRepository;
import com.asindu.jinadasa_pos.repository.RecipeLineRepository;
import com.asindu.jinadasa_pos.repository.SettingsRepository;
import com.asindu.jinadasa_pos.service.PricingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Turns requested dishes into order lines with current names, prices and recipe quantities. */
@Component
@RequiredArgsConstructor
class OrderBuilder {
    /** A new, unsaved line, and the ingredient quantities it needs by ingredient ID. */
    record Draft(OrderLine line, Map<Long, BigDecimal> needs) {
    }

    private final ItemVariantRepository variants;
    private final ExtraRepository extras;
    private final RecipeLineRepository recipes;
    private final SettingsRepository settings;
    private final PricingService pricing;

    List<Draft> build(List<OrderLineRequest> requests) {
        Set<Long> variantIds = requests.stream().map(OrderLineRequest::variantId).collect(Collectors.toSet());
        Set<Long> extraIds = requests.stream().flatMap(r -> r.extras().stream())
                .map(OrderLineRequest.ExtraRequestLine::extraId).collect(Collectors.toSet());
        Map<Long, ItemVariant> variantsById = variants.findAllById(variantIds).stream()
                .collect(Collectors.toMap(ItemVariant::getId, Function.identity()));
        Map<Long, Extra> extrasById = extras.findAllById(extraIds).stream()
                .collect(Collectors.toMap(Extra::getId, Function.identity()));
        Map<Long, List<RecipeLine>> variantRecipes = recipes.findByVariantIdIn(variantIds).stream()
                .collect(Collectors.groupingBy(RecipeLine::getVariantId));
        Map<Long, List<RecipeLine>> extraRecipes = recipes.findByExtraIdIn(extraIds).stream()
                .collect(Collectors.groupingBy(RecipeLine::getExtraId));

        Settings prices = settings.findById(Settings.ONLY_ID).orElseThrow();
        BigDecimal fullShare = prices.getFullPortionRecipePercent().movePointLeft(2);

        List<Draft> drafts = new ArrayList<>();
        for (OrderLineRequest r : requests) {
            ItemVariant variant = variantsById.get(r.variantId());
            requireForSale(variant);
            Item item = variant.getItem();
            boolean full = r.fullPortion();
            if (full && !item.isFullPortion()) {
                throw unavailable("A full portion of " + item.getName());
            }
            List<RecipeLine> recipe = variantRecipes.getOrDefault(variant.getId(), List.of());
            OrderLine line = new OrderLine();
            line.setVariant(variant);
            line.setItemName(item.getName());
            line.setVariantName(variant.getName());
            line.setFullPortion(full);
            line.setUnitPrice(full ? variant.getPrice().add(prices.getFullPortionPrice()) : variant.getPrice());
            line.setQuantity(r.quantity());
            line.setHadRecipe(!recipe.isEmpty());

            Map<Long, BigDecimal> needs = new TreeMap<>();
            BigDecimal portions = BigDecimal.valueOf(r.quantity());
            addNeeds(needs, recipe, full ? portions.multiply(fullShare) : portions);
            Set<Long> used = new HashSet<>();
            for (OrderLineRequest.ExtraRequestLine e : r.extras()) {
                Extra extra = extrasById.get(e.extraId());
                if (extra == null || !extra.isActive() || !item.getExtras().contains(extra)) {
                    throw unavailable("An extra for " + item.getName());
                }
                if (!used.add(extra.getId())) {
                    throw new BusinessRuleException(extra.getName() + " was added twice to the same dish.");
                }
                List<RecipeLine> extraRecipe = extraRecipes.getOrDefault(extra.getId(), List.of());
                OrderLineExtra lineExtra = new OrderLineExtra();
                lineExtra.setOrderLine(line);
                lineExtra.setExtra(extra);
                lineExtra.setExtraName(extra.getName());
                lineExtra.setUnitPrice(extra.getPrice());
                lineExtra.setQuantityPerPortion(e.quantityPerPortion());
                lineExtra.setHadRecipe(!extraRecipe.isEmpty());
                line.getExtras().add(lineExtra);
                addNeeds(needs, extraRecipe, BigDecimal.valueOf(r.quantity() * e.quantityPerPortion()));
            }
            line.setLineAmount(pricing.lineAmount(line.getUnitPrice(), line.getExtras().stream()
                    .map(e -> new PricingService.ExtraPrice(e.getUnitPrice(), e.getQuantityPerPortion())).toList(), r.quantity()));
            drafts.add(new Draft(line, needs));
        }
        return drafts;
    }

    static Map<Long, BigDecimal> totalNeeds(List<Draft> drafts) {
        Map<Long, BigDecimal> total = new TreeMap<>();
        drafts.forEach(d -> d.needs().forEach((id, quantity) -> total.merge(id, quantity, BigDecimal::add)));
        return total;
    }

    private void addNeeds(Map<Long, BigDecimal> needs, List<RecipeLine> recipe, BigDecimal portions) {
        // getId() on an unloaded ingredient does not read it. It is read later, with a lock.
        recipe.forEach(l -> needs.merge(l.getIngredient().getId(),
                l.getQuantity().multiply(portions).setScale(3, RoundingMode.HALF_UP), BigDecimal::add));
    }

    private void requireForSale(ItemVariant v) {
        if (v == null) {
            throw unavailable("A dish");
        }
        Item item = v.getItem();
        if (!v.isActive() || !item.isActive() || !item.getCategory().isActive()) {
            throw unavailable(item.getName() + " - " + v.getName());
        }
    }

    private BusinessRuleException unavailable(String what) {
        return new BusinessRuleException("ITEM_UNAVAILABLE", what + " is no longer for sale. Remove it and try again.");
    }
}
