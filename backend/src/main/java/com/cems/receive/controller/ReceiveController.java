package com.cems.receive.controller;

import com.cems.common.dto.ActionDTO;
import com.cems.common.enums.UserRole;
import com.cems.common.result.*;
import com.cems.common.security.RequireRole;
import com.cems.common.validation.*;
import com.cems.receive.dto.*;
import com.cems.receive.service.ReceiveService;
import com.cems.receive.vo.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.List;
@RestController @RequestMapping("/api/receive-orders") @SecurityRequirement(name="bearerAuth")
public class ReceiveController {
    private final ReceiveService service;
    public ReceiveController(ReceiveService service){this.service=service;}
    @GetMapping @RequireRole({UserRole.STUDENT,UserRole.STAFF,UserRole.ADMIN})
    public Result<PageResult<ReceiveSummaryVO>> list(HttpServletRequest req,@RequestParam(required=false) String page,@RequestParam(required=false) String size,@RequestParam(required=false) String status,@RequestParam(required=false) String companyId,@RequestParam(required=false) String studentId,@RequestParam(required=false) String trackingNo,@RequestParam(required=false) String overdue,@RequestParam(required=false) String from,@RequestParam(required=false) String to){
        QueryParams.validate(req,"page","size","status","companyId","studentId","trackingNo","overdue","from","to");return Result.ok(service.list(PageQuery.parse(page,size),status,companyId,studentId,trackingNo,overdue,from,to));
    }
    @GetMapping("/{id}") @RequireRole({UserRole.STUDENT,UserRole.STAFF,UserRole.ADMIN})
    public Result<ReceiveDetailVO> detail(@PathVariable String id,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.detail(IdCodec.parseId(id)));}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @RequireRole(UserRole.STAFF)
    public Result<ReceiveActionVO> create(@Valid @RequestBody ReceiveCreateDTO dto,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.create(dto));}
    @PostMapping("/{id}/notify") @RequireRole(UserRole.STAFF)
    public Result<ReceiveActionVO> notifyOrder(@PathVariable String id,@Valid @RequestBody ActionDTO dto,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.notifyOrder(IdCodec.parseId(id),dto));}
    @GetMapping("/{id}/pickup-code") @RequireRole(UserRole.STUDENT)
    public ResponseEntity<Result<PickupCodeVO>> pickupCode(@PathVariable String id,HttpServletRequest req){QueryParams.validate(req);return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Result.ok(service.pickupCode(IdCodec.parseId(id))));}
    @PostMapping("/{id}/pickup") @RequireRole(UserRole.STAFF)
    public Result<ReceiveActionVO> pickup(@PathVariable String id,@Valid @RequestBody PickupDTO dto,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.pickup(IdCodec.parseId(id),dto));}
    @PostMapping("/{id}/sign") @RequireRole(UserRole.STUDENT)
    public Result<ReceiveActionVO> sign(@PathVariable String id,@Valid @RequestBody ActionDTO dto,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.sign(IdCodec.parseId(id),dto));}
    @PostMapping("/{id}/archive") @RequireRole(UserRole.ADMIN)
    public Result<ReceiveActionVO> archive(@PathVariable String id,@Valid @RequestBody ActionDTO dto,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.archive(IdCodec.parseId(id),dto));}
    @GetMapping("/{id}/progress") @RequireRole({UserRole.STUDENT,UserRole.STAFF,UserRole.ADMIN})
    public Result<List<ReceiveProgressVO>> progress(@PathVariable String id,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.progress(IdCodec.parseId(id)));}
}
