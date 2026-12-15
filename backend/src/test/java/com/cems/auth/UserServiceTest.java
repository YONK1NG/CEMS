package com.cems.auth;
import com.cems.common.enums.UserRole;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.common.security.*;
import com.cems.common.time.BusinessClock;
import com.cems.user.entity.*;
import com.cems.user.internal.*;
import com.cems.user.mapper.*;
import com.cems.user.service.impl.UserServiceImpl;
import java.time.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class UserServiceTest {
    private SysUserMapper users;
    private SysRoleMapper roles;
    private UserServiceImpl service;
    @BeforeEach void setup() {
        users=mock(SysUserMapper.class); roles=mock(SysRoleMapper.class);
        service=new UserServiceImpl(users,roles,mock(UserCreator.class),new BusinessClock(Clock.systemUTC()));
        UserContext.set(new CurrentUser(16,UserRole.ADMIN));
    }
    @AfterEach void cleanup() { UserContext.clear(); }
    @Test void administratorCannotBeChanged() {
        SysUser row=new SysUser(); row.roleId=3L;
        SysRole role=new SysRole(); role.code="ADMIN";
        when(users.lockById(16L)).thenReturn(row); when(roles.selectById(3L)).thenReturn(role);
        assertEquals(ErrorCode.INVALID_STATE,assertThrows(BusinessException.class,()->service.setEnabled(16,false)).error());
        verify(users,never()).setEnabled(anyLong(),anyBoolean(),any());
    }
    @Test void unchangedEnabledIsIdempotent() {
        SysUser row=new SysUser(); row.roleId=1L; row.enabled=true;
        SysRole role=new SysRole(); role.code="STUDENT";
        UserRow profile=new UserRow(); profile.id=1L; profile.enabled=true; profile.role="STUDENT";
        when(users.lockById(1L)).thenReturn(row); when(roles.selectById(1L)).thenReturn(role); when(users.findProfile(1L)).thenReturn(profile);
        assertTrue(service.setEnabled(1,true).enabled());
        verify(users,never()).setEnabled(anyLong(),anyBoolean(),any());
    }
}
