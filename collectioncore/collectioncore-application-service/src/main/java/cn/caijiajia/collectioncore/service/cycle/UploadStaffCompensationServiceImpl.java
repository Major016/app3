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
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/14
 */
@Slf4j
@Service
public class UploadStaffCompensationServiceImpl extends AbstractXunHuanCompensationService {

    private static final String EMAIL_SUFFIX = "@shuhe.com";

    @Autowired
    private CollectionGatewayAdaptor collectionGatewayAdaptor;

    @Autowired
    private Configs configs;

    @Override
    public boolean process(ExternalCallCompensationLogResp data) {
        //可重试次数
        Integer definedNum = configs.getOrgRepeatNum() == null ? 2 : configs.getOrgRepeatNum();
        //当前重试次数
        Integer repeatNum = 0;
        CycleSyncStaffInfoResp cycleSyncStaffInfoResp = null;
        CompensationOrgAndStaffRequest compensationOrgAndStaffRequest = JSON.parseObject(data.getParam(), CompensationOrgAndStaffRequest.class);
        return invokeXunHuanUploadStaff(cycleSyncStaffInfoResp, data, compensationOrgAndStaffRequest, repeatNum, definedNum, compensationOrgAndStaffRequest.getRole());
    }

    private boolean invokeXunHuanUploadStaff(CycleSyncStaffInfoResp cycleSyncStaffInfoResp, ExternalCallCompensationLogResp data, CompensationOrgAndStaffRequest compensationOrgAndStaffRequest, Integer repeatNum, Integer definedNum, String role) {
        try {
            String param = compensationOrgAndStaffRequest.getOrgOrStaffRequestList();
            if (repeatNum <= definedNum) {
                repeatNum++;
                cycleSyncStaffInfoResp = collectionGatewayAdaptor.sendMsg(data.getChannel(), AiChannelApiEnum.getEnum(data.getInterfaceKey()), param, CycleSyncStaffInfoResp.class);
                log.info("repeatNum:[{}],uploadStaffCompensationServiceImpl cycle sync staffs response:[{}]", repeatNum, cycleSyncStaffInfoResp == null ? null : JSON.toJSONString(cycleSyncStaffInfoResp));
                while (repeatNum <= definedNum && (cycleSyncStaffInfoResp == null || !cycleSyncStaffInfoResp.isSuccess())) {
                    repeatNum++;
                    cycleSyncStaffInfoResp = collectionGatewayAdaptor.sendMsg(data.getChannel(), AiChannelApiEnum.getEnum(data.getInterfaceKey()), param, CycleSyncStaffInfoResp.class);
                    log.info("repeatNum:[{}], uploadStaffCompensationServiceImpl cycle sync staffs response:[{}]", repeatNum, cycleSyncStaffInfoResp == null ? null : JSON.toJSONString(cycleSyncStaffInfoResp));
                }
                return dealSingleStaffResult(cycleSyncStaffInfoResp, data, compensationOrgAndStaffRequest, definedNum, role);
            } else {
                return Boolean.FALSE;
            }
        } catch (Exception e) {
            log.error("repeatNum:[{}], uploadStaffCompensationServiceImpl invokeXunHuanUploadStaff error", repeatNum, e);
            return invokeXunHuanUploadStaff(cycleSyncStaffInfoResp, data, compensationOrgAndStaffRequest, repeatNum, definedNum, role);
        }
    }

    private boolean dealSingleStaffResult(CycleSyncStaffInfoResp cycleSyncStaffInfoResp, ExternalCallCompensationLogResp data, CompensationOrgAndStaffRequest compensationOrgAndStaffRequest, Integer definedNum, String role) {
        if (cycleSyncStaffInfoResp == null || !cycleSyncStaffInfoResp.isSuccess()) {
            return Boolean.FALSE;
        } else {
            List<SyncStaffInfoResp> syncStaffInfoResps = cycleSyncStaffInfoResp.getData();
            for (SyncStaffInfoResp syncStaffInfoResp : syncStaffInfoResps) {
                if (!syncStaffInfoResp.isSuccess()) {
                    return Boolean.FALSE;
                }
            }
            return Boolean.TRUE;
        }
    }
}
