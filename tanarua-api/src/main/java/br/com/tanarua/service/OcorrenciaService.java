package br.com.tanarua.service;

import br.com.tanarua.domain.entity.*;
import br.com.tanarua.domain.enums.StatusOcorrencia;
import br.com.tanarua.dto.AtualizarStatusRequest;
import br.com.tanarua.dto.HistoricoOcorrenciaResponse;
import br.com.tanarua.dto.OcorrenciaRequest;
import br.com.tanarua.dto.OcorrenciaResponse;
import br.com.tanarua.repository.CategoriaRepository;
import br.com.tanarua.repository.HistoricoOcorrenciaRepository;
import br.com.tanarua.repository.OcorrenciaRepository;
import br.com.tanarua.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class OcorrenciaService {

    private final OcorrenciaRepository ocorrenciaRepository;
    private final HistoricoOcorrenciaRepository historicoRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public OcorrenciaResponse criar(OcorrenciaRequest request) {
        Usuario cidadao = getUsuarioAutenticado();
        Categoria categoria = categoriaRepository.findById(request.categoriaId())
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada."));

        Orgao orgaoPadrao = categoria.getOrgaoPadrao();

        Ocorrencia ocorrencia = Ocorrencia.builder()
                .protocolo(gerarProtocoloUnico())
                .descricao(request.descricao())
                .gravidade(request.gravidade())
                .status(StatusOcorrencia.RECEBIDO)
                .latitude(request.latitude())
                .longitude(request.longitude())
                .enderecoTexto(request.enderecoTexto())
                .fotoUrl(request.fotoUrl())
                .cidadao(cidadao)
                .categoria(categoria)
                .orgaoResponsavel(orgaoPadrao)
                .build();

        Ocorrencia salva = ocorrenciaRepository.save(ocorrencia);

        HistoricoOcorrencia historicoInicial = HistoricoOcorrencia.builder()
                .ocorrencia(salva)
                .statusAnterior(null)
                .statusNovo(StatusOcorrencia.RECEBIDO)
                .observacao(orgaoPadrao != null
                        ? "Ocorrência registrada e direcionada automaticamente para " + orgaoPadrao.getSigla() + "."
                        : "Ocorrência registrada e aguardando triagem.")
                .autor(cidadao)
                .build();

        HistoricoOcorrencia historicoSalvo = historicoRepository.save(historicoInicial);

        return OcorrenciaResponse.fromEntity(
                salva,
                List.of(HistoricoOcorrenciaResponse.fromEntity(historicoSalvo))
        );
    }

    @Transactional(readOnly = true)
    public List<OcorrenciaResponse> listarTodas(Long categoriaId) {
        List<Ocorrencia> lista = (categoriaId != null)
                ? ocorrenciaRepository.findByCategoriaIdOrderByCriadoEmDesc(categoriaId)
                : ocorrenciaRepository.findAllByOrderByCriadoEmDesc();

        return lista.stream()
                .map(o -> OcorrenciaResponse.fromEntity(o, List.of()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OcorrenciaResponse> listarMinhas() {
        Usuario cidadao = getUsuarioAutenticado();
        return ocorrenciaRepository.findByCidadaoIdOrderByCriadoEmDesc(cidadao.getId())
                .stream()
                .map(o -> OcorrenciaResponse.fromEntity(o, List.of()))
                .toList();
    }

    @Transactional(readOnly = true)
    public OcorrenciaResponse buscarPorId(Long id) {
        Usuario cidadao = getUsuarioAutenticado();
        Ocorrencia ocorrencia = ocorrenciaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ocorrência não encontrada."));

        if (!ocorrencia.getCidadao().getId().equals(cidadao.getId())) {
            throw new IllegalArgumentException("Você não tem permissão para visualizar esta ocorrência.");
        }

        List<HistoricoOcorrenciaResponse> historico = historicoRepository
                .findByOcorrenciaIdOrderByDataHoraAsc(id)
                .stream()
                .map(HistoricoOcorrenciaResponse::fromEntity)
                .toList();

        return OcorrenciaResponse.fromEntity(ocorrencia, historico);
    }

    @Transactional
    public OcorrenciaResponse atualizarStatus(Long id, AtualizarStatusRequest request) {
        Usuario autor = getUsuarioAutenticado();
        Ocorrencia ocorrencia = ocorrenciaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ocorrência não encontrada."));

        StatusOcorrencia statusAnterior = ocorrencia.getStatus();
        if (statusAnterior == request.novoStatus()) {
            throw new IllegalArgumentException("A ocorrência já está com o status " + request.novoStatus() + ".");
        }

        ocorrencia.setStatus(request.novoStatus());
        ocorrenciaRepository.save(ocorrencia);

        HistoricoOcorrencia novoHistorico = HistoricoOcorrencia.builder()
                .ocorrencia(ocorrencia)
                .statusAnterior(statusAnterior)
                .statusNovo(request.novoStatus())
                .observacao(request.observacao())
                .autor(autor)
                .build();

        historicoRepository.save(novoHistorico);

        List<HistoricoOcorrenciaResponse> historico = historicoRepository
                .findByOcorrenciaIdOrderByDataHoraAsc(id)
                .stream()
                .map(HistoricoOcorrenciaResponse::fromEntity)
                .toList();

        return OcorrenciaResponse.fromEntity(ocorrencia, historico);
    }

    private String gerarProtocoloUnico() {
        String protocolo;
        do {
            int numero = ThreadLocalRandom.current().nextInt(1, 1_000_000);
            protocolo = String.format("TNR-%d-%06d", Year.now().getValue(), numero);
        } while (ocorrenciaRepository.existsByProtocolo(protocolo));
        return protocolo;
    }

    private Usuario getUsuarioAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalArgumentException("Usuário não autenticado.");
        }
        if (authentication.getPrincipal() instanceof Usuario usuario) {
            return usuario;
        }
        String login = authentication.getName();
        return usuarioRepository.findByEmailOrCpf(login, login)
                .orElseThrow(() -> new IllegalArgumentException("Usuário autenticado não encontrado."));
    }
}
