package cn.caijiajia.aresplus.application.service.approval;

import cn.caijiajia.aresplus.application.repository.oss.OssRepository;
import cn.caijiajia.aresplus.application.utils.INameConvertEnumUtils;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.domain.bo.approval.ApprovalExtraBo;
import cn.caijiajia.aresplus.domain.bo.preson.PersonApprovalDataBo;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.ApplyCategory;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.aresplus.dto.enums.RemarkTypeEnum;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcSystemLoginLogMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCaseApplyRecord;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcSystemLoginLog;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 审批操作
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class ApprovalOperationService {
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private OssRepository ossRepository;
    @Resource
    private PlcSystemLoginLogMapper plcSystemLoginLogMapper;

    /**
     * 保存稽核信息-附件
     *
     * @param caseApplyRecord 申请记录
     * @param userId          操作人
     * @param ip              ip
     */
    public void saveFileViewOperationLog(PlcCaseApplyRecord caseApplyRecord, Long userId, String ip) {
        String applyNo = caseApplyRecord.getApplyNo();
        ApplyCategory applyCategory = INameConvertEnumUtils.convertToEnum(ApplyCategory.class, caseApplyRecord.getApplyCategory());
        if (applyCategory == null) {
            log.error("applyCategory is null,applyNo:{}", applyNo);
            return;
        }
        PlcUser user = plcUserMapper.findById(userId);
        if (user == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.USER_NOT_EXISTS_MSG);
        }
        switch (applyCategory) {
            case CONTACT_ADD: {
                ApprovalExtraBo approvalExtraBo = ossRepository.get(Constants.HUAN_BEI, ApprovalExtraBo.class, applyNo);
                if (approvalExtraBo == null) {
                    log.error("contact_add approvalExtraBo is null,applyNo:{}", applyNo);
                    return;
                }
                String data = approvalExtraBo.getData();
                if (StringUtils.isBlank(data)) {
                    log.error("contact_add approvalExtraBo is blank data,applyNo:{}", applyNo);
                    return;
                }
                PersonApprovalDataBo personApprovalDataBo = JsonUtil.readValue(data, PersonApprovalDataBo.class);
                if (personApprovalDataBo == null) {
                    log.error("contact_add approvalExtraBo error,applyNo:{}", applyNo);
                    return;
                }
                // 发起时，已脱敏
                String contValue = personApprovalDataBo.getContValue();
                String caseNumber = personApprovalDataBo.getCaseNumber();
                // 脱敏号码+客户号，例如：*******5952,客户号：01120221201201
                String failureReason = contValue + ",客户号：" + caseNumber;
                // 保存
                PlcSystemLoginLog plcSystemLoginLog = new PlcSystemLoginLog();
                plcSystemLoginLog.setOperator(user.getUserName());
                plcSystemLoginLog.setOperateTime(new Date());
                plcSystemLoginLog.setCaseNumber(caseNumber);
                plcSystemLoginLog.setRemark(RemarkTypeEnum.APPROVAL_FILE_VIEW_CONTACT_ADD.getDesc());
                plcSystemLoginLog.setClientIp(ip);
                plcSystemLoginLog.setFailureReason(failureReason);
                plcSystemLoginLog.setLoginStatus(CommonFlag.NO.getCode());
                plcSystemLoginLogMapper.insertSelective(plcSystemLoginLog);
                break;
            }
            default:
                // 默认
                log.warn("view file,userId:{},applyNo:{}", userId, applyNo);
        }
    }

    /**
     * 保存稽核信息-敏感数据
     *
     * @param approvalExtraBo 审批扩展信息
     * @param userId          操作人
     * @param ip              IP
     */
    public void saveSensitiveDataViewLog(ApprovalExtraBo approvalExtraBo, Long userId, String ip) {
        String applyNo = approvalExtraBo.getApplyNo();
        String sensitiveData = approvalExtraBo.getSensitiveData();
        if (StringUtils.isBlank(sensitiveData)) {
            log.info("sensitiveData is blank data,applyNo:{}", applyNo);
            return;
        }
        ApplyCategory applyCategory = INameConvertEnumUtils.convertToEnum(ApplyCategory.class, approvalExtraBo.getApplyCategory());
        if (applyCategory == null) {
            log.error("applyCategory is null,applyNo:{}", applyNo);
            return;
        }
        PlcUser user = plcUserMapper.findById(userId);
        if (user == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.USER_NOT_EXISTS_MSG);
        }
        switch (applyCategory) {
            case CONTACT_ADD: {
                String data = approvalExtraBo.getData();
                if (StringUtils.isBlank(data)) {
                    log.info("data is blank data,applyNo:{}", applyNo);
                    return;
                }
                PersonApprovalDataBo personApprovalDataBo = JsonUtil.readValue(data, PersonApprovalDataBo.class);
                if (personApprovalDataBo == null) {
                    log.error("contact_add approvalExtraBo error,applyNo:{}", applyNo);
                    return;
                }
                // 发起时，已脱敏
                String contValue = personApprovalDataBo.getContValue();
                String caseNumber = personApprovalDataBo.getCaseNumber();
                // 脱敏号码+客户号，例如：*******5952,客户号：01120221201201
                String failureReason = contValue + ",客户号：" + caseNumber;
                // 保存
                PlcSystemLoginLog plcSystemLoginLog = new PlcSystemLoginLog();
                plcSystemLoginLog.setOperator(user.getUserName());
                plcSystemLoginLog.setOperateTime(new Date());
                plcSystemLoginLog.setCaseNumber(caseNumber);
                plcSystemLoginLog.setRemark(RemarkTypeEnum.PHONE_DECODE.getDesc());
                plcSystemLoginLog.setClientIp(ip);
                plcSystemLoginLog.setFailureReason(failureReason);
                plcSystemLoginLog.setLoginStatus(CommonFlag.NO.getCode());
                plcSystemLoginLogMapper.insertSelective(plcSystemLoginLog);
                break;
            }
            default:
                // 默认
                log.warn("view sensitive data,userId:{},applyNo:{}", userId, applyNo);
        }
    }

}
