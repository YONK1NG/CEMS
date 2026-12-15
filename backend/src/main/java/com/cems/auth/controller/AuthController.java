package com.cems.auth.controller;
import com.cems.auth.dto.*;
import com.cems.auth.service.AuthService;
import com.cems.auth.vo.LoginVO;
import com.cems.common.enums.UserRole;
import com.cems.common.result.Result;
import com.cems.common.security.RequireRole;
import com.cems.common.validation.QueryParams;
import com.cems.user.vo.UserVO;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service) { this.service=service; }
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public Result<UserVO> register(@Valid @RequestBody RegisterDTO dto,HttpServletRequest request) {
        QueryParams.validate(request); return Result.ok(service.register(dto));
    }
    @PostMapping("/login")
    public ResponseEntity<Result<LoginVO>> login(@Valid @RequestBody LoginDTO dto,HttpServletRequest request) {
        QueryParams.validate(request);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Result.ok(service.login(dto)));
    }
    @GetMapping("/me") @RequireRole({UserRole.STUDENT,UserRole.STAFF,UserRole.ADMIN}) @SecurityRequirement(name="bearerAuth")
    public Result<UserVO> me(HttpServletRequest request) { QueryParams.validate(request); return Result.ok(service.me()); }
}
