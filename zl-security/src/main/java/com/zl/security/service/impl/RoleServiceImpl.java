package com.zl.security.service.impl;

import com.zl.model.entity.security.Role;

import com.zl.security.mapper.RoleMapper;
import com.zl.security.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

public class RoleServiceImpl implements RoleService {
    @Autowired
    private RoleMapper roleMapper;

    /**
     * 根据用户id获取角色列表
     * 
     * @param id
     * @return
     */
    @Override
    public List<Role> getRoleListByUserId(Long id) {
        return roleMapper.getRoleListByUserId(id);
    }

}