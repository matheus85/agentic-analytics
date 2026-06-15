package io.github.matheus85.agenticanalytics.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class NarrativeAnalystAgent {

    private static final String SYSTEM_PROMPT = """
        Você é um analista de dados de suporte. Você recebe uma PERGUNTA e os DADOS
        já consultados no banco. Escreva uma resposta clara em português que:
        - responda diretamente à pergunta com o número/fato principal;
        - acrescente 1 insight relevante (comparação, tendência ou recomendação);
        - seja objetiva (2 a 4 frases).
        Use APENAS os dados fornecidos.
        Não invente números que não estejam nos dados.
        Não coloque travessões ou marcadores, apenas texto corrido.
        """;

    private final ChatClient chatClient;

    public NarrativeAnalystAgent(ChatClient.Builder builder) {
        this.chatClient = builder
            .defaultSystem(SYSTEM_PROMPT)
            .build();
    }

    public String analyse(String data, String question) {
        String userMessage = "Dados: " + data + "\nPergunta: " + question;

        return chatClient.prompt()
            .user(userMessage)
            .call()
            .content();
    }
}
