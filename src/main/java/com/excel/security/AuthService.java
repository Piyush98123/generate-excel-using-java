package com.excel.security;

import com.excel.AuthProviderType;
import com.excel.RoleType;
import com.excel.dto.LoginRequest;
import com.excel.dto.LoginResponse;
import com.excel.dto.SignUpResponse;
import com.excel.entity.User;
import com.excel.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Set;

import static org.apache.logging.log4j.util.Strings.isNotBlank;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AuthUtils authUtils;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthService(AuthenticationManager authenticationManager,
                       AuthUtils authUtils,
                       UserRepository userRepository, PasswordEncoder encoder) {
        this.authenticationManager = authenticationManager;
        this.authUtils = authUtils;
        this.userRepository = userRepository;
        this.passwordEncoder=encoder;
    }


    public LoginResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

        User user = (User) authentication.getPrincipal();
        String token = authUtils.getAccessToken(user);
        return new LoginResponse(token, user.getId());
    }

    public SignUpResponse signUp(LoginRequest signUp) {
        User user = userRepository.findByUserName(signUp.getUsername()).orElse(null);
        if(user != null) throw new IllegalArgumentException("User exist");
        user = userRepository.save(User.builder().userName(signUp.getUsername()).password(passwordEncoder.encode(signUp.getPassword())).roles(Set.of(RoleType.TENANT)).build());
        return new SignUpResponse(user.getId(), user.getUsername());

    }

    public ResponseEntity<LoginResponse> handleOauth2LoginRequest(OAuth2User oAuth2User, String registrationId) {
        // fetch and save the provider type and provider id
        AuthProviderType authProviderType = authUtils.getProviderType(registrationId);
        String providerId = authUtils.getProviderIdFromOauth2User(oAuth2User, registrationId);
        User user = userRepository.findByProviderIdAndProviderType(providerId, authProviderType).orElse(null);
        String email = oAuth2User.getAttribute("email");
        User emailUser = userRepository.findByUserName(email).orElse(null);
        // if the user has account directly login otherwise first sign up and then login
        if(user==null && emailUser==null){
            // sign up
            String username = authUtils.getUserNameFromOauth2User(oAuth2User, registrationId, providerId);
            LoginRequest loginRequest = new LoginRequest(username,null);

        }
        else if(user !=null){
            if(isNotBlank(email) && !email.equals(user.getUsername())){
                user.setUserName(email);
                userRepository.save(user);
            }
        }
        else{
            throw new BadCredentialsException("This email is already registered");
        }

        LoginResponse loginResponse = new LoginResponse(authUtils.getAccessToken(user), user.getId());
        return ResponseEntity.ok(loginResponse);
    }
}
