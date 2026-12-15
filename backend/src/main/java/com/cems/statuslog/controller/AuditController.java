package com.cems.statuslog.controller;
import com.cems.common.enums.*;
import com.cems.common.result.*;
import com.cems.common.security.RequireRole;
import com.cems.common.validation.*;
import com.cems.statuslog.service.AuditService;
import com.cems.statuslog.vo.AuditLogVO;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/audit") @SecurityRequirement(name="bearerAuth")
@RequireRole({UserRole.STAFF,UserRole.ADMIN})
public class AuditController {
    private final AuditService service;
    public AuditController(AuditService service) { this.service=service; }
    @GetMapping("/{businessType}/{id}")
    public Result<PageResult<AuditLogVO>> list(HttpServletRequest req, @PathVariable String businessType,
            @PathVariable String id, @RequestParam(required=false) String page, @RequestParam(required=false) String size) {
        QueryParams.validate(req,"page","size");
        return Result.ok(service.list(QueryParams.parseEnum(businessType,BusinessType.class),IdCodec.parseId(id),PageQuery.parse(page,size)));
    }
}
