package vn.aerp.autherpservice.security;

import vn.aerp.autherpservice.model.UserAuth;
import vn.aerp.autherpservice.repository.UserAuthRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserAuthRepository userAuthRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAuth userAuth = userAuthRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        Set<GrantedAuthority> authorities = userAuth.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))
                .collect(Collectors.toSet());

        return User.builder()
                .username(userAuth.getUsername())
                .password(userAuth.getPassword())
                .authorities(authorities)
                .accountExpired(!userAuth.getIsAccountNonExpired())
                .accountLocked(!userAuth.getIsAccountNonLocked())
                .credentialsExpired(!userAuth.getIsCredentialsNonExpired())
                .disabled(!userAuth.getEnabled())
                .build();
    }
}

