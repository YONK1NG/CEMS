package com.cems.interceptor;
import com.cems.common.enums.UserRole;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.common.security.*;
import com.cems.user.internal.UserRow;
import com.cems.user.mapper.SysUserMapper;
import jakarta.servlet.http.*;
import java.util.*;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.AsyncHandlerInterceptor;
@Component
public class AuthInterceptor implements AsyncHandlerInterceptor {
    private final JwtService jwt;
    private final SysUserMapper users;
    public AuthInterceptor(JwtService jwt, SysUserMapper users) { this.jwt=jwt; this.users=users; }
    @Override public boolean preHandle(HttpServletRequest request,HttpServletResponse response,Object handler) {
        UserContext.clear();
        String path=request.getRequestURI().substring(request.getContextPath().length());
        String method=request.getMethod();
        if ((method.equals("POST") && (path.equals("/api/auth/register") || path.equals("/api/auth/login")))
                || (method.equals("GET") && path.equals("/api/health"))) return true;
        if (!(handler instanceof HandlerMethod hm)) return true; // non-controller resource handling
        boolean ok=false;
        try {
            List<String> headers=Collections.list(request.getHeaders("Authorization"));
            if (headers.size()!=1) throw new BusinessException(ErrorCode.INVALID_TOKEN);
            String header=headers.getFirst();
            if (!header.matches("(?i:Bearer) [A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+"))
                throw new BusinessException(ErrorCode.INVALID_TOKEN);
            long id=jwt.parse(header.substring(7));
            UserRow row=users.findProfile(id);
            if (row==null) throw new BusinessException(ErrorCode.INVALID_TOKEN);
            if (!Boolean.TRUE.equals(row.enabled)) throw new BusinessException(ErrorCode.ACCOUNT_DISABLED);
            UserRole role=UserRole.valueOf(row.role);
            RequireRole allowed=AnnotatedElementUtils.findMergedAnnotation(hm.getMethod(),RequireRole.class);
            if (allowed==null) allowed=AnnotatedElementUtils.findMergedAnnotation(hm.getBeanType(),RequireRole.class);
            if (allowed==null || !Arrays.asList(allowed.value()).contains(role)) throw new BusinessException(ErrorCode.FORBIDDEN);
            UserContext.set(new CurrentUser(id,role));
            ok=true;
            return true;
        } finally { if (!ok) UserContext.clear(); }
    }
    @Override public void afterCompletion(HttpServletRequest request,HttpServletResponse response,Object handler,Exception ex) { UserContext.clear(); }
    @Override public void afterConcurrentHandlingStarted(HttpServletRequest request,HttpServletResponse response,Object handler) { UserContext.clear(); }
}
