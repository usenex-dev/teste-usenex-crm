package com.usenex.crm.config;

import com.usenex.crm.model.Usuario;
import com.usenex.crm.model.enums.PerfilUsuario;
import com.usenex.crm.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminMasterSeedConfig {

    private static final Logger log = LoggerFactory.getLogger(AdminMasterSeedConfig.class);

    @Bean
    public CommandLineRunner inicializarAdminMaster(UsuarioRepository usuarioRepository,
                                                    PasswordEncoder passwordEncoder) {
        return args -> {
            String loginMaster = "NexAdmin Use";
            if (!usuarioRepository.existsByLogin(loginMaster)) {
                Usuario admin = new Usuario();
                admin.setLogin(loginMaster);
                admin.setSenha(passwordEncoder.encode("#UNX23+1"));
                admin.setPerfil(PerfilUsuario.ADMIN_MASTER);
                admin.setConta(null);
                admin.setAtivo(true);

                usuarioRepository.save(admin);
                log.info(">>> Admin-master '{}' criado com sucesso no banco de dados.", loginMaster);
            } else {
                log.info(">>> Admin-master '{}' já cadastrado.", loginMaster);
            }
        };
    }
}
