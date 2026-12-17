
package com.ChamadosApiApplication.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public final class DatabaseBootstrap {

    private DatabaseBootstrap() {
    }

    public static void ensureDatabaseExists() {
        Properties config = carregarConfiguracoes();

        String urlAplicacao = obter(
                config,
                "DB_URL",
                "jdbc:postgresql://localhost:5432/chamados_db"
        );

        String nomeBanco = obter(
                config,
                "DB_NAME",
                extrairNomeBanco(urlAplicacao)
        );

        String urlAdministrativa = obter(
                config,
                "DB_ADMIN_URL",
                substituirBanco(urlAplicacao, "postgres")
        );

        String usuario = obter(config, "DB_USERNAME", "postgres");
        String senha = obter(config, "DB_PASSWORD", null);

        if (senha == null || senha.isBlank()) {
            throw new IllegalStateException(
                    "DB_PASSWORD não foi configurada no arquivo .env."
            );
        }

        if (!nomeBanco.matches("[A-Za-z_][A-Za-z0-9_]*")) {
            throw new IllegalArgumentException(
                    "Nome de banco de dados inválido: " + nomeBanco
            );
        }

        try (Connection conexao = DriverManager.getConnection(
                urlAdministrativa, usuario, senha
        )) {
            conexao.setAutoCommit(true);

            boolean existe = bancoExiste(conexao, nomeBanco);

            if (existe) {
                System.out.println(
                        "Banco de dados '" + nomeBanco + "' já existe."
                );
                return;
            }

            try (Statement statement = conexao.createStatement()) {
                statement.execute(
                        "CREATE DATABASE \"" + nomeBanco + "\""
                );
            }

            System.out.println(
                    "Banco de dados '" + nomeBanco + "' criado com sucesso."
            );

        } catch (SQLException exception) {
            if ("42P04".equals(exception.getSQLState())) {
                System.out.println(
                        "O banco já foi criado por outra instância."
                );
                return;
            }

            throw new IllegalStateException(
                    "Não foi possível verificar ou criar o banco PostgreSQL. "
                    + "Confira se o serviço está ativo e se as credenciais "
                    + "do usuário postgres estão corretas. Detalhes: "
                    + exception.getMessage(),
                    exception
            );
        }
    }

    private static boolean bancoExiste(
            Connection conexao,
            String nomeBanco
    ) throws SQLException {

        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM pg_database
                    WHERE datname = ?
                )
                """;

        try (PreparedStatement statement =
                     conexao.prepareStatement(sql)) {

            statement.setString(1, nomeBanco);

            try (ResultSet resultado = statement.executeQuery()) {
                resultado.next();
                return resultado.getBoolean(1);
            }
        }
    }

    private static Properties carregarConfiguracoes() {
        Properties properties = new Properties();

        Path arquivoEnv = Path.of(".env");

        if (Files.exists(arquivoEnv)) {
            try (var reader = Files.newBufferedReader(
                    arquivoEnv,
                    StandardCharsets.UTF_8
            )) {
                properties.load(reader);
            } catch (IOException exception) {
                throw new IllegalStateException(
                        "Não foi possível ler o arquivo .env.",
                        exception
                );
            }
        }

        System.getenv().forEach(properties::setProperty);

        return properties;
    }

    private static String obter(
            Properties properties,
            String chave,
            String valorPadrao
    ) {
        String valor = properties.getProperty(chave);

        return valor == null || valor.isBlank()
                ? valorPadrao
                : valor.trim();
    }

    private static String extrairNomeBanco(String url) {
        String semParametros = url.split("\\?", 2)[0];
        return semParametros.substring(
                semParametros.lastIndexOf('/') + 1
        );
    }

    private static String substituirBanco(
            String url,
            String novoBanco
    ) {
        int indiceParametros = url.indexOf('?');

        String base = indiceParametros >= 0
                ? url.substring(0, indiceParametros)
                : url;

        String parametros = indiceParametros >= 0
                ? url.substring(indiceParametros)
                : "";

        return base.substring(0, base.lastIndexOf('/') + 1)
                + novoBanco
                + parametros;
    }
}
