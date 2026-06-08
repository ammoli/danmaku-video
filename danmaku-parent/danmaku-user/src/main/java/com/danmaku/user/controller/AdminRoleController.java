package com.danmaku.user.controller;

import com.danmaku.common.util.RespResult;
import com.danmaku.user.entity.Permission;
import com.danmaku.user.entity.Role;
import com.danmaku.user.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/role")
public class AdminRoleController {

    @Autowired
    private RoleService roleService;

    @GetMapping("/list")
    public RespResult<List<Role>> getRoleList() {
        return RespResult.success(roleService.getRoleList());
    }

    @PostMapping
    public RespResult<Role> createRole(@RequestBody Role role) {
        return RespResult.success(roleService.createRole(role));
    }

    @PutMapping("/{id}")
    public RespResult<Role> updateRole(@PathVariable Long id, @RequestBody Role role) {
        role.setId(id);
        return RespResult.success(roleService.updateRole(role));
    }

    @DeleteMapping("/{id}")
    public RespResult<Void> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return RespResult.success();
    }

    @PostMapping("/{id}/permissions")
    public RespResult<Void> assignPermissions(@PathVariable Long id, @RequestBody Map<String, List<Long>> body) {
        roleService.assignPermissions(id, body.get("permissionIds"));
        return RespResult.success();
    }

    @GetMapping("/{id}/permissions")
    public RespResult<List<Permission>> getPermissionsByRoleId(@PathVariable Long id) {
        return RespResult.success(roleService.getPermissionsByRoleId(id));
    }

    @GetMapping("/permissions")
    public RespResult<List<Permission>> getAllPermissions() {
        return RespResult.success(roleService.getAllPermissions());
    }

    @PostMapping("/assign")
    public RespResult<Void> assignRoleToUser(@RequestBody Map<String, Long> body) {
        roleService.assignRoleToUser(body.get("userId"), body.get("roleId"));
        return RespResult.success();
    }
}
