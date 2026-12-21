package com.zl.agent.controller;

import com.zl.agent.handler.AgentHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * Agent智能体
 * @Author: GuihaoLv
 */
@RestController
@RequestMapping("/web/agent")
public class AgentController {
    @Autowired
    private AgentHandler agentHandler;

      /**
      * SSE 流式调用Agent
      * @param message
      * @param chatId
      * @return
      */
     @GetMapping(value = "/chat/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
     public Flux<String> doChatWithLoveAppSSE(@RequestParam("message") String message, String chatId) {
         message="hello";
         return agentHandler.doChatByStream(message, chatId);
     }


}
