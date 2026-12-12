package com.Oauth.service.Impl;

import com.Oauth.enums.AuthProvider;
import com.Oauth.model.User;
import com.Oauth.repository.UsersRepository;
import com.Oauth.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UsersRepository usersRepository;

    private final PasswordEncoder passwordEncoder;

    @Override
    public User registerUserLocal(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setAuthProvider(AuthProvider.local);
        return usersRepository.save(user);
    }

    @Override
    public User loginUserLocal(User user) {
        User existingUser = usersRepository.findByEmail(user.getEmail()).orElse(null);
        if (existingUser != null) {
            if (passwordEncoder.matches(user.getPassword(), existingUser.getPassword())) {
                log.info("User logged in successfully: {}", user.getEmail());
                return existingUser;
            } else {
                log.error("Invalid password for user: {}", user.getEmail());
            }
        }
        log.error("User not found: {}", user.getEmail());
        return null;
    }

    @Override
    public User loginRegisterByGoogleOAuth(OAuth2AuthenticationToken oAuth2AuthenticationToken) {
        String email = oAuth2AuthenticationToken.getPrincipal().getAttribute("email");
        String name = oAuth2AuthenticationToken.getPrincipal().getAttribute("name");
        User existingUser = usersRepository.findByEmail(email).orElse(null);

        if (existingUser != null) {
            log.info("User logged in successfully via Google OAuth: {}", email);
            return existingUser;
        } else {
            User newUser = new User();
            newUser.setEmail(email);
            newUser.setName(name);
            newUser.setAuthProvider(AuthProvider.google);
            User savedUser = usersRepository.save(newUser);
            log.info("New user registered via Google OAuth: {}", email);
            return savedUser;
        }
    }


}
