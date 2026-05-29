package com.bank.auth.repository;

import com.bank.auth.entity.AuthCredential;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AuthCredentialRepository extends JpaRepository<AuthCredential, UUID> {

    boolean existsByLoginCode(String loginCode);

    boolean existsByLoginCodeAndIdNot(String loginCode, UUID id);

    List<AuthCredential> findByLoginCodeContainingIgnoreCase(String loginCode);
}
