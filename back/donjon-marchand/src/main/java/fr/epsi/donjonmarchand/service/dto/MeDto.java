package fr.epsi.donjonmarchand.service.dto;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import java.util.List;

public record MeDto(String username, List<String> roles) {
    public static MeDto of(Authentication auth) {
        return new MeDto(auth.getName(),
                auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());
    }
}
