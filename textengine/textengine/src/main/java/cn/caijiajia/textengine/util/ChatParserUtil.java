package cn.caijiajia.textengine.util;

import cn.caijiajia.textengine.common.domain.StreamParseResult;
import cn.caijiajia.textengine.enums.OpenAiErrorEnum;
import cn.caijiajia.textengine.exp.OpenAiBizException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * OpenAI API Key 解析/校验工具类
 *
 * @author yaosongbing
 **/
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Slf4j
public class ChatParserUtil {


    private static final String CALL_USER_TYPE_SF = "SF";



    /**
     * 从 HTTP 请求头中解析 API Key（适配 OpenAI 官方请求头格式）
     * @param authorizationHeader 请求头中的 Authorization 字段值（如 "Bearer sk-xxxx"）
     * @return 解析后的 API Key
     * @throws IllegalArgumentException 解析失败时抛出异常
     */
    public static String parseApiKeyFromHeader(String authorizationHeader) {
        // 步骤1：校验请求头非空
        if (StringUtils.isBlank(authorizationHeader)) {
            throw new OpenAiBizException(OpenAiErrorEnum.INVALID_API_KEY,"Api-Key非法或未携带，未在请求头中检测到有效Api-Key");
        }

        // 步骤2：拆分 Bearer + API Key（按空格拆分，且必须是两部分）
        String[] parts = authorizationHeader.split(" ");
        if (parts.length != 2) {
            throw new OpenAiBizException(OpenAiErrorEnum.INVALID_API_KEY,"Api-Key非法或未携带，未在请求头中检测到有效Api-Key");
        }

        // 步骤3：提取并校验 API Key 本身
        return parts[1];
    }

    /**
     * 核心方法：分段解析内容（支持不完整内容）
     * 格式:#意图#情绪#话术#挂机标识
     *
     * @param content 待解析的内容（可以是单个分段/拼接后的分段）
     * @return ParseResult 解析结果（能解析的字段都会返回，未解析的为null）
     */
    public static StreamParseResult parseSegmentContent(String content) {
        StreamParseResult result = new StreamParseResult();

        // 空值校验
        if (StringUtils.isBlank(content)) {
            log.debug("待解析内容为空，返回空结果");
            return result;
        }

        // 按#拆分（兼容任意长度的分段）
        String[] parts = content.split("#");
        log.debug("解析内容：{}，拆分后长度：{}", content, parts.length);

        // 逐个字段解析（不强制长度，能解析多少算多少）
        // parts[0] 永远是空字符串（因为开头是#），从parts[1]开始解析
        // 1. 解析意图（parts[1]）
        if (parts.length >= 2) {
            String intent = parts[1].trim();
            if (StringUtils.isNotBlank(intent)) {
                result.setIntent(intent);
            }
        }

        // 2. 解析情绪（parts[2]）
        if (parts.length >= 3) {
            String emotion = parts[2].trim();
            if (StringUtils.isNotBlank(emotion)) {
                result.setEmotion(emotion);
            }
        }

        // 3. 解析话术（parts[3]）
        if (parts.length >= 4) {
            String talkContent = parts[3].trim();
            if (StringUtils.isNotBlank(talkContent)) {
                result.setTalkContent(talkContent);
            }
        }

        // 4. 解析挂机标识（parts[4]）
        if (parts.length >= 5) {
            String hangupFlag = parts[4].trim();
            if (StringUtils.isNotBlank(hangupFlag)) {
                result.setHangupFlag(hangupFlag);
            }
        }

        return result;
    }

    /**
     * 提取当前分段的话术增量（适配分段解析）
     *
     * @param currentChunk       当前流式分段内容
     * @param totalContent       累计拼接的所有内容
     * @param returnedTalkLength 已返回给前端的话术长度
     * @return 本次需要返回的话术增量
     */
    public static String extractTalkIncrement(String currentChunk, String totalContent, int returnedTalkLength) {
        // 先解析累计内容中的话术
        StreamParseResult totalResult = parseSegmentContent(totalContent);
        String fullTalk = totalResult.getTalkContent();

        if (StringUtils.isBlank(fullTalk)) {
            // 累计内容中无有效话术，直接返回当前分段（兜底）
            return currentChunk;
        }

        // 计算增量：当前完整话术 - 已返回的部分
        if (fullTalk.length() > returnedTalkLength) {
            String increment = fullTalk.substring(returnedTalkLength);
            log.debug("提取话术增量：{}（已返回长度：{}，总长度：{}）", increment, returnedTalkLength, fullTalk.length());
            return increment;
        }
        return StringUtils.EMPTY;
    }


    /**
     * 根据意图配置判断是否为三方
     *
     * @param modelIntent     模型意图，或者历史意图
     * @param sfConfigIntents 三方配置意图
     * @return 用户类型 三方
     */
    public  static  String getCallUserTypeByIntent(String modelIntent, List<String> sfConfigIntents) {
        if(StringUtils.isBlank(modelIntent)){
            return StringUtils.EMPTY;
        }

        boolean isSf = Optional.ofNullable(sfConfigIntents).orElse(Collections.emptyList())
                .stream().anyMatch(configIntent -> configIntent.equals(modelIntent));

        if (isSf) {
            return CALL_USER_TYPE_SF;
        }

        return StringUtils.EMPTY;

    }

    /**
     * 将 JSON 字符串中 string 值内的控制字符（0x00-0x1F 全范围）转义。
     * 当调用方传入的 JSON 字符串的 string 值中含有未转义的字面控制字符时，
     * FastJSON 解析会抛出 "unclosed string" 异常，通过此方法预处理后可正常解析。
     * @param json json
     * @return String
     */
    public static String escapeControlCharsInJsonStrings(String json) {
        if (StringUtils.isBlank(json)) {
            return null;
        }
        StringBuilder sb = new StringBuilder(json.length());
        boolean inString = false;
        boolean escaped = false;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escaped) {
                if (c < 0x20) {
                    // \<控制字符> 是非法的 JSON 转义序列（如 \<换行>）
                    // 删除已追加的 \，改为正确转义该控制字符
                    sb.deleteCharAt(sb.length() - 1);
                    escapeControlChar(sb, c);
                } else {
                    sb.append(c);
                }
                escaped = false;
            } else if (c == '\\') {
                sb.append(c);
                escaped = true;
            } else if (c == '"') {
                sb.append(c);
                inString = !inString;
            } else if (inString && c < 0x20) {
                // JSON 字符串值内的控制字符（0x00-0x1F），JSON 规范要求全部转义
                escapeControlChar(sb, c);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * escapeControlChar
     *
     * @param sb sb
     * @param c  c
     */
    private static void escapeControlChar(StringBuilder sb, char c) {
        switch (c) {
            case '\n':
                sb.append("\\n");
                break;
            case '\r':
                sb.append("\\r");
                break;
            case '\t':
                sb.append("\\t");
                break;
            case '\b':
                sb.append("\\b");
                break;
            case '\f':
                sb.append("\\f");
                break;
            default:
                sb.append(String.format("\\u%04X", (int) c));
                break;
        }
    }


}
