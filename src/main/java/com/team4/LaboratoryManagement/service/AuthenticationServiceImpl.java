package com.team4.LaboratoryManagement.service;

import com.nimbusds.jose.JOSEException;
import com.team4.LaboratoryManagement.dto.JwtInfo;
import com.team4.LaboratoryManagement.dto.TokenPayload;
import com.team4.LaboratoryManagement.dto.request.ChangePasswordRequest;
import com.team4.LaboratoryManagement.dto.request.ForgotPasswordRequest;
import com.team4.LaboratoryManagement.dto.request.LoginRequest;
import com.team4.LaboratoryManagement.dto.request.ResetPasswordRequest;
import com.team4.LaboratoryManagement.dto.response.LoginResponse;
import com.team4.LaboratoryManagement.model.BlacklistedAccessToken;
import com.team4.LaboratoryManagement.model.PasswordResetToken;
import com.team4.LaboratoryManagement.model.User;
import com.team4.LaboratoryManagement.model.ValidRefreshToken;
import com.team4.LaboratoryManagement.repository.BlacklistedAccessTokenRepository;
import com.team4.LaboratoryManagement.repository.PasswordResetTokenRepository;
import com.team4.LaboratoryManagement.repository.UserRepository;
import com.team4.LaboratoryManagement.repository.ValidRefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthenticationServiceImpl implements AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtServiceImpl jwtServiceImpl;
    private final ValidRefreshTokenRepository validRefreshTokenRepository;
    private final BlacklistedAccessTokenRepository blacklistedAccessTokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;


    @Override
    public LoginResponse login(LoginRequest request){
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword());
        Authentication authentication = authenticationManager.authenticate(authenticationToken);

        User user = (User) authentication.getPrincipal();

        TokenPayload accessPayload = jwtServiceImpl.generateAccessToken(user);
        TokenPayload refreshPayload = jwtServiceImpl.generateRefreshToken(user);

        validRefreshTokenRepository.save(ValidRefreshToken.builder()
                .jwtId(refreshPayload.getJwtId())
                .user(user)
                .expiredTime(refreshPayload.getExpiredTime())
                .revoked(false)
                .build());

        //trả về token
        return LoginResponse.builder()
                .accessToken(accessPayload.getToken())
                .refreshToken(refreshPayload.getToken())
                .build();
    }

    @Override
    public void logout(String token) throws ParseException {
        JwtInfo jwtInfo = jwtServiceImpl.parseToken(token);
        String jwtId = jwtInfo.getJwtId();
        Date expiredTime = jwtInfo.getExpiredTime();

        long ttl = (expiredTime.getTime() - System.currentTimeMillis()) /1000;
        if (ttl <=0 ){
            log.info("Token already expired, no need to blacklist.");
            return;
        }
        // 1. Thêm Access Token vào Blacklist (Redis)
        blacklistedAccessTokenRepository.save(BlacklistedAccessToken.builder()
                .jwtId(jwtId)
                .expiredTime(ttl) // Tự xóa sau khi hết hạn
                .build());

        log.info("Logout Success, Access Token blacklisted in Redis");
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) throws ParseException, JOSEException {
        // 1. Xác thực chữ ký và HSD
        if (!jwtServiceImpl.verifyToken(refreshToken, false)) { // false = không check blacklist
            throw new RuntimeException("Invalid Refresh Token signature or expired");
        }

        JwtInfo rtInfo = jwtServiceImpl.parseToken(refreshToken);

        // 2. SỬA: Kiểm tra RT trong PostgreSQL
        ValidRefreshToken storedToken = validRefreshTokenRepository.findByJwtId(rtInfo.getJwtId())
                .orElseThrow(() -> new RuntimeException("Refresh token not found in DB or revoked"));

        if (storedToken.isRevoked() || storedToken.getExpiredTime().before(new Date())) {
            throw new RuntimeException("Refresh token is revoked or expired");
        }

        // 3. Lấy thông tin user
        User user = storedToken.getUser();

        // 4. Tạo Access Token MỚI
        TokenPayload newAccessPayload = jwtServiceImpl.generateAccessToken(user);

        // Để tăng bảo mật, bạn thu hồi RT cũ và tạo RT mới
        storedToken.setRevoked(true); // Thu hồi RT cũ
        validRefreshTokenRepository.save(storedToken);

        TokenPayload newRefreshPayload = jwtServiceImpl.generateRefreshToken(user);
        validRefreshTokenRepository.save(ValidRefreshToken.builder()
                .jwtId(newRefreshPayload.getJwtId())
                .user(user)
                .expiredTime(newRefreshPayload.getExpiredTime())
                .revoked(false)
                .build());

        // 5. Trả về AT mới và RT MỚI
        return LoginResponse.builder()
                .accessToken(newAccessPayload.getToken())
                .refreshToken(newRefreshPayload.getToken()) // Trả về RT MỚI
                .build();
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) {
        //find user
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found with email: " + request.getEmail()));

        //create token
        String token = UUID.randomUUID().toString();
        LocalDateTime expiryDate = LocalDateTime.now().plusMinutes(5);//token die after 5mins

        //find old token (if has)
        PasswordResetToken resetToken = passwordResetTokenRepository.findByUser(user)
                .orElse(null); //find token ib db, if don't have -> null

        if (resetToken != null){
            //token has in db -> update
            log.info("Updating existing password reset token for user {}", user.getEmail());
            resetToken.setToken(token);
            resetToken.setExpiryDate(expiryDate);
        } else {
            //token does not exist -> CREATE NEW
            log.info("Creating new password reset token for user {}", user.getEmail());
            resetToken = new PasswordResetToken(token, user, expiryDate);
        }

        //save to db
        passwordResetTokenRepository.save(resetToken);

        //send mail
        emailService.sendPasswordResetEmail(user.getEmail(), token);
        log.info("Password reset email sent to {}", user.getEmail());
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        //valid token
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new RuntimeException("Invalid password reset token"));

        //check toeken expiry or not
        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())){
            passwordResetTokenRepository.delete(resetToken);
            throw new RuntimeException("Password reset token has expired");
        }

        //check password
        if (!request.getNewPassword().equals(request.getConfirmPassword())){
            throw new RuntimeException("New password and confirm password not match together!");
        }

        //check format password
        if (!isValidPassword(request.getNewPassword())){
            throw new RuntimeException("New password not invalid! Password must be over 8 characters, include letters and numbers");
        }

        //update new password
        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        //save log
        auditLogService.logAction(user,"RESET_PASSWORD", "User " + user.getEmail() + " reset password successfully");

        //inactive all refreshToken
        log.info("Revoking all refresh tokens for user: {}", user.getEmail());
        validRefreshTokenRepository.deleteAllByUser(user);

        //delete token reset used
        passwordResetTokenRepository.delete(resetToken);
        log.info("Password reset successful for user {}", user.getEmail());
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

        // SỬA: Xóa tất cả Refresh Token của user này khỏi PostgreSQL
        log.info("Revoking all refresh tokens for user: {}", email);
        int revokedCount = validRefreshTokenRepository.deleteAllByUser(user);
        log.info("Revoked {} tokens.", revokedCount);
    }

    private boolean isValidPassword(String password){
        return password.length() >= 8
                && password.matches(".*[A-Za-z].*")
                && password.matches(".*[0-9].*");
    }
}
