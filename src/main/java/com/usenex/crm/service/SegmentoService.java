package com.usenex.crm.service;

import com.usenex.crm.model.Segmento;
import com.usenex.crm.repository.ContaRepository;
import com.usenex.crm.repository.SegmentoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SegmentoService {

    private final SegmentoRepository segmentoRepository;
    private final ContaRepository contaRepository;

    public SegmentoService(SegmentoRepository segmentoRepository, ContaRepository contaRepository) {
        this.segmentoRepository = segmentoRepository;
        this.contaRepository = contaRepository;
    }

    public List<Segmento> listarTodos() {
        return segmentoRepository.findAll(Sort.by("tipo").ascending());
    }

    public Segmento buscarPorId(Long id) {
        return segmentoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Segmento não encontrado."));
    }

    @Transactional
    public Segmento salvar(Segmento segmento) {
        String nomeLimpo = segmento.getTipo().trim();
        segmentoRepository.findByTipoIgnoreCase(nomeLimpo).ifPresent(existente -> {
            if (segmento.getId() == null || !existente.getId().equals(segmento.getId())) {
                throw new IllegalArgumentException("Já existe um segmento cadastrado com o nome: " + nomeLimpo);
            }
        });
        segmento.setTipo(nomeLimpo);
        return segmentoRepository.save(segmento);
    }

    @Transactional
    public void excluir(Long id) {
        if (contaRepository.countBySegmentoId(id) > 0) {
            throw new IllegalStateException("Não é possível excluir este segmento pois existem contas vinculadas a ele.");
        }
        segmentoRepository.deleteById(id);
    }
}
