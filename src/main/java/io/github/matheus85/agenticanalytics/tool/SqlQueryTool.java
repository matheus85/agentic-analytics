package io.github.matheus85.agenticanalytics.tool;

import java.util.List;
import java.util.Map;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SqlQueryTool {

    private final JdbcTemplate jdbcTemplate;

    private static final List<String> PROIBIDAS = List.of(
        "insert", "update", "delete", "drop", "alter", "truncate", "create", "grant", "revoke"
    );

    @Tool(description = "Executa uma consulta no banco de chamados e retorna as linhas")
    public String executeSql(@ToolParam(description = "Consulta SQL a ser executada") String sql) {
        System.out.println("Executando SQL: " + sql);

        String sqlLower = sql.trim().toLowerCase();

        if (!sqlLower.startsWith("select")) {
            throw new IllegalArgumentException("Apenas SELECT é permitido");
        }

        if (sqlLower.contains(";")) {
            throw new IllegalArgumentException("Não é permitido mais de um comando");
        }

        for (String proibida : PROIBIDAS) {
            if (sqlLower.contains(proibida)) {
                throw new IllegalArgumentException("Comando SQL proibido: " + proibida);
            }
        }

        List<Map<String, Object>> resultados = jdbcTemplate.queryForList(sql);
        return resultados.toString();
    }
}
