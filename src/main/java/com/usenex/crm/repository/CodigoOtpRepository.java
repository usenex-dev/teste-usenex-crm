package com.usenex.crm.repository;

import com.usenex.crm.model.CodigoOtp;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CodigoOtpRepository extends JpaRepository<CodigoOtp, Long> {
    Optional<CodigoOtp> findTopByTelefoneOrderByCriadoEmDesc(String telefone);
}
