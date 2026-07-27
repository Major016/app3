package cn.caijiajia.themis.application.manager.general;

import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.StringConvertUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.SftpPushStatus;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.infrastructure.themis.dao.SftpPushRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetBatchInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawBatchInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.SftpPushRecord;
import cn.caijiajia.themis.infrastructure.themis.pojo.SftpPushRecordExample;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * SftpPushRecordManager
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class SftpPushRecordManager {
    @Resource
    private SftpPushRecordDAO sftpPushRecordDAO;

    /**
     * 初始化推送信息
     *
     * @param lawBatchInfo 批次
     * @param downloadWay  下载方式
     * @param generateWay  生成方式
     * @return Long
     */
    public Long initManualSftpPushStatus(LawBatchInfo lawBatchInfo,
                                         String downloadWay,
                                         String generateWay) {

        // 批次号
        String batchNo = lawBatchInfo.getBatchNo();
        // 操作人
        SysUserBO sysUserBO = UserContext.get();
        Long operatorId = sysUserBO == null ? Constants.SYSTEM_ID : sysUserBO.getUserId();
        String operatorName = sysUserBO == null ? Constants.SYSTEM : sysUserBO.getRealName();
        // 初始化推送记录
        SftpPushRecord sftpPushRecord = new SftpPushRecord();
        sftpPushRecord.setBatchNo(batchNo);
        sftpPushRecord.setStatus(SftpPushStatus.INIT.name());
        sftpPushRecord.setGenerateWay(generateWay);
        sftpPushRecord.setDownloadWay(downloadWay);
        sftpPushRecord.setCreatedBy(operatorName);
        sftpPushRecord.setUpdatedBy(operatorName);
        sftpPushRecord.setCompanyCode(lawBatchInfo.getCompanyCode());
        sftpPushRecord.setCompanyShortName(lawBatchInfo.getCompanyShortName());
        sftpPushRecord.setTransferSubject(lawBatchInfo.getTransferSubject());
        sftpPushRecord.setAssignedSubject(lawBatchInfo.getAssignedSubject());
        sftpPushRecord.setOperatorId(operatorId);
        sftpPushRecordDAO.insertSelective(sftpPushRecord);
        return sftpPushRecord.getId();
    }

    /**
     * 初始化推送信息
     *
     * @param assetBatchInfo 批次
     * @param downloadWay    下载方式
     * @param generateWay    生成方式
     * @return Long
     */
    public Long initSftpPushStatus(AssetBatchInfo assetBatchInfo,
                                   String downloadWay,
                                   String generateWay) {
        // 批次号
        String batchNo = assetBatchInfo.getBatchNo();
        // 操作人
        SysUserBO sysUserBO = UserContext.get();
        Long operatorId = sysUserBO == null ? Constants.SYSTEM_ID : sysUserBO.getUserId();
        String operatorName = sysUserBO == null ? Constants.SYSTEM : sysUserBO.getRealName();
        // 初始化推送记录
        SftpPushRecord sftpPushRecord = new SftpPushRecord();
        sftpPushRecord.setBatchNo(batchNo);
        sftpPushRecord.setStatus(SftpPushStatus.INIT.name());
        sftpPushRecord.setGenerateWay(generateWay);
        sftpPushRecord.setDownloadWay(downloadWay);
        sftpPushRecord.setCreatedBy(operatorName);
        sftpPushRecord.setUpdatedBy(operatorName);
        sftpPushRecord.setCompanyCode(assetBatchInfo.getCompanyCode());
        sftpPushRecord.setCompanyShortName(assetBatchInfo.getCompanyShortName());
        sftpPushRecord.setTransferSubject(assetBatchInfo.getTransferSubject());
        sftpPushRecord.setAssignedSubject(assetBatchInfo.getAssignedSubject());
        sftpPushRecord.setOperatorId(operatorId);
        sftpPushRecordDAO.insertSelective(sftpPushRecord);
        return sftpPushRecord.getId();
    }

    /**
     * 更新推送信息-成功
     *
     * @param id          id
     * @param zipFileName zipFileName
     * @param sftpPath    sftpPath
     * @param pwd         pwd
     */
    public void updateSftpPushStatusSuc(Long id, String zipFileName, String sftpPath, String pwd) {
        // 操作人
        SysUserBO sysUserBO = UserContext.get();
        String operatorName = sysUserBO == null ? Constants.SYSTEM : sysUserBO.getRealName();
        // 更新推送记录
        SftpPushRecord sftpPushRecord = new SftpPushRecord();
        sftpPushRecord.setId(id);
        sftpPushRecord.setStatus(SftpPushStatus.SUCCESS.getCode());
        sftpPushRecord.setFileName(zipFileName);
        sftpPushRecord.setFilePath(sftpPath);
        sftpPushRecord.setFilePassword(pwd);
        sftpPushRecord.setUpdatedBy(operatorName);
        sftpPushRecordDAO.updateByPrimaryKeySelective(sftpPushRecord);
    }

    /**
     * 更新推送信息-成功
     *
     * @param id          id
     * @param zipFileName zipFileName
     * @param sftpPath    sftpPath
     * @param pwd         pwd
     * @param overDueTime overDueTime
     */
    public void updateSftpPushStatusSuc(Long id, String zipFileName, String sftpPath, String pwd, Date overDueTime) {
        // 操作人
        SysUserBO sysUserBO = UserContext.get();
        String operatorName = sysUserBO == null ? Constants.SYSTEM : sysUserBO.getRealName();
        // 更新推送记录
        SftpPushRecord sftpPushRecord = new SftpPushRecord();
        sftpPushRecord.setId(id);
        sftpPushRecord.setStatus(SftpPushStatus.SUCCESS.getCode());
        sftpPushRecord.setFileName(zipFileName);
        sftpPushRecord.setFilePath(sftpPath);
        sftpPushRecord.setFilePassword(pwd);
        sftpPushRecord.setOverdueTime(overDueTime);
        sftpPushRecord.setUpdatedBy(operatorName);
        sftpPushRecordDAO.updateByPrimaryKeySelective(sftpPushRecord);
    }

    /**
     * 更新推送信息-失败
     *
     * @param id       id
     * @param errorMsg errorMsg
     */
    public void updateSftpPushStatusFail(Long id, String errorMsg) {
        // 操作人
        SysUserBO sysUserBO = UserContext.get();
        String operatorName = sysUserBO == null ? Constants.SYSTEM : sysUserBO.getRealName();
        // 更新推送记录
        SftpPushRecord sftpPushRecord = new SftpPushRecord();
        sftpPushRecord.setId(id);
        sftpPushRecord.setStatus(SftpPushStatus.FAIL.getCode());
        if (StringUtils.isNotBlank(errorMsg)) {
            errorMsg = StringConvertUtil.cutShort(errorMsg, Constants.MSG_MAX_LENGTH);
            sftpPushRecord.setErrorMessage(errorMsg);
        }
        sftpPushRecord.setUpdatedBy(operatorName);
        sftpPushRecordDAO.updateByPrimaryKeySelective(sftpPushRecord);
    }

    /**
     * 更新推送信息-失败
     *
     * @param idList   idList
     * @param errorMsg errorMsg
     */
    public void updateSftpPushStatusFail(List<Long> idList, String errorMsg) {
        // 操作人
        SysUserBO sysUserBO = UserContext.get();
        String operatorName = sysUserBO == null ? Constants.SYSTEM : sysUserBO.getRealName();
        // 更新推送记录：失败
        SftpPushRecord updateSftpPushRecord = new SftpPushRecord();
        updateSftpPushRecord.setStatus(SftpPushStatus.FAIL.getCode());
        if (StringUtils.isNotBlank(errorMsg)) {
            errorMsg = StringConvertUtil.cutShort(errorMsg, Constants.MSG_MAX_LENGTH);
            updateSftpPushRecord.setErrorMessage(errorMsg);
        }
        updateSftpPushRecord.setUpdatedBy(operatorName);
        // 条件
        SftpPushRecordExample sftpPushRecordExample = new SftpPushRecordExample();
        sftpPushRecordExample.createCriteria()
                .andIdIn(idList);
        int row = sftpPushRecordDAO.updateByExampleSelective(updateSftpPushRecord, sftpPushRecordExample);
        if (row != idList.size()) {
            log.error("revert sftp push fail,row:{},idList:{}", row, idList);
            return;
        }
        log.info("revert sftp push suc,row{},idList:{}", row, idList);
    }

}
