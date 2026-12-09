package com.usenex.crm.config;

import com.usenex.crm.dto.UsuarioAutenticado;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class RedirecionamentoSucessoHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        UsuarioAutenticado usuario = (UsuarioAutenticado) authentication.getPrincipal();

        String destino = switch (usuario.getPerfil()) {
            case ADMIN_MASTER -> "/admin/painel";
            case SUB_ADMIN -> "/subadmin/painel";
            case GERENTE -> "/gerente/painel";
            case VENDEDOR -> "/vendedor/painel";
            case CLIENTE -> "/cliente/catalogo";
        };

        response.sendRedirect(request.getContextPath() + destino);
    }
}
