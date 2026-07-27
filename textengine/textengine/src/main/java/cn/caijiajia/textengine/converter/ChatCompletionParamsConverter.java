package cn.caijiajia.textengine.converter;

import cn.caijiajia.textengine.common.domain.ExtendDataInfo;
import cn.caijiajia.textengine.common.req.api.ChatCompletionReq;
import cn.caijiajia.textengine.util.ChatParserUtil;
import cn.caijiajia.textengine.util.ExpUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 扩展参数解析 JSONObject -> ExtendDataInfo
 *
 * @author yaosongbing
 **/
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ChatCompletionParamsConverter {


    /**
     * 扩展参数解析策略
     *
     * @param request      request
     * @param accessorCode 接入方code
     * @return ExtendDataInfo标准的扩展参数
     */
    public static ExtendDataInfo convert(ChatCompletionReq request, String accessorCode) {
        JSONObject extendData = request.getExtendData();
        return switch (accessorCode) {
            case "ALI_ICE" -> ChatCompletionParamsConverter.convertAliParams(extendData);
            case "SH_CHAT_BOT_FLOW" -> ChatCompletionParamsConverter.convertAliParams(extendData);
            default ->
                    throw ExpUtil.of(500, String.format("接入方:[%s]不支持解析扩展参数", accessorCode), HttpStatus.BAD_REQUEST.value()).unchecked();
        };

    }


    /**
     * 解析智能语音LLM扩展参数-阿里
     *
     * @param extendData extendData
     * @return ExtendDataInfo标准的扩展参数
     */
    private static ExtendDataInfo convertAliParams(JSONObject extendData) {
        return ExtendDataInfo.builder()
                .sessionId(extendData.getString("instanceId"))
                .messageId(extendData.getString("sentenceId"))
                .userData(JSONObject.parseObject(ChatParserUtil.escapeControlCharsInJsonStrings(extendData.getString("userData"))))
                .build();
    }



}
