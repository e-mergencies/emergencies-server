package com.emergencies.server.security;

import com.emergencies.server.model.User;
import com.emergencies.server.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio de detalles de usuario que lee de la base de datos.
 * Implementa UserDetailsService para que Spring Security use usuarios de la BD.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPasswordHash(),
                user.getActivo(),
                !user.isBlocked(),  // enabled: no está bloqueado
                true,               // credentialsNonExpired
                true,               // accountNonLocked
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRol().name()))
        );
    }
}

