package kr.jm.spring.ai.cli.chatbot;

import ch.qos.logback.classic.LoggerContext;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.document.DocumentReader;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.util.Arrays;
import java.util.Scanner;

@SpringBootApplication
public class SpringAiCliChatbotApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiCliChatbotApplication.class, args);
    }

    @Order(1)
    @Bean
    public ApplicationRunner initVectorStore(DocumentReader[] documentReaders, TextSplitter textSplitter,
            VectorStore vectorStore) {
        return args -> {
            // Load the documents in vector store
            Arrays.stream(documentReaders).map(DocumentReader::read).map(textSplitter::split).forEach(vectorStore::add);
        };
    }

    @Order(2)
    @Bean
    public CommandLineRunner cli(ChatClient chatClient, @Value("${spring.application.name}") String applicationName) {
        return args -> {

            // Disable stdout logging (for CLI mode) by removing ROOT console appender
            LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
            context.getLogger("ROOT").detachAppender("CONSOLE");

            // Define a custom StreamAdvisor named AssistantPrinter to run before assistant response starts
            StreamAdvisor AssistantPrefixStreamAdvisor = new StreamAdvisor() {
                @Override
                public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest,
                        StreamAdvisorChain streamAdvisorChain) {
                    System.out.print("\nASSISTANT: ");
                    return streamAdvisorChain.nextStream(chatClientRequest);
                }

                @Override
                public String getName() {
                    return "AssistantPrefix";
                }

                @Override
                public int getOrder() {
                    // Run just before ChatModel execution
                    return Ordered.LOWEST_PRECEDENCE - 1;
                }
            };

            // Start the chat loop
            System.out.println("\n" + applicationName);
            try (Scanner scanner = new Scanner(System.in)) {
                while (true) {
                    System.out.print("\nUSER: ");
                    String userMessage = scanner.nextLine();
                    chatClient.prompt(userMessage).advisors(AssistantPrefixStreamAdvisor).stream().content().toStream()
                            .forEach(System.out::print);
                    System.out.println();
                }
            }
        };
    }

    @Bean
    @ConditionalOnMissingBean(VectorStore.class)
    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }

    @Bean
    @ConditionalOnMissingBean(DocumentReader.class)
    public DocumentReader[] documentReaders(
            @Value("${spring.application.cli-chatbot.documents-location-pattern}") String documentsLocationPattern) throws
            IOException {
        return Arrays.stream(new PathMatchingResourcePatternResolver().getResources(documentsLocationPattern))
                .map(TikaDocumentReader::new).toArray(DocumentReader[]::new);
    }

    @Bean
    @ConditionalOnMissingBean(TextSplitter.class)
    public TextSplitter textSplitter() {
        return new TokenTextSplitter();
    }

    @Bean
    @ConditionalOnMissingBean(RetrievalAugmentationAdvisor.class)
    public RetrievalAugmentationAdvisor retrievalAugmentationAdvisor(VectorStore vectorStore) {
        // Enable RAG
        return RetrievalAugmentationAdvisor.builder().order(1).documentRetriever(
                VectorStoreDocumentRetriever.builder().similarityThreshold(0.50).vectorStore(vectorStore)
                        .build()).build();
    }

    @Bean
    @ConditionalOnMissingBean(MessageChatMemoryAdvisor.class)
    public MessageChatMemoryAdvisor messageChatMemoryAdvisor() {
        // Enable chat memory
        return MessageChatMemoryAdvisor.builder(MessageWindowChatMemory.builder()
                .maxMessages(10).build()).order(2).build();
    }

    @Bean
    public RetrievedDocumentsCliPrintAdvisor retrievedDocumentsCliPrintAdvisor() {
        // Executes after RetrievalAugmentationAdvisor and before ChatModelCallAdvisor and ChatModelStreamAdvisor (LOWEST_PRECEDENCE).
        return new RetrievedDocumentsCliPrintAdvisor(Ordered.LOWEST_PRECEDENCE - 2);
    }

    @Bean
    public SimpleLoggerAdvisor SimpleLoggerAdvisor() {
        return SimpleLoggerAdvisor.builder().order(3).build();
    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder, Advisor[] advisors,
            @Value("${spring.application.cli-chatbot.system-prompt}") String systemPrompt) {
        return chatClientBuilder
                .defaultSystem(systemPrompt)
                .defaultAdvisors(advisors)
                .build();
    }

}
