package com.ChamadosApiApplication.service;

import com.ChamadosApiApplication.dto.ChamadoRequest;
import com.ChamadosApiApplication.dto.ChamadoResponse;
import com.ChamadosApiApplication.exception.ChamadoNaoEncontradoException;
import com.ChamadosApiApplication.exception.DadosInvalidosException;
import com.ChamadosApiApplication.model.Chamado;
import com.ChamadosApiApplication.model.Prioridade;
import com.ChamadosApiApplication.model.StatusChamado;
import com.ChamadosApiApplication.repository.ChamadoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ChamadoService {

    private final ChamadoRepository repository;

    public ChamadoService(ChamadoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponse> listarTodos(String setor, String prioridade, String texto) {
        String setorFiltro = normalizarFiltro(setor);
        String textoFiltro = normalizarFiltro(texto);
        Prioridade prioridadeFiltro = prioridade == null || prioridade.isBlank()
                ? null
                : converterPrioridade(prioridade);

        if (prioridade != null && !prioridade.isBlank() && prioridadeFiltro == null) {
            throw new DadosInvalidosException(
                    "Prioridade inválida. Use BAIXA, MEDIA ou ALTA."
            );
        }

        // Monta apenas os predicados dos filtros realmente informados.
        // Isso evita passar parâmetros nulos para LOWER/LIKE no PostgreSQL,
        // causa do erro "function lower(bytea) does not exist".
        Specification<Chamado> especificacao = (root, query, criteriaBuilder) -> {
            List<Predicate> predicados = new ArrayList<>();

            if (setorFiltro != null) {
                predicados.add(criteriaBuilder.equal(
                        criteriaBuilder.lower(root.get("setor")),
                        setorFiltro.toLowerCase(Locale.ROOT)
                ));
            }

            if (prioridadeFiltro != null) {
                predicados.add(criteriaBuilder.equal(
                        root.get("prioridade"),
                        prioridadeFiltro
                ));
            }

            if (textoFiltro != null) {
                predicados.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("titulo")),
                        "%" + textoFiltro.toLowerCase(Locale.ROOT) + "%"
                ));
            }

            return criteriaBuilder.and(predicados.toArray(new Predicate[0]));
        };

        return repository.findAll(especificacao, Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(this::paraResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ChamadoResponse buscarPorId(Long id) {
        return paraResponse(obterEntidade(id));
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponse> filtrarPorSetor(String nome) {
        // Mantém o comportamento do Trabalho 01: setor vazio não encontra registros.
        String setor = nome == null ? "" : nome.trim();
        return repository.findBySetorIgnoreCaseOrderByIdAsc(setor)
                .stream()
                .map(this::paraResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponse> filtrarPorPrioridade(String nivel) {
        Prioridade prioridade = converterPrioridade(nivel);
        if (prioridade == null) {
            throw new DadosInvalidosException(
                    "Prioridade inválida. Use BAIXA, MEDIA ou ALTA."
            );
        }
        return repository.findByPrioridadeOrderByIdAsc(prioridade)
                .stream()
                .map(this::paraResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponse> buscarPorTitulo(String texto) {
        // O Trabalho 01 retornava todos os títulos quando o termo era vazio.
        String termo = texto == null ? "" : texto.trim();
        return repository.findByTituloContainingIgnoreCaseOrderByIdAsc(termo)
                .stream()
                .map(this::paraResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponse> listarCriticos() {
        return repository.findByPrioridadeAndStatusNotOrderByIdAsc(
                        Prioridade.ALTA,
                        StatusChamado.RESOLVIDO
                )
                .stream()
                .map(this::paraResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> obterResumo() {
        Map<String, Long> resumo = new LinkedHashMap<>();
        resumo.put("abertos", repository.countByStatus(StatusChamado.ABERTO));
        resumo.put("em_andamento", repository.countByStatus(StatusChamado.EM_ANDAMENTO));
        resumo.put("resolvidos", repository.countByStatus(StatusChamado.RESOLVIDO));
        resumo.put("total", repository.count());
        return resumo;
    }

    @Transactional
    public ChamadoResponse cadastrar(ChamadoRequest requisicao) {
        DadosChamado dados = validarRequisicao(requisicao, null, true);

        Chamado novoChamado = new Chamado(
                dados.titulo(),
                dados.solicitante(),
                dados.setor(),
                dados.prioridade(),
                dados.status()
        );

        return paraResponse(repository.save(novoChamado));
    }

    @Transactional
    public ChamadoResponse atualizar(Long id, ChamadoRequest requisicao) {
        Chamado chamadoExistente = obterEntidade(id);
        DadosChamado dados = validarRequisicao(requisicao, chamadoExistente.getStatus(), false);

        // A entidade recuperada é alterada e salva: nenhum novo ID é criado.
        chamadoExistente.setTitulo(dados.titulo());
        chamadoExistente.setSolicitante(dados.solicitante());
        chamadoExistente.setSetor(dados.setor());
        chamadoExistente.setPrioridade(dados.prioridade());
        chamadoExistente.setStatus(dados.status());

        return paraResponse(repository.save(chamadoExistente));
    }

    @Transactional
    public void excluir(Long id) {
        Chamado chamado = obterEntidade(id);
        repository.delete(chamado);
    }

    private Chamado obterEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ChamadoNaoEncontradoException(id));
    }

    private DadosChamado validarRequisicao(
            ChamadoRequest requisicao,
            StatusChamado statusAtual,
            boolean cadastro
    ) {
        if (requisicao == null) {
            throw new DadosInvalidosException("O corpo da requisição é obrigatório.");
        }
        if (requisicao.titulo() == null || requisicao.titulo().isBlank()) {
            throw new DadosInvalidosException("O título é obrigatório.");
        }
        if (requisicao.solicitante() == null || requisicao.solicitante().isBlank()) {
            throw new DadosInvalidosException("O solicitante é obrigatório.");
        }
        if (requisicao.setor() == null || requisicao.setor().isBlank()) {
            throw new DadosInvalidosException("O setor é obrigatório.");
        }
        if (requisicao.titulo().trim().length() > 150) {
            throw new DadosInvalidosException("O título deve ter no máximo 150 caracteres.");
        }
        if (requisicao.solicitante().trim().length() > 120) {
            throw new DadosInvalidosException("O solicitante deve ter no máximo 120 caracteres.");
        }
        if (requisicao.setor().trim().length() > 80) {
            throw new DadosInvalidosException("O setor deve ter no máximo 80 caracteres.");
        }

        Prioridade prioridade = converterPrioridade(requisicao.prioridade());
        if (prioridade == null) {
            throw new DadosInvalidosException(
                    "Prioridade inválida. Use BAIXA, MEDIA ou ALTA."
            );
        }

        StatusChamado status;
        if (requisicao.status() == null || requisicao.status().isBlank()) {
            status = cadastro ? StatusChamado.ABERTO : statusAtual;
        } else {
            status = converterStatus(requisicao.status());
            if (status == null) {
                throw new DadosInvalidosException(
                        "Status inválido. Use ABERTO, EM_ANDAMENTO ou RESOLVIDO."
                );
            }
        }

        return new DadosChamado(
                requisicao.titulo().trim(),
                requisicao.solicitante().trim(),
                requisicao.setor().trim(),
                prioridade,
                status
        );
    }

    private Prioridade converterPrioridade(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Prioridade.valueOf(valor.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private StatusChamado converterStatus(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return StatusChamado.valueOf(valor.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private String normalizarFiltro(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private ChamadoResponse paraResponse(Chamado chamado) {
        return new ChamadoResponse(
                chamado.getId(),
                chamado.getTitulo(),
                chamado.getSolicitante(),
                chamado.getSetor(),
                chamado.getPrioridade(),
                chamado.getStatus()
        );
    }

    private record DadosChamado(
            String titulo,
            String solicitante,
            String setor,
            Prioridade prioridade,
            StatusChamado status
    ) {
    }
}
