package com.cems.auth;
import com.cems.auth.dto.LoginDTO;
import com.cems.auth.service.impl.AuthServiceImpl;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.common.security.JwtService;
import com.cems.user.internal.*;
import com.cems.user.mapper.SysUserMapper;
import java.time.*;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class AuthServiceTest {
    @Test void seedHashLoginAndDisabledAccount() {
        SysUserMapper users=mock(SysUserMapper.class);
        JwtService jwt=new JwtService(Base64.getEncoder().encodeToString(new byte[32]),7200,Clock.systemUTC());
        AuthServiceImpl auth=new AuthServiceImpl(mock(UserCreator.class),users,new BCryptPasswordEncoder(10),jwt);
        UserRow row=new UserRow(); row.id=1L; row.role="STUDENT"; row.enabled=true;
        row.username="demo_student01"; row.displayName="模拟学生01";
        row.createdAt=row.updatedAt=LocalDateTime.of(2026,11,20,10,0);
        row.passwordHash="$2y$10$ozYnkJcmYAUy8gydUOpMg.UQuab0xItcGMgqLs19mXzN6iyInX7um";
        when(users.findLogin(row.username)).thenReturn(row);
        var dto=new LoginDTO(row.username,"CemsDemo!2026");
        var login=auth.login(dto);
        assertEquals("1",login.user().id()); assertEquals(1L,jwt.parse(login.token()));
        row.enabled=false;
        assertEquals(ErrorCode.LOGIN_FAILED,assertThrows(BusinessException.class,()->auth.login(dto)).error());
        row.enabled=true;
        assertEquals(ErrorCode.LOGIN_FAILED,assertThrows(BusinessException.class,()->auth.login(new LoginDTO(row.username,"wrongPassword"))).error());
    }
}
