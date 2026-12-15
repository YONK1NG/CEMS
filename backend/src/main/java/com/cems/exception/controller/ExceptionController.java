package com.cems.exception.controller;
import com.cems.common.dto.ActionDTO;
import com.cems.common.enums.UserRole;
import com.cems.common.result.*;
import com.cems.common.security.RequireRole;
import com.cems.common.validation.*;
import com.cems.exception.dto.*;
import com.cems.exception.service.ExceptionService;
import com.cems.exception.vo.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.List;
@RestController @RequestMapping("/api/exception-orders") @SecurityRequirement(name="bearerAuth")
public class ExceptionController {
    private final ExceptionService service;
    public ExceptionController(ExceptionService service){this.service=service;}
    @GetMapping @RequireRole({UserRole.STUDENT,UserRole.STAFF,UserRole.ADMIN})
    public Result<PageResult<ExceptionVO>> list(HttpServletRequest req,@RequestParam(required=false) String page,@RequestParam(required=false) String size,@RequestParam(required=false) String receiveOrderId,@RequestParam(required=false) String type,@RequestParam(required=false) String status,@RequestParam(required=false) String studentId,@RequestParam(required=false) String from,@RequestParam(required=false) String to){
        QueryParams.validate(req,"page","size","receiveOrderId","type","status","studentId","from","to");return Result.ok(service.list(PageQuery.parse(page,size),receiveOrderId,type,status,studentId,from,to));
    }
    @GetMapping("/{id}") @RequireRole({UserRole.STUDENT,UserRole.STAFF,UserRole.ADMIN})
    public Result<ExceptionVO> detail(@PathVariable String id,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.detail(IdCodec.parseId(id)));}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @RequireRole(UserRole.STAFF)
    public Result<ExceptionActionVO> create(@Valid @RequestBody ExceptionCreateDTO dto,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.create(dto));}
    @PostMapping("/{id}/start") @RequireRole(UserRole.STAFF)
    public Result<ExceptionActionVO> start(@PathVariable String id,@Valid @RequestBody ActionDTO dto,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.start(IdCodec.parseId(id),dto));}
    @PostMapping("/{id}/remind") @RequireRole(UserRole.STAFF)
    public Result<ExceptionActionVO> remind(@PathVariable String id,@Valid @RequestBody ActionDTO dto,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.remind(IdCodec.parseId(id),dto));}
    @PostMapping("/{id}/resolve-address") @RequireRole(UserRole.ADMIN)
    public Result<ExceptionActionVO> resolveAddress(@PathVariable String id,@Valid @RequestBody AddressResolveDTO dto,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.resolveAddress(IdCodec.parseId(id),dto));}
    @GetMapping("/{id}/records") @RequireRole({UserRole.STAFF,UserRole.ADMIN})
    public Result<PageResult<ExceptionRecordVO>> records(@PathVariable String id,HttpServletRequest req,@RequestParam(required=false) String page,@RequestParam(required=false) String size){QueryParams.validate(req,"page","size");return Result.ok(service.records(IdCodec.parseId(id),PageQuery.parse(page,size)));}
    @GetMapping("/{id}/progress") @RequireRole({UserRole.STUDENT,UserRole.STAFF,UserRole.ADMIN})
    public Result<List<ExceptionProgressVO>> progress(@PathVariable String id,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.progress(IdCodec.parseId(id)));}
}
