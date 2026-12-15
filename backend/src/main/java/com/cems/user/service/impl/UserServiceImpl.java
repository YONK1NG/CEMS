package com.cems.user.service.impl;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cems.common.enums.UserRole;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.*;
import com.cems.common.security.UserContext;
import com.cems.common.time.BusinessClock;
import com.cems.common.validation.*;
import com.cems.user.dto.CreateStaffDTO;
import com.cems.user.entity.*;
import com.cems.user.internal.*;
import com.cems.user.mapper.*;
import com.cems.user.service.UserService;
import com.cems.user.vo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
@Service
public class UserServiceImpl implements UserService {
    private final SysUserMapper users;
    private final SysRoleMapper roles;
    private final UserCreator creator;
    private final BusinessClock clock;
    public UserServiceImpl(SysUserMapper users, SysRoleMapper roles, UserCreator creator, BusinessClock clock) {
        this.users=users; this.roles=roles; this.creator=creator; this.clock=clock;
    }
    @Override @Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ)
    public PageResult<UserVO> list(PageQuery page, String username, UserRole role, Boolean enabled) {
        UserContext.requireRole(UserRole.ADMIN);
        IPage<UserRow> result=users.listUsers(page.<UserRow>toPage(), username == null ? null : UserInputs.username(username),
                role == null ? null : role.name(), enabled);
        return new PageResult<>(result.getRecords().stream().map(UserVO::from).toList(), result.getTotal(), page.page(), page.size());
    }
    @Override @Transactional
    public UserVO createStaff(CreateStaffDTO dto) {
        UserContext.requireRole(UserRole.ADMIN);
        return creator.create(UserRole.STAFF,dto.username(),dto.password(),dto.displayName());
    }
    @Override @Transactional
    public UserVO setEnabled(long id, boolean enabled) {
        UserContext.requireRole(UserRole.ADMIN);
        SysUser row=users.lockById(id);
        if (row == null) throw new BusinessException(ErrorCode.NOT_FOUND);
        SysRole role=roles.selectById(row.roleId);
        if (role == null) throw new IllegalStateException("Role missing");
        if (!"STUDENT".equals(role.code) && !"STAFF".equals(role.code)) throw new BusinessException(ErrorCode.INVALID_STATE);
        if (Boolean.TRUE.equals(row.enabled) != enabled) {
            var now=clock.now();
            if (now.isBefore(row.updatedAt)) now=row.updatedAt;
            if (users.setEnabled(id,enabled,now) != 1) throw new IllegalStateException("User update failed");
        }
        UserRow saved=users.findProfile(id);
        if (saved == null) throw new IllegalStateException("Updated profile missing");
        return UserVO.from(saved);
    }
    @Override @Transactional(readOnly=true)
    public StudentLookupVO studentLookup(String username) {
        UserContext.requireRole(UserRole.STAFF);
        UserRow row=users.findEnabledStudent(UserInputs.username(username));
        if (row == null) throw new BusinessException(ErrorCode.NOT_FOUND);
        return new StudentLookupVO(IdCodec.formatId(row.id),row.username,row.displayName);
    }
}
