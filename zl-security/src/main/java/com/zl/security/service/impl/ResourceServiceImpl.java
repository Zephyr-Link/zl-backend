package com.zl.security.service.impl;

import com.zl.model.entity.security.Resource;
import com.zl.model.entity.security.Role;

import com.zl.security.mapper.ResourceMapper;
import com.zl.security.mapper.RoleMapper;
import com.zl.security.service.ResourceService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ResourceServiceImpl implements ResourceService {
    @Autowired
    private ResourceMapper resourceMapper;
    @Autowired
    private RoleMapper roleMapper;

    /**
     * 根据用户id获取资源列表
     * 
     * @param userId
     * @return
     */
    @Override
    public List<Resource> getResourceListByUserId(Long userId) {
        List<Role> roles = roleMapper.getRoleListByUserId(userId);
        // 使用 LinkedHashMap 按资源 id 去重，避免原 contains 造成的 O(n²) 比较
        Map<Long, Resource> resourceMap = new LinkedHashMap<>();
        for (Role role : roles) {
            List<Resource> resources = resourceMapper.getResourceByRoleId(role.getId());
            for (Resource resource : resources) {
                resourceMap.putIfAbsent(resource.getId(), resource);
            }
        }
        return new ArrayList<>(resourceMap.values());
    }
}