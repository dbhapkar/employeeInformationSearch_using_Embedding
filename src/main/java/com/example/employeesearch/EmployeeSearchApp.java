package com.example.employeesearch;

import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.time.Duration;
import java.util.List;
import java.util.Scanner;

public class EmployeeSearchApp {

    private static final String OLLAMA_BASE_URL =
            System.getenv().getOrDefault("OLLAMA_BASE_URL", "http://localhost:11434");
    private static final String EMBEDDING_MODEL =
            System.getenv().getOrDefault("OLLAMA_EMBEDDING_MODEL", "nomic-embed-text");
    private static final String CHAT_MODEL =
            System.getenv().getOrDefault("OLLAMA_CHAT_MODEL", "llama3.2:3b");
    private static final int MAX_QUESTIONS = 10;
    private static final double MIN_SCORE = 0.6;
    // nomic-embed-text is trained for asymmetric retrieval: documents and
    // queries must be prefixed for good ranking discrimination.
    private static final String DOCUMENT_PREFIX = "search_document: ";
    private static final String QUERY_PREFIX = "search_query: ";

    private static final String SYSTEM_PROMPT = """
            You answer questions using ONLY the employee records in the context.
            Give ONLY what the question asks for. Never include records that do
            not match the question.

            Example:
            Question: employees in the Finance department
            Answer:
            - Karan Mehta (Financial Analyst)

            If the question asks for all values of a field (for example "all
            department names"), list each distinct value only once.

            If nothing matches, reply: No matching employee information found.""";

    public static void main(String[] args) {
        EmbeddingModel embeddingModel = OllamaEmbeddingModel.builder()
                .baseUrl(OLLAMA_BASE_URL)
                .modelName(EMBEDDING_MODEL)
                .timeout(Duration.ofMinutes(2))
                .build();

        ChatModel chatModel = OllamaChatModel.builder()
                .baseUrl(OLLAMA_BASE_URL)
                .modelName(CHAT_MODEL)
                .temperature(0.1)
                .timeout(Duration.ofMinutes(2))
                .build();

        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

        List<Employee> employees = EmployeeDataset.sampleEmployees();
        List<TextSegment> segments = employees.stream()
                .map(EmployeeSearchApp::toSegment)
                .toList();

        System.out.printf("Embedding %d employee records using '%s' via Ollama at %s ...%n",
                segments.size(), EMBEDDING_MODEL, OLLAMA_BASE_URL);

        List<Embedding> embeddings = embeddingModel.embedAll(segments).content();
        embeddingStore.addAll(embeddings, segments);

        System.out.printf("Employee index ready. You can ask up to %d questions; "
                + "type 'exit' to quit anytime.%n%n", MAX_QUESTIONS);

        try (Scanner scanner = new Scanner(System.in)) {
            int asked = 0;
            while (asked < MAX_QUESTIONS) {
                System.out.printf("search [%d/%d]> ", asked + 1, MAX_QUESTIONS);
                if (!scanner.hasNextLine()) {
                    break;
                }
                String query = scanner.nextLine().trim();
                if (query.equalsIgnoreCase("exit") || query.equalsIgnoreCase("quit")) {
                    break;
                }
                if (query.isEmpty()) {
                    continue;
                }
                answer(embeddingModel, chatModel, embeddingStore, segments.size(), query);
                asked++;
            }
            if (asked >= MAX_QUESTIONS) {
                System.out.println("Question limit reached.");
            }
        }

        System.out.println("Goodbye!");
    }

    private static TextSegment toSegment(Employee employee) {
        Metadata metadata = new Metadata()
                .put("id", String.valueOf(employee.id()))
                .put("name", employee.name())
                .put("department", employee.department())
                .put("designation", employee.designation())
                .put("skills", String.join(", ", employee.skills()));
        return TextSegment.from(DOCUMENT_PREFIX + employee.toSearchableText(), metadata);
    }

    private static void answer(EmbeddingModel embeddingModel,
                               ChatModel chatModel,
                               InMemoryEmbeddingStore<TextSegment> embeddingStore,
                               int datasetSize,
                               String query) {
        Embedding queryEmbedding = embeddingModel.embed(QUERY_PREFIX + query).content();

        EmbeddingSearchRequest request = EmbeddingSearchRequest.builder()
                .queryEmbedding(queryEmbedding)
                .maxResults(datasetSize)
                .minScore(MIN_SCORE)
                .build();

        List<EmbeddingMatch<TextSegment>> matches = embeddingStore.search(request).matches();

        if (matches.isEmpty()) {
            System.out.printf("%nNo relevant employees found.%n%n");
            return;
        }

        StringBuilder context = new StringBuilder();
        for (EmbeddingMatch<TextSegment> match : matches) {
            Metadata m = match.embedded().metadata();
            context.append("- #%s %s | department: %s | designation: %s | skills: %s%n"
                    .formatted(
                            m.getString("id"),
                            m.getString("name"),
                            m.getString("department"),
                            m.getString("designation"),
                            m.getString("skills")));
        }

        UserMessage userMessage = UserMessage.from(
                "Employee records (most relevant first):\n" + context
                        + "\nQuestion: " + query);

        String reply = chatModel.chat(ChatRequest.builder()
                        .messages(SystemMessage.from(SYSTEM_PROMPT), userMessage)
                        .build())
                .aiMessage()
                .text();

        System.out.printf("%n%s%n%n", reply.trim());
    }
}
