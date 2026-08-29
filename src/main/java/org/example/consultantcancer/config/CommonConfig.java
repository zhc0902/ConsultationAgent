package org.example.consultantcancer.config;

import dev.langchain4j.community.store.embedding.redis.RedisEmbeddingStore;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.util.List;
import java.util.Date;

@Configuration
public class CommonConfig {

    @Autowired
    private OpenAiChatModel model;

    @Autowired
    private ChatMemoryStore redisChatMemoryStore;

    @Autowired
    private EmbeddingModel embeddingModel;

    @Autowired
    private RedisEmbeddingStore redisEmbeddingStore;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    //        @Bean
//        public ConsultantService consultantService() {
//            ConsultantService consultantService = AiServices.builder(ConsultantService.class)
//                    .chatModel(model)
//                    .build();
//
//            return consultantService;
//        }
    // 构建会话记忆对象
    @Bean
    public ChatMemory chatMemory(){
        MessageWindowChatMemory memory = MessageWindowChatMemory.builder()
                .maxMessages(20)
                .build();
        return memory;
    }

    // 构建ChatMemoryProvider对象
    @Bean
    public ChatMemoryProvider chatMemoryProvider(){
        ChatMemoryProvider chatMemoryProvider = new ChatMemoryProvider(){

            @Override
            public ChatMemory get(Object memoryId) {
                return MessageWindowChatMemory.builder()
                        .id(memoryId)
                        .maxMessages(20)
                        .chatMemoryStore(redisChatMemoryStore)
                        .build();
            }
        };
        return chatMemoryProvider;
    }

    // 构建向量数据库操作对象
    // 智能持久化机制：检查Redis中是否已有数据，避免重复向量化
    @Bean
    public EmbeddingStore store(){
        try {
            // 检查Redis中是否已有知识库数据
            String knowledgeBaseKey = "knowledge_base_initialized";
            String lastUpdateKey = "knowledge_base_last_update";
            Boolean isInitialized = redisTemplate.hasKey(knowledgeBaseKey);
            
            if (isInitialized != null && isInitialized) {
                // 检查PDF文件是否有更新
                boolean needUpdate = checkIfPdfFilesUpdated(lastUpdateKey);
                if (!needUpdate) {
                    System.out.println("检测到Redis中已有知识库数据，跳过向量化过程...");
                    System.out.println("知识库加载完成！");
                    return redisEmbeddingStore;
                } else {
                    System.out.println("检测到PDF文件有更新，需要重新向量化...");
                }
            }
            
            System.out.println("Redis中未检测到知识库数据，开始初始化知识库...");
            
            //1.加载文档进内存(类路径）
            List<Document> documents = ClassPathDocumentLoader.loadDocuments("content",new ApachePdfBoxDocumentParser());
            System.out.println("成功加载 " + documents.size() + " 个PDF文档");
            
            // 构建文档分割器对象 - 增加片段大小以更好地处理长PDF
            DocumentSplitter ds = DocumentSplitters.recursive(1000,200);
            
            // 3.构建一个EmbeddingStoreIngestor对象，完成文本数据切割以及向量化和存储
            EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                    .embeddingStore(redisEmbeddingStore)
                    .documentSplitter(ds)
                    .embeddingModel(embeddingModel)
                    .build();

            System.out.println("开始向量化文档并存储到Redis...");
            ingestor.ingest(documents);
            
            // 标记知识库已初始化
            redisTemplate.opsForValue().set(knowledgeBaseKey, "true");
            
            // 记录最后更新时间
            long currentTime = System.currentTimeMillis();
            redisTemplate.opsForValue().set(lastUpdateKey, String.valueOf(currentTime));
            
            System.out.println("知识库初始化完成！数据已持久化到Redis。");
            
        } catch (Exception e) {
            System.err.println("知识库初始化过程中出现错误: " + e.getMessage());
            e.printStackTrace();
            // 即使出错也返回redisEmbeddingStore，避免应用启动失败
        }
        
        return redisEmbeddingStore;
    }

    // 构建向量数据库检索对象
    @Bean
    public ContentRetriever contentRetriever(EmbeddingStore store){
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(redisEmbeddingStore)
                .embeddingModel(embeddingModel)
                .minScore(0.3)  // 降低最小分数阈值，提高检索召回率
                .maxResults(5)  // 增加检索结果数量
                .build();
    }
    
    // 手动重新初始化知识库的方法（当PDF文件更新时使用）
    public void reinitializeKnowledgeBase() {
        try {
            System.out.println("手动重新初始化知识库...");
            
            // 清除Redis中的知识库标记
            String knowledgeBaseKey = "knowledge_base_initialized";
            redisTemplate.delete(knowledgeBaseKey);
            
            // 清除Redis中的所有向量数据（可选，根据需要决定是否清除）
            // redisTemplate.getConnectionFactory().getConnection().flushDb();
            
            // 重新加载文档
            List<Document> documents = ClassPathDocumentLoader.loadDocuments("content", new ApachePdfBoxDocumentParser());
            System.out.println("成功加载 " + documents.size() + " 个PDF文档");
            
            // 重新向量化
            DocumentSplitter ds = DocumentSplitters.recursive(1000, 200);
            EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                    .embeddingStore(redisEmbeddingStore)
                    .documentSplitter(ds)
                    .embeddingModel(embeddingModel)
                    .build();

            System.out.println("开始重新向量化文档...");
            ingestor.ingest(documents);
            
            // 重新标记知识库已初始化
            redisTemplate.opsForValue().set(knowledgeBaseKey, "true");
            System.out.println("知识库重新初始化完成！");
            
        } catch (Exception e) {
            System.err.println("重新初始化知识库时出现错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // 检查PDF文件是否有更新
    private boolean checkIfPdfFilesUpdated(String lastUpdateKey) {
        try {
            // 获取上次更新时间
            String lastUpdateStr = (String) redisTemplate.opsForValue().get(lastUpdateKey);
            long lastUpdateTime = lastUpdateStr != null ? Long.parseLong(lastUpdateStr) : 0;
            
            // 检查content目录下所有PDF文件的最后修改时间
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath:content/*.pdf");
            
            long maxFileTime = 0;
            for (Resource resource : resources) {
                if (resource.exists()) {
                    long fileTime = resource.lastModified();
                    maxFileTime = Math.max(maxFileTime, fileTime);
                }
            }
            
            // 如果文件时间大于上次更新时间，说明有更新
            boolean needUpdate = maxFileTime > lastUpdateTime;
            
            if (needUpdate) {
                // 更新最后修改时间
                redisTemplate.opsForValue().set(lastUpdateKey, String.valueOf(maxFileTime));
                System.out.println("检测到PDF文件更新，最后修改时间: " + new Date(maxFileTime));
            }
            
            return needUpdate;
            
        } catch (Exception e) {
            System.err.println("检查PDF文件更新时出错: " + e.getMessage());
            // 出错时默认需要更新
            return true;
        }
    }
}
