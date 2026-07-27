package cn.caijiajia.textengine.agent.cs.client.valid;

import cn.caijiajia.textengine.agent.cs.client.CsAgentChatClient;
import cn.caijiajia.textengine.agent.cs.client.valid.entity.PocData;
import cn.caijiajia.textengine.agent.cs.client.valid.entity.PocDataValid;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 文本机器人 POC 数据验证主类
 * <p>
 * 流程：查询原始对话 -> 按会话分组排序 -> 线程池并发处理（会话间并发，会话内串行） -> 写入验证结果表
 *
 * @author aibot
 * @since 2026-03-06
 */
public class PocRun {

    private static final Logger log = LoggerFactory.getLogger(PocRun.class);

    /**
     * qizhi_welcome 消息不调用接口，仅作为 system 上下文
     */
    private static final String WELCOME_QUESTION = "qizhi_welcome";

    /**
     * 会话超时自动结束的回复，遇到此回复则跳过，不存储不调用
     */
    private static final String SESSION_TIMEOUT_ANSWER = "很抱歉，由于长时间未能收到您的回复，本次会话将自动结束，给您造成不便还请谅解，谢谢！";

    /**
     * 并发线程数
     */
    private static final int THREAD_POOL_SIZE = 10;

    // ======================== 数据库配置 ========================

    private static final String DB_URL = "jdbc:mysql://cjjcrm.db.ali-bj-sit01.shuheo.net:3306/customersystem" +
            "?useUnicode=true&characterEncoding=UTF-8&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String DB_USER = "customersystem";
    private static final String DB_PASSWORD = "AeCiek5A";

    // ======================== SQL ========================

    private static final String QUERY_SQL =
            "SELECT t.*\n" +
                    "FROM customersystem.text_robot_poc_data t\n" +
                    "         INNER JOIN (SELECT sessionid\n" +
                    "                     FROM (\n" +
                    "                              -- 优先级1：多轮 + 有工具调用\n" +
                    "                              SELECT sessionid, 1 AS priority\n" +
                    "                              FROM customersystem.text_robot_poc_data\n" +
                    "                              GROUP BY sessionid\n" +
                    "                              HAVING COUNT(*) >= 2\n" +
                    "                                 AND SUM(CASE WHEN LENGTH(api_calls) > 2 THEN 1 ELSE 0 END) > 0\n" +
                    "\n" +
                    "                              UNION ALL\n" +
                    "\n" +
                    "                              -- 优先级2：单轮 + 有工具调用\n" +
                    "                              SELECT sessionid, 2 AS priority\n" +
                    "                              FROM customersystem.text_robot_poc_data\n" +
                    "                              GROUP BY sessionid\n" +
                    "                              HAVING COUNT(*) = 1\n" +
                    "                                 AND SUM(CASE WHEN LENGTH(api_calls) > 2 THEN 1 ELSE 0 END) > 0\n" +
                    "\n" +
                    "                              UNION ALL\n" +
                    "\n" +
                    "                              -- 优先级3：多轮 + 无工具调用\n" +
                    "                              SELECT sessionid, 3 AS priority\n" +
                    "                              FROM customersystem.text_robot_poc_data\n" +
                    "                              GROUP BY sessionid\n" +
                    "                              HAVING COUNT(*) >= 2\n" +
                    "                                 AND SUM(CASE WHEN LENGTH(api_calls) > 2 THEN 1 ELSE 0 END) = 0\n" +
                    "\n" +
                    "                              UNION ALL\n" +
                    "\n" +
                    "                              -- 优先级4：单轮 + 无工具调用\n" +
                    "                              SELECT sessionid, 4 AS priority\n" +
                    "                              FROM customersystem.text_robot_poc_data\n" +
                    "                              GROUP BY sessionid\n" +
                    "                              HAVING COUNT(*) = 1\n" +
                    "                                 AND SUM(CASE WHEN LENGTH(api_calls) > 2 THEN 1 ELSE 0 END) = 0) combined\n" +
                    "                     GROUP BY sessionid\n" +
                    "                     ORDER BY MIN(priority), sessionid\n" +
                    "                     LIMIT 100) selected ON t.sessionid = selected.sessionid\n" +
                    "ORDER BY t.fakeuid DESC, t.type DESC, t.messageid ASC";

    private static final String INSERT_SQL =
            "INSERT INTO customersystem.text_robot_poc_data_valid " +
                    "(type, uid, fakeuid, sessionid, messageid, context, question, answer, batch_no) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    // ======================== 线程安全计数器 ========================

    private final AtomicInteger totalCount = new AtomicInteger();
    private final AtomicInteger successCount = new AtomicInteger();
    private final AtomicInteger failCount = new AtomicInteger();

    // ======================== 入口 ========================

    public static void main(String[] args) {
        new PocRun().execute();
    }

    /**
     * 执行验证主流程
     */
    private void execute() {
        String batchNo = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmm"));
        log.info("========== 开始执行 POC 数据验证（线程池大小={}，批次号={}） ==========", THREAD_POOL_SIZE, batchNo);

        // 1. 查询并分组（使用独立连接，查询完即关闭）
        Map<String, List<PocData>> sessionGroups;
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            log.info("数据库连接成功");
            sessionGroups = queryAndGroupBySession(conn);
        } catch (SQLException e) {
            log.error("查询数据失败", e);
            return;
        }

        log.info("共查询到 {} 个会话", sessionGroups.size());
        if (sessionGroups.isEmpty()) {
            log.info("无数据需要处理");
            return;
        }

        // 2. 线程池并发处理（会话间并发，会话内串行）
        CsAgentChatClient aiClient = new CsAgentChatClient();
        processAllSessionsConcurrently(aiClient, sessionGroups, batchNo);

        log.info("========== POC 数据验证完成 ==========");
        log.info("批次号: {}, 总计: {}, 成功: {}, 失败: {}", batchNo, totalCount.get(), successCount.get(), failCount.get());
    }

    // ======================== 步骤1：查询 & 分组 ========================

    /**
     * 查询原始数据，按 sessionid 分组，组内按 type 降序、messageid 升序排列
     */
    private Map<String, List<PocData>> queryAndGroupBySession(Connection conn) throws SQLException {
        Map<String, List<PocData>> sessionGroups = new LinkedHashMap<>();

        try (PreparedStatement stmt = conn.prepareStatement(QUERY_SQL);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                PocData data = mapResultSet(rs);
                sessionGroups.computeIfAbsent(data.getSessionid(), k -> new ArrayList<>()).add(data);
            }
        }

        // 组内排序：type 降序、messageid 升序
        for (List<PocData> records : sessionGroups.values()) {
            records.sort(Comparator
                    .comparing(PocData::getType, Comparator.nullsLast(Comparator.reverseOrder()))
                    .thenComparing(PocData::getMessageid, Comparator.nullsLast(Comparator.naturalOrder())));
        }

        return sessionGroups;
    }

    // ======================== 步骤2：并发处理所有会话 ========================

    /**
     * 线程池并发处理所有会话，每个会话一个任务，会话内消息串行调用
     */
    private void processAllSessionsConcurrently(CsAgentChatClient aiClient,
                                                Map<String, List<PocData>> sessionGroups,
                                                String batchNo) {
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
        int totalSessions = sessionGroups.size();
        AtomicInteger sessionIndex = new AtomicInteger();
        CountDownLatch latch = new CountDownLatch(totalSessions);

        for (Map.Entry<String, List<PocData>> entry : sessionGroups.entrySet()) {
            String sid = entry.getKey();
            List<PocData> records = entry.getValue();

            executor.submit(() -> {
                int idx = sessionIndex.incrementAndGet();
                String newSessionId = "session-" + UUID.randomUUID().toString().substring(0, 8);
                log.info("处理会话 [{}/{}] sessionid={}, newSessionId={}, 消息数={}",
                        idx, totalSessions, sid, newSessionId, records.size());

                // 每个线程独立获取数据库连接
                try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                     PreparedStatement insertStmt = conn.prepareStatement(INSERT_SQL)) {

                    processOneSession(aiClient, insertStmt, records, newSessionId, batchNo);

                } catch (SQLException e) {
                    log.error("会话处理失败（数据库异常）, sessionid={}", sid, e);
                } finally {
                    latch.countDown();
                    log.info("会话完成 [{}/{}] sessionid={}", idx, totalSessions, sid);
                }
            });
        }

        // 等待所有会话处理完成
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("等待线程池完成被中断", e);
        } finally {
            executor.shutdown();
        }
    }

    // ======================== 步骤3：处理单个会话 ========================

    /**
     * 处理单个会话内的所有消息，维护对话上下文
     * <p>
     * 上下文结构：system(欢迎语) -> user(问) -> assistant(答) -> user(问) -> ...
     */
    private void processOneSession(CsAgentChatClient aiClient, PreparedStatement insertStmt,
                                   List<PocData> records, String newSessionId, String batchNo) {
        for (PocData data : records) {
            int current = totalCount.incrementAndGet();

            try {
                // qizhi_welcome: 欢迎语直接跳过，不落表不调AI
                if (WELCOME_QUESTION.equals(data.getQuestion())) {
                    log.info("[{}/跳过] id={}, question=qizhi_welcome, 欢迎语跳过",
                            current, data.getId());
                    continue;
                }

                log.info("[{}/进行中] id={}, fakeuid={}, question={}",
                        current, data.getId(), data.getFakeuid(), truncate(data.getQuestion(), 50));

                // 发送当前用户消息
                JSONArray messages = new JSONArray();
                JSONObject userMsg = new JSONObject();
                userMsg.put("role", "user");
                userMsg.put("content", data.getQuestion());
                messages.add(userMsg);

                String newAnswer = aiClient.sendMessage(data.getFakeuid(), newSessionId, messages);

                // 会话超时自动结束的回复，跳过不存储不调用
                if (SESSION_TIMEOUT_ANSWER.equals(newAnswer)) {
                    log.info("[{}/跳过] id={}, fakeuid={}, 收到会话超时结束回复，跳过",
                            current, data.getId(), data.getFakeuid());
                    continue;
                }

                // 写入验证结果表
                executeInsert(insertStmt, buildValid(data, newAnswer, batchNo));

                successCount.incrementAndGet();
                log.info("[{}/成功] id={}, newAnswer={}", current, data.getId(), truncate(newAnswer, 100));

            } catch (Exception e) {
                failCount.incrementAndGet();
                log.error("[{}/失败] id={}, fakeuid={}", current, data.getId(), data.getFakeuid(), e);
            }
        }
    }

    // ======================== 辅助方法 ========================

    /**
     * ResultSet -> PocData
     */
    private static PocData mapResultSet(ResultSet rs) throws SQLException {
        return PocData.builder()
                .id(rs.getLong("id"))
                .type(rs.getString("type"))
                .uid(rs.getString("uid"))
                .fakeuid(rs.getString("fakeuid"))
                .sessionid(rs.getString("sessionid"))
                .messageid(rs.getString("messageid"))
                .context(rs.getString("context"))
                .question(rs.getString("question"))
                .answer(rs.getString("answer"))
                .apiCalls(rs.getString("api_calls"))
                .build();
    }

    /**
     * PocData + 新回答 -> PocDataValid
     */
    private static PocDataValid buildValid(PocData data, String newAnswer, String batchNo) {
        return PocDataValid.builder()
                .type(data.getType())
                .uid(data.getUid())
                .fakeuid(data.getFakeuid())
                .sessionid(data.getSessionid())
                .messageid(data.getMessageid())
                .context(data.getContext())
                .question(data.getQuestion())
                .answer(newAnswer)
                .apiCalls(data.getApiCalls())
                .batchNo(batchNo)
                .build();
    }

    /**
     * 执行插入
     */
    private static void executeInsert(PreparedStatement stmt, PocDataValid valid) throws SQLException {
        stmt.setString(1, valid.getType());
        stmt.setString(2, valid.getUid());
        stmt.setString(3, valid.getFakeuid());
        stmt.setString(4, valid.getSessionid());
        stmt.setString(5, valid.getMessageid());
        stmt.setString(6, valid.getContext());
        stmt.setString(7, valid.getQuestion());
        stmt.setString(8, valid.getAnswer());
        stmt.setString(9, valid.getBatchNo());
        stmt.executeUpdate();
    }

    /**
     * 截断字符串用于日志输出
     */
    private static String truncate(String text, int maxLen) {
        if (text == null) {
            return "null";
        }
        return text.length() > maxLen ? text.substring(0, maxLen) + "..." : text;
    }
}
