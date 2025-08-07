package com.newgoai.llm.controller;

import com.newgoai.llm.util.Constants;
import okhttp3.*;
import okio.Buffer;
import okio.BufferedSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;


@Controller
@RequestMapping("/stream")
public class StreamController {

    @Autowired
    HttpServletResponse response;
    Logger logger = LoggerFactory.getLogger(StreamController.class);

    /**
     * 流式输出，需要根据业务逻辑，试情况验证用户权限
     * 试情况自行保存数据
     */
    @PostMapping(value = "/agent", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter agent(@RequestParam String chatId, @RequestParam String content) {

        response.setHeader("Cache-Control", "no-cache");
        response.setHeader("X-Accel-Buffering", "no");

        SseEmitter emitter = new SseEmitter(0L);
        // 创建 OkHttpClient
        OkHttpClient client = new OkHttpClient.Builder().connectTimeout(10, TimeUnit.SECONDS).writeTimeout(50, TimeUnit.SECONDS).readTimeout(10, TimeUnit.MINUTES).build();

        // 构建请求体（表单格式）
        RequestBody requestBody = new FormBody.Builder()
                .add("chatId", chatId)  // 添加 id 参数
                .add("content", content)  // 添加 params 参数
                .build();

        // 创建 Request
        Request request = new Request.Builder()
                .url(Constants.BASE_URL + "/stream/agent")  // 替换为你的 SSE 接口地址
                .post(requestBody)  // 使用 POST 方法
                .addHeader("token", Constants.LLM_SK)
                .build();

        // 发起请求并处理 SSE 流
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                logger.error("SSE request failed: " + e.getMessage(), e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    logger.error("SSE request failed: " + response.code() + " " + response.message());
                    return;
                }

                // 读取 SSE 流
                try (ResponseBody responseBody = response.body()) {
                    if (responseBody != null) {
                        BufferedSource source = responseBody.source();
                        Buffer buffer = new Buffer();
                        while (source.read(buffer, 8192) != -1) {
                            String chunk = buffer.readUtf8();
                            if (StringUtils.hasText(chunk)) {
                                emitter.send(SseEmitter.event().data(chunk.replace("data:", "")));
                            }
                            buffer.clear();
                        }
                    }
                }
                emitter.complete();
            }
        });

        return emitter;
    }

}
