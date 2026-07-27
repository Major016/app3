package cn.caijiajia.collectionengine.event;

import cn.caijiajia.collectionengine.service.BatchJobStatusService;
import cn.caijiajia.collectionengine.service.DataHubService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * 写此类是因为凌晨4点,CaseDecisionJob跑批有可能由于服务器资源问题导致异常重启,重启后job会一直卡在running状态无法正常重启
 * @author duanfeiyang
 */
@Component
@Order(Integer.MIN_VALUE)
@Slf4j
public class SpringClosedForDecisionListener implements ApplicationListener<ContextClosedEvent> {

    @Autowired
    private BatchJobStatusService batchJobStatusService;

    @Override
    public void onApplicationEvent(ContextClosedEvent contextClosedEvent) {
        log.warn("监听到spring容器销毁事件,作分案job特殊处理");
        Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        String batchNo = DataHubService.generateBatchNo(currentDate);
        int records = batchJobStatusService.updateCaseDecisionJobForRunningRestart(batchNo);
        log.warn("batchNo={},分案job从RUNNING回到PAUSED状态的条数为{}", batchNo, records);
    }
}
