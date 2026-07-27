package cn.caijiajia.collectioncore.domain.bo.aiaction;

import com.alibaba.fastjson.annotation.JSONField;
import com.alibaba.fastjson.parser.DefaultJSONParser;
import com.alibaba.fastjson.parser.JSONToken;
import com.alibaba.fastjson.parser.deserializer.ObjectDeserializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.lang.reflect.Type;

/**
 * AI决策外呼动作参数
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiCallActionParams {


    /**
     * 规则码
     */
    private String  ruleCode;


    /**
     * 外呼目标
     */
    private ActionTarget target;

    /**
     * 外呼策略
     */
    @JSONField(deserializeUsing = AiCallStrategyDeserializer.class)
    private AiCallStrategy strategy;

    /**
     * AI决策外呼策略
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AiCallStrategy {

        /**
         * 身份
         */
        private String identity;

        /**
         * 人设
         */
        private String persona;

        /**
         * 施压点
         */
        @JSONField(name = "pressure_points")
        private String pressurePoints;

        /**
         * 完整对话流程
         */
        @JSONField(name = "full_dialogue_flow")
        private String fullDialogueFlow;
    }

    /**
     * 兼容小脑 strategy 返回字符串或对象两种结构。
     */
    public static class AiCallStrategyDeserializer implements ObjectDeserializer {

        @Override
        @SuppressWarnings("unchecked")
        public <T> T deserialze(DefaultJSONParser parser, Type type, Object fieldName) {
            Object value = parser.parse();
            if (value == null) {
                return null;
            }
            if (value instanceof AiCallStrategy) {
                return (T) value;
            }
            if (value instanceof String) {
                AiCallStrategy strategy = new AiCallStrategy();
                strategy.setFullDialogueFlow((String) value);
                return (T) strategy;
            }
            return (T) com.alibaba.fastjson.JSON.parseObject(
                    com.alibaba.fastjson.JSON.toJSONString(value), AiCallStrategy.class);
        }

        @Override
        public int getFastMatchToken() {
            return JSONToken.LBRACE;
        }
    }
}
