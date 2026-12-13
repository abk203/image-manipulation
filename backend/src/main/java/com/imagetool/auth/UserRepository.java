package com.imagetool.auth;

import java.util.Optional;

public interface UserRepository {
    Optional<UserAccount> findByUsername(String username);

    /** Saves a new user. Returns false if the username is already taken. */
    boolean create(UserAccount user);
}
