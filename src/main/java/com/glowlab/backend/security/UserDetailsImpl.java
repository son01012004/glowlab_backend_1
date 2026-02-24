package com.glowlab.backend.security;

import com.glowlab.backend.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID; // Bổ sung import UUID

public class UserDetailsImpl implements UserDetails {
    
    private UUID id; // Bổ sung trường ID
    private String email;
    private String password;
    private Collection<? extends GrantedAuthority> authorities;

    public UserDetailsImpl(User user) {
        this.id = user.getId(); // Ánh xạ ID từ Database lên Context
        this.email = user.getEmail();
        this.password = user.getPassword();
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole()));
    }

    // ==========================================
    // BỔ SUNG 2 HÀM GETTER ĐỂ CONTROLLER GỌI ĐƯỢC
    // ==========================================
    public UUID getId() { 
        return id; 
    }
    
    public String getEmail() { 
        return email; 
    }

    // Các hàm mặc định của Spring Security giữ nguyên
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }

    @Override
    public String getPassword() { return password; }

    @Override
    public String getUsername() { return email; } 

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}