package com.example;

import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
@RequestMapping("/api")
public class WebApp {

    private static WeatherAgent agent;

    interface WeatherAgent {
        String chat(String userMessage);
    }

    public static void main(String[] args) {
        String apiKey = System.getenv("DASHSCOPE_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            System.err.println("错误：未找到环境变量 DASHSCOPE_API_KEY");
            return;
        }

        ChatLanguageModel model = OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")
                .modelName("qwen-max")
                .build();

        // 注意：这里假设你的 WeatherTool 和 TaskTool 已经被正确初始化
        agent = AiServices.builder(WeatherAgent.class)
                .chatLanguageModel(model)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                // .tools(new WeatherTool(), new TaskTool())  // 你的工具类
                .tools(new WeatherTool(), new TaskTool())
                .build();

        SpringApplication.run(WebApp.class, args);
    }

    // 接收前端发来的对话请求
    @GetMapping("/chat")
    public String chat(@RequestParam String message) {
        try {
            return agent.chat(message);
        } catch (Exception e) {
            e.printStackTrace();
            return "系统出错了：" + e.getMessage();
        }
    }
}