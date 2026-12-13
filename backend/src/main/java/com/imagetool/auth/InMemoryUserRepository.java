package com.imagetool.auth;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Used for local development and tests (any profile except "aws"). */
@Repository
@Profile("!aws")
public class InMemoryUserRepository implements UserRepository {

    private final Map<String, UserAccount> users = new ConcurrentHashMap<>();

    @Override
    public Optional<UserAccount> findByUsername(String username) {
        return Optional.ofNullable(users.get(username));
    }

    @Override
    public boolean create(UserAccount user) {
        return users.putIfAbsent(user.username(), user) == null;
    }
}
