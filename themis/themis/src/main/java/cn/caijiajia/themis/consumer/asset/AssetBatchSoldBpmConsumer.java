package cn.caijiajia.themis.consumer.asset;

import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.themis.application.manager.asset.AssetBatchManager;
import cn.caijiajia.themis.application.service.tag.TagService;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.domain.bpm.BpmCallBackBO;
import cn.caijiajia.themis.domain.enums.ApplyStatus;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetBatchInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetBatchInfo;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.Charset;
import java.util.Map;

/**
 * 资处批次出让Bpm审批回调
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class AssetBatchSoldBpmConsumer implements MessageListener {
    @Resource
    private AssetBatchInfoDAO assetBatchInfoDAO;
    @Resource
    private TagService tagService;
    @Resource
    private AssetBatchManager assetBatchManager;

    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("batch sold bpm callback message:{}", messageBody);
        // 解析消息
        BpmCallBackBO bpmCallBackBO = JsonUtil.readValue(messageBody, BpmCallBackBO.class);
        if (bpmCallBackBO == null) {
            log.error("read json error:{}", messageBody);
            return;
        }
        String dataMapStr = bpmCallBackBO.getDataMap();
        // 解析JsonString
        Map<String, String> dataParseMap = JsonUtil.readValue(dataMapStr, new TypeReference<Map<String, String>>() {
        });
        if (dataParseMap == null) {
            log.error("read dataMap json String error:{}", messageBody);
            return;
        }
        bpmCallBackBO.setDataParseMap(dataParseMap);
        // 状态
        String status = bpmCallBackBO.getStatus();
        ApplyStatus applyStatus = ApplyStatus.getByBpmStatus(status);
        if (applyStatus == null) {
            log.error("status unKnow,bpmCallBackBO:{}", bpmCallBackBO);
            return;
        }
        // bpmNo
        String bpmNo = bpmCallBackBO.getOrderNo();
        if (StringUtils.isBlank(bpmNo)) {
            log.error("bpmNo is null,bpmCallBackBO:{}", bpmCallBackBO);
            return;
        }
        try {
            // 批次
            AssetBatchInfo assetBatchInfo = assetBatchInfoDAO.selectByBpmNo(bpmNo);
            if (assetBatchInfo == null) {
                log.error("bpmNo unKnow,bpmCallBackBO:{}", bpmCallBackBO);
                return;
            }
            String batchNo = assetBatchInfo.getBatchNo();
            // 审批结果
            switch (applyStatus) {
                case PASS:
                    // 批次、案件更新
                    boolean isSuc = assetBatchManager.batchSoldAfterApplyPass(assetBatchInfo, bpmCallBackBO);
                    if (isSuc) {
                        // 批次下案件打标
                        // 申请人
                        String applyUser = dataParseMap.get("applyUser");
                        // 审批通过后：异步打标【出让】
                        tagService.tagAssetBatch(batchNo, TagTypeEnum.SOLD.name(), applyUser);
                        break;
                    }
                    log.error("batch sold pass error,bpmCallBackBO:{}", bpmCallBackBO);
                    break;
                case REJECT:
                    // 获取数据
                    // 申请人
                    String applyUser = dataParseMap.get("applyUser");
                    // 批次、案件更新
                    assetBatchManager.batchSoldAfterApplyReject(batchNo, applyUser);
                    break;
                default:
                    log.error("bpm status unknown,bpmCallBackBO:{}", bpmCallBackBO);
                    break;
            }
        } catch (Exception e) {
            log.error("error,bpmCallBackBO:{}", bpmCallBackBO, e);
        }
    }

}
