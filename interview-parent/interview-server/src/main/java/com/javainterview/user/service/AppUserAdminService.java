package com.javainterview.user.service;

import com.javainterview.common.response.PageResult;
import com.javainterview.user.dto.AdminPunishDTO;
import com.javainterview.user.dto.AdminUserQueryDTO;
import com.javainterview.user.vo.AdminAppUserDetailVO;
import com.javainterview.user.vo.AdminAppUserItemVO;

/**
 * 后台用户管理：查询与处罚。
 */
public interface AppUserAdminService {

    PageResult<AdminAppUserItemVO> page(AdminUserQueryDTO query);

    AdminAppUserDetailVO getDetail(Long id);

    void punish(Long id, AdminPunishDTO dto, Long adminId, String ip);
}
