package cn.caijiajia.aibotengine.service.sdkaction;


import cn.caijiajia.aibotengine.constant.enums.InteractiveModulesEnum;
import cn.caijiajia.aibotengine.pojo.dto.CoreSlotModelDto;
import cn.caijiajia.aibotengine.pojo.po.KfAiRobotInteractiveModuleDetail;
import cn.caijiajia.aibotengine.pojo.bo.CollectWordBO;
import cn.caijiajia.aibotengine.req.CollectWordSdkReq;
import cn.caijiajia.aibotengine.resp.CollectWordSdkResp;
import cn.caijiajia.aibotengine.service.KfAiRobotService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 收集词槽sdk动作
 * @author liuxiang
 * @description 收集词槽sdk动作
 * @date 2025/4/16
 */
@Component
@Slf4j
public class CollectWordSdkAction {
    @Resource
    private KfAiRobotService kfAiRobotService;

    /**
     * 执行
     *
     * @param req 需求
     * @return {@link CollectWordSdkResp }
     */
    public CollectWordSdkResp excute(CollectWordSdkReq req) {
        log.info("执行收集词槽sdk动作请求参数,{}", JSON.toJSONString(req));
        //2、查询模块对应的上线子版本,获取api配置信息调用API
        KfAiRobotInteractiveModuleDetail moduleDetail = kfAiRobotService.getOnlineVersion(req.getModuleId());
        log.info("收集词槽,查询模块对应的上线子版本：{}", JSON.toJSONString(moduleDetail));
        if (moduleDetail == null || StringUtils.isEmpty(moduleDetail.getDetail())) {
            log.warn("收集词槽,模块对应的上线子版本为空配置信息有误");
            return null;
        }
        //模块详细配置信息
        CollectWordBO collectWordBO = JSON.parseObject(moduleDetail.getDetail(), CollectWordBO.class);
        log.info("收集词槽,模块对应的上线子版本解析为：{}", JSON.toJSONString(collectWordBO));
        try {
            //查询词槽对应的话术
            String wordSlotsSpeech = queryWordSlotsSpeech(collectWordBO.getCollectedWordSlots());
            log.info("收集词槽,查询话术：{}", wordSlotsSpeech);
            collectWordBO.setWordSlotsSpeech(wordSlotsSpeech);
        } catch (Exception e) {
            log.warn("收集词槽查询话术异常", e);
        }
        if (StringUtils.isBlank(collectWordBO.getWordSlotsSpeech())) {
            collectWordBO.setWordSlotsSpeech(collectWordBO.getCollectedWordSlots());
        }
        CollectWordSdkResp result = CollectWordSdkResp.builder()
                .type(InteractiveModulesEnum.COLLECT_WORD_SLOTS.name())
                .collectWordBO(collectWordBO)
                .build();
        log.info("CollectWordSdkAction，req:{},response：{}", JSON.toJSONString(req), JSON.toJSONString(result));
        return result;
    }

    /**
     * 查询词槽话术
     * @param collectedWordSlots 收集单词槽
     * @return 字符串
     */
    public String queryWordSlotsSpeech(String collectedWordSlots) {
        CoreSlotModelDto slot = kfAiRobotService.getCoreSlotByName(collectedWordSlots);
        return slot == null ? null : slot.getInquire();
    }
}
