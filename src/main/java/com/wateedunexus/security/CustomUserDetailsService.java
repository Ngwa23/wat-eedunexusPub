package com.wateedunexus.security;

import com.wateedunexus.model.Role;
import com.wateedunexus.model.User;
import com.wateedunexus.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        // Role hierarchy: SUPERADMIN implies ADMIN so every admin-protected rule applies.
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
        if (user.getRole() == Role.SUPERADMIN) {
            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        }
        // Per-user capabilities granted by a SUPERADMIN → PERM_CREATE / PERM_EDIT / PERM_DELETE
        // / PERM_REPRODUCE. These add power on top of the role (see SecurityConfig).
        if (user.getPermissions() != null && !user.getPermissions().isBlank()) {
            for (String p : user.getPermissions().split(",")) {
                String flag = p.trim().toUpperCase();
                if (!flag.isEmpty()) authorities.add(new SimpleGrantedAuthority("PERM_" + flag));
            }
        }

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPasswordHash())
                .disabled(!user.isEnabled())
                .authorities(authorities)
                .build();
    }
}
