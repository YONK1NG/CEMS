package com.cems.user.controller;
import com.cems.common.enums.UserRole;
import com.cems.common.result.*;
import com.cems.common.security.RequireRole;
import com.cems.common.validation.*;
import com.cems.user.dto.*;
import com.cems.user.service.UserService;
import com.cems.user.vo.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/users") @SecurityRequirement(name="bearerAuth")
public class UserController {
    private final UserService service;
    public UserController(UserService service) { this.service=service; }
    @GetMapping @RequireRole(UserRole.ADMIN)
    public Result<PageResult<UserVO>> list(HttpServletRequest request,
            @RequestParam(required=false) String page,@RequestParam(required=false) String size,
            @RequestParam(required=false) String username,@RequestParam(required=false) String role,
            @RequestParam(required=false) String enabled) {
        QueryParams.validate(request,"page","size","username","role","enabled");
        return Result.ok(service.list(PageQuery.parse(page,size),username,
                role==null?null:QueryParams.parseEnum(role,UserRole.class),
                enabled==null?null:QueryParams.parseBoolean(enabled)));
    }
    @PostMapping("/staff") @ResponseStatus(HttpStatus.CREATED) @RequireRole(UserRole.ADMIN)
    public Result<UserVO> createStaff(@Valid @RequestBody CreateStaffDTO dto,HttpServletRequest request) {
        QueryParams.validate(request); return Result.ok(service.createStaff(dto));
    }
    @PatchMapping("/{id}/enabled") @RequireRole(UserRole.ADMIN)
    public Result<UserVO> setEnabled(@PathVariable String id,@Valid @RequestBody EnabledDTO dto,HttpServletRequest request) {
        QueryParams.validate(request); return Result.ok(service.setEnabled(IdCodec.parseId(id),dto.enabled()));
    }
    @GetMapping("/student-lookup") @RequireRole(UserRole.STAFF)
    public Result<StudentLookupVO> studentLookup(@RequestParam String username,HttpServletRequest request) {
        QueryParams.validate(request,"username"); return Result.ok(service.studentLookup(username));
    }
}
