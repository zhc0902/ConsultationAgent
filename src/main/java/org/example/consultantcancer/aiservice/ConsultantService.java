package org.example.consultantcancer.aiservice;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
import reactor.core.publisher.Flux;

//替代CommonConfig类中@Bean去创建并注册一个代理对象，
// 而是直接在这里就创建一个代理对象以便给Controller类去@Autowired
@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT, //手动装配
        chatModel = "openAiChatModel", //指定模型
        streamingChatModel = "openAiStreamingChatModel",
        chatMemory = "chatMemory" ,// 配置会话记忆对象
        chatMemoryProvider = "chatMemoryProvider" ,// 配置会话记忆提供者对象
        contentRetriever = "contentRetriever" ,//配置向量数据库检索对象
        tools = "reservationTool"
)
public interface ConsultantService {
    @SystemMessage(fromResource = "system.txt")
    public Flux<String> chat(@MemoryId String memoryId, @UserMessage String message);
}
