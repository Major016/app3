package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.PlcPersonalContactTemp;
import cn.fintecher.fplms.service.model.SyncBaseDataModel;
import cn.fintecher.fplms.service.repository.PersonalAddressRepository;
import cn.fintecher.fplms.service.repository.PersonalContactRepository;
import cn.fintecher.fplms.service.repository.PersonalContactTempRepository;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 *
 */
@Service
public class PersonalContactSyncService extends BaseService {

    @Autowired
    private AsyncSubService asyncSubService;
    @Autowired
    private PersonalContactTempRepository personalContactTempRepository;
    @Autowired
    private PersonalContactRepository personalContactRepository;
    @Autowired
    private PersonalAddressRepository personalAddressRepository;

    private static final int PART_SIZE = 1000;
    /**
     * @Description: 同步客户联系人和地址
     */
    public Map<String, String> initPersonalContact() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        log.info("开始同步客户联系人和地址数据");
        SyncBaseDataModel model = createDataModel();
        // 创建任务
        List<CompletableFuture<List<String>>> taskList = new ArrayList<>();
        //分批更新，每批1000，若小于1000，则一次性更新完成
        partition(PART_SIZE, model, taskList);
        log.info("等待子线程完成客户联系人和地址更新");
        for (CompletableFuture<List<String>> future : taskList) {
            try {
                future.get();
            } catch (Exception e) {
                log.error(e.getMessage(), e);
            }
        }
        if (!model.getContactSet().isEmpty()) {
            personalContactRepository.saveAll(model.getContactSet());
        }
        if (!model.getAddressSet().isEmpty()) {
            personalAddressRepository.saveAll(model.getAddressSet());
        }
        stopWatch.stop();
        log.info("结束同步客户联系人和地址数据,耗时：{} 秒", stopWatch.getTotalTimeSeconds());
        return model.getStrMap();
    }

    private void partition(int pageSize, SyncBaseDataModel model, List<CompletableFuture<List<String>>> taskList) {
        //获取客户联系地址中间表
        List<PlcPersonalContactTemp> contactTempList = personalContactTempRepository.findAll();
        if (contactTempList.isEmpty()) {
            return;
        }
        //多线程处理分页数据
        List<List<PlcPersonalContactTemp>> lists = Lists.partition(contactTempList, pageSize);
        for (List<PlcPersonalContactTemp> tempList : lists) {
            CompletableFuture<List<String>> subTask = asyncSubService.callContactTask(tempList, model);
            taskList.add(subTask);
        }
    }

}