package cn.caijiajia.aibotengine.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 文本机器人暂停节点
 * @author wangdayong
 * @date 2025/05/08
 */
@Component("aiBotCallbackProcess")
@Slf4j
public class AiBotCallbackProcess extends BaseBizFlowProcess<Object> {

    private static final String INTERRUPT_ID = "interruptId";
    private static final String ENTER_ID = "enterId";
    @Override
    protected ProcessResult doProcess(ProcessContext<Object> processContext, Object o) {
        Map<String, Object> facts = processContext.getFacts();
        //新增两个重录标识位
        String interruptId =(String) facts.get(INTERRUPT_ID);
        String enterId = (String)facts.get(ENTER_ID);
        log.info("aiBotCallbackProcess执行,facts:{}", JSON.toJSONString(facts));
        //开始id为空或者两个id不相等 则为第一次执行节点则设置成Callback节点
        if (StringUtils.isBlank(interruptId) || !interruptId.equals(enterId)) {
            if (StringUtils.isBlank(interruptId)) {
                interruptId = UUID.randomUUID().toString();
                facts.put(INTERRUPT_ID, interruptId);
            }
            //两个标识位设置一样 用来重录的时候做比较
            enterId = interruptId;
            facts.put(ENTER_ID, enterId);
            log.info("aiBotCallbackProcess设置完第一次参数,facts:{}", JSON.toJSONString(facts));
            return createCallbackProcessResult("文本机器人回调节点");
        }
        //两个id相等的话 意味着执行重录逻辑 设置成成功节点 继续执行下面的流程
        //生成一个新的重录标识位 后续的aiBotCallbackProcess会继续执行同样的逻辑
        facts.put(INTERRUPT_ID, UUID.randomUUID().toString());
        log.info("aiBotCallbackProcess设置完第二次参数,facts:{}", JSON.toJSONString(facts));
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "aiBotCallbackProcess";
    }
}
