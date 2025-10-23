package com.team4.LaboratoryManagement.service;

import com.team4.LaboratoryManagement.dto.JwtInfo;
import com.team4.LaboratoryManagement.dto.TokenPayload;
import com.team4.LaboratoryManagement.dto.request.ChangePasswordRequest;
import com.team4.LaboratoryManagement.dto.request.LoginRequest;
import com.team4.LaboratoryManagement.dto.response.LoginResponse;
import com.team4.LaboratoryManagement.model.RedisToken;
import com.team4.LaboratoryManagement.model.User;
import com.team4.LaboratoryManagement.repository.RedisTokenRepository;
import com.team4.LaboratoryManagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.Date;


@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationServiceImpl implements AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtServiceImpl jwtServiceImpl;
    private final RedisTokenRepository redisTokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;


    @Override
    public LoginResponse login(LoginRequest request){
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword());
        Authentication authentication = authenticationManager.authenticate(authenticationToken);

        User user = (User) authentication.getPrincipal();

        TokenPayload accessPayload = jwtServiceImpl.generateAccessToken(user);
        TokenPayload refreshPayload = jwtServiceImpl.generateRefreshToken(user);

        long ttlRefreshToken = (refreshPayload.getExpiredTime().getTime() - System.currentTimeMillis())/1000;
        if (ttlRefreshToken <= 0) ttlRefreshToken = 1;

        redisTokenRepository.save(RedisToken.builder()
                .jwtId(refreshPayload.getJwtId())
                .expiredTime(ttlRefreshToken)
                .build());


        //trả về token
        return LoginResponse.builder()
                .accessToken(accessPayload.getToken())
                .refreshToken(refreshPayload.getToken())
                .build();
    }

    @Override
    public void logout(String token) throws ParseException {
        JwtInfo jwtInfo = jwtServiceImpl.parseToken( token);
        String jwtId = jwtInfo.getJwtId();
        Date issueTime = jwtInfo.getIssueTime();
        Date expiredTime = jwtInfo.getExpiredTime();
        if (expiredTime.before(new Date())){
            return;
        }
        RedisToken redisToken = RedisToken.builder()
                .jwtId(jwtId)
                .expiredTime(expiredTime.getTime() - issueTime.getTime())
                .build();
        redisTokenRepository.save(redisToken);
        log.info("Logout Success");
    }

    @Override
    public void changePassword(String email, ChangePasswordRequest request) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));

        //check old password and password in system
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())){
            throw new RuntimeException("Old password is incorrect");
        }

        //check old password different between new password
        if (request.getOldPassword().equals(request.getNewPassword())) {
            throw new RuntimeException("New password must be different from old password!");
        }

        //check format new password
        if (!isValidPassword(request.getNewPassword())){
            throw new RuntimeException("New password not invalid! Password must be over 8 characters, include letters and numbers");
        }

        //check confirm password
        if (!request.getNewPassword().equals(request.getConfirmPassword())){
            throw new RuntimeException("New password and confirm password not match together!");
        }

        //update new password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
//        user.setPasswordChangeAt(LocalDateTime.now());
        auditLogService.logAction(user, "CHANGE_PASSWORD", "User " + user.getEmail() + " changed password successfully");
        userRepository.save(user);
    }

    private boolean isValidPassword(String password){
        return password.length() >= 8
                && password.matches(".*[A-Za-z].*")
                && password.matches(".*[0-9].*");
    }
}
