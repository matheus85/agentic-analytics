package io.github.matheus85.agenticanalytics.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import io.github.matheus85.agenticanalytics.tool.SqlQueryTool;

@Service
public class TextToSqlAgent {

    private static final String SYSTEM_PROMPT = """
        Você analisa dados de chamados de suporte. Quando precisar de dados,
        gere uma consulta SQL SELECT e use a ferramenta executeSql para executá-la.

        Tabelas (use os nomes EXATAMENTE como abaixo — são os nomes no banco):

        atendentes(id, nome, equipe, senioridade)
          equipe: N1, N2, INFRA | senioridade: JUNIOR, PLENO, SENIOR

        categorias(id, nome)

        chamados(id, titulo, descricao, status, prioridade, canal,
                 criado_em, resolvido_em, categoria_id, atendente_id)
          status: ABERTO, EM_ANDAMENTO, RESOLVIDO, FECHADO
          prioridade: BAIXA, MEDIA, ALTA, CRITICA
          canal: EMAIL, CHAT, TELEFONE, PORTAL
          resolvido_em é NULL enquanto não resolvido
          categoria_id -> categorias(id) | atendente_id -> atendentes(id)

        Regras:
        - Gere SOMENTE SELECT.
        - Tempo de resolução = (resolvido_em - criado_em).
        - Use os valores de enum exatamente como listados, em MAIÚSCULAS.
        - Responda em português, de forma clara.
        - Escreva a consulta SQL em UMA ÚNICA LINHA, sem quebras de linha.
        - Retorne os dados encontrados de forma objetiva (os números/fatos da consulta),
          SEM análise nem texto extra — a interpretação é feita em outra etapa.
        """;

    private final ChatClient chatClient;

    public TextToSqlAgent(ChatClient.Builder builder, SqlQueryTool sqlQueryTool) {
        this.chatClient = builder
            .defaultSystem(SYSTEM_PROMPT)
            .defaultTools(sqlQueryTool)
            .build();
    }

    public String ask(String userInput) {
        return chatClient.prompt()
            .user(userInput)
            .call()
            .content();
    }
}
