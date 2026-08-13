package com.example.bai5.config;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Vi du CACH THAY THE de giai quyet xung dot bean ChatModel khi ca 2
 * starter (Ollama + OpenAI) cung nam tren classpath, bang cach tu khai
 * bao bean va gan @Profile cho tung bean.
 *
 * Trong project nay, giai phap DANG DUNG THUC TE la tat auto-config
 * cua ben khong active qua property (xem application-local.properties
 * va application-cloud.properties: spring.ai.openai.chat.enabled=false
 * / spring.ai.ollama.chat.enabled=false). Ca 2 cach deu dat cung 1 muc
 * tieu: tai 1 thoi diem chi co DUY NHAT 1 bean ChatModel trong context.
 *
 * File nay duoc giu o dang "khong active" (khong co @Configuration
 * tren class) de tranh tao bean trung voi auto-config dang dung trong
 * application*.properties. Ban co the doi ten class + bo comment de
 * dung cach nay thay the neu muon tu quan ly viec khoi tao ChatModel.
 */
// @Configuration
public class AiModelConfig {

    // ==== Cach A: dung @Profile ====
    // Bean nay chi duoc dang ky khi spring.profiles.active=local
    // @Bean
    // @Profile("local")
    public ChatModel ollamaChatModel() {
        OllamaApi ollamaApi = OllamaApi.builder()
                .baseUrl("http://localhost:11434")
                .build();
        return OllamaChatModel.builder()
                .ollamaApi(ollamaApi)
                .build();
    }

    // Bean nay chi duoc dang ky khi spring.profiles.active=cloud
    // @Bean
    // @Profile("cloud")
    public ChatModel openAiChatModel(@Value("${OPENROUTER_API_KEY}") String apiKey) {
        OpenAiApi openAiApi = OpenAiApi.builder()
                .baseUrl("https://openrouter.ai/api")
                .apiKey(apiKey)
                .build();
        return OpenAiChatModel.builder()
                .openAiApi(openAiApi)
                .build();
    }

    // ==== Cach B: dung @Primary (khi muon CA 2 bean cung ton tai) ====
    // Dung khi he thong can goi ca 2 model song song (vi du: Ollama loc so bo,
    // OpenAI phan tich sau), va chi dinh 1 bean mac dinh cho @Autowired ChatModel
    // khong kem @Qualifier.
    //
    // @Bean
    // @Primary
    // public ChatModel ollamaChatModelPrimary() { ... }
    //
    // @Bean
    // public ChatModel openAiChatModelSecondary() { ... }
    // -> Muon lay bean con lai phai inject bang @Qualifier("openAiChatModelSecondary")
}
