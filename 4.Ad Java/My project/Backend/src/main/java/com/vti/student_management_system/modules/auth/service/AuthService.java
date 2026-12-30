package com.vti.student_management_system.modules.auth.service;

import com.vti.student_management_system.common.exception.BadRequestException;
import com.vti.student_management_system.common.exception.ResourceNotFoundException;
import com.vti.student_management_system.common.security.CustomUserDetails;
import com.vti.student_management_system.common.security.JwtTokenProvider;
import com.vti.student_management_system.modules.accounts.entity.Account;
import com.vti.student_management_system.modules.accounts.repository.AccountRepository;
import com.vti.student_management_system.modules.auth.dto.AuthDtos.*;
import com.vti.student_management_system.modules.students.entity.Student;
import com.vti.student_management_system.modules.students.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final AccountRepository accountRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginResponse login(LoginRequest req) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.identifier().trim(), req.password()));
        CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();
        String token = jwtTokenProvider.generateToken(user);

        Student student = studentRepository.findByAccountAccountId(user.getAccountId()).orElse(null);
        String fullName = student != null ? student.getFullName() : user.getUsername();
        Integer studentId = student != null ? student.getStudentId() : null;

        return new LoginResponse(
                token,
                user.getAccountId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name(),
                fullName,
                studentId
        );
    }

    public LoginResponse me(CustomUserDetails user) {
        Student student = studentRepository.findByAccountAccountId(user.getAccountId()).orElse(null);
        String fullName = student != null ? student.getFullName() : user.getUsername();
        Integer studentId = student != null ? student.getStudentId() : null;
        return new LoginResponse(
                null,
                user.getAccountId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name(),
                fullName,
                studentId
        );
    }

    @Transactional
    public Map<String, Object> forgotPassword(ForgotPasswordRequest req) {
        Account account = accountRepository.findByEmail(req.email().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản với email: " + req.email()));

        String otp = String.format("%06d", new SecureRandom().nextInt(1_000_000));
        account.setOtpCode(otp);
        account.setOtpExpiry(LocalDateTime.now().plusMinutes(10));
        accountRepository.save(account);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Mã OTP khôi phục mật khẩu đã được tạo (hiệu lực 10 phút).");
        res.put("demoOtp", otp);
        return res;
    }

    @Transactional
    public Map<String, Object> resetPassword(ResetPasswordRequest req) {
        Account account = accountRepository.findByEmail(req.email().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản với email: " + req.email()));

        if (account.getOtpCode() == null || !account.getOtpCode().equals(req.otpCode().trim())) {
            throw new BadRequestException("Mã OTP không chính xác.");
        }
        if (account.getOtpExpiry() == null || account.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Mã OTP đã hết hạn. Vui lòng yêu cầu mã mới.");
        }

        account.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        account.setOtpCode(null);
        account.setOtpExpiry(null);
        accountRepository.save(account);

        return Map.of("message", "Đặt lại mật khẩu thành công. Bạn có thể đăng nhập bằng mật khẩu mới.");
    }

    @Transactional
    public Map<String, Object> changePassword(CustomUserDetails user, ChangePasswordRequest req) {
        Account account = accountRepository.findById(user.getAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));

        if (!passwordEncoder.matches(req.currentPassword(), account.getPasswordHash())) {
            throw new BadRequestException("Mật khẩu hiện tại không đúng.");
        }
        account.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        accountRepository.save(account);
        return Map.of("message", "Đổi mật khẩu thành công.");
    }
}
