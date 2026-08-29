package org.example.consultantcancer.controller;

import org.example.consultantcancer.config.CommonConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class KnowledgeBaseController {

    @Autowired
    private CommonConfig commonConfig;

    /**
     * 重新初始化知识库
     * 当您更新了PDF文件后，可以调用此接口重新向量化
     */
    @PostMapping("/reinit-knowledge-base")
    public String reinitializeKnowledgeBase() {
        try {
            commonConfig.reinitializeKnowledgeBase();
            return "知识库重新初始化成功！";
        } catch (Exception e) {
            return "知识库重新初始化失败: " + e.getMessage();
        }
    }

    /**
     * 检查知识库状态
     */
    @GetMapping("/knowledge-base-status")
    public String getKnowledgeBaseStatus() {
        return "知识库管理接口已就绪。使用 POST /admin/reinit-knowledge-base 重新初始化知识库。";
    }
}

