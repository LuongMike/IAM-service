package com.team4.LaboratoryManagement.model;

import com.team4.LaboratoryManagement.model.Role.Role;
import com.team4.LaboratoryManagement.utils.AttributeEncryptor;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(unique = true, nullable = false)
    private String email;

    @Convert(converter = AttributeEncryptor.class) // Mã hóa SĐT
    @Column(unique = true)
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    private Integer age;

    @Convert(converter = AttributeEncryptor.class) // Mã hóa Địa chỉ
    private String address;

    private LocalDate dateOfBirth;

    @Convert(converter = AttributeEncryptor.class) // Mã hóa CCCD
    @Column(name = "identify_number", unique = true)
    private String identifyNumber;

    @Column(nullable = false, name = "is_activated")
    @Builder.Default
    private Boolean activated = true;

    @Column(nullable = false)
    private String password;

    @Column(name = "failed_login_attempts")
    private Integer failedLoginAttempts = 0;

    @Column(name = "lock_time")
    private LocalDateTime lockTime;

    @Column(name = "last_password_change_date")
    private LocalDateTime lastPasswordChangeDate;

    @Column(name = "last_login_date")
    private LocalDateTime lastLoginDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (role == null || role.getPrivileges() == null){
            return List.of();
        }

        return role.getPrivileges().stream()
                .map(privileges -> new SimpleGrantedAuthority(privileges.getPrivilegeCode()))
                .collect(Collectors.toList());
    }

    @Override
    public String getUsername() {
        return this.email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        //if not have lock time -> account not lock
        if (lockTime == null){
            return true;
        }

        //lockout policy: lock in 30mins
        long lockDurationMinutes = 30;

        //If the current time has exceeded the lock time + 30 minutes -> Considered unlocked
        if (LocalDateTime.now().isAfter(lockTime.plusMinutes(lockDurationMinutes))){
            return true;
        }

        return false;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        //logic expired password
        if (lastPasswordChangeDate == null) return false;

        // If the password change date + 90 days is still after the current date -> Not expired (True)
        // Otherwise -> Expired (False)
        return lastPasswordChangeDate.plusDays(90).isAfter(LocalDateTime.now());
    }

    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(this.activated);
    }

    @PrePersist
    protected void onCreate() {
        if (lastPasswordChangeDate == null) lastPasswordChangeDate = LocalDateTime.now();
        if (lastLoginDate == null) lastLoginDate = LocalDateTime.now();
        if (failedLoginAttempts == null) failedLoginAttempts = 0;
    }
}
