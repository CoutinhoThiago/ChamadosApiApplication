package com.ChamadosApiApplication.config;

import com.ChamadosApiApplication.model.Chamado;
import com.ChamadosApiApplication.model.Prioridade;
import com.ChamadosApiApplication.model.StatusChamado;
import com.ChamadosApiApplication.repository.ChamadoRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ChamadoDataInitializer {

    @Bean
    ApplicationRunner carregarDadosIniciais(ChamadoRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.saveAll(List.of(
                        new Chamado("Computador não liga", "Ana Souza", "Financeiro",
                                Prioridade.ALTA, StatusChamado.ABERTO),
                        new Chamado("Impressora sem conexão", "Carlos Mendes", "RH",
                                Prioridade.MEDIA, StatusChamado.EM_ANDAMENTO),
                        new Chamado("Acesso ao sistema bloqueado", "Juliana Lima", "TI",
                                Prioridade.ALTA, StatusChamado.EM_ANDAMENTO),
                        new Chamado("Internet lenta no setor", "Pedro Alves", "Comercial",
                                Prioridade.MEDIA, StatusChamado.ABERTO),
                        new Chamado("Instalação do pacote Office", "Mariana Costa", "Administrativo",
                                Prioridade.BAIXA, StatusChamado.RESOLVIDO),
                        new Chamado("Monitor com tela piscando", "Roberto Dias", "Financeiro",
                                Prioridade.MEDIA, StatusChamado.RESOLVIDO),
                        new Chamado("Falha no acesso ao e-mail", "Fernanda Rocha", "RH",
                                Prioridade.ALTA, StatusChamado.RESOLVIDO),
                        new Chamado("Teclado não funciona", "Lucas Oliveira", "TI",
                                Prioridade.BAIXA, StatusChamado.ABERTO),
                        new Chamado("Sistema financeiro indisponível", "Beatriz Santos", "Financeiro",
                                Prioridade.ALTA, StatusChamado.ABERTO),
                        new Chamado("Configuração de impressora", "Diego Martins", "Comercial",
                                Prioridade.BAIXA, StatusChamado.EM_ANDAMENTO)
                ));
            }
        };
    }
}
