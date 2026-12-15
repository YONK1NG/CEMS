package com.cems.user.internal;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.user.entity.SysRole;
import com.cems.user.entity.SysUser;
import com.cems.user.mapper.SysRoleMapper;
import com.cems.user.mapper.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
@Service
public class StudentAccessImpl implements StudentAccess {
    private final SysUserMapper users;
    private final SysRoleMapper roles;
    public StudentAccessImpl(SysUserMapper users, SysRoleMapper roles) { this.users = users; this.roles = roles; }
    @Override @Transactional(propagation = Propagation.MANDATORY)
    public StudentRef lockEnabledStudent(long id) {
        SysUser row = users.lockById(id);
        if (row == null) throw new BusinessException(ErrorCode.NOT_FOUND);
        SysRole role = roles.selectById(row.roleId);
        if (role == null || !"STUDENT".equals(role.code)) throw new BusinessException(ErrorCode.NOT_FOUND);
        if (!Boolean.TRUE.equals(row.enabled)) throw new BusinessException(ErrorCode.REFERENCE_DISABLED);
        return new StudentRef(row.id, row.displayName);
    }
}
