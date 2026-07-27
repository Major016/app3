package cn.caijiajia.collectioncore.service.systemparam;

import cn.caijiajia.collectioncore.domain.bo.HistoryCommunication;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.robotdispatcher.common.req.SummaryReq;
import cn.caijiajia.robotdispatcher.common.resp.SummaryResp;
import cn.caijiajia.robotdispatcher.feignclient.AiCallFeignClient;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 历史沟通结果系统参数。
 *
 * @author codex
 */
@Service
@Slf4j
public class HistoryCommunicationParamValueHandler implements SystemTypeParamValueHandler {

    public static final String PARAM_KEY = "history_communication";

    @Autowired
    private AiCallFeignClient aiCallFeignClient;

    @Override
    public String getParamKey() {
        return PARAM_KEY;
    }

    @Override
    public String getValue(SystemTypeParamValueContext context) {
        if (StringUtils.isBlank(context.getMobile()) || StringUtils.isBlank(context.getTenant())) {
            log.warn("[HistoryCommunicationParamValueHandler] history_communication param missing mobile or tenant,uid:{},mobile:{},tenant:{}",
                    context.getUid(), context.getMobile(), context.getTenant());
            return ErrorResponseConstant.D_999;
        }
        SummaryReq summaryReq = new SummaryReq();
        summaryReq.setMobile(context.getMobile());
        summaryReq.setTenant(context.getTenant());
        try {
            SummaryResp summaryResp = aiCallFeignClient.summary(summaryReq);
            return this.buildHistoryCommunicationString(JSON.parseArray(Optional.ofNullable(summaryResp)
                    .map(SummaryResp::getData).orElse("[]"), HistoryCommunication.class));
        } catch (Exception e) {
            log.error("[HistoryCommunicationParamValueHandler]  history_communication summary error,uid:{},mobile:{},tenant:{}",
                    context.getUid(), context.getMobile(), context.getTenant(), e);
            return ErrorResponseConstant.D_999;
        }
    }


    /**
     * 构建历史沟通结果字符串
     * 格式：通话 (下标): 结果时间；沟通结果；沟通小结。
     * 格式：通话 1:2025-10-01 20:00:00; 拒绝还款 - 首次；客户明确表示手里没钱，暂时无法还款，并主动挂断。
     * 通话 2:2025-10-02 10:00:00; 承诺还款；客户承诺在本周内还款。
     *
     * @param historyCommunicationList 历史沟通结果列表
     * @return 格式化的历史沟通字符串
     */
    public String buildHistoryCommunicationString(List<HistoryCommunication> historyCommunicationList) {
        if (CollectionUtils.isEmpty(historyCommunicationList)) {
            return ErrorResponseConstant.D_999;
        }

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < historyCommunicationList.size(); i++) {
            HistoryCommunication comm = historyCommunicationList.get(i);

            // 通话 (下标): 结果时间；沟通结果；沟通小结
            sb.append("通话").append(i + 1).append(":");
            sb.append(StringUtils.defaultString(comm.getResultDateTime(), "")).append(";");
            sb.append(StringUtils.defaultString(comm.getResult(), "")).append(";");
            sb.append(StringUtils.defaultString(comm.getResultDesc(), "")).append("。");

            // 每个需要换行符，最后一个不用
            if (i < historyCommunicationList.size() - 1) {
                sb.append("\n");
            }
        }

        return sb.toString();
    }
}
