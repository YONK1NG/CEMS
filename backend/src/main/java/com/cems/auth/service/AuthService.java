package com.cems.auth.service;
import com.cems.auth.dto.*;
import com.cems.auth.vo.LoginVO;
import com.cems.user.vo.UserVO;
public interface AuthService {
    UserVO register(RegisterDTO dto);
    LoginVO login(LoginDTO dto);
    UserVO me();
}
