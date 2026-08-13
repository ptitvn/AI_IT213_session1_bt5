# Bài 5 — Kiến trúc & Code: Thiết kế Loosely Coupled

Project độc lập minh họa cách gọi LLM theo hướng **Loosely Coupled**
(Lập trình hướng giao diện) cho hệ thống CSKH của R-Logistics.

## Cấu trúc project

```
bai5-loosely-coupled/
├── build.gradle
├── settings.gradle
├── gradle/wrapper/gradle-wrapper.properties
└── src/main/
    ├── java/com/example/feedback/
    │   ├── Bai5Application.java
    │   ├── FeedbackController.java              (demo endpoint)
    │   ├── service/
    │   │   └── FeedbackAnalysisService.java      ★ trọng tâm bài 5
    │   └── config/
    │       └── AiModelConfig.java                (ví dụ @Profile / @Primary)
    └── resources/
        ├── application.properties                (profile mặc định = local)
        ├── application-local.properties           (Ollama)
        └── application-cloud.properties           (OpenRouter)
```

## 1. `FeedbackAnalysisService`

Inject **interface `ChatModel`** của Spring AI (không inject trực tiếp
`OllamaChatModel` hay `OpenAiChatModel`). Phương thức `analyzeFeedback(String feedbackText)`
gọi model và trả về text từ `ChatResponse`.

## 2. Vì sao đây là Loosely Coupled

`FeedbackAnalysisService` chỉ phụ thuộc vào **abstraction** (`ChatModel`), không
phụ thuộc vào **implementation cụ thể**. Đây là áp dụng nguyên lý:

- **Programming to Interface, not Implementation**
- **Dependency Inversion Principle (D trong SOLID)**: module cấp cao (business logic)
  không phụ thuộc module cấp thấp (Ollama/OpenAI client) — cả hai cùng phụ thuộc vào
  abstraction `ChatModel`.

Kết quả: đổi hạ tầng AI (local ↔ cloud, đổi vendor) chỉ cần đổi **cấu hình/bean**,
không cần sửa, biên dịch lại logic nghiệp vụ. Cũng giúp việc **unit test** dễ dàng
hơn vì chỉ cần mock interface `ChatModel`.

## 3. Giải quyết xung đột bean (Ambiguous Bean Definition)

Project này nạp **cả 2 starter** (`spring-ai-starter-model-ollama` và
`spring-ai-starter-model-openai`) trên classpath — đúng như đề bài — nên nếu không
xử lý gì, Spring sẽ tạo ra 2 bean `ChatModel` (Ollama + OpenAI) và gây lỗi
`NoUniqueBeanDefinitionException` khi resolve `ChatModel` cho `FeedbackAnalysisService`.

**Giải pháp đang dùng trong project** (đơn giản, tương đương hiệu quả với `@Profile`):
tắt auto-config của bên không dùng bằng property, theo từng profile:

```properties
# application-local.properties
spring.ai.openai.chat.enabled=false
```
```properties
# application-cloud.properties
spring.ai.ollama.chat.enabled=false
```
→ Tại một thời điểm chỉ có **1 bean `ChatModel` duy nhất** tồn tại → không xung đột.

**Giải pháp thay thế bằng annotation** (xem `AiModelConfig.java`, đang để dạng comment
để không trùng với auto-config ở trên):

- **`@Profile("local")` / `@Profile("cloud")`** trên từng `@Bean ChatModel`: chỉ bean
  khớp với `spring.profiles.active` hiện tại mới được đăng ký vào context.
- **`@Primary`**: dùng khi muốn **cả 2 bean cùng tồn tại song song**, chỉ định 1 bean
  làm mặc định cho `@Autowired ChatModel` không kèm `@Qualifier`; bean còn lại phải
  inject tường minh bằng `@Qualifier("tenBean")`.

## Chạy thử (Windows)

> Lưu ý: `gradlew.bat` chưa có sẵn trong zip (môi trường tạo file không tải được
> Gradle wrapper). Mở project bằng **IntelliJ IDEA** (tự sinh wrapper), hoặc nếu đã
> cài Gradle sẵn, chạy `gradle wrapper` một lần trong thư mục gốc để sinh `gradlew.bat`.

Chạy profile local (Ollama):
```powershell
gradlew.bat bootRun
```

Chạy profile cloud (OpenRouter):
```powershell
$env:OPENROUTER_API_KEY="sk-or-xxxxxxxxxxxxxxxx"
gradlew.bat bootRun --args="--spring.profiles.active=cloud"
```

Test API:
```
http://localhost:8080/feedback/analyze?text=San pham giao cham 3 ngay, rat khong hai long
```
