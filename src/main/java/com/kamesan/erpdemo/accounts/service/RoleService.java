package com.kamesan.erpdemo.accounts.service;

import com.kamesan.erpdemo.accounts.entity.Role;
import com.kamesan.erpdemo.accounts.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 角色服務層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;

    /**
     * 分頁查詢所有角色
     */
    @Transactional(readOnly = true)
    public Page<Role> findAll(Pageable pageable) {
        return roleRepository.findAll(pageable);
    }

    /**
     * 查詢所有角色
     */
    @Transactional(readOnly = true)
    public List<Role> findAll() {
        return roleRepository.findAll();
    }

    /**
     * 根據 ID 查詢
     */
    @Transactional(readOnly = true)
    public Optional<Role> findById(Long id) {
        return roleRepository.findById(id);
    }

    /**
     * 根據代碼查詢
     */
    @Transactional(readOnly = true)
    public Optional<Role> findByCode(String code) {
        return roleRepository.findByCode(code);
    }

    /**
     * 儲存角色
     */
    @Transactional
    public Role save(Role role) {
        log.info("儲存角色: {}", role.getCode());
        return roleRepository.save(role);
    }

    /**
     * 刪除角色
     */
    @Transactional
    public void delete(Long id) {
        log.info("刪除角色: {}", id);
        roleRepository.deleteById(id);
    }

    /**
     * 檢查代碼是否存在
     */
    public boolean existsByCode(String code) {
        return roleRepository.existsByCode(code);
    }
}
