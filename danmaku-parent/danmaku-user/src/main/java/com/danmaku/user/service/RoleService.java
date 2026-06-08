package com.danmaku.user.service;

import com.danmaku.user.entity.Permission;
import com.danmaku.user.entity.Role;

import java.util.List;

public interface RoleService {

    List<Role> getRoleList();

    Role createRole(Role role);

    Role updateRole(Role role);

    void deleteRole(Long id);

    void assignPermissions(Long roleId, List<Long> permissionIds);

    List<Permission> getPermissionsByRoleId(Long roleId);

    List<Permission> getAllPermissions();

    void assignRoleToUser(Long userId, Long roleId);
}
