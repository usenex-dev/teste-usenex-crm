package com.usenex.crm.service;

import com.usenex.crm.dto.RelatorioSegmentoDTO;
import com.usenex.crm.model.Segmento;
import com.usenex.crm.repository.CobrancaPixRepository;
import com.usenex.crm.repository.ContaRepository;
import com.usenex.crm.repository.SegmentoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RelatorioSegmentoService {

    private final SegmentoRepository segmentoRepository;
    private final ContaRepository contaRepository;
    private final CobrancaPixRepository cobrancaPixRepository;

    public RelatorioSegmentoService(SegmentoRepository segmentoRepository,
                                    ContaRepository contaRepository,
                                    CobrancaPixRepository cobrancaPixRepository) {
        this.segmentoRepository = segmentoRepository;
        this.contaRepository = contaRepository;
        this.cobrancaPixRepository = cobrancaPixRepository;
    }

    public List<RelatorioSegmentoDTO> gerarRelatorioConsolidado(Long segmentoIdFiltro) {
        List<Segmento> segmentos = (segmentoIdFiltro != null)
                ? segmentoRepository.findById(segmentoIdFiltro).map(List::of).orElse(List.of())
                : segmentoRepository.findAll(Sort.by("tipo").ascending());

        List<RelatorioSegmentoDTO> resultado = new ArrayList<>();
        for (Segmento seg : segmentos) {
            long total = contaRepository.countBySegmentoId(seg.getId());
            long ativas = contaRepository.countBySegmentoIdAndAtivoTrue(seg.getId());
            long inativas = total - ativas;
            long cobrancas = cobrancaPixRepository.countByContaSegmentoId(seg.getId());
            resultado.add(new RelatorioSegmentoDTO(seg.getId(), seg.getTipo(), total, ativas, inativas, cobrancas));
        }
        return resultado;
    }
}
