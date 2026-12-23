package com.xhzb.nursing.controller;

import cn.hutool.core.util.StrUtil;
import com.xhzb.common.core.domain.AjaxResult;
import com.xhzb.common.exception.base.BaseException;
import com.xhzb.common.utils.SecurityUtils;
import com.xhzb.nursing.domain.vo.RagSourceVo;
import com.xhzb.nursing.service.ChatHistoryService;
import com.xhzb.nursing.service.IRagRetrievalService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 对话控制器
 *
 * @Author mr.wu
 * @Date 2026-8-13 16:39
 */
@RestController
@RequestMapping("/ai")
public class ChatController {

    /**
     * 通用对话客户端：带 ChatMemory、知识库检索、护理项目工具
     * 容器中存在 chatClient 与 chatClientDeepseekHealth 两个同类型 Bean，
     * 必须用 @Qualifier 明确指定，否则按类型注入会报 "expected single matching bean but found 2"
     */
    @Autowired
    @Qualifier("chatClient")
    private ChatClient chatClient;

    @Autowired
    private ChatHistoryService chatHistoryService;

    @Autowired
    private IRagRetrievalService ragRetrievalService;

    /**
     * 对话接口 - 非流式输出（与流式接口路径区分，避免 Spring MVC 映射冲突）
     * @param prompt
     * @return
     */
    @RequestMapping("/chat/sync")
    public String chat(String prompt) {
        return chatClient.prompt()
                .user(prompt)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, "sync-" + SecurityUtils.getUserId()))
                .call()  // 阻塞效果
                .content();
    }

    /**
     * 对话接口 - 流式输出
     * @param prompt
     * @return
     */
    @RequestMapping(value = "/chat", produces = "text/html;charset=utf-8")
    public Flux<String> chat(String prompt,String chatId) {

        if(StrUtil.isBlank(chatId) || "null".equals(chatId.trim())) {
            throw new BaseException("请先新建会话");
        }

        chatHistoryService.saveHistory(SecurityUtils.getUserId().toString(), chatId);

        return chatClient.prompt()
                .user(prompt)
                .advisors(x-> x.param(ChatMemory.CONVERSATION_ID,chatId)) //每次对话时传递唯一对话ID
                .stream()// 持续输出效果
                .content();
    }

    /**
     * 检索接口（引用溯源 / 调试用）
     * <p>
     * 返回混合检索命中的片段及得分明细，前端可在回答结束后调用并展示参考资料。
     */
    @GetMapping("/retrieve")
    public AjaxResult retrieve(@RequestParam("query") String query) {
        if (StrUtil.isBlank(query)) {
            throw new BaseException("查询内容不能为空");
        }
        List<Document> documents = ragRetrievalService.search(query);
        return AjaxResult.success(RagSourceVo.fromDocuments(documents));
    }
}