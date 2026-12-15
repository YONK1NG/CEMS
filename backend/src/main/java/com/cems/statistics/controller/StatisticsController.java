package com.cems.statistics.controller;
import com.cems.common.enums.UserRole;
import com.cems.common.result.Result;
import com.cems.common.security.RequireRole;
import com.cems.common.validation.QueryParams;
import com.cems.statistics.service.StatisticsService;
import com.cems.statistics.vo.*;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/statistics") @SecurityRequirement(name="bearerAuth")
@RequireRole({UserRole.STAFF, UserRole.ADMIN})
public class StatisticsController {
    private final StatisticsService service;
    public StatisticsController(StatisticsService service) { this.service = service; }
    @GetMapping("/overview")
    public Result<StatisticsVO> overview(HttpServletRequest req, @RequestParam String from, @RequestParam String to) {
        QueryParams.validate(req,"from","to");
        return Result.ok(service.overview(from,to));
    }
    @GetMapping("/status-distribution")
    public Result<DistributionVO> distribution(HttpServletRequest req, @RequestParam String from, @RequestParam String to) {
        QueryParams.validate(req,"from","to");
        return Result.ok(service.distribution(from,to));
    }
}
