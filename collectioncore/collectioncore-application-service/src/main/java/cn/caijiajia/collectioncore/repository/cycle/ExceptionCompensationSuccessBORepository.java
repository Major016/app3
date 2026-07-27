package cn.caijiajia.collectioncore.repository.cycle;

import cn.caijiajia.collectioncore.config.structmap.cycle.ExternalCallCompensationLogStructMapper;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle.ExceptionCompensationSuccessMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.ExceptionCompensationSuccess;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.ExternalCallCompensationLog;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;



/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/02
 */
@Slf4j
@Repository
public class ExceptionCompensationSuccessBORepository {

    @Autowired
    private ExceptionCompensationSuccessMapper exceptionCompensationSuccessMapper;

    @Autowired
    private ExternalCallCompensationLogBORepository externalCallCompensationLogBORepository;

    @Autowired
    private ExternalCallCompensationLogStructMapper externalCallCompensationLogStructMapper;

    public Integer add(ExceptionCompensationSuccess exceptionCompensationSuccess) {
        exceptionCompensationSuccessMapper.setCharsetToUtf8mb4();
        return exceptionCompensationSuccessMapper.save(exceptionCompensationSuccess);
    }

    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void afterCompensationSuccess(ExternalCallCompensationLog externalCallCompensationLog) {
        if (externalCallCompensationLog == null) {
            return;
        }
        ExceptionCompensationSuccess exceptionCompensationSuccess = externalCallCompensationLogStructMapper.mapExceptionCompensationSuccess(externalCallCompensationLog);
        Integer addCompensationSuccess = add(exceptionCompensationSuccess);
        if (addCompensationSuccess <= 0) {
            log.error("afterCompensationSuccess add exceptionCompensationSuccess error param[{}]", JSON.toJSONString(exceptionCompensationSuccess));
            throw new CjjClientException(ErrorResponseConstant.ADD_COMPENSATION_SUCCESS_ERROR_CODE, ErrorResponseConstant.ADD_COMPENSATION_SUCCESS_ERROR_MSG);
        }
        Integer deleteResult = externalCallCompensationLogBORepository.delete(externalCallCompensationLog.getId());
        if (deleteResult <= 0) {
            log.error("afterCompensationSuccess delete externalCallCompensationLog error id[{}]", externalCallCompensationLog.getId());
            throw new CjjClientException(ErrorResponseConstant.DELETE_COMPENSATION_ERROR_CODE, ErrorResponseConstant.DELETE_COMPENSATION_ERROR_MSG);
        }
    }
}
