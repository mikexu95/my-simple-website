package com.example.xiaobaidemo.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class DeepSeekClient {
    @Value("${deepseek.api.url}")
    private String apiUrl;
    @Value("${deepseek.api.key}")
    private String apiKey;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 向DeepSeek AI发送一条消息并获取回复
     *
     * @param userMessage 用户输入的消息
     * @return AI返回的回复内容
     */
    public String chatWithAI(String userMessage) {
        // 使用 try-with-resources 自动关闭 HttpClient 和 Response
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            // 1. 创建POST请求
            HttpPost httpPost = new HttpPost(apiUrl + "/v1/chat/completions");

            // 2. 设置请求头 (认证和内容类型)
            httpPost.setHeader("Authorization", "Bearer " + apiKey);
            httpPost.setHeader("Content-Type", "application/json");

            // 3. 构建请求体 JSON
            //// 根据DeepSeek API文档要求构建请求参数
            //String requestJson = String.format("""
            //        {
            //            "model": "deepseek-chat",
            //            "messages": [
            //                {"role": "user", "content": "%s"}
            //            ],
            //            "stream": false
            //        }
            //        """, userMessage.replace("\"", "\\\"")); // 简单处理JSON中的引号

            // 3. 构建请求体 JSON - 使用Jackson安全地构建JSON对象
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", "deepseek-chat");
            requestBody.put("stream", false);

            ArrayNode messagesArray = objectMapper.createArrayNode();
            ObjectNode userMessageNode = objectMapper.createObjectNode();
            userMessageNode.put("role", "user");
            userMessageNode.put("content", userMessage);
            messagesArray.add(userMessageNode);

            requestBody.set("messages", messagesArray);

// 将JSON对象转换为字符串
            String requestJson = objectMapper.writeValueAsString(requestBody);

            // 【新增】打印调试信息
            System.out.println(">>> Sending request to: " + apiUrl + "/v1/chat/completions");
            System.out.println(">>> Authorization Header: " + "Bearer " + apiKey);
            System.out.println(">>> Request JSON: " + requestJson);

            // 4. 将JSON字符串设置为请求体
            httpPost.setEntity(new StringEntity(requestJson, "UTF-8"));

            // 5. 执行请求并获取响应
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                // 【新增】打印响应状态
                System.out.println("<<< Response Status: " + response.getStatusLine());
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    String responseString = EntityUtils.toString(entity, "UTF-8");
                    // 6. 解析响应JSON，提取AI回复内容
                    // 这里是一个简化的解析，你需要根据DeepSeek实际的返回JSON结构进行调整
                    return parseAIResponse(responseString);
                }
            }
        } catch (IOException e) {
            e.printStackTrace(); // 生产环境中应使用日志记录，而非打印堆栈
            return "抱歉，AI服务暂时不可用: " + e.getMessage();
        }
        return "抱歉，未能获取到AI的回复。";
    }

    /**
     * 解析DeepSeek API的返回JSON，提取出回复文本
     *
     * @param jsonResponse API返回的原始JSON字符串
     * @return 提取出的AI回复内容
     */
    private String parseAIResponse(String jsonResponse) {
        try {
            // 使用Jackson解析JSON
            JsonNode rootNode = objectMapper.readTree(jsonResponse);

            // 根据我们推断的结构，提取出AI的回复内容
            // 路径: choices -> 第一个元素 -> message -> content
            String aiContent = rootNode
                    .path("choices")
                    .path(0) // 获取choices数组的第一个元素
                    .path("message")
                    .path("content")
                    .asText(); // 获取content字段的文本值

            // 如果成功提取到内容，则返回；否则返回原始JSON用于调试
            if (aiContent != null && !aiContent.isEmpty()) {
                return aiContent;
            } else {
                return "未找到回复内容。原始响应: " + jsonResponse;
            }

        } catch (IOException e) {
            e.printStackTrace();
            return "解析JSON响应时出错: " + e.getMessage() + "。原始响应: " + jsonResponse;
        } catch (Exception e) {
            e.printStackTrace();
            return "解析响应时发生意外错误: " + e.getMessage();
        }
    }
}
