package com.newgoai.llm.controller;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.newgoai.llm.dto.Result;

import com.newgoai.llm.util.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chat")
public class ChatInfoController {

    Logger logger = LoggerFactory.getLogger(ChatInfoController.class);

    /**
     * 创建会话，需要根据业务逻辑，试情况验证用户权限
     *
     * @return
     */
    @PostMapping("/create")
    public Result create() {
        String ret = HttpUtil.createPost(Constants.BASE_URL + "/chat/create").header("token", Constants.LLM_SK).execute().body();
        logger.info("create result = {}", ret);
        //todo 这里需要根据业务逻辑，试情况自行保存数据
        return Result.ok(JSONUtil.parseObj(ret).getJSONObject("data"));
    }

    /**
     * 获取会话列表，需要根据业务逻辑，试情况验证用户权限
     *
     * @return
     */
    @GetMapping("/getChatList")
    public Result getChatList(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum, @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        String ret = HttpUtil.createGet(Constants.BASE_URL + "/chat/getChatList?pageNum=" + pageNum + "&pageSize=" + pageSize).header("token", Constants.LLM_SK).execute().body();
        logger.info("getChatList result = {}", ret);
        //todo 这里需要根据业务逻辑，试情况自行保存数据
        return Result.ok(JSONUtil.parseObj(ret).getJSONObject("data"));
    }

    /**
     * 获取会话中的消息列表，需要根据业务逻辑，试情况验证用户权限
     *
     * @return
     */
    @GetMapping("/getChatMessageList")
    public Result getChatMessageList(@RequestParam("chatId") String chatId) {
        String ret = HttpUtil.createGet(Constants.BASE_URL + "/chat/getChatMessageList?chatId=" + chatId).header("token", Constants.LLM_SK).execute().body();
        logger.info("getChatMessageList result = {}", ret);
        //todo 这里需要根据业务逻辑，试情况自行保存数据
        return Result.ok(JSONUtil.parseObj(ret).getJSONArray("data"));
    }

}
