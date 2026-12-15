package com.cems.auth;
import com.cems.auth.controller.AuthController;
import com.cems.auth.service.AuthService;
import com.cems.common.exception.GlobalExceptionHandler;
import com.cems.common.exception.BusinessException;
import com.cems.common.security.*;
import com.cems.interceptor.AuthInterceptor;
import com.cems.user.controller.UserController;
import com.cems.user.internal.UserRow;
import com.cems.user.mapper.SysUserMapper;
import com.cems.user.service.UserService;
import com.cems.user.vo.UserVO;
import com.cems.common.enums.UserRole;
import java.time.Clock;
import java.util.Base64;
import org.junit.jupiter.api.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
class AuthInterceptorTest {
    private MockMvc mvc;
    private UserRow row;
    private String bearer;
    @BeforeEach void setup() {
        var users=mock(SysUserMapper.class);
        var jwt=new JwtService(Base64.getEncoder().encodeToString(new byte[32]),7200,Clock.systemUTC());
        row=new UserRow(); row.id=1L; row.role="STUDENT"; row.enabled=true;
        when(users.findProfile(1L)).thenReturn(row);
        AuthService auth=mock(AuthService.class);
        when(auth.me()).thenAnswer(invocation->{
            assertEquals(1L,UserContext.require().id());
            return new UserVO("1","demo_student01","学生",UserRole.STUDENT,true,"2026-12-06T10:00:00.000+08:00","2026-12-06T10:00:00.000+08:00");
        });
        mvc=MockMvcBuilders.standaloneSetup(new AuthController(auth),new UserController(mock(UserService.class)))
                .setControllerAdvice(new GlobalExceptionHandler()).addInterceptors(new AuthInterceptor(jwt,users)).build();
        bearer="Bearer "+jwt.issue(1L);
    }
    @AfterEach void cleanup() { UserContext.clear(); }
    @Test void missingToken() throws Exception {
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized()).andExpect(header().string("WWW-Authenticate","Bearer")).andExpect(jsonPath("$.code").value(40102));
    }
    @Test void forbiddenRole() throws Exception {
        mvc.perform(get("/api/users").header("Authorization",bearer)).andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value(40301));
        assertThrows(BusinessException.class,UserContext::require);
    }
    @Test void enabledThenDisabledWithSameToken() throws Exception {
        mvc.perform(get("/api/auth/me").header("Authorization",bearer)).andExpect(status().isOk()).andExpect(jsonPath("$.data.id").value("1"));
        assertThrows(BusinessException.class,UserContext::require);
        row.enabled=false;
        mvc.perform(get("/api/auth/me").header("Authorization",bearer)).andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value(40302));
        assertThrows(BusinessException.class,UserContext::require);
    }
}
