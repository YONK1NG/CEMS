package com.cems.notification.controller;

import com.cems.notification.service.NotificationService;
import com.cems.notification.vo.*;
import com.cems.common.enums.UserRole;
import com.cems.common.security.RequireRole;
import com.cems.common.result.*;
import com.cems.common.validation.*;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/notifications") @RequireRole(UserRole.STUDENT) @SecurityRequirement(name="bearerAuth")
public class NotificationController {
    private final NotificationService service;
    public NotificationController(NotificationService service){this.service=service;}
    @GetMapping public Result<PageResult<NotificationVO>> list(HttpServletRequest req,@RequestParam(required=false) String page,@RequestParam(required=false) String size,@RequestParam(required=false) String unread){
        QueryParams.validate(req,"page","size","unread");return Result.ok(service.list(PageQuery.parse(page,size),unread==null?null:QueryParams.parseBoolean(unread)));
    }
    @PatchMapping("/{id}/read") public Result<ReadVO> read(@PathVariable String id,HttpServletRequest req,@RequestBody(required=false) byte[] body){
        QueryParams.validate(req);if(body!=null&&body.length>0)throw BusinessInputs.invalid();return Result.ok(service.read(IdCodec.parseId(id)));
    }
}
