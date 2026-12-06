package com.javainterview.admin.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.javainterview.admin.entity.AdminUser;
import com.javainterview.admin.mapper.AdminUserMapper;
import com.javainterview.admin.service.AdminUserService;
import org.springframework.stereotype.Service;

/**
 * 管理员业务实现。
 */
@Service
public class AdminUserServiceImpl extends ServiceImpl<AdminUserMapper, AdminUser>
        implements AdminUserService {

    @Override
    public AdminUser getByUsername(String username) {
        return lambdaQuery().eq(AdminUser::getUsername, username).one();
    }
}
