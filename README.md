# AI Chat - Spring Boot Service

Middleware-tjänst som kopplar en användare till ett LLM via OpenRouter.

## Krav

- Java 25
- API-nyckel från [openrouter.ai](https://openrouter.ai)

## Kom igång

### 1. Klona repot
```bash
git clone https://github.com/Rickank/ai-chat.git
cd ai-chat
```

### 2. Skapa `src/main/resources/application.properties`
```properties
spring.application.name=ai-chat
openrouter.api.key=${OPENROUTER_API_KEY}
openrouter.api.url=https://openrouter.ai/api/v1/chat/completions
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.api-docs.path=/api-docs
```

### 3. Starta
Kör `AiChatApplication.java` i IntelliJ.

- **UI:** http://localhost:8080
- **Swagger:** http://localhost:8080/swagger-ui/index.html
