package cn.caijiajia.themis.consumer.tag;

import cn.caijiajia.accountingoperation.common.constants.TagBatchDetailStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagSourceEnum;
import cn.caijiajia.accountingoperation.common.msg.TagQueryResultMsg;
import cn.caijiajia.accountingoperation.common.resp.tag.TagQueryResultResponse;
import cn.caijiajia.themis.application.service.tag.TagService;
import cn.caijiajia.themis.application.utils.JsonUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.Charset;
import java.util.List;

/**
 * 打标结果消息
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class TagResultConsumer implements MessageListener {
    @Resource
    private TagService tagService;

    @Override
    public void onMessage(Message message) {
        // 消息体
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("tag result msg,message:{}", messageBody);
        try {
            // 解析消息体
            TagQueryResultMsg tagQueryResultMsg = JsonUtil.readValue(messageBody, new TypeReference<TagQueryResultMsg>() {
            });
            // 判断消息体是否为空
            if (tagQueryResultMsg == null) {
                // 打印日志
                log.error("tag result error,message:{}", messageBody);
                return;
            }
            // 打标来源
            TagSourceEnum tagSourceEnum = tagQueryResultMsg.getTagSourceEnum();
            // 判断是否是themis打标请求
            if (!TagSourceEnum.THEMIS.equals(tagSourceEnum)) {
                // 打印日志
                log.info("not themis tag request,tagQueryResultMsg:{}", tagQueryResultMsg);
                return;
            }
            // 是否存在打标明细
            List<TagQueryResultMsg.TagDetail> tagDetailList = tagQueryResultMsg.getTagDetails();
            if (CollectionUtils.isEmpty(tagDetailList)) {
                // 打印日志
                log.error("themis tag request error,tagQueryResultMsg:{}", tagQueryResultMsg);
                return;
            }
            // 是否当前请求下，所有的案件打标请求均处理完毕
            boolean isTagDetailsNotDone = tagDetailList.stream().anyMatch(tagDetail -> TagBatchDetailStatusEnum.INIT.equals(tagDetail.getStatusEnum()));
            if (isTagDetailsNotDone) {
                // 打印日志
                log.info("current request tag not finish,tagQueryResultMsg:{}", tagQueryResultMsg);
                return;
            }
            // 请求流水号
            String requestSerial = tagQueryResultMsg.getRequestSerial();
            // 对象转化
            String json = JsonUtil.writeValueAsString(tagQueryResultMsg.getTagDetails());
            // 对象转化
            List<TagQueryResultResponse.TagDetail> tagDetails = JsonUtil.readValue(json, new TypeReference<List<TagQueryResultResponse.TagDetail>>() {
            });
            // 处理业务
            tagService.tagResultMsg(requestSerial, messageBody, tagDetails);
        } catch (Exception e) {
            // 打印日志
            log.error("tag result error,message:{}", messageBody, e);
        }
    }

}
