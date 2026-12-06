package com.javainterview.admin.converter;

import com.javainterview.admin.entity.AdminUser;
import com.javainterview.admin.vo.AdminUserVO;

/**
 * 管理员对象转换，显式映射，避免密码哈希等同名字段被带出。
 */
public final class AdminUserConverter {

    private AdminUserConverter() {
    }

    public static AdminUserVO toVO(AdminUser adminUser) {
        AdminUserVO vo = new AdminUserVO();
        vo.setId(adminUser.getId());
        vo.setUsername(adminUser.getUsername());
        return vo;
    }
}
