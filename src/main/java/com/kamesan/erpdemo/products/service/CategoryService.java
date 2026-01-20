package com.kamesan.erpdemo.products.service;

import com.kamesan.erpdemo.products.entity.Category;
import com.kamesan.erpdemo.products.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 商品分類服務層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public Page<Category> findAll(Pageable pageable) {
        return categoryRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public List<Category> findAllActive() {
        return categoryRepository.findByIsActiveTrueOrderBySortOrder();
    }

    @Transactional(readOnly = true)
    public List<Category> findTopLevel() {
        return categoryRepository.findByParentIsNullOrderBySortOrder();
    }

    @Transactional(readOnly = true)
    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    @Transactional
    public Category save(Category category) {
        log.info("儲存分類: {}", category.getCode());
        return categoryRepository.save(category);
    }

    @Transactional
    public void delete(Long id) {
        log.info("刪除分類: {}", id);
        categoryRepository.deleteById(id);
    }

    public boolean existsByCode(String code) {
        return categoryRepository.existsByCode(code);
    }
}
