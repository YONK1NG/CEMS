package com.cems.system.controller;

import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.common.result.Result;
import com.cems.common.validation.QueryParams;
import com.cems.system.service.HealthService;
import com.cems.system.vo.HealthVO;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    private final HealthService healthService;
    public HealthController(HealthService healthService) { this.healthService = healthService; }

    @Operation(operationId = "sys_01", summary = "健康检查")
    @GetMapping("/api/health")
    public Result<HealthVO> health(HttpServletRequest request) {
        QueryParams.validate(request);
        if (!healthService.isDatabaseReady()) throw new BusinessException(ErrorCode.DATABASE_UNAVAILABLE);
        return Result.ok(new HealthVO("UP"));
    }
}
