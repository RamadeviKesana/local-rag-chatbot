package kr.jm.spring.ai.cli.chatbot;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.core.Ordered;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT;

public class RetrievedDocumentsCliPrintAdvisor implements BaseAdvisor {

    private final int order;

    public RetrievedDocumentsCliPrintAdvisor() {
        this(Ordered.LOWEST_PRECEDENCE - 1);
    }

    public RetrievedDocumentsCliPrintAdvisor(int order) {
        this.order = order;
    }

    private static ChatClientRequest loggingRetrievedDocuments(ChatClientRequest chatClientRequest) {
        printSearchResults(Optional.ofNullable(chatClientRequest.context().get(DOCUMENT_CONTEXT))
                .stream().map(documents -> (List<Document>) documents).flatMap(List::stream).toList());
        return chatClientRequest;
    }

    public static void printSearchResults(List<Document> results) {
        System.out.println("\n[ Search Results ]");
        System.out.println("===============================================");

        if (results == null || results.isEmpty()) {
            System.out.println("  No search results found.");
            System.out.println("===============================================");
            return;
        }

        for (int i = 0; i < results.size(); i++) {
            Document document = results.get(i);
            System.out.printf("▶ %d Document, Score: %.2f%n", i + 1, document.getScore());
            System.out.println("-----------------------------------------------");
            Optional.ofNullable(document.getText()).stream().map(text -> text.split("\n")).flatMap(Arrays::stream)
                    .forEach(line -> System.out.printf("%s%n", line));
            System.out.println("===============================================");
        }
    }

    @Override
    public int getOrder() {
        return this.order;
    }

    @Override
    public ChatClientRequest before(ChatClientRequest chatClientRequest, AdvisorChain advisorChain) {
        return loggingRetrievedDocuments(chatClientRequest);
    }

    @Override
    public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) {
        return chatClientResponse;
    }
}