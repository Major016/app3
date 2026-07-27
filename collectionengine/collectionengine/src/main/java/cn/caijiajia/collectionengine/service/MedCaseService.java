package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.common.constant.DistributeLockConstant;
import cn.caijiajia.collectionengine.converter.MedCaseConverter;
import cn.caijiajia.collectionengine.domain.collectionengine.MedCaseResult;
import cn.caijiajia.collectionengine.enums.ErrorResponseEnum;
import cn.caijiajia.collectionengine.mapper.collectionengine.MedCaseResultMapper;
import cn.caijiajia.collectionengine.req.SaveMedCaseResultActionReq;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 调解相关接口
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class MedCaseService {
    @Resource
    private MedCaseResultMapper medCaseResultMapper;
    @Resource
    private MedCaseConverter medCaseConverter;
    @Resource
    private DistributedLock distributedLock;

    /**
     * 调解分案结果落数动作
     *
     * @param req req
     */
    public void saveMedCaseResultAction(SaveMedCaseResultActionReq req) {
        // 业务流水号
        String bizSerial = req.getBizSerial();
        // 校验
        String uid = req.getUid();
        String caseNumber = req.getCaseNumber();
        if (StringUtils.isBlank(caseNumber) || StringUtils.isBlank(uid)) {
            throw new CjjClientException(ErrorResponseEnum.MED_CASE_RESULT_DATA_ERROR.getCode(),
                    ErrorResponseEnum.MED_CASE_RESULT_DATA_ERROR.getMessage());
        }
        // 数据转化
        MedCaseResult medCaseResult = medCaseConverter.toMedCaseResult(req);
        // 锁
        String key = DistributeLockConstant.MED_CASE_RESULT_WRITE_LOCK + caseNumber;
        boolean isLock = distributedLock.tryLock(key);
        if (isLock) {
            try {
                // 查询
                Long medCaseResultId = medCaseResultMapper.selectIdByCaseNumber(caseNumber);
                if (medCaseResultId == null) {
                    // 新增
                    int row = medCaseResultMapper.insertSelective(medCaseResult);
                    log.info("med case result insert,bizSerial:{},caseNumber:{},row:{}", bizSerial, caseNumber, row);
                    return;
                }
                // 更新
                medCaseResult.setId(medCaseResultId);
                int row = medCaseResultMapper.updateByPrimaryKeySelective(medCaseResult);
                log.info("med case result update,bizSerial:{},caseNumber:{},row:{}", bizSerial, caseNumber, row);
            } finally {
                distributedLock.unlock(key);
            }
        } else {
            log.warn("med case result write lock fail,bizSerial:{},caseNumber:{}", bizSerial, caseNumber);
        }
    }

}
