package com.Oauth.controller;

import com.Oauth.model.User;
import com.Oauth.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URI;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;


    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestBody @Validated User user) {
        User registeredUser = userService.registerUserLocal(user);
        if (registeredUser != null) {
            return ResponseEntity.status(HttpStatus.CREATED).body(registeredUser);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PostMapping("/login/local")
    public ResponseEntity<String> login(@RequestBody @Validated User user) {
        User loggedInUser = userService.loginUserLocal(user);
        if (loggedInUser != null) {
            return ResponseEntity.ok("User logged in successfully: " + loggedInUser.getEmail());
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid email or password");
        }
    }

    @GetMapping("/login/google")
    public ResponseEntity<String> loginRegisterByGoogleOAuth(HttpServletResponse response) throws IOException {
        response.sendRedirect("/oauth2/authorization/google");
        return ResponseEntity.ok("Redirecting to Google OAuth login");
    }


    @GetMapping("/loginSuccess")
    public ResponseEntity<?> handleGoogleSuccess(OAuth2AuthenticationToken oAuth2AuthenticationToken ) throws IOException {
       User user = userService.loginRegisterByGoogleOAuth(oAuth2AuthenticationToken);
        if (user != null) {
            return ResponseEntity.ok("User logged in successfully: " + user.getEmail());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).location(URI.create("http://localhost:3000/home")).build();
        }
    }



}
