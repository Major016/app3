package cn.caijiajia.collectioncore.service.cycle;


import cn.caijiajia.collectioncore.config.structmap.cycle.ExternalCallCompensationLogStructMapper;
import cn.caijiajia.collectioncore.domain.enums.cycle.CycleStatusIntEnum;
import cn.caijiajia.collectioncore.common.resp.cycle.ExternalCallCompensationLogResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.ExternalCallCompensationLog;
import cn.caijiajia.collectioncore.repository.cycle.ExceptionCompensationSuccessBORepository;
import cn.caijiajia.collectioncore.repository.cycle.ExternalCallCompensationLogBORepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/02
 */
@Slf4j
public abstract class AbstractXunHuanCompensationService {

    @Autowired
    private ExternalCallCompensationLogBORepository externalCallCompensationLogBORepository;

    @Autowired
    private ExternalCallCompensationLogStructMapper externalCallCompensationLogStructMapper;

    @Autowired
    private ExceptionCompensationSuccessBORepository exceptionCompensationSuccessBORepository;

    public void excuteCompensation(ExternalCallCompensationLogResp externalCallCompensationLogResp) {
        boolean success = process(externalCallCompensationLogResp);
        //根据补偿结果判断是否更新补偿次数,如果补偿失败更新补偿次数,成功删除记录
        ExternalCallCompensationLog externalCallCompensationLog = externalCallCompensationLogStructMapper.mapExternalCallCompensationLog(externalCallCompensationLogResp);
        externalCallCompensationLog.setCompensationNum(externalCallCompensationLog.getCompensationNum() == null ? 1 : externalCallCompensationLog.getCompensationNum() + 1);
        if (!success) {
            externalCallCompensationLog.setStatus(CycleStatusIntEnum.COMPENSATION_FAIL.getCode());
            Integer updateResult = externalCallCompensationLogBORepository.update(externalCallCompensationLog);
            if (updateResult <= 0) {
                log.error("update externalCallCompensationLog error,param[{}]", externalCallCompensationLog);
            }
        } else {
            try {
                exceptionCompensationSuccessBORepository.afterCompensationSuccess(externalCallCompensationLog);
            } catch (Exception e) {
                externalCallCompensationLog.setStatus(CycleStatusIntEnum.COMPENSATION_SUCCESS.getCode());
                Integer updateResult = externalCallCompensationLogBORepository.update(externalCallCompensationLog);
                if (updateResult <= 0) {
                    log.error("update externalCallCompensationLog error,param[{}]", externalCallCompensationLog);
                }
            }
        }
    }

    /**
     * 业务处理程序员自己实现
     */
    public abstract boolean process(ExternalCallCompensationLogResp externalCallCompensationLogResp);

}
