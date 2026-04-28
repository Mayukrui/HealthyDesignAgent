package com.healthydesign.agent.service;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ClaudeGateway {

    private final ObjectProvider<ChatModel> chatModelProvider;
    private final String provider;
    private final String model;

    public ClaudeGateway(
            ObjectProvider<ChatModel> chatModelProvider,
            @Value("${healthy-design.llm.provider:mock}") String provider,
            @Value("${healthy-design.llm.claude.model:claude-3-5-sonnet-latest}") String model
    ) {
        this.chatModelProvider = chatModelProvider;
        this.provider = provider;
        this.model = model;
    }

    public String providerLabel() {
        if ("claude".equalsIgnoreCase(provider) && chatModelProvider.getIfAvailable() != null) {
            return "Claude reserved via Spring AI ChatModel (" + model + ")";
        }
        return "Mock reasoning provider";
    }

    public String polishReasoning(String draft) {
        ChatModel chatModel = chatModelProvider.getIfAvailable();
        if (!"claude".equalsIgnoreCase(provider) || chatModel == null) {
            return draft;
        }

        return chatModel.call("""
                请把下面的医疗辅助诊断推理整理为谨慎、合规、简短的中文摘要。
                不要给出确定性诊断，不要替代医生判断。
                内容：
                """ + draft);
    }
}

