package com.cems.masterdata.controller;
import com.cems.common.enums.UserRole;
import com.cems.common.result.*;
import com.cems.common.security.RequireRole;
import com.cems.common.validation.*;
import com.cems.masterdata.dto.*;
import com.cems.masterdata.service.CompanyService;
import com.cems.masterdata.vo.MasterVO;
import com.cems.user.dto.EnabledDTO;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/companies") @SecurityRequirement(name = "bearerAuth")
public class CompanyController {
    private final CompanyService service;
    public CompanyController(CompanyService service) { this.service = service; }
    @GetMapping @RequireRole({UserRole.STUDENT, UserRole.STAFF, UserRole.ADMIN})
    public Result<PageResult<MasterVO>> list(HttpServletRequest request,
            @RequestParam(required = false) String page, @RequestParam(required = false) String size,
            @RequestParam(required = false) String code, @RequestParam(required = false) String enabled) {
        QueryParams.validate(request, "page", "size", "code", "enabled");
        return Result.ok(service.list(PageQuery.parse(page, size), code, enabled == null ? null : QueryParams.parseBoolean(enabled)));
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @RequireRole(UserRole.ADMIN)
    public Result<MasterVO> create(@Valid @RequestBody MasterCreateDTO dto, HttpServletRequest request) {
        QueryParams.validate(request);
        return Result.ok(service.create(dto));
    }
    @PatchMapping("/{id}") @RequireRole(UserRole.ADMIN)
    public Result<MasterVO> rename(@PathVariable String id, @Valid @RequestBody MasterUpdateDTO dto, HttpServletRequest request) {
        QueryParams.validate(request);
        return Result.ok(service.rename(IdCodec.parseId(id), dto));
    }
    @PatchMapping("/{id}/enabled") @RequireRole(UserRole.ADMIN)
    public Result<MasterVO> setEnabled(@PathVariable String id, @Valid @RequestBody EnabledDTO dto, HttpServletRequest request) {
        QueryParams.validate(request);
        return Result.ok(service.setEnabled(IdCodec.parseId(id), dto.enabled()));
    }
}
