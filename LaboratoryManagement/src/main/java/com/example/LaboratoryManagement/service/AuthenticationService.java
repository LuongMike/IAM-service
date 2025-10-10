package com.example.LaboratoryManagement.service;

import com.example.LaboratoryManagement.dto.JwtInfo;
import com.example.LaboratoryManagement.dto.TokenPayload;
import com.example.LaboratoryManagement.dto.request.LoginRequest;
import com.example.LaboratoryManagement.dto.respone.LoginResponse;
import com.example.LaboratoryManagement.model.RedisToken;
import com.example.LaboratoryManagement.model.User;
import com.example.LaboratoryManagement.repository.RedisTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.Date;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RedisTokenRepository redisTokenRepository;


    public LoginResponse login(LoginRequest request){
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword());
        Authentication authentication = authenticationManager.authenticate(authenticationToken);

        User user = (User) authentication.getPrincipal();

        TokenPayload accessPayload = jwtService.generateAccessToken(user);
        TokenPayload refreshPayload = jwtService.generateRefreshToken(user);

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

    public void logout(String token) throws ParseException {
        JwtInfo jwtInfo = jwtService.parseToken(token);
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
}
