package cn.caijiajia.collectioncore.service.workphone;

import cn.caijiajia.collectioncore.common.req.WorkPhoneCallRecordQueryReq;
import cn.caijiajia.collectioncore.common.resp.WorkPhoneCallRecordQueryResp;
import cn.caijiajia.collectioncore.common.vo.WorkPhoneCallRecordVo;
import cn.caijiajia.collectioncore.config.structmap.WorkPhoneCallRecordStructMapper;
import cn.caijiajia.collectioncore.domain.bo.WorkPhoneCallRecordResultMsg;
import cn.caijiajia.collectioncore.domain.enums.CompletionCallRecordStrategyEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.collectioncore.producer.WorkPhoneProducer;
import cn.caijiajia.collectioncore.repository.WorkPhoneCallRecordBoRepository;
import cn.caijiajia.collectioncore.service.gateway.CollectionGatewayAdaptor;
import cn.caijiajia.collectioncore.service.workphone.strategy.CompletionCallRecordStrategy;
import cn.caijiajia.collectioncore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import static cn.caijiajia.collectioncore.domain.enums.AiChannelApiEnum.WORK_PHONE_CALL_RECORD_QUERY;

/**
 * @author xiongzixuan
 */
@Service
@Slf4j
public class WorkPhoneCallRecordService {

    @Autowired
    private CompletionCallRecordStrategyFactory completionCallRecordStrategyFactory;


    /**
     * 补偿电话流水
     */
    public void completionCallRecord(String externalData) {
        String[] externalDatas = externalData.split(",");
        String strategyType = externalDatas[0];
        // 获取补偿策略
        CompletionCallRecordStrategyEnum strategyEnum = CompletionCallRecordStrategyEnum.valueOf(strategyType);
        CompletionCallRecordStrategy strategy = completionCallRecordStrategyFactory.getInstance(strategyEnum);
        String executeData = completionCallRecordStrategyFactory.getExecuteData(strategyEnum, externalDatas);
        // 执行补偿
        strategy.execute(executeData);
    }

}
