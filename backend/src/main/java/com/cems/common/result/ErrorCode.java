package com.cems.common.result;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    INVALID_PARAMETER(400, 40001, "参数非法或不符合业务输入约束"),
    LOGIN_FAILED(401, 40101, "账号或密码错误，或账号不可登录"),
    INVALID_TOKEN(401, 40102, "Token 缺失、非法或过期"),
    FORBIDDEN(403, 40301, "角色或操作权限不足"),
    ACCOUNT_DISABLED(403, 40302, "账号已禁用"),
    NOT_FOUND(404, 40401, "资源不存在或不可访问"),
    INVALID_STATE(409, 40901, "当前状态不允许该操作"),
    DUPLICATE_IDENTIFIER(409, 40902, "唯一约束冲突（重复业务标识）"),
    REFERENCE_DISABLED(409, 40903, "关联账号或主数据已停用"),
    ADDRESS_ERROR_BLOCKED(409, 40904, "存在未结地址异常，禁止此操作"),
    NOT_OVERDUE(409, 40905, "未达到超期登记条件"),
    ACTIVE_EXCEPTION_EXISTS(409, 40906, "同类型未结异常已存在"),
    PICKUP_CODE_COLLISION(409, 40907, "取件码生成冲突，请重试入库"),
    PICKUP_CODE_WRONG(422, 42201, "取件码错误"),
    PICKUP_LOCKED(429, 42901, "取件核验暂时锁定"),
    INTERNAL_ERROR(500, 50001, "系统内部异常"),
    DATABASE_UNAVAILABLE(503, 50301, "数据库未就绪");

    private final HttpStatus httpStatus;
    private final int code;
    private final String message;

    ErrorCode(int httpStatus, int code, String message) {
        this.httpStatus = HttpStatus.valueOf(httpStatus);
        this.code = code;
        this.message = message;
    }
    public HttpStatus httpStatus() { return httpStatus; }
    public int code() { return code; }
    public String message() { return message; }
}
