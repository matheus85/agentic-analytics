package io.github.matheus85.agenticanalytics.tool;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

@ExtendWith(MockitoExtension.class)
class SqlQueryToolTest {

    @Mock
    JdbcTemplate jdbcTemplate;

    @InjectMocks
    SqlQueryTool sqlQueryTool;

    @Test
    void shouldExecuteSelectAndReturnRows() {
        String sql = "SELECT * FROM chamados";
        when(jdbcTemplate.queryForList(sql))
            .thenReturn(List.of(Map.of("id", 1, "titulo", "Teste")));

        String resultado = sqlQueryTool.executeSql(sql);

        assertTrue(resultado.contains("Teste"));
        verify(jdbcTemplate).queryForList(sql);
    }

    @Test
    void shouldBlockDelete() {
        assertThrows(IllegalArgumentException.class,
            () -> sqlQueryTool.executeSql("DELETE FROM chamados"));
    }

    @Test
    void shouldBlockMultipleStatements() {
        assertThrows(IllegalArgumentException.class,
            () -> sqlQueryTool.executeSql("SELECT * FROM chamados; DROP TABLE chamados"));
    }

    @Test
    void shouldBlockForbiddenWordInsideSelect() {
        assertThrows(IllegalArgumentException.class,
            () -> sqlQueryTool.executeSql("SELECT * FROM logs WHERE acao = 'delete'"));
    }
}