package com.cems.auth.vo;
import com.cems.user.vo.UserVO;
public record LoginVO(String token, String tokenType, int expiresIn, UserVO user) {
    @Override public String toString() { return "LoginVO[redacted]"; }
}
