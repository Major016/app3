package cn.caijiajia.collectioncore.service.cycle;


import cn.caijiajia.collectioncore.common.req.cycle.*;
import cn.caijiajia.collectioncore.common.resp.cycle.*;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.enums.AiChannelApiEnum;
import cn.caijiajia.collectioncore.common.resp.cycle.ExternalCallCompensationLogResp;
import cn.caijiajia.collectioncore.service.gateway.CollectionGatewayAdaptor;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/14
 */
@Slf4j
@Service
public class UploadOrgCompensationServiceImpl extends AbstractXunHuanCompensationService {

    @Autowired
    private CollectionGatewayAdaptor collectionGatewayAdaptor;

    @Autowired
    private SyncOrgAndStaffService syncOrgAndStaffService;

    @Autowired
    private Configs configs;

    @Resource(name = "syncOrgAndStaffTaskExecutor")
    private ThreadPoolTaskExecutor taskExecutor;

    @Override
    public boolean process(ExternalCallCompensationLogResp data) {
        //可重试次数
        Integer definedNum = configs.getOrgRepeatNum() == null ? 2 : configs.getOrgRepeatNum();
        //当前重试次数
        Integer repeatNum = 0;
        CycleSyncOrganizationResp cycleSyncOrganizationResp = null;
        CompensationOrgAndStaffRequest compensationOrgAndStaffRequest = JSON.parseObject(data.getParam(), CompensationOrgAndStaffRequest.class);
        return invokeXunHuanUploadOrg(cycleSyncOrganizationResp, data, compensationOrgAndStaffRequest, repeatNum, definedNum);
    }

    private boolean invokeXunHuanUploadOrg(CycleSyncOrganizationResp cycleSyncOrganizationResp, ExternalCallCompensationLogResp data, CompensationOrgAndStaffRequest compensationOrgAndStaffRequest,
                                           Integer repeatNum, Integer definedNum) {
        try {
            String param = compensationOrgAndStaffRequest.getOrgOrStaffRequestList();
            if (repeatNum <= definedNum) {
                repeatNum++;
                cycleSyncOrganizationResp = collectionGatewayAdaptor.sendMsg(data.getChannel(), AiChannelApiEnum.getEnum(data.getInterfaceKey()), param, CycleSyncOrganizationResp.class);
                log.info("repeatNum:[{}],uploadOrgCompensationServiceImpl cycle sync organizations response:[{}]", repeatNum, cycleSyncOrganizationResp == null ? null : JSON.toJSONString(cycleSyncOrganizationResp));
                while (repeatNum <= definedNum && (cycleSyncOrganizationResp == null || !cycleSyncOrganizationResp.isSuccess())) {
                    repeatNum++;
                    cycleSyncOrganizationResp = collectionGatewayAdaptor.sendMsg(data.getChannel(), AiChannelApiEnum.getEnum(data.getInterfaceKey()), param, CycleSyncOrganizationResp.class);
                    log.info("repeatNum:[{}], uploadOrgCompensationServiceImpl cycle sync organizations response:[{}]", repeatNum, cycleSyncOrganizationResp == null ? null : JSON.toJSONString(cycleSyncOrganizationResp));
                }
                return dealUploadDeptResult(cycleSyncOrganizationResp, compensationOrgAndStaffRequest, data);
            } else {
                return Boolean.FALSE;
            }
        } catch (Exception e) {
            log.error("repeatNum:[{}], uploadOrgCompensationServiceImpl invokeXunHuanUploadOrg error", repeatNum, e);
            return invokeXunHuanUploadOrg(cycleSyncOrganizationResp, data, compensationOrgAndStaffRequest, repeatNum, definedNum);
        }
    }

    private boolean dealUploadDeptResult(CycleSyncOrganizationResp cycleSyncOrganizationResp, CompensationOrgAndStaffRequest compensationOrgAndStaffRequest, ExternalCallCompensationLogResp data) {
        if (cycleSyncOrganizationResp != null && cycleSyncOrganizationResp.isSuccess()) {
            List<SyncOrganizationResp> syncOrganizationRespData = cycleSyncOrganizationResp.getData();
            Map<String, String> syncStaffMap = compensationOrgAndStaffRequest.getSyncStaffMap();
            AtomicReference<Integer> successNum = new AtomicReference<>(0);
            for (SyncOrganizationResp syncOrganizationResp : syncOrganizationRespData) {
                if (syncOrganizationResp.isSuccess()) {
                    if (syncStaffMap.containsKey(syncOrganizationResp.getId())) {
                        successNum.getAndSet(successNum.get() + 1);
                    }
                } else {
                    log.error("a department failed to upload data during compensation,deptCode[{}]", syncOrganizationResp.getId());
                    return Boolean.FALSE;
                }
            }
            CountDownLatch countDownLatch = new CountDownLatch(successNum.get());
            syncOrganizationRespData.forEach(item -> {
                if (syncStaffMap.containsKey(item.getId())) {
                    taskExecutor.execute(() -> {
                        //部门下相关人员上传
                        try {
                            //部门下相关人员上传
                            syncOrgAndStaffService.syncStaff(data.getChannel(), item.getId(), syncStaffMap.get(item.getId()));
                        } catch (Exception e) {
                            log.error("compensation org upload staff error,deptCode[{}]", item.getId(), e);
                        } finally {
                            countDownLatch.countDown();
                        }
                    });
                }
            });
            try {
                countDownLatch.await();
            } catch (InterruptedException e) {
                log.error("compensation org upload staff countDown error", e);
                Thread.currentThread().interrupt();
            }
        } else {
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }
}
