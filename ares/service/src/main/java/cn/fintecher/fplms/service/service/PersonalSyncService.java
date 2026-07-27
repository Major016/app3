package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.Personal;
import cn.fintecher.fplms.entity.domain.PlcPersonalTemp;
import cn.fintecher.fplms.service.model.SyncBaseDataModel;
import cn.fintecher.fplms.service.repository.EnterpriseInfoRepository;
import cn.fintecher.fplms.service.repository.PersonalRepository;
import cn.fintecher.fplms.service.repository.PersonalTempRepository;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;


@Service
public class PersonalSyncService extends BaseService {

    @Autowired
    private AsyncSubService asyncSubService;
    @Autowired
    private PersonalTempRepository personalTempRepository;
    @Autowired
    private PersonalRepository personalRepository;
    @Autowired
    private EnterpriseInfoRepository enterpriseInfoRepository;

    private static final int PART_SIZE = 1000;


    /**
     * 同步客户信息
     * @Description:
     */
    public Map<String, Personal> initPersonalInfo(Map<String, String> personalPhone) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        log.info("开始同步客户数据");
        SyncBaseDataModel model = createDataModel();
        model.setStrMap(personalPhone);
        // 创建任务
        List<CompletableFuture<List<String>>> taskList = new ArrayList<>();
        //分批更新，每批1000，若小于1000，则一次性更新完成
        partition(PART_SIZE, model, taskList);
        log.info("等待子线程完成更新");
        for (CompletableFuture<List<String>> future : taskList) {
            try {
                future.get();
            } catch (Exception e) {
                log.error(e.getMessage(), e);
            }
        }
        //客户信息
        if (!model.getEnterpriseInfoSet().isEmpty()) {
            enterpriseInfoRepository.saveAll(model.getEnterpriseInfoSet());
        }
        if (!model.getPersonalSet().isEmpty()) {
            personalRepository.saveAll(model.getPersonalSet());
        }
        stopWatch.stop();
        log.info("结束同步客户数据,耗时：{} 秒", stopWatch.getTotalTimeSeconds());
        return model.getAllPersonalMap();
    }

    private void partition(int pageSize, SyncBaseDataModel model, List<CompletableFuture<List<String>>> taskList) {
        //获取客户中间表信息
        List<PlcPersonalTemp> personalTempList = personalTempRepository.findAll();
        if (personalTempList.isEmpty()) {
            return;
        }

        List<String> personalNos = personalTempList.stream().map(PlcPersonalTemp::getPersonalNo).collect(Collectors.toList());
        List<Personal> oldPersonals = personalRepository.findByPersonalNoIn(personalNos);
        Map<String, Personal> oldPersonalMap = new HashMap<>();
        oldPersonals.forEach(e -> {
            if (!oldPersonalMap.containsKey(e.getPersonalNo())) {
                oldPersonalMap.put(e.getPersonalNo(), e);
            }
        });
        model.setOldPersonalMap(oldPersonalMap);
        //多线程处理分页数据
        List<List<PlcPersonalTemp>> lists = Lists.partition(personalTempList, pageSize);
        for (List<PlcPersonalTemp> tempList : lists) {
            CompletableFuture<List<String>> subTask = asyncSubService.callPersonalTask(tempList, model);
            taskList.add(subTask);
        }
    }

    public void mergeStat(Map<String, Personal> personalMap) {
        //客户下对应账户信息
        List<Personal> personalList = new ArrayList<>();
        personalRepository.saveAll(personalList);
    }

}