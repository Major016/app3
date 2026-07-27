package cn.caijiajia.themis.application.service.asset;

import cn.caijiajia.aresplus.dto.resp.outsource.OutSourceCompanyResponse;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.themis.application.converter.asset.AssetCaseInfoConverter;
import cn.caijiajia.themis.application.converter.asset.AssetRepayInfoConverter;
import cn.caijiajia.themis.application.manager.company.CompanyManager;
import cn.caijiajia.themis.application.manager.file.OssManager;
import cn.caijiajia.themis.application.manager.general.SftpPushRecordManager;
import cn.caijiajia.themis.application.service.general.TransferSubjectService;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.*;
import cn.caijiajia.themis.domain.asset.AssetCaseInfoCsvBO;
import cn.caijiajia.themis.domain.asset.AssetEvidenceSftpInfoBO;
import cn.caijiajia.themis.domain.asset.AssetRepayInfoCsvBO;
import cn.caijiajia.themis.domain.config.AssetSftpPushConfig;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.constant.ThreadPoolConstants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.domain.system.SftpServer;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.system.SendEmailMsgReq;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.*;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.fastjson.JSON;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.github.rholder.retry.WaitStrategies;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinTask;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.caijiajia.themis.domain.constant.Constants.*;

/**
 * 资处sftp推送
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class AssetSftpPushService {
    @Resource
    private SftpPushRecordDAO sftpPushRecordDAO;
    @Resource
    private AssetBatchInfoDAO assetBatchInfoDAO;
    @Resource
    private AssetCaseInfoDAO assetCaseInfoDAO;
    @Resource
    private AssetCaseMergeInfoDAO assetCaseMergeInfoDAO;
    @Resource
    private AssetRepayInfoDAO assetRepayInfoDAO;
    @Resource
    private AssetEvidenceInfoDAO assetEvidenceInfoDAO;
    @Resource
    private OssManager ossManager;
    @Resource
    private CompanyManager companyManager;
    @Resource
    private SftpPushRecordManager sftpPushRecordManager;
    @Resource
    private TransferSubjectService transferSubjectService;
    @Resource
    private AssetCaseInfoConverter assetCaseInfoConverter;
    @Resource
    private AssetRepayInfoConverter assetRepayInfoConverter;
    @Resource
    private CjjRabbitTemplate rabbitTemplate;
    @Resource
    private Configs configs;
    @Resource
    private DistributedLock distributedLock;
    @Resource(name = ThreadPoolConstants.THEMIS_ASSET_CORE_EXECUTOR)
    private ThreadPoolTaskExecutor threadPoolAssetCoreTaskExecutor;

    /**
     * 材料推送
     *
     * @param batchNo 批次号
     */
    public void batchSftpPush(String batchNo) {
        // 批次信息校验
        AssetBatchInfo assetBatchInfo = assetBatchInfoDAO.selectByBatchNo(batchNo);
        if (assetBatchInfo == null) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        // lock
        String key = RedisLockKey.ASSET_BATCH_SFTP_PUSH.getCode() + batchNo;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.debug("sftp push tryLock fail,batchNo:{}", batchNo);
            throw new CjjClientException(ResponseCode.SFTP_PUSH_ING_ERROR.getCode(), ResponseCode.SFTP_PUSH_ING_ERROR.getMsg());
        }
        try {
            // 推送
            this.submitBatchSftpPush(assetBatchInfo);
        } catch (CjjException e) {
            log.warn("sftp push error,batchNo:{}", batchNo, e);
            throw e;
        } catch (Exception e) {
            log.error("sftp push error,batchNo:{}", batchNo, e);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 补推新增的证据材料
     *
     * @param batchNo 批次号
     */
    public void batchSftpPushSupplementEvidence(String batchNo) {
        // 批次信息校验
        AssetBatchInfo assetBatchInfo = assetBatchInfoDAO.selectByBatchNo(batchNo);
        if (assetBatchInfo == null) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        // 尝试推送
        this.batchSftpPushSupplementEvidence(assetBatchInfo);
    }

    /**
     * 尝试补推新增的证据材料
     *
     * @param assetBatchInfo 批次
     */
    public void tryBatchSftpPushSupplementEvidence(AssetBatchInfo assetBatchInfo) {
        // 批次号
        String batchNo = assetBatchInfo.getBatchNo();
        try {
            this.batchSftpPushSupplementEvidence(assetBatchInfo);
        } catch (Exception e) {
            log.error("evidence sftp push error,batchNo:{}", batchNo, e);
        }
    }

    /**
     * 补推新增的证据材料
     *
     * @param assetBatchInfo 批次
     */
    public void batchSftpPushSupplementEvidence(AssetBatchInfo assetBatchInfo) {
        // 批次号
        String batchNo = assetBatchInfo.getBatchNo();
        // lock
        String key = RedisLockKey.ASSET_BATCH_SFTP_PUSH.getCode() + batchNo;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.debug("evidence sftp push tryLock fail,batchNo:{}", batchNo);
            throw new CjjClientException(ResponseCode.SFTP_PUSH_ING_ERROR.getCode(), ResponseCode.SFTP_PUSH_ING_ERROR.getMsg());
        }
        try {
            // 推送
            this.submitBatchSftpPushSupplementEvidence(assetBatchInfo);
        } catch (CjjException e) {
            log.warn("evidence sftp push error,batchNo:{}", batchNo, e);
            throw e;
        } catch (Exception e) {
            log.error("evidence sftp push error,batchNo:{}", batchNo, e);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 推送材料
     *
     * @param assetBatchInfo 批次信息
     */
    private void submitBatchSftpPush(AssetBatchInfo assetBatchInfo) {
        // 校验推送材料
        OutSourceCompanyResponse outSourceCompanyResponse = this.sftpPushCheck(assetBatchInfo);
        // 批次号
        String batchNo = assetBatchInfo.getBatchNo();
        // 操作人
        SysUserBO sysUserBO = UserContext.get();
        // Sftp文件生成任务
        Runnable runnable = () -> ThreadLocalUtil.wrapperSysUserBO(() -> {
            // 批次下成功的推送Id
            List<Long> allSucSftpRecordIdList = new ArrayList<>();
            // 生成方式
            String generateWay = GenerateWay.MANUAL.getCode();
            try {
                // 推送案件信息
                this.pushCaseInfo(assetBatchInfo, outSourceCompanyResponse, allSucSftpRecordIdList);
                // 推送证据
                this.pushEvidence(assetBatchInfo, outSourceCompanyResponse, true, generateWay, allSucSftpRecordIdList);
            } catch (Exception e) {
                log.error("sftp push error,batchNo:{}", batchNo, e);
                // 失败，则全部推送均失败
                sftpPushRecordManager.updateSftpPushStatusFail(allSucSftpRecordIdList, e.getMessage());
            }
        }, sysUserBO);
        // 异步执行任务
        threadPoolAssetCoreTaskExecutor.execute(() -> {
            try {
                TimeCostUtils.wrapperTimeCost(runnable, "sftp push", batchNo);
            } catch (Exception e) {
                log.error("sftp push error,batchNo:{}", batchNo, e);
            }
        });
        log.debug("sftp push task submit,batchNo:{}", batchNo);
    }

    /**
     * 补推新增的证据材料
     *
     * @param assetBatchInfo 批次
     */
    private void submitBatchSftpPushSupplementEvidence(AssetBatchInfo assetBatchInfo) {
        // 校验推送材料
        OutSourceCompanyResponse outSourceCompanyResponse = this.sftpPushEvidenceCheck(assetBatchInfo);
        // 批次号
        String batchNo = assetBatchInfo.getBatchNo();
        // 操作人
        SysUserBO sysUserBO = UserContext.get();
        // Sftp文件生成任务
        Runnable runnable = () -> ThreadLocalUtil.wrapperSysUserBO(() -> {
            // 批次下成功的推送Id
            List<Long> allSucSftpRecordIdList = new ArrayList<>();
            // 生成方式
            String generateWay = GenerateWay.AUTO.getCode();
            try {
                // 推送证据
                this.pushEvidence(assetBatchInfo, outSourceCompanyResponse, false, generateWay, allSucSftpRecordIdList);
            } catch (Exception e) {
                log.error("supplement evidence sftp push error,batchNo:{}", batchNo, e);
                // 失败，则全部推送均失败
                sftpPushRecordManager.updateSftpPushStatusFail(allSucSftpRecordIdList, e.getMessage());
            }
        }, sysUserBO);
        // 异步执行任务
        threadPoolAssetCoreTaskExecutor.execute(() -> {
            try {
                TimeCostUtils.wrapperTimeCost(runnable, "auto supplement evidence sftp push", batchNo);
            } catch (CjjClientException e) {
                log.warn("supplement evidence sftp push error,batchNo:{}", batchNo, e);
            } catch (Exception e) {
                log.error("supplement evidence sftp push error,batchNo:{}", batchNo, e);
            }
        });
        log.debug("supplement evidence sftp push task submit,batchNo:{}", batchNo);
    }

    /**
     * 推送材料校验
     *
     * @param assetBatchInfo 批次信息
     * @return OutSourceCompanyResponse
     */
    private OutSourceCompanyResponse sftpPushCheck(AssetBatchInfo assetBatchInfo) {
        // 通用校验
        this.sftpPushCommonCheck(assetBatchInfo);
        // 批次号
        String batchNo = assetBatchInfo.getBatchNo();
        // 是否已经有在推送的
        SftpPushRecordExample sftpPushRecordExample = new SftpPushRecordExample();
        sftpPushRecordExample.createCriteria().andBatchNoEqualTo(batchNo).andStatusEqualTo(SftpPushStatus.INIT.getCode());
        int count = sftpPushRecordDAO.countByExample(sftpPushRecordExample);
        if (count > 0) {
            throw new CjjClientException(ResponseCode.SFTP_PUSH_ING_ERROR.getCode(), ResponseCode.SFTP_PUSH_ING_ERROR.getMsg());
        }
        // 校验公司信息
        String companyCode = assetBatchInfo.getCompanyCode();
        return companyManager.getAndCheckCompanyInfoSftp(companyCode);
    }

    /**
     * 证据材料推送校验
     *
     * @param assetBatchInfo 批次信息
     * @return OutSourceCompanyResponse
     */
    private OutSourceCompanyResponse sftpPushEvidenceCheck(AssetBatchInfo assetBatchInfo) {
        // 通用校验
        this.sftpPushCommonCheck(assetBatchInfo);
        // 批次号
        String batchNo = assetBatchInfo.getBatchNo();
        // 是否已经有手工推送的
        SftpPushRecord sftpPushRecord = sftpPushRecordDAO.selectLatestByBatchNo(batchNo);
        if (sftpPushRecord == null) {
            // 推送记录为空，则不推送
            throw new CjjClientException(ResponseCode.AUTO_SFTP_PUSH_ING_ERROR.getCode(), ResponseCode.AUTO_SFTP_PUSH_ING_ERROR.getMsg());
        }
        // 是否已经有在推送的
        String status = sftpPushRecord.getStatus();
        boolean isInPushing = !SftpPushStatus.SUCCESS.getCode().equals(status)
                && !SftpPushStatus.FAIL.getCode().equals(status);
        if (isInPushing) {
            // 最新一条记录为非终态, 无需重复发起推送
            throw new CjjClientException(ResponseCode.SFTP_PUSH_ING_ERROR.getCode(), ResponseCode.SFTP_PUSH_ING_ERROR.getMsg());
        }
        // 校验并获取公司信息
        String companyCode = assetBatchInfo.getCompanyCode();
        return companyManager.getAndCheckCompanyInfoSftp(companyCode);
    }

    /**
     * 推送材料通用校验
     *
     * @param assetBatchInfo 批次信息
     */
    private void sftpPushCommonCheck(AssetBatchInfo assetBatchInfo) {
        // 批次号
        String batchNo = assetBatchInfo.getBatchNo();
        // 批次状态校验
        String batchStatus = assetBatchInfo.getBatchStatus();
        if (!AssetBatchStatus.SOLD.getCode().equals(batchStatus)) {
            throw new CjjClientException(ResponseCode.ASSET_BATCH_SEND_SFTP_STATUS_ERROR.getCode(), ResponseCode.ASSET_BATCH_SEND_SFTP_STATUS_ERROR.getMsg());
        }
        // 案件状态校验
        AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
        assetCaseInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                // 已出让
                .andCaseStatusNotEqualTo(AssetCaseStatus.SOLD.getCode());
        int count = assetCaseInfoDAO.countByExample(assetCaseInfoExample);
        if (count > 0) {
            throw new CjjClientException(ResponseCode.ASSET_BATCH_SEND_SFTP_CASE_STATUS_ERROR.getCode(), ResponseCode.ASSET_BATCH_SEND_SFTP_CASE_STATUS_ERROR.getMsg());
        }
        // 案件打标状态校验
        assetCaseInfoExample.clear();
        assetCaseInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                // 打标成功
                .andTagStatusNotEqualTo(TagStatus.SUCCESS.getCode());
        count = assetCaseInfoDAO.countByExample(assetCaseInfoExample);
        if (count > 0) {
            throw new CjjClientException(ResponseCode.ASSET_BATCH_SEND_SFTP_CASE_TAG_STATUS_ERROR.getCode(), ResponseCode.ASSET_BATCH_SEND_SFTP_CASE_TAG_STATUS_ERROR.getMsg());
        }
    }

    /**
     * 推送案件和还款信息
     *
     * @param assetBatchInfo           批次
     * @param outSourceCompanyResponse 公司信息
     * @param allSucSftpRecordIdList   批次下成功的推送Id
     */
    private void pushCaseInfo(AssetBatchInfo assetBatchInfo, OutSourceCompanyResponse outSourceCompanyResponse, List<Long> allSucSftpRecordIdList) {
        // 批次号
        String batchNo = assetBatchInfo.getBatchNo();
        // 公司名称
        String companyName = outSourceCompanyResponse.getCompanyName();
        // 推送配置
        AssetSftpPushConfig assetSftpPushConfig = configs.getAssetSftpPushConfig();
        // 压缩和Sftp上传最大重试次数
        Integer retryTimes = assetSftpPushConfig.getRetryTimes();
        // 压缩和Sftp上传重试间隔(单位:S)
        Integer retryInterval = assetSftpPushConfig.getRetryInterval();
        // 建立重试机制
        Retryer<Boolean> retryer = RetryerBuilder.<Boolean>newBuilder()
                // 代码异常重试
                .retryIfException()
                // 结果异常重试
                .retryIfResult(result -> !result)
                // 停止策略
                .withStopStrategy(StopStrategies.stopAfterAttempt(retryTimes))
                // 等待策略
                .withWaitStrategy(WaitStrategies.randomWait(retryInterval, TimeUnit.SECONDS))
                .build();
        // 文件前缀
        // 案件信息文件名称前缀
        String caseInfoFileNamePrefix = assetSftpPushConfig.getCaseInfoFileNamePrefix();
        // 还款信息文件名称前缀
        String repayInfoFileNamePrefix = assetSftpPushConfig.getRepayInfoFileNamePrefix();
        // 案件(案件、还款)Zip文件名称前缀
        String caseZipFileNamePrefix = assetSftpPushConfig.getCaseZipFileNamePrefix();
        // 文件路径
        // 案件(案件、还款)信息本地路径
        String caseLocalFolderTmp = Constants.TMP_ASSET_CASE_FOLDER + batchNo + SEPARATOR + StringConvertUtil.getUUID() + SEPARATOR;
        // 案件(案件、还款)压缩包sftp文件路径
        String zipFileSftpPath = outSourceCompanyResponse.getSftpPath() + SEPARATOR + batchNo;
        // 单个推送包数量：案件(案件、还款)材料文件分包大小
        int limit = assetSftpPushConfig.getCaseZipFileBatchSize();
        // 获取数据
        List<String> uidByBatchList = assetCaseMergeInfoDAO.selectUidByBatchNoAndCaseStatusAndTagStatus(batchNo, AssetCaseStatus.SOLD.getCode(), TagStatus.SUCCESS.getCode());
        // By Uid分组
        List<List<String>> uidPartitionList = Lists.partition(uidByBatchList, limit);
        // 分批推送，避免文件过大
        List<AssetCaseInfoCsvBO> assetCaseInfoCsvBoList;
        List<AssetRepayInfoCsvBO> assetRepayInfoCsvBOList;
        File caseInfoCsvFile;
        File repayInfoCsvFile;
        Long sftpPushRecordId;
        for (List<String> uidItemList : uidPartitionList) {
            // 初始化Sftp推送
            sftpPushRecordId = sftpPushRecordManager.initSftpPushStatus(assetBatchInfo, DownLoadWay.SFTP.getCode(), GenerateWay.MANUAL.getCode());
            try {
                // 获取当前包下的案件
                assetCaseInfoCsvBoList = this.getAssetCaseInfoCsvBo(batchNo, uidItemList, AssetCaseStatus.SOLD.getCode(), TagStatus.SUCCESS.getCode());
                // 获取当前包下的还款信息
                assetRepayInfoCsvBOList = this.getAssetRepayInfoCsvBo(batchNo, uidItemList, AssetCaseStatus.SOLD.getCode(), TagStatus.SUCCESS.getCode());
                // 生产csv文件名称：案件+还款信息
                String caseInfoFileName = caseInfoFileNamePrefix + OldDateUtil.convert2Str(new Date(), OldDateUtil.YMDHMS) + companyName + RandomUtil.randomNumbers(4) + ".csv";
                String repayInfoFileName = repayInfoFileNamePrefix + OldDateUtil.convert2Str(new Date(), OldDateUtil.YMDHMS) + companyName + RandomUtil.randomNumbers(4) + ".csv";
                // 生成csv文件:案件信息
                caseInfoCsvFile = new File(caseLocalFolderTmp + caseInfoFileName);
                // 生成csv文件:还款信息
                repayInfoCsvFile = new File(caseLocalFolderTmp + repayInfoFileName);
                // 生成csv:案件信息
                EasyExcelUtil.createCsv(FileUtils.openOutputStream(caseInfoCsvFile), AssetCaseInfoCsvBO.class, assetCaseInfoCsvBoList);
                // 生成csv:还款信息
                EasyExcelUtil.createCsv(FileUtils.openOutputStream(repayInfoCsvFile), AssetRepayInfoCsvBO.class, assetRepayInfoCsvBOList);
                // 生成密码
                String pwd = RandomUtil.randomString(PWD_CODE, 10);
                // 两个csv加密压缩
                List<File> fileList = new ArrayList<>(2);
                fileList.add(caseInfoCsvFile);
                fileList.add(repayInfoCsvFile);
                // 压缩包文件名称：案件材料+20240101121012+xx公司+1234.zip
                String zipFileName = caseZipFileNamePrefix + OldDateUtil.convert2Str(new Date(), OldDateUtil.YMDHMS) + companyName + RandomUtil.randomNumbers(4) + ".zip";
                // 压缩文件本地全路径
                String zipFileLocalFullPath = caseLocalFolderTmp + zipFileName;
                // Zip加密
                retryer.call(() -> Zip4jUtil.zipFilesWithPassword(fileList, zipFileLocalFullPath, pwd));
                log.debug("pushCaseInfo zip suc,batchNo:{},zipFileLocalFullPath:{},pwd:{}", batchNo, zipFileLocalFullPath, pwd);
                // 上传sftp
                retryer.call(() -> this.uploadFileToSftp(outSourceCompanyResponse, zipFileLocalFullPath, zipFileSftpPath, zipFileName));
                log.debug("pushCaseInfo sftp upload suc,batchNo:{},zipFileSftpPath:{}", batchNo, zipFileSftpPath);
                // 发送邮件
                this.sendEmail(outSourceCompanyResponse, zipFileName, pwd);
                // 更新推送状态
                sftpPushRecordManager.updateSftpPushStatusSuc(sftpPushRecordId, zipFileName, zipFileSftpPath, pwd);
                // 清理本地文件
                try {
                    // 删除案件材料本地文件夹下所有文件
                    FileUtils.deleteDirectory(new File(caseLocalFolderTmp));
                    log.debug("pushCaseInfo delete local tmp file,batchNo:{},caseLocalFolderTmp:{}", batchNo, caseLocalFolderTmp);
                } catch (Exception e) {
                    log.error("pushCaseInfo delete local tmp file error,batchNo:{},caseLocalFolderTmp:{}", batchNo, caseLocalFolderTmp, e);
                }
                // 添加到成功队列
                allSucSftpRecordIdList.add(sftpPushRecordId);
            } catch (CjjClientException e) {
                log.error("sftp pushEvidence error,batchNo:{}", batchNo, e);
                // 更新推送状态
                sftpPushRecordManager.updateSftpPushStatusFail(sftpPushRecordId, e.getMessage());
                throw e;
            } catch (Exception e) {
                log.error("sftp pushEvidence error,batchNo:{}", batchNo, e);
                // 更新推送状态
                sftpPushRecordManager.updateSftpPushStatusFail(sftpPushRecordId, "SFTP推送失败");
                // 抛出异常
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "SFTP推送失败");
            }
        }
    }

    /**
     * 推送证据材料
     *
     * @param assetBatchInfo           批次
     * @param outSourceCompanyResponse 公司
     * @param pushAll                  是否推送所有：true 是 false 否
     * @param generateWay              生成方式
     * @param allSucSftpRecordIdList   批次下成功的推送Id
     */
    private void pushEvidence(AssetBatchInfo assetBatchInfo,
                              OutSourceCompanyResponse outSourceCompanyResponse,
                              boolean pushAll,
                              String generateWay,
                              List<Long> allSucSftpRecordIdList) {
        // 批次号
        String batchNo = assetBatchInfo.getBatchNo();
        // 批次下的Uid
        List<String> uidByBatchList = assetEvidenceInfoDAO.selectUidByBatchNoAndCaseStatusAndTagStatus(batchNo,
                AssetCaseStatus.SOLD.getCode(),
                TagStatus.SUCCESS.getCode(),
                pushAll ? null : CommonFlag.NO.name()
        );
        if (CollectionUtils.isEmpty(uidByBatchList)) {
            log.debug("pushEvidence has no uid,batchNo:{}", batchNo);
            return;
        }
        // 公司名称
        String companyName = outSourceCompanyResponse.getCompanyName();
        // sftp配置
        AssetSftpPushConfig assetSftpPushConfig = configs.getAssetSftpPushConfig();
        // 压缩和Sftp上传最大重试次数
        Integer retryTimes = assetSftpPushConfig.getRetryTimes();
        // 压缩和Sftp上传重试间隔(单位:S)
        Integer retryInterval = assetSftpPushConfig.getRetryInterval();
        // 建立重试机制
        Retryer<Boolean> retryer = RetryerBuilder.<Boolean>newBuilder()
                // 代码异常重试
                .retryIfException()
                // 结果异常重试
                .retryIfResult(result -> !result)
                // 停止策略
                .withStopStrategy(StopStrategies.stopAfterAttempt(retryTimes))
                // 等待策略
                .withWaitStrategy(WaitStrategies.randomWait(retryInterval, TimeUnit.SECONDS))
                .build();
        // 文件前缀
        // 证据材料Zip文件名称前缀
        String evidenceZipFileNamePrefix = assetSftpPushConfig.getEvidenceZipFileNamePrefix();
        // 文件路径
        // 证据材料本地路径
        String evidenceLocalFolderTmp = Constants.TMP_ASSET_EVIDENCE_FOLDER + batchNo + SEPARATOR + StringConvertUtil.getUUID() + SEPARATOR;
        // 证据材料压缩包sftp文件路径
        String zipFileSftpPath = outSourceCompanyResponse.getSftpPath() + SEPARATOR + batchNo;
        // 单个推送包数量：证据材料文件分包大小
        int limit = assetSftpPushConfig.getEvidenceZipFileBatchSize();
        // By Uid分组
        List<List<String>> uidPartitionList = Lists.partition(uidByBatchList, limit);
        // 分批推送，避免文件过大
        List<AssetEvidenceSftpInfoBO> assetEvidenceInfoList;
        // 证据材料文件下载ForkJoinPool的池子大小（n*Cpu核心数）
        int evidenceDownloadCpuCoreMultiple = assetSftpPushConfig.getEvidenceDownloadCpuCoreMultiple();
        // 创建ForkJoinPool
        ForkJoinPool forkJoinPool = new ForkJoinPool(Runtime.getRuntime().availableProcessors() * evidenceDownloadCpuCoreMultiple);
        try {
            for (List<String> uidItemList : uidPartitionList) {
                // 初始化Sftp推送
                Long sftpPushRecordId = sftpPushRecordManager.initSftpPushStatus(assetBatchInfo, DownLoadWay.SFTP.getCode(), generateWay);
                try {
                    // 获取指定Uid的数据
                    assetEvidenceInfoList = assetEvidenceInfoDAO.selectByBatchNoAndCaseStatusAndTagStatus(batchNo,
                            uidItemList,
                            AssetCaseStatus.SOLD.getCode(),
                            TagStatus.SUCCESS.getCode(),
                            pushAll ? null : CommonFlag.NO.name()
                    );
                    if (CollectionUtils.isEmpty(assetEvidenceInfoList)) {
                        log.debug("pushEvidence has no evidence,uidList:{}", uidItemList);
                        // 更新推送状态
                        sftpPushRecordManager.updateSftpPushStatusFail(sftpPushRecordId, "未查询到对应案件下的证据材料数据，请检查数据后补偿！");
                        continue;
                    }
                    // 下载当前包下，所有文件
                    this.downloadEvidence(batchNo, assetEvidenceInfoList, evidenceLocalFolderTmp, forkJoinPool);
                    // 生成密码
                    String pwd = RandomUtil.randomString(PWD_CODE, 10);
                    // 压缩文件名称：证据材料+20240101121012+xx公司+1234.zip
                    String zipFileName = evidenceZipFileNamePrefix + OldDateUtil.convert2Str(new Date(), OldDateUtil.YMDHMS)
                            + companyName + RandomUtil.randomNumbers(4) + Constants.ZIP;
                    // 压缩文件本地全路径
                    String zipFileLocalFullPath = evidenceLocalFolderTmp + zipFileName;
                    // Zip加密
                    retryer.call(() -> Zip4jUtil.zipFolderWithPassword(new File(evidenceLocalFolderTmp), zipFileLocalFullPath, pwd));
                    log.debug("pushEvidence zip suc,batchNo:{},zipFileLocalFullPath:{},pwd:{}", batchNo, zipFileLocalFullPath, pwd);
                    // 上传sftp
                    retryer.call(() -> this.uploadFileToSftp(outSourceCompanyResponse, zipFileLocalFullPath, zipFileSftpPath, zipFileName));
                    log.debug("pushEvidence sftp upload suc,batchNo:{},zipFileSftpPath:{}", batchNo, zipFileSftpPath);
                    // 发送邮件
                    this.sendEmail(outSourceCompanyResponse, zipFileName, pwd);
                    // 更新推送状态
                    sftpPushRecordManager.updateSftpPushStatusSuc(sftpPushRecordId, zipFileName, zipFileSftpPath, pwd);
                    // 清理本地文件
                    try {
                        // 删除证据材料本地文件夹下所有文件
                        FileUtils.deleteDirectory(new File(evidenceLocalFolderTmp));
                        // 删除压缩包
                        FileUtils.deleteQuietly(new File(zipFileLocalFullPath));
                        log.debug("pushEvidence delete local tmp file suc,batchNo:{},evidenceLocalFolderTmp:{}", batchNo, evidenceLocalFolderTmp);
                    } catch (Exception e) {
                        log.error("pushEvidence delete local tmp file error,batchNo:{}", batchNo, e);
                    }
                    // 更新证件材料推送完成
                    List<Long> assetEvidenceInfoIdList = assetEvidenceInfoList.stream().map(AssetEvidenceSftpInfoBO::getId).collect(Collectors.toList());
                    this.updateEvidenceSftpSend(batchNo, assetEvidenceInfoIdList);
                    // 添加到成功队列
                    allSucSftpRecordIdList.add(sftpPushRecordId);
                } catch (CjjClientException e) {
                    log.error("sftp pushEvidence error,batchNo:{}", batchNo, e);
                    // 更新推送状态
                    sftpPushRecordManager.updateSftpPushStatusFail(sftpPushRecordId, e.getMessage());
                    // 抛出异常
                    throw e;
                } catch (Exception e) {
                    log.error("sftp pushEvidence error,batchNo:{}", batchNo, e);
                    // 更新推送状态
                    sftpPushRecordManager.updateSftpPushStatusFail(sftpPushRecordId, "SFTP推送失败");
                    // 抛出异常
                    throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "SFTP推送失败");
                }
            }
        } finally {
            // 关闭线程池
            forkJoinPool.shutdown();
        }
    }

    /**
     * 下载推送证据材料
     *
     * @param batchNo                批次号
     * @param assetEvidenceInfoList  证据材料
     * @param evidenceLocalFolderTmp 证据材料根目录
     * @param forkJoinPool           forkJoinPool
     */
    private void downloadEvidence(String batchNo, List<AssetEvidenceSftpInfoBO> assetEvidenceInfoList,
                                  String evidenceLocalFolderTmp, ForkJoinPool forkJoinPool) {
        // 按Uid汇总数据
        Map<String, List<AssetEvidenceSftpInfoBO>> assetEvidenceInfoByUidMap = assetEvidenceInfoList.stream()
                .collect(Collectors.groupingBy(AssetEvidenceSftpInfoBO::getUid));
        Collection<List<AssetEvidenceSftpInfoBO>> assetEvidenceSftpInfoBoList = assetEvidenceInfoByUidMap.values();
        // 并行执行
        ForkJoinTask<?> forkJoinTask = forkJoinPool.submit(() -> assetEvidenceSftpInfoBoList.parallelStream()
                .forEach(listGroupByUid -> {
                    try {
                        AssetEvidenceSftpInfoBO assetEvidenceSftpInfoBO = listGroupByUid.get(0);
                        String uid = assetEvidenceSftpInfoBO.getUid();
                        log.debug("downloadEvidenceByUid,batchNo:{},uid:{},forkJoin thread name:{}", batchNo, uid, Thread.currentThread().getName());
                        // bY 客户维度规整文件
                        this.downloadEvidenceByUid(listGroupByUid, evidenceLocalFolderTmp);
                    } catch (Exception e) {
                        log.error("download evidence error,batchNo:{},uidList:{}", batchNo, JsonUtil.writeValueAsString(listGroupByUid), e);
                    }
                })
        );
        // 等待所有任务执行完成
        forkJoinTask.join();
    }

    /**
     * by uid 证据下载并按照目录要求规整
     * 一级目录：{客户uid}-{客户姓名}
     * 身份证正面
     * 身份证反面
     * 二级目录：{订单号}
     * 借款合同
     * 担保合同
     * 放款凭证
     * 代偿凭证
     * 订单的文件类型重复的名称按序号区分，身份证正反面不需要
     *
     * @param assetEvidenceInfoList assetEvidenceInfoList
     * @param dir                   the dir
     * @throws IOException the io exception
     */
    private void downloadEvidenceByUid(List<AssetEvidenceSftpInfoBO> assetEvidenceInfoList, String dir) throws IOException {
        // 获取文件类型和订单号对应关系
        Map<String, Integer> assetEvidenceFileTypeCountMap = new HashMap<>();
        for (AssetEvidenceSftpInfoBO assetEvidenceInfo : assetEvidenceInfoList) {
            assetEvidenceFileTypeCountMap.put(assetEvidenceInfo.getFileType() + assetEvidenceInfo.getOrderNo(), 0);
        }
        for (AssetEvidenceSftpInfoBO assetEvidenceInfo : assetEvidenceInfoList) {
            // 校验数据合法性
            if (!this.checkAssetEvidenceInfo(assetEvidenceInfo)) {
                continue;
            }
            // 获取文件类型
            AssetEvidenceFileType assetEvidenceFileType = AssetEvidenceFileType.getByCode(assetEvidenceInfo.getFileType());
            if (Objects.isNull(assetEvidenceFileType)) {
                continue;
            }
            String countKey = assetEvidenceInfo.getFileType() + assetEvidenceInfo.getOrderNo();
            // 获取文件路径
            Integer rank = assetEvidenceFileTypeCountMap.get(countKey);
            String evidencePath = this.getEvidencePath(assetEvidenceFileType, assetEvidenceInfo.getOrderNo(), rank);
            if (StringUtils.isBlank(evidencePath)) {
                continue;
            }
            rank++;
            assetEvidenceFileTypeCountMap.put(countKey, rank);

            // 下载文件
            String cusNam = assetEvidenceInfo.getCusNam();
            String fileFullPath = dir + assetEvidenceInfo.getUid() + "-" + cusNam + SEPARATOR + evidencePath;
            InputStream inputStream = ossManager.tryDownloadFile(HUAN_BEI, assetEvidenceInfo.getOssBukNam(), assetEvidenceInfo.getOssUrl());
            FileUtils.copyInputStreamToFile(inputStream, new File(fileFullPath));
        }
    }

    /**
     * 检查证据下载信息是否完整
     *
     * @param assetEvidenceInfo assetEvidenceInfo
     * @return boolean
     */
    private boolean checkAssetEvidenceInfo(AssetEvidenceSftpInfoBO assetEvidenceInfo) {
        String fileType = assetEvidenceInfo.getFileType();
        if (Objects.isNull(AssetEvidenceFileType.getByCode(fileType))) {
            return false;
        }
        return !StringUtils.isBlank(assetEvidenceInfo.getUid())
                && !StringUtils.isBlank(assetEvidenceInfo.getCusNam())
                && !StringUtils.isBlank(assetEvidenceInfo.getOrderNo())
                && !StringUtils.isBlank(assetEvidenceInfo.getOssBukNam())
                && !StringUtils.isBlank(assetEvidenceInfo.getOssUrl());
    }

    /**
     * 获取本地文件地址
     *
     * @param assetEvidenceFileType assetEvidenceFileType
     * @param orderNo               the order no
     * @param rank                  the rank
     * @return the evidence path
     */
    private String getEvidencePath(AssetEvidenceFileType assetEvidenceFileType, String orderNo, Integer rank) {
        String rankStr = rank == 0 ? "" : "-" + rank;
        if (USER_DIM.equals(assetEvidenceFileType.getDim())) {
            return SEPARATOR + assetEvidenceFileType.getDesc() + rankStr + ".jpg";
        }
        if (ORDER_DIM.equals(assetEvidenceFileType.getDim())) {
            return SEPARATOR + orderNo + SEPARATOR + assetEvidenceFileType.getDesc() + "-" + orderNo + rankStr + ".pdf";
        }
        return null;
    }

    /**
     * 将文件推送公司sftp
     *
     * @param outSourceCompanyResponse outSourceCompanyResponse
     * @param localFileFullPath        本地文件全路径
     * @param remoteFilePath           远程文件路径
     * @param fileName                 文件名称
     * @return boolean true：推送成功，false：推送失败
     * @throws CjjClientException 推送失败时，抛出异常
     */
    private boolean uploadFileToSftp(OutSourceCompanyResponse outSourceCompanyResponse, String localFileFullPath,
                                     String remoteFilePath, String fileName) {
        // 获取sftp连接信息
        SftpServer sftpServer = SftpServer.builder()
                .host(outSourceCompanyResponse.getSftpHost())
                .port(Integer.parseInt(outSourceCompanyResponse.getSftpPort()))
                .username(outSourceCompanyResponse.getSftpAccount())
                .password(outSourceCompanyResponse.getSftpPassword())
                .build();
        // 上传文件
        SFTPUtil sftpUtil = new SFTPUtil(sftpServer);
        try {
            // 登录
            sftpUtil.login();
            // 上传文件
            return sftpUtil.uploadWithBreakContinue(localFileFullPath, remoteFilePath, fileName);
        } catch (Exception e) {
            log.error("sftpUtil upload file error,localFileFullPath:{}", localFileFullPath, e);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "ZIP上传失败");
        } finally {
            // 登出
            sftpUtil.logout();
        }
    }

    /**
     * 发送邮件通知
     */
    private void sendEmail(OutSourceCompanyResponse outSourceCompanyResponse, String zipFileName, String password) {
        AssetSftpPushConfig assetSftpPushConfig = configs.getAssetSftpPushConfig();
        // 发邮件
        SendEmailMsgReq sendEmailMsgReq = new SendEmailMsgReq();
        sendEmailMsgReq.setEmail(outSourceCompanyResponse.getContactEmail());
        sendEmailMsgReq.setTrigger(assetSftpPushConfig.getEmailTrigger());
        sendEmailMsgReq.setUid(assetSftpPushConfig.getDefaultId());
        sendEmailMsgReq.setSupplierName(outSourceCompanyResponse.getCompanyName());
        sendEmailMsgReq.setZipName(zipFileName);
        sendEmailMsgReq.setPassword(password);
        log.debug("sendEmail-start : {}", sendEmailMsgReq);
        rabbitTemplate.convertAndSend(assetSftpPushConfig.getEmailExchange(), null, JSON.toJSONString(sendEmailMsgReq));
        log.debug("sendEmail-end : {}", sendEmailMsgReq);
    }

    /**
     * 更新证据材料Sftp推送标记
     *
     * @param batchNo                 批次号
     * @param assetEvidenceInfoIdList 证据材料Id
     */
    private void updateEvidenceSftpSend(String batchNo, List<Long> assetEvidenceInfoIdList) {
        // 操作人
        SysUserBO sysUserBO = UserContext.get();
        String operatorName = sysUserBO == null ? Constants.SYSTEM : sysUserBO.getRealName();
        // 更新标记
        AssetEvidenceInfo assetEvidenceInfo = new AssetEvidenceInfo();
        assetEvidenceInfo.setSftpSend(CommonFlag.YES.name());
        assetEvidenceInfo.setUpdatedBy(operatorName);
        // 条件
        AssetEvidenceInfoExample assetEvidenceInfoExample = new AssetEvidenceInfoExample();
        assetEvidenceInfoExample.createCriteria()
                .andIdIn(assetEvidenceInfoIdList)
                .andSftpSendEqualTo(CommonFlag.NO.name());
        int row = assetEvidenceInfoDAO.updateByExampleSelective(assetEvidenceInfo, assetEvidenceInfoExample);
        log.debug("update evidence sftpSend suc,batchNo:{},size:{},row:{}", batchNo, assetEvidenceInfoIdList.size(), row);
    }

    /**
     * 获取推送的案件信息
     *
     * @param batchNo    批次号
     * @param uidList    uid
     * @param caseStatus 案件状态
     * @param tagStatus  打标状态
     * @return List<AssetCaseInfoCsvBO>
     */
    private List<AssetCaseInfoCsvBO> getAssetCaseInfoCsvBo(String batchNo, List<String> uidList, String caseStatus, String tagStatus) {
        List<AssetCaseMergeInfo> assetCaseMergeInfoList = assetCaseMergeInfoDAO.selectByBatchNoAndCaseStatusAndTagStatus(batchNo, uidList,
                caseStatus, tagStatus);
        if (CollectionUtils.isEmpty(assetCaseMergeInfoList)) {
            return new ArrayList<>();
        }
        return assetCaseMergeInfoList.stream()
                .map(assetCaseMergeInfo -> {
                    // 转换为导出对象
                    AssetCaseInfoCsvBO assetCaseInfoCsvVo = assetCaseInfoConverter.assetCaseMergeInfo2AssetCaseInfoCsvBo(assetCaseMergeInfo);
                    // 债权主体
                    String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(assetCaseMergeInfo.getSubMai());
                    assetCaseInfoCsvVo.setSubMai(transferSubjectDesc);
                    return assetCaseInfoCsvVo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 获取推送的分期计划信息
     *
     * @param batchNo    批次号
     * @param uidList    uid
     * @param caseStatus 案件状态
     * @param tagStatus  打标状态
     * @return List<AssetRepayInfoCsvBO>
     */
    private List<AssetRepayInfoCsvBO> getAssetRepayInfoCsvBo(String batchNo, List<String> uidList, String caseStatus, String tagStatus) {
        List<AssetRepayInfo> assetRepayInfoList = assetRepayInfoDAO.selectByBatchNoAndCaseStatusAndTagStatus(batchNo, uidList, caseStatus, tagStatus);
        if (CollectionUtils.isEmpty(assetRepayInfoList)) {
            return new ArrayList<>();
        }
        return assetRepayInfoList.stream().map(assetRepayInfoConverter::assetRepayInfo2AssetRepayInfoCsvBo).collect(Collectors.toList());
    }

}
