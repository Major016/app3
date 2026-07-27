package cn.caijiajia.textengine.agent.cs.client;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

/**
 * 客服Agent多轮对话客户端
 *
 * <p>模拟用户通过控制台输入进行多轮对话，调用 OpenAI 兼容接口</p>
 *
 * @author claude
 * @since 2026-03-06
 */
@Slf4j
public class CsAgentChatClient {

    private static final String BASE_URL = "http://localhost:8080/textengine/openai/v1/chat/completions";
    private static final String ROUTE_CODE = "SH_CHAT_BOT_FLOW";
    private static final String AUTHORIZATION = "Bearer a39edb96-411b-f85c-6a60-67f827d5c7c9";
    private static final String MODEL = "cs-agent-robot";

    private final RestTemplate restTemplate;
    private final String sessionId;
    private final String userId;
    private final List<JSONObject> messageHistory;

    public CsAgentChatClient() {
        this.restTemplate = new RestTemplate();

        this.sessionId = "session-" + UUID.randomUUID().toString().substring(0, 8);
        this.userId = "2b4b1087-4077-4fa8-80be-8f4eb6c7d9ae-CS20260304215032024225049101";
        this.messageHistory = new ArrayList<>();

        log.info("初始化客服Agent客户端: sessionId={}, userId={}", sessionId, userId);
    }

    /**
     * 启动多轮对话
     */
    public void start() {
        System.out.println("=".repeat(80));
        System.out.println("欢迎使用客服Agent多轮对话客户端");
        System.out.println("输入 'exit' 或 'quit' 退出对话");
        System.out.println("输入 'clear' 清空对话历史");
        System.out.println("输入 'history' 查看对话历史");
        System.out.println("=".repeat(80));
        System.out.println();

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("用户: ");
            String userInput = scanner.nextLine().trim();

            // 处理特殊命令
            if (userInput.equalsIgnoreCase("exit") || userInput.equalsIgnoreCase("quit")) {
                System.out.println("感谢使用,再见!");
                break;
            }
            if (userInput.equalsIgnoreCase("clear")) {
                messageHistory.clear();
                System.out.println("对话历史已清空");
                System.out.println();
                continue;
            }
            if (userInput.equalsIgnoreCase("history")) {
                printHistory();
                System.out.println();
                continue;
            }
            if (userInput.isEmpty()) {
                continue;
            }

            // 发送消息并获取响应
            try {
                String response = sendMessage(userInput);
                System.out.println("AI: " + response);
                System.out.println();
            } catch (Exception e) {
                System.err.println("错误: " + e.getMessage());
                log.error("发送消息失败", e);
                e.printStackTrace();
                System.out.println();
            }
        }

        scanner.close();
    }

    /**
     * 发送消息到服务端
     *
     * @param userMessage 用户消息
     * @return AI响应
     */
    private String sendMessage(String userMessage) {
        // 构建请求体
        JSONObject userMsg = new JSONObject();
        userMsg.put("role", "user");
        userMsg.put("content", userMessage);
        messageHistory.add(userMsg);

        JSONArray messages = new JSONArray();
        messages.add(messageHistory.get(messageHistory.size() - 1));

        JSONObject requestBody = buildRequestBody(userId, sessionId, messages);

        String aiResponse = executeRequest(requestBody);

        JSONObject aiMsg = new JSONObject();
        aiMsg.put("role", "assistant");
        aiMsg.put("content", aiResponse);
        messageHistory.add(aiMsg);

        return aiResponse;
    }

    /**
     * 发送消息到服务端
     *
     * @param userId   用户ID，用于 extend_data 中的 uid
     * @param sessionId 会话ID，同一会话内保持一致
     * @param messages  完整的对话上下文（含历史问答 + 当前 question），最后一条必须是 user
     * @return AI 回答内容
     */
    public String sendMessage(String userId, String sessionId, JSONArray messages) {
        try {
            JSONObject requestBody = buildRequestBody(userId, sessionId, messages);
            return executeRequest(requestBody);
        } catch (Exception e) {
            log.error("AI 接口调用失败, userId={}", userId, e);
            return "ERROR: " + e.getMessage();
        }
    }

    /**
     * 构建请求体
     *
     * @param uid       uid
     * @param sessionId sessionId
     * @param messages  messages
     * @return 请求体JSON
     */
    private JSONObject buildRequestBody(String uid, String sessionId, JSONArray messages) {
        String messageId = "message-" + UUID.randomUUID().toString().substring(0, 8);

        JSONObject userData = new JSONObject();
        userData.put("uid", uid);

        JSONObject extendData = new JSONObject();
        extendData.put("instanceId", sessionId);
        extendData.put("sentenceId", messageId);
        extendData.put("userData", userData);

        JSONObject body = new JSONObject();
        body.put("model", MODEL);
        body.put("stream", false);
        body.put("messages", messages);
        body.put("extendData", extendData);

        return body;
    }

    /**
     * 执行 HTTP 请求并解析响应
     */
    private String executeRequest(JSONObject requestBody) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", AUTHORIZATION);

        String url = BASE_URL + "?r_c=" + ROUTE_CODE;
        HttpEntity<String> request = new HttpEntity<>(requestBody.toJSONString(), headers);

        long startTime = System.currentTimeMillis();
        ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
        long duration = System.currentTimeMillis() - startTime;

        log.info("收到响应 (耗时: {}ms): {}", duration, response.getBody());
        return parseResponse(response.getBody());
    }

    /**
     * 解析响应
     *
     * @param responseBody 响应体
     * @return AI回复内容
     */
    private String parseResponse(String responseBody) {
        try {
            JSONObject json = JSON.parseObject(responseBody);
            JSONArray choices = json.getJSONArray("choices");
            if (choices != null && !choices.isEmpty()) {
                JSONObject firstChoice = choices.getJSONObject(0);
                JSONObject message = firstChoice.getJSONObject("message");
                if (message != null) {
                    return message.getString("content");
                }
            }
            return "无法解析响应";
        } catch (Exception e) {
            log.error("解析响应失败", e);
            return "响应解析错误: " + e.getMessage();
        }
    }

    /**
     * 打印对话历史
     */
    private void printHistory() {
        System.out.println("-".repeat(80));
        System.out.println("对话历史 (共 " + messageHistory.size() + " 条消息):");
        System.out.println("-".repeat(80));

        for (int i = 0; i < messageHistory.size(); i++) {
            JSONObject msg = messageHistory.get(i);
            String role = msg.getString("role");
            String content = msg.getString("content");

            String prefix = role.equals("user") ? "用户" : "AI";
            System.out.printf("[%d] %s: %s%n", i + 1, prefix, content);
        }

        System.out.println("-".repeat(80));
    }

    /**
     * 主方法
     */
    public static void main(String[] args) {
        CsAgentChatClient client = new CsAgentChatClient();
        client.start();
    }
}
