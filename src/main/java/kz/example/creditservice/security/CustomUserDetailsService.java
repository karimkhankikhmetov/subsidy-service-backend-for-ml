package kz.example.creditservice.security;

import kz.example.creditservice.entity.User;
import kz.example.creditservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String bin) throws UsernameNotFoundException {
        User user = userRepository.findByBin(bin)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь с БИН '" + bin + "' не найден"));

        return new org.springframework.security.core.userdetails.User(
                user.getBin(),
                user.getPasswordHash(),
                List.of(new SimpleGrantedAuthority(user.getRole().name()))
        );
    }
}
