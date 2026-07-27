package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoExample;
import cn.caijiajia.aresjob.ares.domain.PlcOutSourceCompany;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcOutSourceCompanyMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.enums.*;
import cn.caijiajia.aresjob.error.ResponseCode;
import cn.caijiajia.aresjob.job.context.JobContext;
import cn.caijiajia.aresjob.listener.OutFollowupRecordListener;
import cn.caijiajia.aresjob.model.OutFollowupRecordModel;
import cn.caijiajia.aresjob.service.PlcBatchJobService;
import cn.caijiajia.aresjob.service.PlcOutSourceFollowupService;
import cn.caijiajia.aresjob.service.PlcOutSourceFollowupSftpLogService;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.aresjob.util.DateUtil;
import cn.caijiajia.aresjob.util.SFTPUtil;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import com.alibaba.excel.EasyExcel;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.SftpException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

@Service
@Slf4j
public class OutFollowupCallBackService {
    @Autowired
    private PlcOutSourceCompanyMapper plcOutSourceCompanyMapper;
    @Autowired
    private PlcOutSourceFollowupSftpLogService plcOutSourceFollowupSftpLogService;
    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Autowired
    private PlcOutSourceFollowupService plcOutSourceFollowupService;
    @Resource
    private PlcBatchJobService plcBatchJobService;
    @Autowired
    private Configs configs;
    private static final String FMORT = "第%s行：";
    private static final String COMMA = ",";
    private static final String SEMICOLON = ";";
    private static final String SUCCESS_MSG = "该文件内容已全消费!";
    private static final String EMPTY_MSG = "文件内空记录";
    private static final String XLSX = ".xlsx";
    private static final String TXT = "_消费结果.txt";

    /**
     * 催记回传
     *
     * @param shardingContext 分片信息
     */
    public void execute(ShardingContext shardingContext) {
        // Job上下文
        JobContext jobContext = new JobContext();
        String batchNo = BatchNoUtil.getBatchNo();
        jobContext.setBatchNo(batchNo);
        CollectionJobEnum jobType = CollectionJobEnum.OUTER_FOLLOWUP_CALLBACK_JOB;
        jobContext.setCollectionJobEnum(jobType);
        // 当前父Job是否完成
        String fatherJobStatus = plcBatchJobService.getStatusByBatchNoJobTenant(batchNo, jobType.name(), Tenant.SHUHE.getCode());
        if (CollectionJobStatusEnum.DONE.name().equals(fatherJobStatus)) {
            log.info("currentJobStatus done,context:{}", jobContext);
            return;
        }
        //查数据
        Integer shardingItem = shardingContext.getShardingItem();
        Integer shardingTotal = shardingContext.getShardingTotal();
        List<PlcOutSourceCompany> outSourceCompanyList = plcOutSourceCompanyMapper.selectOutSourceCompanyByfollowupFlag(shardingItem, shardingTotal);
        String date = DateUtil.convert2Str(DateUtil.addDays(new Date(), -1));
        String path = configs.getOutFollowupFilePath();
        for (PlcOutSourceCompany outSourceCompany : outSourceCompanyList) {
            try {
                // 初始化Sftp
                String userName = outSourceCompany.getSftpAccount();
                String password = outSourceCompany.getSftpPassword();
                String host = outSourceCompany.getSftpHost();
                int port = Integer.parseInt(outSourceCompany.getSftpPort());
                SFTPUtil sftpUtil = new SFTPUtil(userName, password, host, port);
                // sftp登录
                sftpUtil.login();
                try {
                    // 是否目录存在
                    String fullPath = path + date;
                    if (!sftpUtil.isDirExist(fullPath)) {
                        log.info("催记回传{} 目录不存在", outSourceCompany.getCompanyName());
                        continue;
                    }
                    // 是否目录下有文件
                    String datePath = fullPath + "/";
                    Vector<ChannelSftp.LsEntry> fileList = (Vector<ChannelSftp.LsEntry>) sftpUtil.listFiles(fullPath);
                    if (fileList.isEmpty()) {
                        // 无文件
                        continue;
                    }
                    for (ChannelSftp.LsEntry entry : fileList) {
                        String fileName = entry.getFilename();
                        // 非xlsx文件不处理
                        if (!fileName.endsWith(XLSX)) {
                            continue;
                        }
                        try {
                            int exists = plcOutSourceFollowupSftpLogService.isExists(date, outSourceCompany.getCompanyCode(), fileName);
                            if (exists > 0) {
                                log.info("催记回传，文件已被消费：{},{}", outSourceCompany.getCompanyCode(), datePath + fileName);
                                continue;
                            }
                            //委外催记表sftp日志表 init
                            plcOutSourceFollowupSftpLogService.init(date, outSourceCompany.getCompanyCode(), fileName, null);
                            InputStream fileInputStream = sftpUtil.getInputStream(datePath + fileName);
                            List<OutFollowupRecordModel> OutFollowupRecordModels = EasyExcel.read(fileInputStream,
                                            OutFollowupRecordModel.class, new OutFollowupRecordListener())
                                    .sheet()
                                    .doReadSync();
                            if (CollectionUtils.isEmpty(OutFollowupRecordModels)) {
                                resultFile(sftpUtil, datePath, fileName.replace(XLSX, TXT), EMPTY_MSG);
                                plcOutSourceFollowupSftpLogService.update(date, outSourceCompany.getCompanyCode(), fileName,
                                        EMPTY_MSG, FollowupSftpLogStatus.SUCCESS.getCode());
                                continue;
                            }
                            plcOutSourceFollowupSftpLogService.update(date, outSourceCompany.getCompanyCode(), fileName,
                                    null, FollowupSftpLogStatus.RUNNING.getCode());
                            log.info("催记回传开始校验文件：{}, {}", outSourceCompany.getCompanyName(), fileName);
                            StringBuilder errorMsg = checkData(OutFollowupRecordModels, outSourceCompany.getCompanyCode());
                            log.info("催记回传校验完成文件：{}, {}", outSourceCompany.getCompanyName(), fileName);
                            if (errorMsg.length() > 0) {
                                resultFile(sftpUtil, datePath, fileName.replace(XLSX, TXT), errorMsg.toString());
                                int index = errorMsg.indexOf("\n");
                                plcOutSourceFollowupSftpLogService.update(date, outSourceCompany.getCompanyCode(), fileName,
                                        errorMsg.substring(0, index), FollowupSftpLogStatus.SUCCESS.getCode());
                            } else {
                                plcOutSourceFollowupService.batchInsert(OutFollowupRecordModels);
                                resultFile(sftpUtil, datePath, fileName.replace(XLSX, TXT), SUCCESS_MSG);
                                plcOutSourceFollowupSftpLogService.update(date, outSourceCompany.getCompanyCode(), fileName,
                                        null, FollowupSftpLogStatus.SUCCESS.getCode());
                            }
                            // 累计成功数
                            jobContext.setSuccessDataNum(jobContext.getSuccessDataNum() + 1L);
                        } catch (Exception e) {
                            plcOutSourceFollowupSftpLogService.update(date, outSourceCompany.getCompanyCode(), fileName,
                                    null, FollowupSftpLogStatus.FAIL.getCode());
                            log.error("催记回传文件消费异常，公司：{}", outSourceCompany.getCompanyName(), e);
                            // 累计失败数
                            jobContext.setFailedDataNum(jobContext.getFailedDataNum() + 1L);
                        }
                    }
                } finally {
                    sftpUtil.logout();
                }
            } catch (SftpException e) {
                log.error("催记回传sftp异常，公司：{}", outSourceCompany.getCompanyName(), e);
                // 累计失败数
                jobContext.setFailedDataNum(jobContext.getFailedDataNum() + 1L);
            } catch (Exception e) {
                log.error("催记回传异常，公司：{}", outSourceCompany.getCompanyName(), e);
                // 累计失败数
                jobContext.setFailedDataNum(jobContext.getFailedDataNum() + 1L);
            }
        }
        // 写入父Job
        String status = jobContext.getFailedDataNum() == 0 ? CollectionJobStatusEnum.DONE.name() : CollectionJobStatusEnum.PAUSED.name();
        int row = plcBatchJobService.saveFatherJob(batchNo, jobType.name(), Tenant.SHUHE.getCode(), jobContext.getSuccessDataNum(), status);
        log.info("催记回传执行完成,status:{},row:{}", status, row);
    }

    public StringBuilder checkData(List<OutFollowupRecordModel> followupRecordModelList, String companyCode) {
        List<String> recordSummaryCodeList = configs.getOutFollowupRecordSummaryCode();
        Integer outFollowupCount = configs.getOutFollowupCount();
        StringBuilder errorMsg = new StringBuilder();
        StringBuilder lineError = new StringBuilder();
        if (followupRecordModelList.size() > outFollowupCount) {
            errorMsg.append(String.format(ResponseCode.FILE_UPPER_LIMIT_TO_LONG.getMsg(), outFollowupCount)).append(SEMICOLON).append("\n");
        }
        int loop = followupRecordModelList.size() > outFollowupCount ? outFollowupCount : followupRecordModelList.size();
        for (int i = 0; i < loop; i++) {
            OutFollowupRecordModel followupRecordModel = followupRecordModelList.get(i);
            followupRecordModel.setCompanyCode(companyCode);
            //催收时间 不为空
            String followupAtStr = followupRecordModel.getFollowupAtsStr();
            if (StringUtils.isBlank(followupAtStr)) {
                lineError.append(ResponseCode.FOLLOWUP_AT_IS_NULL.getMsg()).append(COMMA);
            }
            //催收时间 年月日 时分秒
            if (StringUtils.isNotBlank(followupAtStr)) {
                try {
                    followupRecordModel.setFollowupAt(DateUtil.convert2Date(followupAtStr, DateUtil.YMDHMS3));
                } catch (Exception e) {
                    lineError.append(ResponseCode.FOLLOWUP_AT_FMORT_ERROR.getMsg()).append(COMMA);
                }
            }
            //uid 不为空
            String uid = followupRecordModel.getUid();
            if (StringUtils.isBlank(uid)) {
                lineError.append(ResponseCode.UID_IS_NULL.getMsg()).append(COMMA);
            }
            if (StringUtils.isNotBlank(uid)) {
                PlcCaseInfoExample caseInfoExample = new PlcCaseInfoExample();
                caseInfoExample.createCriteria().andUidEqualTo(followupRecordModel.getUid());
                int count = plcCaseInfoMapper.countByExample(caseInfoExample);
                //uid 存在ares
                if (count == 0) {
                    lineError.append(ResponseCode.UID_NOT_EXISTS.getMsg()).append(COMMA);
                }
            }
            //催收动作 不为空
            String followupType = followupRecordModel.getFollowupType();
            if (StringUtils.isBlank(followupType)) {
                lineError.append(ResponseCode.FOLLOWUP_TYPE_IS_NULL.getMsg()).append(COMMA);
            }
            //催收动作 存在枚举
            if (StringUtils.isNotBlank(followupType) && Objects.isNull(FollowupType.findFollowupType(followupType))) {
                lineError.append(ResponseCode.FOLLOWUP_TYPE_ERROR.getMsg()).append(COMMA);
            }
            //联系人姓名 不为空
            String contName = followupRecordModel.getContName();
            if (StringUtils.isBlank(contName)) {
                lineError.append(ResponseCode.CONT_NAME_IS_NULL.getMsg()).append(COMMA);
            }
            //联系人姓名 长度至多100字
            if (StringUtils.isNotBlank(contName) && contName.length() > 100) {
                lineError.append(ResponseCode.CONT_NAME_TO_LONG.getMsg()).append(COMMA);
            }
            //联系人类型 不为空
            String contactRelation = followupRecordModel.getContactRelation();
            if (StringUtils.isBlank(contactRelation)) {
                lineError.append(ResponseCode.CONTACT_RELATION_IS_NULL.getMsg()).append(COMMA);
            }
            //联系人类型 存在枚举
            if (StringUtils.isNotBlank(contactRelation) && Objects.isNull(ContactRelationEnum.findContactRelationEnum(contactRelation))) {
                lineError.append(ResponseCode.CONTACT_RELATION_ERROR.getMsg()).append(COMMA);
            }
            //总结码 不为空
            String summaryCode = followupRecordModel.getSummaryCode();
            if (StringUtils.isBlank(summaryCode)) {
                lineError.append(ResponseCode.SUMMARY_CODE_IS_NULL.getMsg()).append(COMMA);
            }
            //总结码 存在枚举
            if (StringUtils.isNotBlank(summaryCode) && !recordSummaryCodeList.contains(summaryCode)) {
                lineError.append(ResponseCode.SUMMARY_CODE_ERROR.getMsg()).append(COMMA);
            }
            //备注 不为空时至多200字
            String remark = followupRecordModel.getRemark();
            if (StringUtils.isNotBlank(remark) && remark.length() > 200) {
                lineError.append(ResponseCode.REMARK_TO_LONG.getMsg()).append(COMMA);
            }
            if (lineError.length() > 0) {
                lineError.deleteCharAt(lineError.lastIndexOf(COMMA)).append(SEMICOLON);
                errorMsg.append(String.format(FMORT, i + 2)).append(lineError).append("\n");
                lineError.setLength(0);
            }
        }
        return errorMsg;
    }


    void resultFile(SFTPUtil sftpUtil, String path, String fileName, String resultMsg) {
        InputStream inputStream = new ByteArrayInputStream(resultMsg.getBytes());
        sftpUtil.upload(path, fileName, inputStream);
        try {
            inputStream.close();
        } catch (IOException e) {
            log.error("催记回传,消费结果文件关流失败! 文件名:{}", fileName);
            throw new RuntimeException(e);
        }
    }


}
