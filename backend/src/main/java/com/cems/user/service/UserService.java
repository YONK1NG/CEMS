package com.cems.user.service;
import com.cems.common.enums.UserRole;
import com.cems.common.result.PageResult;
import com.cems.common.validation.PageQuery;
import com.cems.user.dto.CreateStaffDTO;
import com.cems.user.vo.*;
public interface UserService {
    PageResult<UserVO> list(PageQuery page, String username, UserRole role, Boolean enabled);
    UserVO createStaff(CreateStaffDTO dto);
    UserVO setEnabled(long id, boolean enabled);
    StudentLookupVO studentLookup(String username);
}
