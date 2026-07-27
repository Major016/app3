package cn.caijiajia.themis.application.service.law;

import cn.caijiajia.aresplus.dto.req.outsource.OutSourceCompanyRequest;
import cn.caijiajia.aresplus.dto.resp.outsource.OutSourceCompanyResponse;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.themis.application.converter.law.LawCaseInfoConverter;
import cn.caijiajia.themis.application.converter.law.LawRepayInfoConverter;
import cn.caijiajia.themis.application.manager.file.OssManager;
import cn.caijiajia.themis.application.manager.general.SftpPushRecordManager;
import cn.caijiajia.themis.application.service.general.TransferSubjectService;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.*;
import cn.caijiajia.themis.domain.config.LawSftpPushConfig;
import cn.caijiajia.themis.domain.config.OssConfig;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.constant.ThreadPoolConstants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.domain.law.LawEvidenceSftpInfoBO;
import cn.caijiajia.themis.domain.system.SftpServer;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.law.LawCaseInfoQueryReq;
import cn.caijiajia.themis.dto.req.system.SendEmailMsgReq;
import cn.caijiajia.themis.dto.vo.law.LawCaseInfoCsvVo;
import cn.caijiajia.themis.dto.vo.law.LawRepayInfoCsvVo;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.*;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawBatchInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseInfoExample;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseMergeInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawRepayInfo;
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
import java.io.*;
import java.util.*;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinTask;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.caijiajia.themis.domain.constant.Constants.*;

/**
 * The type Law sftp push service.
 *
 * @Author dengyuanshuai
 * @Description 批次法诉材料sftp推送服务
 * @Date 2023 /9/11
 */
@Slf4j
@Service
public class LawSftpPushService {
    @Resource
    private SftpPushRecordDAO sftpPushRecordDAO;
    @Resource
    private LawCaseMergeInfoDAO lawCaseMergeInfoDAO;
    @Resource
    private LawRepayInfoDAO lawRepayInfoDAO;
    @Resource
    private LawBatchInfoDAO lawBatchInfoDAO;
    @Resource
    private LawCaseInfoDAO lawCaseInfoDAO;
    @Resource
    private LawEvidenceInfoDAO lawEvidenceInfoDAO;
    @Resource
    private TransferSubjectService transferSubjectService;
    @Resource
    protected OssManager ossManager;
    @Resource
    private SftpPushRecordManager sftpPushRecordManager;
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;
    @Resource
    private LawCaseInfoConverter lawCaseInfoConverter;
    @Resource
    private LawRepayInfoConverter lawRepayInfoConverter;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private Configs configs;
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;
    @Resource(name = ThreadPoolConstants.THEMIS_CORE_EXECUTOR)
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    /**
     * 推送诉讼材料
     *
     * @param batchNo      the batch no
     */
    public void lawSftpPushByBatchNo(String batchNo) {
        // 批次信息校验
        LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(batchNo);
        if (lawBatchInfo == null) {
            log.info("批次信息为空,batchNo:{}", batchNo);
            throw new CjjClientException(ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        //判断公司信息
        OutSourceCompanyRequest req = new OutSourceCompanyRequest();
        req.setCompanyCode(lawBatchInfo.getCompanyCode());
        OutSourceCompanyResponse outSourceCompanyResponse = aresPlusFeignClient.getCompany(req);
        if (Objects.isNull(outSourceCompanyResponse)) {
            throw new CjjClientException(ResponseCode.SFTP_PUSH_GET_COMPANY_INFO_EMPTY_ERROR.getCode(), ResponseCode.SFTP_PUSH_GET_COMPANY_INFO_EMPTY_ERROR.getMsg());
        }
        String checkCompanyInfoMsg = checkCompanyInfo(outSourceCompanyResponse);
        if (StringUtils.isNotBlank(checkCompanyInfoMsg)) {
            log.error("公司信息校验异常，outSourceCompanyResponse:{},checkCompanyInfoMsg:{}", outSourceCompanyResponse, checkCompanyInfoMsg);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), checkCompanyInfoMsg);
        }

        //判断案件信息是否都是委案中
        LawCaseInfoExample lawCaseInfoExample = new LawCaseInfoExample();
        lawCaseInfoExample.createCriteria().andBatchNoEqualTo(batchNo).andCaseStatusNotEqualTo(LawCaseStatus.ENTRUSTED.getCode());
        int count = lawCaseInfoDAO.countByExample(lawCaseInfoExample);
        if(count>0){
            throw new CjjClientException(ResponseCode.CASE_STATUS_ERROR.getCode(), ResponseCode.CASE_STATUS_ERROR.getMsg());
        }
        //更新信息
        LawBatchInfo updateLawBatchInfo = new LawBatchInfo();
        updateLawBatchInfo.setId(lawBatchInfo.getId());
        updateLawBatchInfo.setPushFileStatus(1);
        lawBatchInfoDAO.updateByPrimaryKeySelective(updateLawBatchInfo);
        //推送文件
        this.manualSftpPushAsync(lawBatchInfo);
    }

    /**
     * 异步推送诉讼材料
     *
     * @param lawBatchInfo 批次信息
     */
    public void manualSftpPushAsync(LawBatchInfo lawBatchInfo) {
        String batchNo = lawBatchInfo.getBatchNo();
        // 操作人
        SysUserBO sysUserBO = UserContext.get();
        Runnable runnable = () -> ThreadLocalUtil.wrapperSysUserBO(() -> {
            try {
                this.manualSftpPush(lawBatchInfo);
            } catch (Exception e) {
                log.error("sftp push error,batchNo:{}", batchNo, e);
            }
        }, sysUserBO);
        // 异步执行任务
        threadPoolTaskExecutor.execute(() -> {
            try {
                TimeCostUtils.wrapperTimeCost(runnable, "sftp push", batchNo);
            } catch (Exception e) {
                log.error("sftp push error,batchNo:{}", batchNo, e);
            }
        });
    }

    /**
     * 推送诉讼材料
     *
     * @param lawBatchInfo 批次
     */
    public void manualSftpPush(LawBatchInfo lawBatchInfo) {
        String companyCode = lawBatchInfo.getCompanyCode();
        // 获取公司信息
        OutSourceCompanyRequest req = new OutSourceCompanyRequest();
        req.setCompanyCode(companyCode);
        OutSourceCompanyResponse outSourceCompanyResponse = aresPlusFeignClient.getCompany(req);
        String checkCompanyInfoMsg = checkCompanyInfo(outSourceCompanyResponse);
        if (StringUtils.isNotBlank(checkCompanyInfoMsg)) {
            log.error("公司信息校验异常，outSourceCompanyResponse:{},checkCompanyInfoMsg:{}", outSourceCompanyResponse, checkCompanyInfoMsg);
            return;
        }
        // 推送案件信息和证据
        this.manualPushCaseInfo(lawBatchInfo, outSourceCompanyResponse);
        this.manualPushEvidence(lawBatchInfo, outSourceCompanyResponse);
    }

    /**
     * 推送证据材料
     *
     * @param lawBatchInfo             批次号
     * @param outSourceCompanyResponse the out source company response
     */
    private void manualPushEvidence(LawBatchInfo lawBatchInfo, OutSourceCompanyResponse outSourceCompanyResponse) {
        LawSftpPushConfig lawSftpPushConfig = configs.getLawSftpPushConfig();
        String companyName = outSourceCompanyResponse.getCompanyName();
        String batchNo = lawBatchInfo.getBatchNo();
        //获取数据
        List<LawEvidenceSftpInfoBO> lawEvidenceInfoList = lawEvidenceInfoDAO.selectByBatchNoAndCaseStatusAndTagStatus(batchNo,
                Arrays.asList( LawCaseStatus.ENTRUSTED.getCode()),
                TagStatus.SUCCESS.getCode());
        if (CollectionUtils.isEmpty(lawEvidenceInfoList)) {
            log.info("pushEvidence 获取数据为空");
            return;
        }

        Map<String, List<LawEvidenceSftpInfoBO>> lawEvidenceInfoMap = lawEvidenceInfoList.stream().collect(Collectors.groupingBy(LawEvidenceSftpInfoBO::getUid));
        int limit = lawSftpPushConfig.getEvidenceZipFileBatchSize();
        String evidenceFolderTmp = Constants.TMP_LAW_EVIDENCE_FOLDER + batchNo;
        // 分批推送，避免文件过大
        List<List<LawEvidenceSftpInfoBO>> lawEvidenceInfoUidList = lawEvidenceInfoMap.entrySet().stream().map(Map.Entry::getValue).collect(Collectors.toList());
        List<List<List<LawEvidenceSftpInfoBO>>> lawEvidenceInfoUidPartitionList = Lists.partition(lawEvidenceInfoUidList, limit);
        for (List<List<LawEvidenceSftpInfoBO>> lists : lawEvidenceInfoUidPartitionList) {
            for (List<LawEvidenceSftpInfoBO> list : lists) {
                try {
                    // bY 客户维度规整文件
                    downloadEvidenceByUid(list, evidenceFolderTmp);
                } catch (Exception e) {
                    log.error("pushEvidence下载证据异常");
                }
            }
            // 密码
            String pwd = RandomUtil.randomString(PWD_CODE, 10);
            // 压缩文件
            String zipFileName = lawSftpPushConfig.getEvidenceZipPrefix() + OldDateUtil.convert2Str(new Date(), OldDateUtil.YMDHMS) + companyName + RandomUtil.randomNumbers(4) + ".zip";
            String zipFilePath = Constants.TMP_LAW_EVIDENCE_FOLDER + zipFileName;
            Zip4jUtil.zipFolderWithPassword(new File(evidenceFolderTmp), zipFilePath, pwd);
            log.info("pushEvidence 压缩文件{} pwd{}", zipFilePath, pwd);

            String sftpPath = outSourceCompanyResponse.getSftpPath() + SEPARATOR + batchNo;
            Long sftpPushRecordId = sftpPushRecordManager.initManualSftpPushStatus(lawBatchInfo, DownLoadWay.SFTP.getCode(), GenerateWay.MANUAL.getCode());
            try {
                // 上传sftp
                uploadFileCompanySftp(outSourceCompanyResponse, zipFilePath, sftpPath);
                log.info("pushEvidence 上传的sftp文件路径：{} 文件名：{} pwd: {}", sftpPath, zipFileName, pwd);
                // 发送邮件
                sendEmail(outSourceCompanyResponse, zipFileName, pwd);
                sftpPushRecordManager.updateSftpPushStatusSuc(sftpPushRecordId, zipFileName, sftpPath, pwd);
            }catch (Exception e){
                sftpPushRecordManager.updateSftpPushStatusFail(sftpPushRecordId, e.getMessage());
                log.error("pushCaseInfo 上次失败 {}", e.getMessage());
            }
            //清理本地文件
            try {
                log.info("pushEvidence 清理本次临时文件夹 {}", evidenceFolderTmp);
                FileUtils.deleteDirectory(new File(evidenceFolderTmp));
                FileUtils.deleteQuietly(new File(zipFilePath));
            } catch (Exception e) {
                log.error("pushEvidence 清理本次临时文件夹异常 {}", e.getMessage());
            }
        }
    }

    /**
     * 材料打包下载
     *
     * @param req                req
     * @param lawCaseInfoExample lawCaseInfoExample
     */
    public void batchOssPush(LawCaseInfoQueryReq req, LawCaseInfoExample lawCaseInfoExample) {
        // 必填
        String batchNo = req.getBatchNo();
        if (StringUtils.isBlank(batchNo)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "批次号必填");
        }
        // 查询案件
        int count = lawCaseInfoDAO.countByExample(lawCaseInfoExample);
        if (count == 0) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "未查询到数据");
        }
        // 案件清单不超过n条
        final int maxLimit = 100;
        if (count > maxLimit) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "案件清单不超过" + maxLimit + "条");
        }
        // 推送
        this.batchOssPush(batchNo, lawCaseInfoExample);
    }

    /**
     * 材料打包下载
     *
     * @param batchNo            batchNo
     * @param lawCaseInfoExample lawCaseInfoExample
     */
    public void batchOssPush(String batchNo, LawCaseInfoExample lawCaseInfoExample) {
        // 操作人
        SysUserBO sysUserBO = UserContext.get();
        // Sftp文件生成任务
        Runnable runnable = () -> ThreadLocalUtil.wrapperSysUserBO(() -> {
            // 操作人
            Long userId = sysUserBO.getUserId();
            // lock
            String key = RedisLockKey.LAW_BATCH_OSS_PUSH.getCode() + userId;
            boolean isLock = distributedLock.tryLock(key);
            if (!isLock) {
                throw new CjjClientException(ResponseCode.REPEAT_ERROR.getCode(), ResponseCode.REPEAT_ERROR.getMsg());
            }
            // 批次下成功的推送Id
            List<Long> allSucSftpRecordIdList = new ArrayList<>();
            try {
                // 查询批次
                LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(batchNo);
                // 查询案件
                List<String> uidList = lawCaseInfoDAO.selectUidByExample(lawCaseInfoExample);
                // 推送证据
                this.pushEvidence(lawBatchInfo, uidList, allSucSftpRecordIdList);
            } catch (Exception e) {
                log.error("oss push error,batchNo:{}", batchNo, e);
                // 失败，则全部推送均失败
                sftpPushRecordManager.updateSftpPushStatusFail(allSucSftpRecordIdList, e.getMessage());
            } finally {
                distributedLock.unlock(key);
            }
        }, sysUserBO);
        // 异步执行任务
        threadPoolTaskExecutor.execute(() -> {
            try {
                TimeCostUtils.wrapperTimeCost(runnable, "sftp push", batchNo);
            } catch (Exception e) {
                log.error("oss push error,batchNo:{}", batchNo, e);
            }
        });
        log.info("oss push task submit,batchNo:{}", batchNo);
    }

    /**
     * 推送证据材料
     *
     * @param lawBatchInfo           lawBatchInfo
     * @param uidList                uidList
     * @param allSucSftpRecordIdList allSucSftpRecordIdList
     */
    public void pushEvidence(LawBatchInfo lawBatchInfo,
                             List<String> uidList,
                             List<Long> allSucSftpRecordIdList) {
        // 批次号
        String batchNo = lawBatchInfo.getBatchNo();
        // sftp配置
        LawSftpPushConfig lawSftpPushConfig = configs.getLawSftpPushConfig();
        // 压缩和Sftp上传最大重试次数
        Integer retryTimes = lawSftpPushConfig.getRetryTimes();
        // 压缩和Sftp上传重试间隔(单位:S)
        Integer retryInterval = lawSftpPushConfig.getRetryInterval();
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
        // 证据材料本地路径
        String evidenceLocalFolder = Constants.TMP_LAW_EVIDENCE_FOLDER + batchNo + SEPARATOR + StringConvertUtil.getUUID();
        // 证据材料压缩包sftp文件路径
        String zipFileOssFolder = Constants.LAW_EVIDENCE_OSS_FOLDER + batchNo;
        // 单个推送包数量：证据材料文件分包大小
        int limit = lawSftpPushConfig.getEvidenceZipFileBatchSize();
        // By Uid分组
        List<List<String>> uidPartitionList = Lists.partition(uidList, limit);
        // 分批推送，避免文件过大
        List<LawEvidenceSftpInfoBO> evidenceSftpInfoBOList;
        // 证据材料文件下载ForkJoinPool的池子大小（n*Cpu核心数）
        int evidenceDownloadCpuCoreMultiple = lawSftpPushConfig.getEvidenceDownloadCpuCoreMultiple();
        // 创建ForkJoinPool
        ForkJoinPool forkJoinPool = new ForkJoinPool(Runtime.getRuntime().availableProcessors() * evidenceDownloadCpuCoreMultiple);
        // 过期时间
        Date overdueTime = OldDateUtil.addDays(new Date(), 7);
        try {
            for (List<String> uidItemList : uidPartitionList) {
                // 初始化Sftp推送
                Long sftpPushRecordId = sftpPushRecordManager.initManualSftpPushStatus(lawBatchInfo, DownLoadWay.OSS.getCode(), GenerateWay.MANUAL_PACKET.getCode());
                try {
                    // 获取指定Uid的数据
                    evidenceSftpInfoBOList = lawEvidenceInfoDAO.selectByUid(uidItemList);
                    if (CollectionUtils.isEmpty(evidenceSftpInfoBOList)) {
                        log.info("pushEvidence has no evidence,uidList:{}", uidItemList);
                        // 更新推送状态
                        sftpPushRecordManager.updateSftpPushStatusFail(sftpPushRecordId, "未查询到对应案件下的证据材料数据，请检查数据后补偿！");
                        continue;
                    }
                    // 下载当前包下，所有文件
                    this.downloadEvidence(batchNo, evidenceSftpInfoBOList, evidenceLocalFolder, forkJoinPool);
                    // 生成密码
                    String pwd = RandomUtil.randomString(PWD_CODE, 10);
                    // 压缩文件名称：批次号+20260106121012+1234.zip
                    String zipFileName = batchNo + OldDateUtil.convert2Str(new Date(), OldDateUtil.YMDHMS)
                            + RandomUtil.randomNumbers(4) + Constants.ZIP;
                    // 压缩文件本地全路径
                    String zipFileLocalFullPath = evidenceLocalFolder + SEPARATOR + zipFileName;
                    // 压缩文件Oss全路径
                    String zipFileOssFullPath = zipFileOssFolder + SEPARATOR + zipFileName;
                    // Zip加密
                    retryer.call(() -> Zip4jUtil.zipFolderWithPassword(new File(evidenceLocalFolder), zipFileLocalFullPath, pwd));
                    log.info("pushEvidence zip suc,batchNo:{},zipFileLocalFullPath:{},pwd:{}", batchNo, zipFileLocalFullPath, pwd);
                    // 上传Oss
                    retryer.call(() -> this.uploadFileToOss(zipFileLocalFullPath, zipFileOssFolder));
                    log.info("pushEvidence oss upload suc,batchNo:{},zipFileOssFullPath:{}", batchNo, zipFileOssFullPath);
                    // 更新推送状态
                    sftpPushRecordManager.updateSftpPushStatusSuc(sftpPushRecordId, zipFileName, zipFileOssFullPath, pwd, overdueTime);
                    // 清理本地文件
                    try {
                        // 删除证据材料本地文件夹下所有文件
                        FileUtils.deleteDirectory(new File(evidenceLocalFolder));
                        // 删除压缩包
                        FileUtils.deleteQuietly(new File(zipFileLocalFullPath));
                        log.info("pushEvidence delete local tmp file suc,batchNo:{},evidenceLocalFolder:{}", batchNo, evidenceLocalFolder);
                    } catch (Exception e) {
                        log.error("pushEvidence delete local tmp file error,batchNo:{}", batchNo, e);
                    }
                    // 添加到成功队列
                    allSucSftpRecordIdList.add(sftpPushRecordId);
                } catch (CjjClientException e) {
                    log.error("oss pushEvidence error,batchNo:{}", batchNo, e);
                    // 更新推送状态
                    sftpPushRecordManager.updateSftpPushStatusFail(sftpPushRecordId, e.getMessage());
                    // 抛出异常
                    throw e;
                } catch (Exception e) {
                    log.error("oss pushEvidence error,batchNo:{}", batchNo, e);
                    // 更新推送状态
                    sftpPushRecordManager.updateSftpPushStatusFail(sftpPushRecordId, "OSS推送失败");
                    // 抛出异常
                    throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "OSS推送失败");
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
     * @param lawEvidenceInfoList    证据材料
     * @param evidenceLocalFolderTmp 证据材料根目录
     * @param forkJoinPool           forkJoinPool
     */
    private void downloadEvidence(String batchNo,
                                  List<LawEvidenceSftpInfoBO> lawEvidenceInfoList,
                                  String evidenceLocalFolderTmp,
                                  ForkJoinPool forkJoinPool) {
        // 按Uid汇总数据
        Map<String, List<LawEvidenceSftpInfoBO>> lawEvidenceInfoByUidMap = lawEvidenceInfoList.stream()
                .collect(Collectors.groupingBy(LawEvidenceSftpInfoBO::getUid));
        Collection<List<LawEvidenceSftpInfoBO>> lawEvidenceSftpInfoBoList = lawEvidenceInfoByUidMap.values();
        // 并行执行
        ForkJoinTask<?> forkJoinTask = forkJoinPool.submit(() -> lawEvidenceSftpInfoBoList.parallelStream()
                .forEach(listGroupByUid -> {
                    try {
                        LawEvidenceSftpInfoBO lawEvidenceSftpInfoBO = listGroupByUid.get(0);
                        String uid = lawEvidenceSftpInfoBO.getUid();
                        log.info("downloadEvidenceByUid,batchNo:{},uid:{},forkJoin thread name:{}", batchNo, uid, Thread.currentThread().getName());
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
     * @param lawEvidenceInfos the law evidence infos
     * @param dir              the dir
     * @throws IOException the io exception
     */
    public void downloadEvidenceByUid(List<LawEvidenceSftpInfoBO> lawEvidenceInfos, String dir) throws IOException {
        Map<String, Integer> lawEvidenceFileTypeCountMap = new HashMap<>();
        for (LawEvidenceSftpInfoBO lawEvidenceInfo : lawEvidenceInfos) {
            lawEvidenceFileTypeCountMap.put(lawEvidenceInfo.getFileType()+lawEvidenceInfo.getOrderNo(), 0);
        }
        for (LawEvidenceSftpInfoBO lawEvidenceInfo : lawEvidenceInfos) {
            if (!checkLawEvidenceInfo(lawEvidenceInfo)) {
                continue;
            }
            // 获取文件类型
            LawEvidenceFileType lawEvidenceFileType = LawEvidenceFileType.getByCode(lawEvidenceInfo.getFileType());
            if (Objects.isNull(lawEvidenceFileType)) {
                continue;
            }
            String countKey = lawEvidenceInfo.getFileType()+lawEvidenceInfo.getOrderNo();
            // 获取文件路径
            Integer rank = lawEvidenceFileTypeCountMap.get(countKey);
            String evidencePath = getEvidencePath(lawEvidenceFileType, lawEvidenceInfo.getOrderNo(), rank);
            if (StringUtils.isBlank(evidencePath)) {
                continue;
            }
            rank++;
            lawEvidenceFileTypeCountMap.put(countKey,rank);

            // 下载文件
            String cusNam = lawEvidenceInfo.getCusNam();
            String fileFullPath = dir + SEPARATOR + lawEvidenceInfo.getUid() + "-" + cusNam + SEPARATOR + evidencePath;
            InputStream inputStream = ossManager.tryDownloadFile(HUAN_BEI, lawEvidenceInfo.getOssBukNam(), lawEvidenceInfo.getOssUrl());
            FileUtils.copyInputStreamToFile(inputStream, new File(fileFullPath));
        }
    }

    /**
     * 检查证据下载信息是否完整
     *
     * @param lawEvidenceInfo the law evidence info
     * @return boolean boolean
     */
    public boolean checkLawEvidenceInfo(LawEvidenceSftpInfoBO lawEvidenceInfo) {
        String fileType = lawEvidenceInfo.getFileType();
        if (Objects.isNull(LawEvidenceFileType.getByCode(fileType))) {
            return false;
        }
        if (StringUtils.isBlank(lawEvidenceInfo.getUid())
                || StringUtils.isBlank(lawEvidenceInfo.getCusNam())
                || StringUtils.isBlank(lawEvidenceInfo.getOrderNo())
                || StringUtils.isBlank(lawEvidenceInfo.getOssBukNam())
                || StringUtils.isBlank(lawEvidenceInfo.getOssUrl())) {
            return false;
        }
        return true;
    }

    /**
     * 获取本地文件地址
     *
     * @param lawEvidenceFileType the law evidence file type
     * @param orderNo             the order no
     * @param rank                the rank
     * @return the evidence path
     */
    public String getEvidencePath(LawEvidenceFileType lawEvidenceFileType, String orderNo, Integer rank) {
        String rankStr = rank == 0 ? "" : "-" + rank;
        if (USER_DIM.equals(lawEvidenceFileType.getDim())) {
            return SEPARATOR + lawEvidenceFileType.getDesc() + rankStr + ".jpg";
        }
        if (ORDER_DIM.equals(lawEvidenceFileType.getDim())) {
            return SEPARATOR + orderNo + SEPARATOR + lawEvidenceFileType.getDesc() + "-" + orderNo + rankStr + ".pdf";
        }
        return null;
    }

    /**
     * 手动推送案件信息到外包公司
     * <p>
     * 该方法用于将整理好的案件信息手动推送给外包公司，以便进行后续的处理和跟进
     * 它需要三个参数：案件批次信息、外包公司响应对象和操作者名称
     *
     * @param lawBatchInfo             案件批次信息对象，包含需要推送的案件详细信息
     * @param outSourceCompanyResponse 外包公司的响应对象，用于记录外包公司对推送信息的响应
     */
    public void manualPushCaseInfo(LawBatchInfo lawBatchInfo, OutSourceCompanyResponse outSourceCompanyResponse) {
        LawSftpPushConfig lawSftpPushConfig = configs.getLawSftpPushConfig();
        String companyName = outSourceCompanyResponse.getCompanyName();
        String batchNo = lawBatchInfo.getBatchNo();
        //获取数据
        List<LawCaseInfoCsvVo> lawCaseInfoCsvVoList = this.getLawCaseInfoCsvVo(batchNo,
                Arrays.asList(LawCaseStatus.ENTRUSTED.getCode()),
                TagStatus.SUCCESS.getCode());
        List<LawRepayInfoCsvVo> lawRepayInfoCsvVoList = this.getLawRepayInfoCsvVo(batchNo,
                Arrays.asList(LawCaseStatus.ENTRUSTED.getCode()),
                TagStatus.SUCCESS.getCode());

        // 生成csv
        String caseInfoFileName = lawSftpPushConfig.getCaseInfoPrefix() + OldDateUtil.convert2Str(new Date(), OldDateUtil.YMDHMS) + companyName + RandomUtil.randomNumbers(4) + ".csv";
        String repayInfoFileName = lawSftpPushConfig.getRepayInfoPrefix() + OldDateUtil.convert2Str(new Date(), OldDateUtil.YMDHMS) + companyName + RandomUtil.randomNumbers(4) + ".csv";
        String caseFolderTmp = Constants.TMP_LAW_CASE_FOLDER + batchNo + SEPARATOR;
        File caseInfoCSVFile = new File(caseFolderTmp + caseInfoFileName);
        File repayInfoCSVFile = new File(caseFolderTmp + repayInfoFileName);
        try {
            EasyExcelUtil.createCsv(FileUtils.openOutputStream(caseInfoCSVFile), LawCaseInfoCsvVo.class, lawCaseInfoCsvVoList);
            EasyExcelUtil.createCsv(FileUtils.openOutputStream(repayInfoCSVFile), LawRepayInfoCsvVo.class, lawRepayInfoCsvVoList);
        } catch (IOException e) {
            log.error("pushCaseInfo 生成csv异常 {}", e.getMessage());
            return;
        }

        // 两个csv加密压缩
        String pwd = RandomUtil.randomString(PWD_CODE, 10);
        List<File> fileList = new ArrayList<>();
        fileList.add(caseInfoCSVFile);
        fileList.add(repayInfoCSVFile);
        //资产处置数据材料+dat日期+供应商名称+随机数.zip
        String zipFileName = lawSftpPushConfig.getCaseZipPrefix() + OldDateUtil.convert2Str(new Date(), OldDateUtil.YMDHMS) + companyName + RandomUtil.randomNumbers(4) + ".zip";
        String zipFilePath = caseFolderTmp + zipFileName;
        Zip4jUtil.zipFilesWithPassword(fileList, zipFilePath, pwd);
        log.info("pushCaseInfo 压缩文件{} pwd{}", zipFilePath, pwd);

        String sftpPath = outSourceCompanyResponse.getSftpPath() + SEPARATOR + batchNo;
        //初始化信息
        Long sftpPushRecordId = sftpPushRecordManager.initManualSftpPushStatus(lawBatchInfo, DownLoadWay.SFTP.getCode(), GenerateWay.MANUAL.getCode());
        try{
            // 上传sftp
            uploadFileCompanySftp(outSourceCompanyResponse, zipFilePath, sftpPath);
            log.info("pushCaseInfo 上传的sftp文件路径：{} 文件名：{} pwd: {}", sftpPath, zipFileName, pwd);
            // 发送邮件
            sendEmail(outSourceCompanyResponse, zipFileName, pwd);
            sftpPushRecordManager.updateSftpPushStatusSuc(sftpPushRecordId, zipFileName, sftpPath, pwd);
        }catch (Exception e){
            sftpPushRecordManager.updateSftpPushStatusFail(sftpPushRecordId, e.getMessage());
            log.error("pushCaseInfo 上次失败 {}", e.getMessage());

        }
        //清理本地文件
        try {
            log.info("pushCaseInfo 清理本次临时文件夹 {}", caseFolderTmp);
            FileUtils.deleteDirectory(new File(caseFolderTmp));
        } catch (Exception e) {
            log.error("pushCaseInfo 清理本次临时文件夹异常 {}", e.getMessage());
        }
    }

    /**
     * 上传文件至公司的SFTP服务器
     *
     * 该方法负责将本地文件上传到外包公司的SFTP服务器上指定的路径下它首先检查外包公司的SFTP服务器信息是否可用，
     * 然后构造上传文件的远程路径，并调用另一个方法来执行实际的文件上传操作
     *
     * @param outSourceCompanyResponse 包含外包公司SFTP服务器信息的响应对象，用于获取服务器连接详情
     * @param localFilePath 本地文件路径，指定需要上传的文件位置
     * @param sftpPath SFTP服务器上的目标路径，用于指定文件上传到服务器的哪个目录
     * @return 返回一个字符串，表示文件上传的状态，"OK"表示上传成功，否则表示上传失败
     */
    private String uploadFileCompanySftp(OutSourceCompanyResponse outSourceCompanyResponse, String localFilePath, String sftpPath) {
        String errorMsg = StringUtils.EMPTY;
        SftpServer sftpServer = SftpServer.builder()
                .host(outSourceCompanyResponse.getSftpHost())
                .port(Integer.parseInt(outSourceCompanyResponse.getSftpPort()))
                .username(outSourceCompanyResponse.getSftpAccount())
                .password(outSourceCompanyResponse.getSftpPassword())
                .build();
        InputStream zipInputStream = null;
        try {
            zipInputStream = new FileInputStream(localFilePath);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        File file = new File(localFilePath);
        uploadForIs(sftpServer, zipInputStream, sftpPath, file.getName());
        return errorMsg;
    }

    /**
     * 上传流到sftp中
     *
     * @param sftpServer   the sftp server
     * @param inputStream  the input stream
     * @param sftpFolder   the sftp folder
     * @param sftpFileName the sftp file name
     * @return the boolean
     */
    public boolean uploadForIs(SftpServer sftpServer, InputStream inputStream, String sftpFolder, String sftpFileName) {
        SFTPUtil sftp = new SFTPUtil(sftpServer);
        try {
            sftp.login();
            return sftp.upload(sftpFolder, sftpFileName, inputStream);
        } finally {
            sftp.logout();
        }
    }

    /**
     * 上传文件到Oss
     *
     * @param localFilePath localFilePath
     * @param ossFilePath   ossFilePath
     * @return boolean 是否成功
     */
    private boolean uploadFileToOss(String localFilePath, String ossFilePath) {
        OssConfig ossConfig = configs.getOssConfig();
        File tempFile = new File(localFilePath);
        ossManager.tryUploadFile(Constants.HUAN_BEI, ossConfig.getHuanbeiBucketName(), ossFilePath, tempFile);
        return true;
    }

    /**
     * 检查公司信息的完整性
     * 此方法用于验证外包公司信息是否完整，以确保后续流程可以顺利进行
     * 它检查的信息包括公司名称、联系方式、地址等关键字段
     *
     * @param outSourceCompanyResponse 包含外包公司信息的响应对象
     *                                这个参数是验证公司信息完整性的基础，必须包含所有必要的字段
     * @return 返回一个字符串，如果公司信息完整则返回"完整"，否则返回缺失的信息项目
     */
    private String checkCompanyInfo(OutSourceCompanyResponse outSourceCompanyResponse) {
        String errorMsg = StringUtils.EMPTY;
        if (Objects.isNull(outSourceCompanyResponse)) {
            errorMsg = ResponseCode.SFTP_PUSH_GET_COMPANY_INFO_EMPTY_ERROR.getMsg();
            return errorMsg;
        }
        String sftpHost = outSourceCompanyResponse.getSftpHost();
        String sftpPort = outSourceCompanyResponse.getSftpPort();
        String sftpAccount = outSourceCompanyResponse.getSftpAccount();
        String sftpPassword = outSourceCompanyResponse.getSftpPassword();
        String sftpPath = outSourceCompanyResponse.getSftpPath();
        if (StringUtils.isBlank(sftpHost)
                || !StringUtils.isNumeric(sftpPort)
                || StringUtils.isBlank(sftpAccount)
                || StringUtils.isBlank(sftpPassword)
                || StringUtils.isBlank(sftpPath)
        ) {
            errorMsg = ResponseCode.SFTP_PUSH_GET_COMPANY_SFTP_INFO_ERROR.getMsg();
            return errorMsg;
        }
        String contactEmail = outSourceCompanyResponse.getContactEmail();
        String companyName = outSourceCompanyResponse.getCompanyName();
        if (StringUtils.isBlank(contactEmail) || StringUtils.isBlank(companyName)) {
            errorMsg = ResponseCode.SFTP_PUSH_COMPANY_EMAIL_SEND_INFO_ERROR.getMsg();
            return errorMsg;
        }
        // sftp登录校验
        SftpServer sftpServer = SftpServer.builder()
                .host(sftpHost)
                .port(Integer.parseInt(sftpPort))
                .username(sftpAccount)
                .password(sftpPassword)
                .build();
        SFTPUtil sftp = new SFTPUtil(sftpServer);
        try {
            sftp.login();
        } catch (Exception e) {
            errorMsg = ResponseCode.SFTP_PUSH_LOGIN_ERROR.getMsg();
        } finally {
            sftp.logout();
        }
        return errorMsg;
    }

    /**
     * 发送电子邮件给外包公司，包含特定的附件和密码保护
     *
     * @param outSourceCompanyResponse 外包公司的响应对象，包含电子邮件地址等信息
     * @param zipFileName              附件的文件名，通常是一个压缩文件
     * @param password                 附件的解压密码
     */
    private void sendEmail(OutSourceCompanyResponse outSourceCompanyResponse, String zipFileName, String password) {
        LawSftpPushConfig lawSftpPushConfig = configs.getLawSftpPushConfig();
        //发邮件
        SendEmailMsgReq sendEmailMsgReq = new SendEmailMsgReq();
        sendEmailMsgReq.setEmail(outSourceCompanyResponse.getContactEmail());
        sendEmailMsgReq.setTrigger(lawSftpPushConfig.getEmailTrigger());
        sendEmailMsgReq.setUid(lawSftpPushConfig.getDefaultId());
        sendEmailMsgReq.setSupplierName(outSourceCompanyResponse.getCompanyName());
        sendEmailMsgReq.setZipName(zipFileName);
        sendEmailMsgReq.setPassword(password);
        log.info("sendEmail-start : {}", sendEmailMsgReq);
        rabbitTemplate.convertAndSend(lawSftpPushConfig.getEmailExchange(), null, JSON.toJSONString(sendEmailMsgReq));
        log.info("sendEmail-end : {}", sendEmailMsgReq);
    }

    /**
     * 获取推送的案件信息
     *
     * @param batchNo        批次号
     * @param caseStatusList 案件状态
     * @param tagStatus      打标状态
     * @return List<LawCaseInfoCsvVo>   law case info csv vo
     */
    public List<LawCaseInfoCsvVo> getLawCaseInfoCsvVo(String batchNo, List<String> caseStatusList, String tagStatus) {
        List<LawCaseMergeInfo> lawCaseMergeInfoList = lawCaseMergeInfoDAO.selectByBatchNoAndCaseStatusAndTagStatus(batchNo,
                caseStatusList, tagStatus);
        if (CollectionUtils.isEmpty(lawCaseMergeInfoList)) {
            return new ArrayList<>();
        }
        return lawCaseMergeInfoList.stream()
                .map(lawCaseMergeInfo -> {
                    LawCaseInfoCsvVo lawCaseInfoCsvVo = lawCaseInfoConverter.lawCaseMergeInfo2LawCaseInfoCsvVo(lawCaseMergeInfo);
                    String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(lawCaseMergeInfo.getSubMai());
                    lawCaseInfoCsvVo.setSubMai(transferSubjectDesc);
                    return lawCaseInfoCsvVo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 获取推送的分期计划信息
     *
     * @param batchNo        批次号
     * @param caseStatusList 案件状态
     * @param tagStatus      打标状态
     * @return List<LawRepayInfoCsvVo>   law repay info csv vo
     */
    public List<LawRepayInfoCsvVo> getLawRepayInfoCsvVo(String batchNo, List<String> caseStatusList, String tagStatus) {
        List<LawRepayInfo> lawRepayInfoList = lawRepayInfoDAO.selectByBatchNoAndCaseStatusAndTagStatus(batchNo, caseStatusList, tagStatus);
        if (CollectionUtils.isEmpty(lawRepayInfoList)) {
            return new ArrayList<>();
        }
        return lawRepayInfoList.stream().map(lawRepayInfoConverter::lawRepayInfo2LawRepayInfoCsvVo).collect(Collectors.toList());
    }

}
