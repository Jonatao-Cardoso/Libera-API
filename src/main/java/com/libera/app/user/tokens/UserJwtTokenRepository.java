package com.libera.app.user.tokens;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserJwtTokenRepository extends JpaRepository<UserJwtToken, Long> {
    Optional<UserJwtToken> findByToken(String token);

    @Query("""
            SELECT token
                FROM UserJwtToken token, User user
                WHERE token.user.id = :userId
                AND (token.expired = false AND token.revoked = false)
            """)
    List<UserJwtToken> findAllValidTokenByUser(@Param("userId") Long userId);

    @Query("""
        SELECT token
            FROM UserJwtToken token
            WHERE token.user.id = :userId
        """)
        Optional<UserJwtToken> findOneByUserId(@Param("userId") Long userId);

    void deleteTokenByUserId(Long userId);
}
