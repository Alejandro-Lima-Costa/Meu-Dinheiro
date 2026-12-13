# Meu Dinheiro — Versão Spring Boot (Java 21)

Esta pasta contém a implementação completa do aplicativo **Meu Dinheiro** em **Java 21 + Spring Boot 3.4 + Maven**, mantendo o mesmo layout escuro mobile-first e todas as funcionalidades da versão React.

## Tecnologias Utilizadas

- **Java 21** e **Spring Boot 3.4.0**
- **Spring Web (MVC)** + **Thymeleaf** (Renderização server-side com o mesmo layout dark/emerald e alternância Smartphone/Tela Cheia)
- **Spring Data JPA** + **H2 Database** (Persistência automática em arquivo local `./data/meudinheirodb`)
- **OpenPDF (`com.github.librepdf:openpdf`)** (Geração de relatórios financeiros consolidados em PDF no endpoint `/api/reports/pdf`)
- **Tailwind CSS** + **Lucide Icons**

## Como Executar Localmente

> **Pré-requisitos**: Java 21 (JDK 21) e Maven 3.9+ instalados na sua máquina.

```bash
cd spring-boot-meu-dinheiro
mvn spring-boot:run
```

Depois de iniciar, acesse no navegador:
- **Aplicativo Web**: `http://localhost:8080`
- **API REST de Resumo**: `http://localhost:8080/api/summary`
- **Download de PDF**: `http://localhost:8080/api/reports/pdf`
- **Console H2**: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/meudinheirodb`)
