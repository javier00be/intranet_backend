package com.example.intranet_school.infrastructure.adapter.persistence.adapter;

import com.example.intranet_school.domain.model.PasswordResetToken;
import com.example.intranet_school.domain.ports.out.PasswordResetTokenRepositoryPort;
import com.example.intranet_school.infrastructure.adapter.persistence.entity.PasswordResetTokenEntity;
import com.example.intranet_school.infrastructure.adapter.persistence.repository.PasswordResetTokenJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PasswordResetTokenRepositoryAdapter implements PasswordResetTokenRepositoryPort {

    private final PasswordResetTokenJpaRepository repo;

    @Override
    public PasswordResetToken save(PasswordResetToken token) {
        return toDomain(repo.save(toEntity(token)));
    }

    @Override
    public Optional<PasswordResetToken> findByToken(String token) {
        return repo.findByToken(token).map(this::toDomain);
    }

    @Override
    @Transactional
    public void deleteByEmail(String email) {
        repo.deleteByEmail(email);
    }

    private PasswordResetToken toDomain(PasswordResetTokenEntity e) {
        return PasswordResetToken.builder()
                .id(e.getId())
                .token(e.getToken())
                .email(e.getEmail())
                .expiresAt(e.getExpiresAt())
                .usado(e.isUsado())
                .build();
    }

    private PasswordResetTokenEntity toEntity(PasswordResetToken t) {
        return PasswordResetTokenEntity.builder()
                .id(t.getId())
                .token(t.getToken())
                .email(t.getEmail())
                .expiresAt(t.getExpiresAt())
                .usado(t.isUsado())
                .build();
    }
}
