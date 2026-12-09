package com.usenex.crm.controller;

import com.usenex.crm.dto.UsuarioAutenticado;
import com.usenex.crm.model.Segmento;
import com.usenex.crm.service.SegmentoService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/segmentos")
public class SegmentoController {

    private final SegmentoService segmentoService;

    public SegmentoController(SegmentoService segmentoService) {
        this.segmentoService = segmentoService;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                         @RequestParam(required = false) Long editarId,
                         Model model) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "segmentos");
        model.addAttribute("segmentos", segmentoService.listarTodos());
        model.addAttribute("segmentoForm", editarId != null ? segmentoService.buscarPorId(editarId) : new Segmento());
        return "admin/segmentos";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("segmentoForm") Segmento segmento,
                         BindingResult result,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("erro", "Informe um nome válido para o segmento.");
            return "redirect:/admin/segmentos";
        }
        try {
            segmentoService.salvar(segmento);
            redirect.addFlashAttribute("sucesso", "Segmento salvo com sucesso!");
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/segmentos";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            segmentoService.excluir(id);
            redirect.addFlashAttribute("sucesso", "Segmento excluído com sucesso!");
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/segmentos";
    }
}
