package com.Oauth.service;

import com.Oauth.model.User;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.OAuth2AccessToken;

public interface UserService {

    public User registerUserLocal(User user) ;

    public User loginUserLocal(User user) ;

    public User loginRegisterByGoogleOAuth(OAuth2AuthenticationToken oAuth2AuthenticationToken) ;
}
