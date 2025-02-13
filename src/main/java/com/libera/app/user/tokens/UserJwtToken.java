package com.libera.app.user.tokens;

import com.libera.app.user.User;
import com.libera.app.utils.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Setter
@Getter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "tb_jwt_token")
public class UserJwtToken extends BaseEntity {

    @Column(columnDefinition = "TEXT")
    private String token;
    private Boolean expired;
    private Boolean revoked;
    private String sessionId;
    
    @ManyToOne
    @JoinColumn(name = "userId", nullable = false)
    private User user;
}
