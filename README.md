Local RAG Chatbot using Spring AI and Ollama

A fully local AI-powered RAG (Retrieval-Augmented Generation) chatbot built using Spring Boot, Spring AI, and Ollama. This project enables document-based question answering using local LLMs and vector search without relying on external cloud AI services.

Features
Fully Local AI Execution
RAG (Retrieval-Augmented Generation)
PDF / DOCX / TXT document support
Vector Search using embeddings
Ollama integration for local LLMs
CLI-based interactive chatbot
Spring AI integration
Chat memory support
Token-based document chunking
Lightweight vector storage using SimpleVectorStore
Tech Stack
Backend
Java 21
Spring Boot 3.4.3
Spring AI 1.0.0
AI / RAG
Ollama
Llama 3.2
BGE-M3 Embedding Model
Retrieval-Augmented Generation (RAG)
Document Processing
Apache Tika
TokenTextSplitter
Vector Storage
SimpleVectorStore
Project Architecture
Documents (PDF/TXT/DOCX)
        ↓
TikaDocumentReader
        ↓
TokenTextSplitter
        ↓
Embedding Model (BGE-M3)
        ↓
SimpleVectorStore
        ↓
RAG Retriever
        ↓
Ollama + Llama 3.2
        ↓
CLI Chatbot Response
How It Works
Documents are loaded into the application.
Documents are split into smaller chunks.
Embeddings are generated using the BGE-M3 embedding model.
Embeddings are stored in a vector store.
User asks a question through the CLI chatbot.
Relevant document chunks are retrieved using vector similarity search.
Retrieved context is sent to the LLM.
Llama generates the final response.
Prerequisites

Install the following before running the project:

Java 21+
Maven
Ollama

Install Ollama:

Ollama Official Website

Required Ollama Models

Pull the required models:

ollama pull llama3.2:1b
ollama pull bge-m3
Run Ollama
ollama serve
Clone Repository
git clone https://github.com/RamadeviKesana/local-rag-chatbot.git
cd local-rag-chatbot
Run the Project
Windows
mvnw.cmd spring-boot:run
Mac/Linux
./mvnw spring-boot:run
Example Chat
USER: Tell me about Hurricane Milton

ASSISTANT:
Hurricane Milton was a powerful storm that...
application.properties
spring.application.name=local-rag-chatbot

spring.application.cli-chatbot.system-prompt=You are a helpful AI assistant.

spring.application.cli-chatbot.documents-location-pattern=classpath:wikipedia-hurricane-milton-page.pdf

spring.ai.ollama.chat.options.model=llama3.2:1b

spring.ai.ollama.embedding.options.model=bge-m3
Key Concepts Used
Large Language Models (LLMs)
Embeddings
Vector Search
Cosine Similarity
Retrieval-Augmented Generation (RAG)
Local AI Inference
Semantic Search
Document Chunking
Future Enhancements
Web-based UI using React
Multiple document uploads
Persistent vector database
REST API integration
Chat history storage
Multi-model support
AI Agent integration
Developer

Ramadevi Kesana

GitHub:
RamadeviKesana GitHub

License

This project is licensed under the Apache License 2.0.
