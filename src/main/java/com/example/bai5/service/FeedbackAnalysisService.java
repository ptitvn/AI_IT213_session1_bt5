package com.example.bai5.service;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FeedbackAnalysisService {

    private final ChatModel chatModel;

    @Autowired
    public FeedbackAnalysisService(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    public String analyzeFeedback(String feedbackText) {
        String promptText = """
                Ban la mot chuyen gia phan tich cham soc khach hang.
                Hay phan tich phan hoi sau day cua khach hang va tra ve:
                1. Cam xuc chung (Tich cuc / Trung lap / Tieu cuc)
                2. Muc do khan cap (Thap / Trung binh / Cao)
                3. Tom tat ngan gon van de chinh

                Phan hoi cua khach hang:
                "%s"
                """.formatted(feedbackText);

        Prompt prompt = new Prompt(promptText);
        ChatResponse response = chatModel.call(prompt);

        return response.getResult().getOutput().getText();
    }
}