package com.cems.user.internal;
import com.cems.common.enums.UserRole;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.common.time.BusinessClock;
import com.cems.common.validation.PasswordValidator;
import com.cems.user.entity.SysUser;
import com.cems.user.mapper.*;
import com.cems.user.vo.UserVO;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
@Service
public class UserCreator {
    private final SysUserMapper users;
    private final SysRoleMapper roles;
    private final BCryptPasswordEncoder passwords;
    private final BusinessClock clock;
    public UserCreator(SysUserMapper users, SysRoleMapper roles, BCryptPasswordEncoder passwords, BusinessClock clock) {
        this.users=users; this.roles=roles; this.passwords=passwords; this.clock=clock;
    }
    @Transactional(propagation = Propagation.MANDATORY)
    public UserVO create(UserRole role, String username, String password, String displayName) {
        if (role != UserRole.STUDENT && role != UserRole.STAFF) throw new BusinessException(ErrorCode.FORBIDDEN);
        SysUser row = new SysUser();
        row.username = UserInputs.username(username);
        row.displayName = UserInputs.displayName(displayName);
        PasswordValidator.requireValid(password);
        row.roleId = roles.findId(role.name());
        if (row.roleId == null) throw new IllegalStateException("Role dictionary missing");
        row.passwordHash = passwords.encode(password);
        row.enabled = true;
        row.createdAt = row.updatedAt = clock.now();
        try {
            if (users.insert(row) != 1 || row.id == null) throw new IllegalStateException("User insert failed");
        } catch (DuplicateKeyException ex) { throw new BusinessException(ErrorCode.DUPLICATE_IDENTIFIER); }
        UserRow saved = users.findProfile(row.id);
        if (saved == null) throw new IllegalStateException("Inserted profile missing");
        return UserVO.from(saved);
    }
}
