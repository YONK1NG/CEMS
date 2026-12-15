package com.cems.auth.service.impl;
import com.cems.auth.dto.*;
import com.cems.auth.service.AuthService;
import com.cems.auth.vo.LoginVO;
import com.cems.common.enums.UserRole;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.common.security.*;
import com.cems.common.validation.PasswordValidator;
import com.cems.user.internal.*;
import com.cems.user.mapper.SysUserMapper;
import com.cems.user.vo.UserVO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AuthServiceImpl implements AuthService {
    private final UserCreator creator;
    private final SysUserMapper users;
    private final BCryptPasswordEncoder passwords;
    private final JwtService jwt;
    private final String dummyHash;
    public AuthServiceImpl(UserCreator creator, SysUserMapper users, BCryptPasswordEncoder passwords, JwtService jwt) {
        this.creator=creator; this.users=users; this.passwords=passwords; this.jwt=jwt;
        this.dummyHash=passwords.encode(java.util.UUID.randomUUID().toString());
    }
    @Override @Transactional
    public UserVO register(RegisterDTO dto) {
        return creator.create(UserRole.STUDENT, dto.username(), dto.password(), dto.displayName());
    }
    @Override @Transactional(readOnly=true)
    public LoginVO login(LoginDTO dto) {
        String username=UserInputs.username(dto.username());
        PasswordValidator.requireValid(dto.password());
        UserRow row=users.findLogin(username);
        boolean matches=passwords.matches(dto.password(), row == null ? dummyHash : row.passwordHash);
        if (row == null || !matches || !Boolean.TRUE.equals(row.enabled)) throw new BusinessException(ErrorCode.LOGIN_FAILED);
        return new LoginVO(jwt.issue(row.id), "Bearer", jwt.ttlSeconds(), UserVO.from(row));
    }
    @Override @Transactional(readOnly=true)
    public UserVO me() {
        UserRow row=users.findProfile(UserContext.require().id());
        if (row == null) throw new BusinessException(ErrorCode.INVALID_TOKEN);
        if (!Boolean.TRUE.equals(row.enabled)) throw new BusinessException(ErrorCode.ACCOUNT_DISABLED);
        return UserVO.from(row);
    }
}
