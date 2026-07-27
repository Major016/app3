package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.Personal;
import cn.fintecher.fplms.entity.domain.PlcAccountTemp;
import cn.fintecher.fplms.service.model.SyncBaseDataModel;
import cn.fintecher.fplms.service.repository.AccountTempRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @program: pangolin
 * @author: dwx
 * @create: 2019-01-28 20:39
 **/
@Service
public class CaseSyncService extends BaseService {

    @Autowired
    private AsyncSubService asyncSubService;
    @Autowired
    private AccountTempRepository accountTempRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    private static final int PART_SIZE = 1000;

    public void initCaseInfo(Map<String, Personal> personalMap) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        log.info("开始同步账户数据");
        SyncBaseDataModel dataModel = createDataModel();
        dataModel.setAllPersonalMap(personalMap);
        // 创建任务
        List<CompletableFuture<List<String>>> taskList = new ArrayList<>();
        //分批更新，每批1000，若小于1000，则一次性更新完成
        partition(PART_SIZE, dataModel, taskList);
        log.info("等待子线程完成账户数据更新");
        for (CompletableFuture<List<String>> future : taskList) {
            try {
                future.get();
            } catch (Exception e) {
                log.error("等待子线程完成账户数据更新异常:{}", e.getMessage());
            }
        }
        //开始更新数据到本地数据库
        if (null != dataModel.getCaseInfoRecordSet() && !dataModel.getCaseInfoRecordSet().isEmpty()) {
            caseInfoRecordRepository.saveAll(dataModel.getCaseInfoRecordSet());
        }
        if (null != dataModel.getCaseInfoSet() && !dataModel.getCaseInfoSet().isEmpty()) {
            caseInfoRepository.saveAll(dataModel.getCaseInfoSet());
        }
        stopWatch.stop();
        log.info("结束同步账户数据数据,耗时：{} 秒", stopWatch.getTotalTimeSeconds());
    }

    private void partition(int pageSize, SyncBaseDataModel dataModel, List<CompletableFuture<List<String>>> taskList) {
        //获取案件信息列表
        List<PlcAccountTemp> accountTempList = accountTempRepository.findAll();
        if (accountTempList.isEmpty()) {
            return;
        }

        List<String> accountNos = accountTempList.stream().map(PlcAccountTemp::getAccountNo).collect(Collectors.toList());
//        List<CaseInfo> oldCaseInfos = caseInfoRepository.findByAccountNoIn(accountNos);
//        Map<String, CaseInfo> oldCaseInfoMap = new HashMap<>();
//        oldCaseInfos.forEach(e -> {
//            if (!oldCaseInfoMap.containsKey(e.getCaseNumber())) {
//                oldCaseInfoMap.put(e.getCaseNumber(), e);
//            }
//        });
//        dataModel.setOldCaseInfoMap(oldCaseInfoMap);
//        dataModel.setOldCaseInfoRecordMap(getCaseInfoRecordMap(oldCaseInfos));
        //多线程处理分页数据
        List<List<PlcAccountTemp>> lists = Lists.partition(accountTempList, pageSize);
        for (List<PlcAccountTemp> tempList : lists) {
            CompletableFuture<List<String>> subTask = asyncSubService.callCaseTask(tempList, dataModel);
            taskList.add(subTask);
        }
    }

}
