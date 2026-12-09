package com.usenex.crm.repository;

import com.usenex.crm.model.ConfiguracaoPixMaster;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConfiguracaoPixMasterRepository extends JpaRepository<ConfiguracaoPixMaster, Long> {
    Optional<ConfiguracaoPixMaster> findFirstByOrderByIdAsc();
}
