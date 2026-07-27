package cn.caijiajia.collectionengine.controller;

import cn.caijiajia.collectionengine.bo.PredictCallStrategyContext;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.req.PredictCallExecuteRoundStrategyReq;
import cn.caijiajia.collectionengine.service.jobtask.impl.PredictCallStrategyJobTaskImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@RestController
@RequestMapping("/predict/call")
public class PredictCallController {

    @Autowired
    private PredictCallStrategyJobTaskImpl predictCallStrategyJobTaskImpl;

    @Autowired
    private Configs configs;


    @Resource(name="taskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;


    @PostMapping("/execute/round/strategy")
    public void executePredictCallRoundStrategy(@RequestBody PredictCallExecuteRoundStrategyReq predictCallExecuteRoundStrategyReq) {
        PredictCallStrategyContext predictCallStrategyContext = PredictCallStrategyContext.builder()
                .strategyCode(StringUtils.isNotBlank(predictCallExecuteRoundStrategyReq.getStrategyCode())?predictCallExecuteRoundStrategyReq.getStrategyCode():"")
                .batchNo(predictCallExecuteRoundStrategyReq.getBatchNo())
                .currentDate(Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()))
                .batchTotal(new AtomicLong(0))
                .totalSuccess(new AtomicLong(0))
                .pageSize(configs.getPredictCallStrategyExecuteConfigBo().getCaseNum())
                .build();
        threadPoolTaskExecutor.execute(()->predictCallStrategyJobTaskImpl.run(predictCallStrategyContext));
    }





}
