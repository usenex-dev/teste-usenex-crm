package com.usenex.crm.controller;

import com.usenex.crm.dto.UsuarioAutenticado;
import com.usenex.crm.model.Funcionario;
import com.usenex.crm.model.enums.FuncaoFuncionario;
import com.usenex.crm.model.enums.FuncionalidadeSistema;
import com.usenex.crm.service.FuncionarioService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/subadmin/funcionarios")
public class FuncionarioSubAdminController {

    private final FuncionarioService funcionarioService;

    public FuncionarioSubAdminController(FuncionarioService funcionarioService) {
        this.funcionarioService = funcionarioService;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "funcionarios");
        model.addAttribute("funcionarios", funcionarioService.listarPorConta(usuario.getContaId()));
        model.addAttribute("funcoes", FuncaoFuncionario.values());
        model.addAttribute("funcionalidades", FuncionalidadeSistema.values());
        return "subadmin/funcionarios";
    }

    @PostMapping("/cadastrar")
    public String cadastrar(@ModelAttribute Funcionario funcionario,
                            @RequestParam String senha,
                            @AuthenticationPrincipal UsuarioAutenticado usuario,
                            RedirectAttributes redirect) {
        try {
            funcionarioService.cadastrarFuncionario(funcionario, senha, usuario.getContaId());
            redirect.addFlashAttribute("sucesso", "Funcionário e acesso criados com sucesso!");
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/subadmin/funcionarios";
    }

    @PostMapping("/{id}/permissoes")
    public String atualizarPermissoes(@PathVariable Long id,
                                      @RequestParam Map<String, String> todosParams,
                                      @AuthenticationPrincipal UsuarioAutenticado usuario,
                                      RedirectAttributes redirect) {
        try {
            funcionarioService.atualizarPermissoes(id, usuario.getContaId(), todosParams);
            redirect.addFlashAttribute("sucesso", "Permissões do funcionário atualizadas!");
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/subadmin/funcionarios";
    }

    @PostMapping("/{id}/validar-sms")
    public String validarSmsManualmente(@PathVariable Long id,
                                       @AuthenticationPrincipal UsuarioAutenticado usuario,
                                       RedirectAttributes redirect) {
        funcionarioService.marcarTelefoneValidado(id, usuario.getContaId());
        redirect.addFlashAttribute("sucesso", "Telefone validado com sucesso!");
        return "redirect:/subadmin/funcionarios";
    }
}
