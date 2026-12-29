package com.excel.repository;

import com.excel.AuthProviderType;
import com.excel.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUserName(String username);

    Optional<User> findByProviderIdAndProviderType(String providerId, AuthProviderType authProviderType);
}
