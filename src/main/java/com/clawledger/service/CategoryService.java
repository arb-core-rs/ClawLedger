package com.clawledger.service;

import com.clawledger.common.ErrorCode;
import com.clawledger.common.exception.ApiException;
import com.clawledger.domain.Category;
import com.clawledger.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final LedgerService ledgerService;
    private final AuditService auditService;

    public CategoryService(CategoryRepository categoryRepository, LedgerService ledgerService, AuditService auditService) {
        this.categoryRepository = categoryRepository;
        this.ledgerService = ledgerService;
        this.auditService = auditService;
    }

    public List<Category> list(UUID ledgerId, UUID userId, String type) {
        ledgerService.require(ledgerId, userId);
        return type == null || type.isBlank()
                ? categoryRepository.findByLedgerIdAndActiveTrue(ledgerId)
                : categoryRepository.findByLedgerIdAndTypeAndActiveTrue(ledgerId, type);
    }

    @Transactional
    public Category create(UUID ledgerId, UUID userId, String type, String code, String name) {
        ledgerService.require(ledgerId, userId);
        Category category = new Category();
        category.setLedgerId(ledgerId);
        category.setType(type);
        category.setCode(code);
        category.setName(name);
        category = categoryRepository.save(category);
        auditService.log(userId, "user", "category", category.getId(), "create", null, category.getName());
        return category;
    }

    public Category require(UUID ledgerId, UUID categoryId) {
        return categoryRepository.findByIdAndLedgerId(categoryId, ledgerId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "category not found"));
    }
}
