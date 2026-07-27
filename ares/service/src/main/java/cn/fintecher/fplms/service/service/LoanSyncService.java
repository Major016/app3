package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.LoanInfo;
import cn.fintecher.fplms.entity.domain.PlcLoanTemp;
import cn.fintecher.fplms.service.model.SyncBaseDataModel;
import cn.fintecher.fplms.service.repository.LoanInfoRepository;
import cn.fintecher.fplms.service.repository.LoanTempRepository;
import com.google.common.collect.Lists;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;


/**
 * 借据同步服务
 */
@Service
public class LoanSyncService extends BaseService {
    private static final Logger LOGGER = LoggerFactory.getLogger(LoanSyncService.class);

    @Autowired
    private AsyncSubService asyncSubService;
    @Autowired
    private LoanTempRepository loanTempRepository;
    @Autowired
    private LoanInfoRepository loanInfoRepository;

    private static final int PART_SIZE = 1000;


    public void initLoanInfo() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        LOGGER.info("开始同步借据数据");
        SyncBaseDataModel dataModel = createDataModel();
        // 创建任务
        List<CompletableFuture<List<String>>> taskList = new ArrayList<>();
        //分批更新，每批1000，若小于1000，则一次性更新完成
        partition(PART_SIZE, dataModel, taskList);
        for (CompletableFuture<List<String>> future : taskList) {
            try {
                future.get();
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
        //开始更新数据到本地数据库
        if (!dataModel.getLoanInfoSet().isEmpty()) {
            loanInfoRepository.saveAll(dataModel.getLoanInfoSet());
        }
        stopWatch.stop();
        LOGGER.info("结束同步借据数据数据,耗时：{} 秒", stopWatch.getTotalTimeSeconds());
    }

    private void partition(int pageSize, SyncBaseDataModel dataModel, List<CompletableFuture<List<String>>> taskList) {
        //获取借据信息列表
        List<PlcLoanTemp> loanTempList = loanTempRepository.findAll();
        if (loanTempList.isEmpty()) {
            return;
        }

        List<String> loanNos = loanTempList.stream().map(PlcLoanTemp::getLoanNo).collect(Collectors.toList());
        List<LoanInfo> oldLoanInfos = loanInfoRepository.findByLoanNoIn(loanNos);
        Map<String, LoanInfo> oldLoanInfoMap = new HashMap<>();
        oldLoanInfos.forEach(e -> {
            if (!oldLoanInfoMap.containsKey(e.getLoanNo())) {
                oldLoanInfoMap.put(e.getLoanNo(), e);
            }
        });
        dataModel.setOldLoanInfoMap(oldLoanInfoMap);
        //多线程处理分页数据
        List<List<PlcLoanTemp>> lists = Lists.partition(loanTempList, pageSize);
        for (List<PlcLoanTemp> tempList : lists) {
            CompletableFuture<List<String>> subTask = asyncSubService.callLoanTask(tempList, dataModel);
            taskList.add(subTask);
        }
    }
}
