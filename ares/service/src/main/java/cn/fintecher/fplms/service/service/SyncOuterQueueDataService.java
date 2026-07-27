package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SyncOuterQueueDataService {

    private static final Logger log = LoggerFactory.getLogger(SyncOuterQueueDataService.class);

    @Autowired
    private OutsourceSyncService outsourceSyncService;

    /**
     * @Description 外包数据同步
     * @Date 2021/1/23 13:56
     **/
    void syncOuterQueueData(List<CaseInfo> caseInfoList){
        log.info("+++++++++++++++++++++++++++++++++++++++++++++++++++++账户数据同步开始调用{}",caseInfoList.size());
        outsourceSyncService.caseUpdateToOut(caseInfoList);
        log.info("+++++++++++++++++++++++++++++++++++++++++++++++++++账户数据同步调用结束");
    }

}
