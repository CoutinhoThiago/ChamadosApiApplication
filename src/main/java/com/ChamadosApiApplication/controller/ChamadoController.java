package com.ChamadosApiApplication.controller;

import com.ChamadosApiApplication.dto.ApiErrorResponse;
import com.ChamadosApiApplication.dto.ChamadoRequest;
import com.ChamadosApiApplication.dto.ChamadoResponse;
import com.ChamadosApiApplication.service.ChamadoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/chamados")
public class ChamadoController {

    private final ChamadoService service;

    public ChamadoController(ChamadoService service) {
        this.service = service;
    }

    @Operation(
            summary = "Listar todos os chamados",
            description = "Retorna todos os chamados. Também permite combinar os filtros "
                    + "opcionais setor, prioridade e texto (busca parcial no título)."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de chamados retornada com sucesso",
            content = @Content(mediaType = "application/json", examples = @ExampleObject(
                    name = "Lista de chamados",
                    value = """
                            [
                              {
                                "id": 1,
                                "titulo": "Computador não liga",
                                "solicitante": "Ana Souza",
                                "setor": "Financeiro",
                                "prioridade": "ALTA",
                                "status": "ABERTO"
                              },
                              {
                                "id": 2,
                                "titulo": "Impressora sem conexão",
                                "solicitante": "Carlos Mendes",
                                "setor": "RH",
                                "prioridade": "MEDIA",
                                "status": "EM_ANDAMENTO"
                              }
                            ]
                            """
            ))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Prioridade inválida",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ApiErrorResponse.class),
                    examples = @ExampleObject(value = "{\"erro\":\"Prioridade inválida. Use BAIXA, MEDIA ou ALTA.\"}")
            )
    )
    @GetMapping
    public List<ChamadoResponse> listarTodos(
            @RequestParam(name = "setor", required = false) String setor,
            @RequestParam(name = "prioridade", required = false) String prioridade,
            @RequestParam(name = "texto", required = false) String texto
    ) {
        return service.listarTodos(setor, prioridade, texto);
    }

    @Operation(
            summary = "Buscar chamado por ID",
            description = "Busca um chamado específico utilizando seu identificador."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Chamado encontrado",
            content = @Content(mediaType = "application/json", examples = @ExampleObject(
                    value = """
                            {
                              "id": 1,
                              "titulo": "Computador não liga",
                              "solicitante": "Ana Souza",
                              "setor": "Financeiro",
                              "prioridade": "ALTA",
                              "status": "ABERTO"
                            }
                            """
            ))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Chamado não encontrado",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ApiErrorResponse.class),
                    examples = @ExampleObject(value = "{\"erro\":\"Chamado com ID 999 não encontrado.\"}")
            )
    )
    @GetMapping("/{id}")
    public ChamadoResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @Operation(
            summary = "Filtrar chamados por setor",
            description = "Retorna os chamados pertencentes ao setor informado. "
                    + "A comparação não diferencia letras maiúsculas e minúsculas."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Chamados filtrados por setor",
            content = @Content(mediaType = "application/json", examples = @ExampleObject(
                    value = """
                            [
                              {
                                "id": 1,
                                "titulo": "Computador não liga",
                                "solicitante": "Ana Souza",
                                "setor": "Financeiro",
                                "prioridade": "ALTA",
                                "status": "ABERTO"
                              },
                              {
                                "id": 6,
                                "titulo": "Monitor com tela piscando",
                                "solicitante": "Roberto Dias",
                                "setor": "Financeiro",
                                "prioridade": "MEDIA",
                                "status": "RESOLVIDO"
                              }
                            ]
                            """
            ))
    )
    @GetMapping("/setor")
    public List<ChamadoResponse> filtrarPorSetor(@RequestParam(name = "nome") String nome) {
        return service.filtrarPorSetor(nome);
    }

    @Operation(
            summary = "Filtrar chamados por prioridade",
            description = "Retorna os chamados que possuem a prioridade informada."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Chamados filtrados por prioridade",
            content = @Content(mediaType = "application/json", examples = @ExampleObject(
                    value = """
                            [
                              {
                                "id": 1,
                                "titulo": "Computador não liga",
                                "solicitante": "Ana Souza",
                                "setor": "Financeiro",
                                "prioridade": "ALTA",
                                "status": "ABERTO"
                              },
                              {
                                "id": 3,
                                "titulo": "Acesso ao sistema bloqueado",
                                "solicitante": "Juliana Lima",
                                "setor": "TI",
                                "prioridade": "ALTA",
                                "status": "EM_ANDAMENTO"
                              }
                            ]
                            """
            ))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Prioridade inválida",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ApiErrorResponse.class),
                    examples = @ExampleObject(value = "{\"erro\":\"Prioridade inválida. Use BAIXA, MEDIA ou ALTA.\"}")
            )
    )
    @GetMapping("/prioridade")
    public List<ChamadoResponse> filtrarPorPrioridade(
            @RequestParam(name = "nivel") String nivel
    ) {
        return service.filtrarPorPrioridade(nivel);
    }

    @Operation(
            summary = "Buscar chamados pelo título",
            description = "Pesquisa chamados cujo título contenha o texto informado. "
                    + "A busca não diferencia maiúsculas e minúsculas."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Resultado da pesquisa",
            content = @Content(mediaType = "application/json", examples = @ExampleObject(
                    value = """
                            [
                              {
                                "id": 2,
                                "titulo": "Impressora sem conexão",
                                "solicitante": "Carlos Mendes",
                                "setor": "RH",
                                "prioridade": "MEDIA",
                                "status": "EM_ANDAMENTO"
                              },
                              {
                                "id": 10,
                                "titulo": "Configuração de impressora",
                                "solicitante": "Diego Martins",
                                "setor": "Comercial",
                                "prioridade": "BAIXA",
                                "status": "EM_ANDAMENTO"
                              }
                            ]
                            """
            ))
    )
    @GetMapping("/busca")
    public List<ChamadoResponse> buscarPorTitulo(
            @RequestParam(name = "texto") String texto
    ) {
        return service.buscarPorTitulo(texto);
    }

    @Operation(
            summary = "Listar chamados críticos",
            description = "Retorna chamados de prioridade ALTA que ainda não foram resolvidos."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de chamados críticos",
            content = @Content(mediaType = "application/json", examples = @ExampleObject(
                    value = """
                            [
                              {
                                "id": 1,
                                "titulo": "Computador não liga",
                                "solicitante": "Ana Souza",
                                "setor": "Financeiro",
                                "prioridade": "ALTA",
                                "status": "ABERTO"
                              },
                              {
                                "id": 3,
                                "titulo": "Acesso ao sistema bloqueado",
                                "solicitante": "Juliana Lima",
                                "setor": "TI",
                                "prioridade": "ALTA",
                                "status": "EM_ANDAMENTO"
                              },
                              {
                                "id": 9,
                                "titulo": "Sistema financeiro indisponível",
                                "solicitante": "Beatriz Santos",
                                "setor": "Financeiro",
                                "prioridade": "ALTA",
                                "status": "ABERTO"
                              }
                            ]
                            """
            ))
    )
    @GetMapping("/criticos")
    public List<ChamadoResponse> listarCriticos() {
        return service.listarCriticos();
    }

    @Operation(
            summary = "Obter resumo dos chamados",
            description = "Retorna as quantidades de chamados abertos, em andamento, "
                    + "resolvidos e o total geral."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Resumo retornado com sucesso",
            content = @Content(mediaType = "application/json", examples = @ExampleObject(
                    value = """
                            {
                              "abertos": 4,
                              "em_andamento": 3,
                              "resolvidos": 3,
                              "total": 10
                            }
                            """
            ))
    )
    @GetMapping("/resumo")
    public Map<String, Long> obterResumo() {
        return service.obterResumo();
    }

    @Operation(
            summary = "Cadastrar novo chamado",
            description = "Cadastra um chamado. Caso o status não seja informado, "
                    + "será utilizado ABERTO. O ID é gerado pelo banco de dados."
    )
    @ApiResponse(
            responseCode = "201",
            description = "Chamado cadastrado com sucesso",
            content = @Content(mediaType = "application/json", examples = @ExampleObject(
                    value = """
                            {
                              "id": 11,
                              "titulo": "Notebook não inicia",
                              "solicitante": "Marcos Silva",
                              "setor": "Suporte",
                              "prioridade": "ALTA",
                              "status": "ABERTO"
                            }
                            """
            ))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Dados inválidos",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ApiErrorResponse.class),
                    examples = @ExampleObject(value = "{\"erro\":\"O título é obrigatório.\"}")
            )
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Dados do chamado que será cadastrado",
            required = true,
            content = @Content(mediaType = "application/json", examples = @ExampleObject(
                    name = "Cadastro de chamado",
                    value = """
                            {
                              "titulo": "Notebook não inicia",
                              "solicitante": "Marcos Silva",
                              "setor": "Suporte",
                              "prioridade": "ALTA"
                            }
                            """
            ))
    )
    @PostMapping
    public ResponseEntity<ChamadoResponse> cadastrar(
            @RequestBody ChamadoRequest requisicao
    ) {
        ChamadoResponse criado = service.cadastrar(requisicao);
        URI localizacao = URI.create("/chamados/" + criado.id());
        return ResponseEntity.created(localizacao).body(criado);
    }

    @Operation(
            summary = "Atualizar chamado existente",
            description = "Atualiza os dados de um chamado existente. O ID não é alterado "
                    + "e nenhum novo registro é criado."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Chamado atualizado com sucesso",
            content = @Content(mediaType = "application/json", examples = @ExampleObject(
                    value = """
                            {
                              "id": 11,
                              "titulo": "Notebook com falha na inicialização",
                              "solicitante": "Marcos Silva",
                              "setor": "Suporte",
                              "prioridade": "MEDIA",
                              "status": "EM_ANDAMENTO"
                            }
                            """
            ))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Dados inválidos",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ApiErrorResponse.class),
                    examples = @ExampleObject(value = "{\"erro\":\"O título é obrigatório.\"}")
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Chamado não encontrado",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ApiErrorResponse.class),
                    examples = @ExampleObject(value = "{\"erro\":\"Chamado com ID 999 não encontrado.\"}")
            )
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Novos dados do chamado",
            required = true,
            content = @Content(mediaType = "application/json", examples = @ExampleObject(
                    value = """
                            {
                              "titulo": "Notebook com falha na inicialização",
                              "solicitante": "Marcos Silva",
                              "setor": "Suporte",
                              "prioridade": "MEDIA",
                              "status": "EM_ANDAMENTO"
                            }
                            """
            ))
    )
    @PutMapping("/{id}")
    public ResponseEntity<ChamadoResponse> atualizar(
            @PathVariable Long id,
            @RequestBody ChamadoRequest requisicao
    ) {
        return ResponseEntity.ok(service.atualizar(id, requisicao));
    }

    @Operation(
            summary = "Excluir chamado",
            description = "Remove permanentemente do banco de dados o chamado informado."
    )
    @ApiResponse(responseCode = "204", description = "Chamado excluído com sucesso")
    @ApiResponse(
            responseCode = "404",
            description = "Chamado não encontrado",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ApiErrorResponse.class),
                    examples = @ExampleObject(value = "{\"erro\":\"Chamado com ID 999 não encontrado.\"}")
            )
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
