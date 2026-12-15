package com.cems.send.controller;
import com.cems.common.dto.ActionDTO;
import com.cems.common.enums.UserRole;
import com.cems.common.result.*;
import com.cems.common.security.RequireRole;
import com.cems.common.validation.*;
import com.cems.send.dto.*;
import com.cems.send.service.SendService;
import com.cems.send.vo.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.List;
@RestController @RequestMapping("/api/send-orders") @SecurityRequirement(name="bearerAuth")
public class SendController {
    private final SendService service;
    public SendController(SendService service){this.service=service;}
    @GetMapping @RequireRole({UserRole.STUDENT,UserRole.STAFF,UserRole.ADMIN})
    public Result<PageResult<SendSummaryVO>> list(HttpServletRequest req,@RequestParam(required=false) String page,@RequestParam(required=false) String size,@RequestParam(required=false) String status,@RequestParam(required=false) String companyId,@RequestParam(required=false) String studentId,@RequestParam(required=false) String trackingNo,@RequestParam(required=false) String from,@RequestParam(required=false) String to){
        QueryParams.validate(req,"page","size","status","companyId","studentId","trackingNo","from","to");return Result.ok(service.list(PageQuery.parse(page,size),status,companyId,studentId,trackingNo,from,to));
    }
    @GetMapping("/{id}") @RequireRole({UserRole.STUDENT,UserRole.STAFF,UserRole.ADMIN})
    public Result<SendDetailVO> detail(@PathVariable String id,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.detail(IdCodec.parseId(id)));}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @RequireRole(UserRole.STUDENT)
    public Result<SendActionVO> create(@Valid @RequestBody SendCreateDTO dto,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.create(dto));}
    @PostMapping("/{id}/accept") @RequireRole(UserRole.STAFF)
    public Result<SendActionVO> accept(@PathVariable String id,@Valid @RequestBody ActionDTO dto,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.accept(IdCodec.parseId(id),dto));}
    @PostMapping("/{id}/verify") @RequireRole(UserRole.STAFF)
    public Result<SendActionVO> verifyOrder(@PathVariable String id,@Valid @RequestBody SendVerifyDTO dto,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.verifyOrder(IdCodec.parseId(id),dto));}
    @PostMapping("/{id}/collect") @RequireRole(UserRole.STAFF)
    public Result<SendActionVO> collect(@PathVariable String id,@Valid @RequestBody SendCollectDTO dto,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.collect(IdCodec.parseId(id),dto));}
    @PostMapping("/{id}/dispatch") @RequireRole(UserRole.STAFF)
    public Result<SendActionVO> dispatch(@PathVariable String id,@Valid @RequestBody ActionDTO dto,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.dispatch(IdCodec.parseId(id),dto));}
    @PostMapping("/{id}/cancel") @RequireRole(UserRole.STUDENT)
    public Result<SendActionVO> cancel(@PathVariable String id,@Valid @RequestBody ReasonDTO dto,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.cancel(IdCodec.parseId(id),dto));}
    @PostMapping("/{id}/reject") @RequireRole(UserRole.STAFF)
    public Result<SendActionVO> reject(@PathVariable String id,@Valid @RequestBody SendRejectDTO dto,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.reject(IdCodec.parseId(id),dto));}
    @GetMapping("/{id}/progress") @RequireRole({UserRole.STUDENT,UserRole.STAFF,UserRole.ADMIN})
    public Result<List<SendProgressVO>> progress(@PathVariable String id,HttpServletRequest req){QueryParams.validate(req);return Result.ok(service.progress(IdCodec.parseId(id)));}
    @GetMapping("/{id}/records") @RequireRole({UserRole.STAFF,UserRole.ADMIN})
    public Result<PageResult<SendRecordVO>> records(@PathVariable String id,HttpServletRequest req,@RequestParam(required=false) String page,@RequestParam(required=false) String size){QueryParams.validate(req,"page","size");return Result.ok(service.records(IdCodec.parseId(id),PageQuery.parse(page,size)));}
}
