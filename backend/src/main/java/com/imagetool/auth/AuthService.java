package com.imagetool.auth;

import com.imagetool.common.ConflictException;
import com.imagetool.common.InvalidCredentialsException;
import com.imagetool.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public AuthResponse register(AuthRequest req) {
        UserAccount account = new UserAccount(req.username(), encoder.encode(req.password()), Instant.now());
        if (!users.create(account)) {
            throw new ConflictException("That username is taken");
        }
        return tokenFor(req.username());
    }

    public AuthResponse login(AuthRequest req) {
        UserAccount account = users.findByUsername(req.username())
                .filter(u -> encoder.matches(req.password(), u.passwordHash()))
                .orElseThrow(InvalidCredentialsException::new);
        return tokenFor(account.username());
    }

    private AuthResponse tokenFor(String username) {
        return new AuthResponse(jwt.issue(username), username, jwt.ttlSeconds());
    }
}
