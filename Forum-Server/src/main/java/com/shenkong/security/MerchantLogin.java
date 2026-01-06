package com.shenkong.security;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.shenkong.entity.Merchant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * @Author 写你的名字
 * @Date 2026/1/6 下午2:49 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class MerchantLogin implements UserDetails {
    private Merchant merchant;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;    }

    @Override
    public boolean isAccountNonLocked() {
        return true;    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;    }

    @Override
    public boolean isEnabled() {
        return "0".equals(merchant.getDelflag());
    }

    @Override
    public String getPassword() {
        return merchant.getPwd();
    }

    @Override
    public String getUsername() {
        return merchant.getTel();
    }
}
