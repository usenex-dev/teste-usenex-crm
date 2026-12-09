package com.usenex.crm.service;

import com.usenex.crm.model.Conta;
import com.usenex.crm.model.Segmento;
import com.usenex.crm.repository.ContaRepository;
import com.usenex.crm.repository.SegmentoRepository;
import com.usenex.crm.util.ValidadorDocumentoUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ContaService {

    private final ContaRepository contaRepository;
    private final SegmentoRepository segmentoRepository;

    public ContaService(ContaRepository contaRepository, SegmentoRepository segmentoRepository) {
        this.contaRepository = contaRepository;
        this.segmentoRepository = segmentoRepository;
    }

    public List<Conta> listarTodas() {
        return contaRepository.findAllComRelacionamentos();
    }

    public Conta buscarPorId(Long id) {
        return contaRepository.findByIdComRelacionamentos(id)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada."));
    }

    @Transactional
    public Conta salvar(Conta conta, Long segmentoId) {
        if (!ValidadorDocumentoUtil.isCpfOuCnpjValido(conta.getCpfCnpj())) {
            throw new IllegalArgumentException("CPF/CNPJ inválido. Verifique os dígitos informados.");
        }

        contaRepository.findByCpfCnpj(conta.getCpfCnpj().trim()).ifPresent(existente -> {
            if (conta.getId() == null || !existente.getId().equals(conta.getId())) {
                throw new IllegalArgumentException("Já existe uma empresa cadastrada com este CPF/CNPJ.");
            }
        });

        Segmento segmento = segmentoRepository.findById(segmentoId)
                .orElseThrow(() -> new IllegalArgumentException("Segmento selecionado é inválido."));

        conta.setSegmento(segmento);
        conta.setCpfCnpj(conta.getCpfCnpj().trim());
        return contaRepository.save(conta);
    }

    @Transactional
    public void excluir(Long id) {
        contaRepository.deleteById(id);
    }
}
