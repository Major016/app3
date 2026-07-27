package cn.caijiajia.collectionengine.job;

import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.domain.ares.*;
import cn.caijiajia.collectionengine.domain.collectionengine.TSmsActionRecord;
import cn.caijiajia.collectionengine.dto.LoanTermResponse;
import cn.caijiajia.collectionengine.dto.SendWorkPhoneMsgRequest;
import cn.caijiajia.collectionengine.enums.WorkPhoneSendSmsErrorEnum;
import cn.caijiajia.collectionengine.feign.CollectionCoreFeignClient;
import cn.caijiajia.collectionengine.mapper.ares.*;
import cn.caijiajia.collectionengine.mapper.collectionengine.TSmsActionRecordMapper;
import cn.caijiajia.collectionengine.producer.Exchange;
import cn.caijiajia.collectionengine.req.RunBizFlowReq;
import cn.caijiajia.collectionengine.resp.RunBizFlowResp;
import cn.caijiajia.collectionengine.service.CollectionengineInvokeBizflowService;
import cn.caijiajia.collectionengine.service.PlcCaseInfoService;
import cn.caijiajia.collectionengine.util.DateUtils;
import cn.caijiajia.loan.intergration.LoanCoreFeignClient;
import cn.caijiajia.loan.intergration.req.TNQBillQueryReq;
import cn.caijiajia.loan.intergration.resp.TNQBillResp;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.AmqpException;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 工作手机批量发短信
 */
@Slf4j
@JobInfo(jobName = "workPhoneBatchSendSmsJob")
public class WorkPhoneBatchSendSmsJob extends JobExecutor {

    @Autowired
    private TSmsActionRecordMapper tSmsActionRecordMapper;


    @Autowired
    private PlcSmsRecordMapper plcSmsRecordMapper;

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    /**
     * job执行
     * @param externalData
     * @return
     */
    @Override
    public JobResult execute(String externalData) {
        log.info("工作手机批量发短信");
        JSONObject jsonObject = JSON.parseObject(externalData);
        List<TSmsActionRecord> tSmsActionRecords = tSmsActionRecordMapper.selectByInitLimit(jsonObject.getInteger("limit"));
        tSmsActionRecords.stream().forEach(tSmsActionRecord -> {
            try {
                rabbitTemplate.convertAndSend(Exchange.WORK_PHONE_SEND_MSG_EXCHANGE, null, tSmsActionRecord.getId());
            } catch (AmqpException e) {
                log.error("工作手机批量发短信失败,msg:{}", JSON.toJSONString(tSmsActionRecord),e);
            }
        });
        return JobResult.success();
    }




    //获取当期应还金额

}
