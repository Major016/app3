package cn.caijiajia.themis.application.service.asset;

import cn.caijiajia.aresplus.dto.req.outsource.OutSourceCompanyRequest;
import cn.caijiajia.aresplus.dto.resp.outsource.OutSourceCompanyResponse;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.themis.application.manager.file.OssManager;
import cn.caijiajia.themis.application.manager.general.TransferSubjectManager;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.*;
import cn.caijiajia.themis.domain.asset.AssetDebtContractBO;
import cn.caijiajia.themis.domain.asset.AssetSmsContractBO;
import cn.caijiajia.themis.domain.config.AssetContractConfig;
import cn.caijiajia.themis.domain.config.OssConfig;
import cn.caijiajia.themis.domain.config.TransferSubjectConfig;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.constant.ThreadPoolConstants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.*;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import cn.hutool.core.util.IdUtil;
import com.alibaba.excel.util.DateUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.*;

/**
 * 资处批次
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class AssetContractService {
    @Resource
    private AssetBatchInfoDAO assetBatchInfoDAO;
    @Resource
    private AssetCaseInfoDAO assetCaseInfoDAO;
    @Resource
    private CompanyAssignedSubjectInfoDAO companyAssignedSubjectInfoDAO;
    @Resource
    private AssetCaseMergeInfoDAO assetCaseMergeInfoDAO;
    @Resource
    private ContractInfoDAO contractInfoDAO;
    @Resource
    private SmsRecordDAO smsRecordDAO;
    @Resource
    private Configs configs;
    @Resource
    private TransferSubjectManager transferSubjectManager;
    @Resource
    private OssManager ossManager;
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;
    @Resource
    private DistributedLock distributedLock;
    @Resource(name = ThreadPoolConstants.THEMIS_ASSET_CORE_EXECUTOR)
    private ThreadPoolTaskExecutor threadPoolAssetCoreTaskExecutor;

    /**
     * 生成债转协议
     *
     * @param batchNo 批次号
     */
    public void batchDebtContractGenerate(String batchNo) {
        // lockKey
        String key = RedisLockKey.ASSET_BATCH_DEBT_CONTRACT_PUSH.getCode() + batchNo;
        // tryLock
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.info("tryLock fail,batchNo:{}", batchNo);
            throw new CjjClientException(ResponseCode.ASSET_DEBT_CONTRACT_GENERATE_ERROR.getCode(), ResponseCode.ASSET_DEBT_CONTRACT_GENERATE_ERROR.getMsg());
        }
        try {
            // 校验
            AssetBatchInfo assetBatchInfo = this.batchDebtContractGenerateCheck(batchNo);
            // 生成主协议记录
            Long mainContractInfoId = this.initBatchContractInfo(assetBatchInfo, ContractType.DEBT_FOR_DEBT_CONTRACT.getCode());
            // 当前用户
            SysUserBO sysUserBO = UserContext.get();
            // 生成任务
            Runnable runnable = () -> ThreadLocalUtil.wrapperSysUserBO(() -> this.batchDebtContractGenerate(mainContractInfoId, assetBatchInfo), sysUserBO);
            // 异步生成
            threadPoolAssetCoreTaskExecutor.execute(() -> {
                try {
                    // 当前用户Wrapper
                    TimeCostUtils.wrapperTimeCost(runnable, "generate debt contract", batchNo);
                } catch (Exception e) {
                    log.error("generate debt contract error,batchNo:{}", batchNo, e);
                }
            });
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 生成债转协议
     *
     * @param mainContractInfoId 主债转协议Id
     * @param assetBatchInfo     批次
     */
    private void batchDebtContractGenerate(Long mainContractInfoId, AssetBatchInfo assetBatchInfo) {
        // 批次号
        String batchNo = assetBatchInfo.getBatchNo();
        // 批次下成功的协议Id
        List<Long> allContractIdList = new ArrayList<>();
        // 添加主协议Id
        allContractIdList.add(mainContractInfoId);
        try {
            // 生成债转协议-附件
            this.batchDebtContractSubGenerateSync(assetBatchInfo, allContractIdList);
            // 生成债转协议-主
            this.batchDebtContractMainGenerateSync(assetBatchInfo, allContractIdList, mainContractInfoId);
        } catch (Exception e) {
            log.error("generate debt contract error,batchNo:{}", batchNo, e);
            // 失败，则全部协议均失败
            this.revertBatchDebtContractGenerate(batchNo, allContractIdList);
        }
    }

    /**
     * 生成短信回执
     *
     * @param batchNo 批次号
     */
    public void batchSmsContractGenerate(String batchNo) {
        // 批次下全量成功的短信记录Id
        List<Long> allSmsRecordIdList = smsRecordDAO.selectIdByStatusAndType(batchNo, SmsStatus.SUCCESS.getCode(), SmsType.SELL.getCode());
        if (CollectionUtils.isEmpty(allSmsRecordIdList)) {
            throw new CjjClientException(ResponseCode.ASSET_BATCH_SMS_CONTRACT_NO_CASE_ERROR.getCode(), ResponseCode.ASSET_BATCH_SMS_CONTRACT_NO_CASE_ERROR.getMsg());
        }
        // 校验并修改短信回执生成标记
        boolean isChangeSuc = this.changeBatchSmsContractGenerate(batchNo);
        if (!isChangeSuc) {
            throw new CjjClientException(ResponseCode.ASSET_SMS_RECEIPT_STATUS_ERROR.getCode(), ResponseCode.ASSET_SMS_RECEIPT_STATUS_ERROR.getMsg());
        }
        // 异步生成
        SysUserBO sysUserBO = UserContext.get();
        // 生成任务
        Runnable runnable = () -> ThreadLocalUtil.wrapperSysUserBO(() -> this.batchSmsContractGenerateSync(batchNo, allSmsRecordIdList), sysUserBO);
        // 异步执行
        threadPoolAssetCoreTaskExecutor.execute(() -> {
            try {
                // 当前用户Wrapper
                TimeCostUtils.wrapperTimeCost(runnable, "generate sms contract", batchNo);
            } catch (Exception e) {
                log.error("generate sms contract error,batchNo:{}", batchNo, e);
            }
        });
    }

    /**
     * 生成债转协议-校验
     *
     * @param batchNo 批次号
     * @return AssetBatchInfo
     */
    private AssetBatchInfo batchDebtContractGenerateCheck(String batchNo) {
        // 批次是否存在
        AssetBatchInfo assetBatchInfo = assetBatchInfoDAO.selectByBatchNo(batchNo);
        if (Objects.isNull(assetBatchInfo)) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        // 资产包状态需要为【已封包】【待发送债转短信】【已出让】
        final List<String> aollowBatchStatusList = Arrays.asList(AssetBatchStatus.PACKET.getCode(),
                AssetBatchStatus.TO_SEND_TRANSFER_MSG.getCode(),
                AssetBatchStatus.SOLD.getCode());
        if (!aollowBatchStatusList.contains(assetBatchInfo.getBatchStatus())) {
            throw new CjjClientException(ResponseCode.ASSET_DEBT_CONTRACT_STATUS_ERROR.getCode(), ResponseCode.ASSET_DEBT_CONTRACT_STATUS_ERROR.getMsg());
        }
        // 案件状态需要为【已封包】【待发送债转短信】【已出让】
        AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
        assetCaseInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andCaseStatusNotIn(Arrays.asList(AssetCaseStatus.PACKET.getCode(),
                        AssetCaseStatus.TO_SEND_TRANSFER_MSG.getCode(),
                        AssetCaseStatus.SOLD.getCode()));
        int count = assetCaseInfoDAO.countByExample(assetCaseInfoExample);
        if (count > 0) {
            throw new CjjClientException(ResponseCode.ASSET_DEBT_CONTRACT_CASE_STATUS_ERROR.getCode(), ResponseCode.ASSET_DEBT_CONTRACT_CASE_STATUS_ERROR.getMsg());
        }
        // “债转协议”需要未生成 获未在生成中
        ContractInfoExample contractInfoExample = new ContractInfoExample();
        contractInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                // 债转协议
                .andContractTypeEqualTo(ContractType.DEBT_FOR_DEBT_CONTRACT.getCode())
                // 初始化 ｜ 已生成
                .andContractStatusIn(Arrays.asList(ContractStatus.INIT.getCode(), ContractStatus.GENERATED.getCode()));
        count = contractInfoDAO.countByExample(contractInfoExample);
        if (count > 0) {
            throw new CjjClientException(ResponseCode.ASSET_DEBT_CONTRACT_GENERATE_ERROR.getCode(), ResponseCode.ASSET_DEBT_CONTRACT_GENERATE_ERROR.getMsg());
        }
        return assetBatchInfo;
    }

    /**
     * 生成债转协议下Word
     *
     * @param assetBatchInfo     批次信息
     * @param allContractIdList  批次下所有协议Id
     * @param mainContractInfoId 协议Id
     */
    private void batchDebtContractMainGenerateSync(AssetBatchInfo assetBatchInfo, List<Long> allContractIdList, Long mainContractInfoId) throws IOException {
        // 批次号
        String batchNo = assetBatchInfo.getBatchNo();
        // 操作人
        SysUserBO sysUserBO = UserContext.get();
        String operatorName = sysUserBO.getRealName();
        // 下载模板文件到本地
        String templateFileLocalPath = this.downloadTemplateFile(Constants.ASSET_MAIN_CONTRACT_DEBT_NAME);
        // 模板参数
        Map<String, String> params = new HashMap<>(0);
        // 协议生成配置
        AssetContractConfig assetContractConfig = configs.getAssetContractConfig();
        // 债转协议模板号
        String debtTemplateMain = assetContractConfig.getDebtTemplateMain();
        // 生成协议编号
        String contractNo = this.generateContractNoAndCheck(debtTemplateMain);
        // 协议编号
        params.put("contractNoNew", contractNo);
        // 资产包批次号
        params.put("assetPackageNum", batchNo);
        // 债权主体
        String transferSubject = assetBatchInfo.getTransferSubject();
        TransferSubjectConfig transferSubjectConfig = transferSubjectManager.getTransferSubjectConfigByTransferSubject(transferSubject);
        params.put("transferSubjectName", transferSubjectConfig.getName());
        params.put("transferSubjectAddress", transferSubjectConfig.getAddress());
        params.put("transferSubjectContactName", transferSubjectConfig.getContactName());
        params.put("transferSubjectContactPhone", transferSubjectConfig.getContactPhone());
        params.put("transferSubjectLegal", transferSubjectConfig.getLegal());
        // 受让主体
        String companyCode = assetBatchInfo.getCompanyCode();
        // 未出让前，无债权主体，则不再填充字段
        if (StringUtils.isNotBlank(companyCode)) {
            // 查询受让主体
            String assignedSubject = assetBatchInfo.getAssignedSubject();
            CompanyAssignedSubjectInfo companyAssignedSubjectInfo = companyAssignedSubjectInfoDAO.selectByCompanyCodeAndFullName(companyCode);
            if (companyAssignedSubjectInfo == null) {
                throw new CjjClientException(ResponseCode.BATCH_MGM_ASSIGNED_SUBJECT_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_ASSIGNED_SUBJECT_NOT_EXIST_ERROR.getMsg());
            }
            params.put("assignedSubjectName", companyAssignedSubjectInfo.getFullName());
            params.put("assignedSubjectAddress", companyAssignedSubjectInfo.getAddress());
            params.put("assignedSubjectLegal", companyAssignedSubjectInfo.getLegalRepresentative());
            // 获取公司信息
            OutSourceCompanyRequest req = new OutSourceCompanyRequest();
            req.setCompanyCode(companyCode);
            OutSourceCompanyResponse outSourceCompanyResponse = aresPlusFeignClient.getCompany(req);
            if (outSourceCompanyResponse == null) {
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "公司不存在，公司Code:" + companyCode);
            }
            params.put("assignedSubjectContactName", outSourceCompanyResponse.getContactName());
            params.put("assignedSubjectContactPhone", outSourceCompanyResponse.getContactPhone());
        }
        // 资产包封包时间的年月日
        params.put("packageDate", OldDateUtil.convert2Str(assetBatchInfo.getPacketTime(), OldDateUtil.YMD4));
        // 资产包资产总额阿拉伯数字，如：197,272,886.11
        params.put("assetPackageAllAmount", BigDecimalUtil.numberGroup(assetBatchInfo.getTotalUnpaidAmt()));
        // 资产包资产总额中文大写，如：壹亿玖仟柒佰贰拾柒万贰仟捌佰捌拾陆元壹角壹分
        params.put("assetPackageAllAmountUp", BigDecimalUtil.rmb2Chinese(assetBatchInfo.getTotalUnpaidAmt()));
        // 资产包剩余本金总额阿拉伯数字
        params.put("assetPackagePrincipalAmount", BigDecimalUtil.numberGroup(assetBatchInfo.getTotalUnpaidPrincipal()));
        // 资产包剩余本金总额中文大写
        params.put("assetPackagePrincipalAmountUp", BigDecimalUtil.rmb2Chinese(assetBatchInfo.getTotalUnpaidPrincipal()));
        // 签章日期（协议生成日期），格式：20XX年XX月XX日
        Date date = new Date();
        params.put("signDay", OldDateUtil.convert2Str(date, OldDateUtil.YMD4));
        // 生成协议
        String contractOssPath = this.generateContractWord(contractNo, templateFileLocalPath, Collections.emptyList(), params);
        // 更新协议记录
        ContractInfo updateContractInfo = new ContractInfo();
        updateContractInfo.setId(mainContractInfoId);
        updateContractInfo.setBizSerial(IdUtil.fastSimpleUUID());
        updateContractInfo.setContractNo(contractNo);
        updateContractInfo.setContractStatus(ContractStatus.GENERATED.getCode());
        updateContractInfo.setContractTime(new Date());
        updateContractInfo.setContractInfo(contractOssPath);
        // 文件名称:【202410-SHUHE】债转协议
        String contractTypeDesc = ContractType.DEBT_FOR_DEBT_CONTRACT.getDesc();
        String fileName = Constants.CONTRACT_FILE_NAME.replaceAll("batchNo", batchNo)
                .replaceAll("contractTypeDesc", contractTypeDesc) + Constants.DOCX;
        updateContractInfo.setFileName(fileName);
        updateContractInfo.setUpdatedBy(operatorName);
        int row = contractInfoDAO.updateByPrimaryKeySelective(updateContractInfo);
        if (row == 0) {
            // 更新失败
            log.error("generate debt main contract error,batcNo:{},mainContractInfoId:{}", batchNo, mainContractInfoId);
            return;
        }
        // 更新成功
        log.info("generate debt main contract suc,batcNo:{},mainContractInfoId:{},row:{}", batchNo, mainContractInfoId, row);
        // 添加成功
        allContractIdList.add(mainContractInfoId);
    }

    /**
     * 生成短信回执协议-同步
     *
     * @param assetBatchInfo    批次
     * @param allContractIdList 批次下所有的协议Id
     */
    private void batchDebtContractSubGenerateSync(AssetBatchInfo assetBatchInfo, List<Long> allContractIdList) throws IOException {
        // 批次号
        String batchNo = assetBatchInfo.getBatchNo();
        // 操作人
        SysUserBO sysUserBO = UserContext.get();
        String operatorName = sysUserBO.getRealName();
        // 协议生成配置
        AssetContractConfig assetContractConfig = configs.getAssetContractConfig();
        // 债转协议模板号
        String debtTemplateSub = assetContractConfig.getDebtTemplateSub();
        // 批次下案件
        List<String> caseStatusList = Arrays.asList(AssetCaseStatus.PACKET.getCode(),
                AssetCaseStatus.TO_SEND_TRANSFER_MSG.getCode(),
                AssetCaseStatus.SOLD.getCode());
        List<Long> assetCaseIdList = assetCaseInfoDAO.selectIdByBatchNoAndCaseStatus(batchNo, caseStatusList);
        // 模板文件Local地址
        String templateFileLocalPath = this.downloadTemplateFile(Constants.ASSET_SUB_CONTRACT_DEBT_NAME);
        // 分组
        assetCaseIdList.sort(Comparator.comparing(Long::intValue));
        List<List<Long>> lists = Lists.partition(assetCaseIdList, assetContractConfig.getDebtBatchSize());
        List<AssetDebtContractBO> assetDebtContractBOList;
        List<String[]> dataList;
        ContractInfo contractInfo;
        // 序号
        int no = 0;
        for (List<Long> list : lists) {
            // 读取当前文件所有数据
            assetDebtContractBOList = assetCaseMergeInfoDAO.selectDebtCaseById(list);
            if (CollectionUtils.isEmpty(assetDebtContractBOList)) {
                log.error("case list is empty,batchNo:{},list:{}", batchNo, list);
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "数据异常");
            }
            // 生成文件所需要数据
            dataList = this.assembleDebtContractData(assetDebtContractBOList);
            // 随机生成合同编号
            String contractNo = this.generateContractNoAndCheck(debtTemplateSub);
            // 生成债转附件Word
            Map<String, String> params = new HashMap<>(0);
            String contractOssPath = this.generateContractWord(contractNo, templateFileLocalPath, dataList, params);
            // 写入数据
            contractInfo = new ContractInfo();
            contractInfo.setBatchNo(batchNo);
            contractInfo.setCompanyCode(assetBatchInfo.getCompanyCode());
            contractInfo.setCompanyShortName(assetBatchInfo.getCompanyShortName());
            contractInfo.setTransferSubject(assetBatchInfo.getTransferSubject());
            contractInfo.setAssignedSubject(assetBatchInfo.getAssignedSubject());
            contractInfo.setContractNo(contractNo);
            contractInfo.setBizSerial(IdUtil.fastSimpleUUID());
            // 债转协议
            contractInfo.setContractType(ContractType.DEBT_FOR_DEBT_CONTRACT.name());
            contractInfo.setContractInfo(contractOssPath);
            // 文件名称:【202410-SHUHE】债转协议-附件一-${no,如1、2、3、4}
            String fileName = Constants.CONTRACT_MULTIPLE_FILE_NAME.replaceAll("batchNo", batchNo)
                    .replaceAll("contractTypeDesc", ContractType.DEBT_FOR_DEBT_CONTRACT.getDesc() + "-附件一")
                    .replaceAll("no", String.valueOf(++no))
                    + Constants.DOCX;
            contractInfo.setFileName(fileName);
            // 已生成
            contractInfo.setContractStatus(ContractStatus.GENERATED.name());
            contractInfo.setContractTime(new Date());
            contractInfo.setCreatedBy(operatorName);
            contractInfo.setUpdatedBy(operatorName);
            contractInfoDAO.insertSelective(contractInfo);
            Long id = contractInfo.getId();
            // 添加成功
            allContractIdList.add(id);
        }
    }

    /**
     * 调整批次为协议生成状态
     *
     * @param batchNo 批次号
     * @return boolean
     */
    private boolean changeBatchSmsContractGenerate(String batchNo) {
        SysUserBO sysUserBO = UserContext.get();
        // 更新
        AssetBatchInfo updateLawBatchInfo = new AssetBatchInfo();
        // 短信回执：已操作生成
        updateLawBatchInfo.setSendSmsReceipt(CommonFlag.YES.getCodeIntValue());
        updateLawBatchInfo.setUpdatedBy(sysUserBO.getRealName());
        // 条件
        AssetBatchInfoExample assetBatchInfoExample = new AssetBatchInfoExample();
        assetBatchInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                // 已出让
                .andBatchStatusEqualTo(AssetBatchStatus.SOLD.getCode())
                // 未操作生成
                .andSendSmsReceiptEqualTo(CommonFlag.NO.getCodeIntValue());
        int row = assetBatchInfoDAO.updateByExampleSelective(updateLawBatchInfo, assetBatchInfoExample);
        // 批次非已出让 ｜ 批次已生成过短信回执
        return row > 0;
    }

    /**
     * 调整批次为债转协议未生成状态
     *
     * @param batchNo 批次号
     */
    private void revertBatchDebtContractGenerate(String batchNo, List<Long> contractIdList) {
        SysUserBO sysUserBO = UserContext.get();
        String operatorName = sysUserBO.getRealName();
        // 更新协议信息
        ContractInfo updateContractInfo = new ContractInfo();
        updateContractInfo.setContractStatus(ContractStatus.FAIL.getCode());
        updateContractInfo.setUpdatedBy(operatorName);
        // 条件
        ContractInfoExample contractInfoExample = new ContractInfoExample();
        contractInfoExample.createCriteria()
                .andIdIn(contractIdList);
        int row = contractInfoDAO.updateByExampleSelective(updateContractInfo, contractInfoExample);
        if (row == 0) {
            // 更新失败
            log.error("revert batch debt contract fail,batchNo:{}", batchNo);
            return;
        }
        // 更新成功
        log.info("revert batch debt contract success,batchNo:{},contract size:{}", batchNo, row);
    }

    /**
     * 调整批次为短信回执协议未生成状态
     *
     * @param batchNo 批次号
     */
    private void revertBatchSmsContractGenerate(String batchNo, List<Long> successContractIdList) {
        SysUserBO sysUserBO = UserContext.get();
        String operatorName = sysUserBO.getRealName();
        // 更新批次信息
        AssetBatchInfo updateLawBatchInfo = new AssetBatchInfo();
        // 短信回执：未操作生成
        updateLawBatchInfo.setSendSmsReceipt(CommonFlag.NO.getCodeIntValue());
        updateLawBatchInfo.setUpdatedBy(operatorName);
        // 条件
        AssetBatchInfoExample assetBatchInfoExample = new AssetBatchInfoExample();
        assetBatchInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo);
        int row = assetBatchInfoDAO.updateByExampleSelective(updateLawBatchInfo, assetBatchInfoExample);
        if (row == 0) {
            log.error("revert fail,batchNo:{}", batchNo);
            return;
        }
        // 更新协议信息
        ContractInfo updateContractInfo = new ContractInfo();
        updateContractInfo.setContractStatus(ContractStatus.FAIL.getCode());
        updateContractInfo.setUpdatedBy(operatorName);
        // 条件
        ContractInfoExample contractInfoExample = new ContractInfoExample();
        contractInfoExample.createCriteria()
                .andIdIn(successContractIdList)
                // 已生成
                .andContractStatusEqualTo(ContractStatus.GENERATED.getCode());
        row = contractInfoDAO.updateByExampleSelective(updateContractInfo, contractInfoExample);
        if (row == 0) {
            // 更新失败
            log.error("revert batch sms contract fail,batchNo:{}", batchNo);
            return;
        }
        // 更新成功
        log.info("revert batch sms contract success,batchNo:{},contract size:{}", batchNo, row);
    }

    /**
     * 生成短信回执协议-同步
     *
     * @param batchNo            批次号
     * @param allSmsRecordIdList 短信记录Id
     */
    private void batchSmsContractGenerateSync(String batchNo, List<Long> allSmsRecordIdList) {
        // 批次下成功的协议Id
        List<Long> successContractIdList = new ArrayList<>();
        try {
            // 当前用户
            SysUserBO sysUserBO = UserContext.get();
            String operatorName = sysUserBO.getRealName();
            // 批次查询
            AssetBatchInfo assetBatchInfo = assetBatchInfoDAO.selectByBatchNo(batchNo);
            // 债权主体公司全称
            String transferSubject = assetBatchInfo.getTransferSubject();
            TransferSubjectConfig transferSubjectConfig = transferSubjectManager.getTransferSubjectConfigByTransferSubject(transferSubject);
            String transferSubjectName = transferSubjectConfig.getName();
            // 协议生成配置
            AssetContractConfig assetContractConfig = configs.getAssetContractConfig();
            // 短信回执模板号
            String smsReceiptTemplate = assetContractConfig.getSmsReceiptTemplate();
            // 模板文件Local地址
            String templateFileLocalPath = this.downloadTemplateFile(Constants.ASSET_CONTRACT_SMS_NAME);
            // 分组
            allSmsRecordIdList.sort(Comparator.comparing(Long::intValue));
            List<List<Long>> lists = Lists.partition(allSmsRecordIdList, assetContractConfig.getSmsReceiptBatchSize());
            List<AssetSmsContractBO> assetSmsContractBOList;
            List<String[]> dataList;
            ContractInfo contractInfo;
            // 序号
            int no = 0;
            for (List<Long> list : lists) {
                // 读取当前文件所有数据
                assetSmsContractBOList = smsRecordDAO.selectSimpleById(list);
                if (CollectionUtils.isEmpty(assetSmsContractBOList)) {
                    log.error("sms list is empty,batchNo:{},list:{}", batchNo, list);
                    throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "数据异常");
                }
                // 内容
                dataList = this.assembleSmsContractData(assetSmsContractBOList, transferSubjectName);
                // 随机生成合同编号
                String contractNo = this.generateContractNoAndCheck(smsReceiptTemplate);
                // 模板参数
                Map<String, String> params = new HashMap<>(1);
                params.put("contractNoNew", contractNo);
                // 生成短信回执Word
                String contractOssPath = this.generateContractWord(contractNo, templateFileLocalPath, dataList, params);
                // 写入数据
                contractInfo = new ContractInfo();
                contractInfo.setBatchNo(batchNo);
                contractInfo.setCompanyCode(assetBatchInfo.getCompanyCode());
                contractInfo.setCompanyShortName(assetBatchInfo.getCompanyShortName());
                contractInfo.setTransferSubject(assetBatchInfo.getTransferSubject());
                contractInfo.setAssignedSubject(assetBatchInfo.getAssignedSubject());
                contractInfo.setContractNo(contractNo);
                contractInfo.setBizSerial(IdUtil.fastSimpleUUID());
                // 短信回执
                contractInfo.setContractType(ContractType.DEBT_TO_SMS_RECEIPT_CONTRACT.name());
                contractInfo.setContractInfo(contractOssPath);
                // 文件名称:【202410-SHUHE】债转协议-附件一-${no,如1、2、3、4}
                String fileName = Constants.CONTRACT_MULTIPLE_FILE_NAME.replaceAll("batchNo", batchNo)
                        .replaceAll("contractTypeDesc", ContractType.DEBT_TO_SMS_RECEIPT_CONTRACT.getDesc())
                        .replaceAll("no", String.valueOf(++no))
                        + Constants.DOCX;
                contractInfo.setFileName(fileName);
                // 已生成
                contractInfo.setContractStatus(ContractStatus.GENERATED.name());
                contractInfo.setContractTime(new Date());
                contractInfo.setCreatedBy(operatorName);
                contractInfo.setUpdatedBy(operatorName);
                contractInfoDAO.insertSelective(contractInfo);
                // 添加成功
                successContractIdList.add(contractInfo.getId());
            }
        } catch (Exception e) {
            log.error("generate sms contract error,batchNo:{}", batchNo, e);
            // 失败，则回退标记
            this.revertBatchSmsContractGenerate(batchNo, successContractIdList);
        }
    }

    /**
     * 构建债转协议Table数据
     *
     * @param assetDebtContractBOList 案件记录
     * @return List<String [ ]>
     */
    private List<String[]> assembleDebtContractData(List<AssetDebtContractBO> assetDebtContractBOList) {
        String[] data;
        // 内容
        List<String[]> dataList = new ArrayList<>(assetDebtContractBOList.size());
        for (int i = 0; i < assetDebtContractBOList.size(); i++) {
            AssetDebtContractBO assetDebtContractBO = assetDebtContractBOList.get(i);
            data = new String[9];
            // 序号
            data[0] = String.valueOf(i + 1);
            // 客户名
            data[1] = assetDebtContractBO.getCusNam();
            // 身份证
            data[2] = assetDebtContractBO.getIdtNo();
            // 合同号
            data[3] = assetDebtContractBO.getOrderNo();
            // 放款时间
            data[4] = OldDateUtil.convert2Str(assetDebtContractBO.getFstItsDte(), OldDateUtil.YMDHMS2);
            // 借款本金
            data[5] = BigDecimalUtil.getString(assetDebtContractBO.getPrcAmt());
            // 借款期限
            data[6] = assetDebtContractBO.getStgNum() == null ? StringUtils.EMPTY : assetDebtContractBO.getStgNum().toString();
            // 本金余额
            data[7] = BigDecimalUtil.getString(assetDebtContractBO.getLftRepPrc());
            // 剩余未还本金
            BigDecimal lftRepPrc = assetDebtContractBO.getLftRepPrc() == null ? BigDecimal.ZERO : assetDebtContractBO.getLftRepPrc();
            // 剩余未还滞纳金
            BigDecimal lftRepLatFee = assetDebtContractBO.getLftRepLatFee() == null ? BigDecimal.ZERO : assetDebtContractBO.getLftRepLatFee();
            // 剩余未还罚息
            BigDecimal lftRepIts = assetDebtContractBO.getLftRepIts() == null ? BigDecimal.ZERO : assetDebtContractBO.getLftRepIts();
            // 剩余未还利息
            BigDecimal lftRepInt = assetDebtContractBO.getLftRepInt() == null ? BigDecimal.ZERO : assetDebtContractBO.getLftRepInt();
            // 剩余未还担保费
            BigDecimal lftRepGuaFee = assetDebtContractBO.getLftRepGuaFee() == null ? BigDecimal.ZERO : assetDebtContractBO.getLftRepGuaFee();
            // 债权总额
            BigDecimal totalUnpaidAmt = lftRepPrc.add(lftRepLatFee).add(lftRepIts).add(lftRepInt).add(lftRepGuaFee);
            data[8] = BigDecimalUtil.getString(totalUnpaidAmt);
            // 添加到list中
            dataList.add(data);
        }
        return dataList;
    }

    /**
     * 构建短信回执Table内容
     *
     * @param assetSmsContractBOList 短信回执记录
     * @param transferSubjectName    债转主体名称
     * @return List<String [ ]>
     */
    private List<String[]> assembleSmsContractData(List<AssetSmsContractBO> assetSmsContractBOList, String transferSubjectName) {
        String[] data;
        // 内容
        List<String[]> dataList = new ArrayList<>(assetSmsContractBOList.size());
        for (AssetSmsContractBO assetSmsContractBO : assetSmsContractBOList) {
            data = new String[7];
            // 订单号
            data[0] = assetSmsContractBO.getOrderNo();
            // 债权主体
            data[1] = transferSubjectName;
            // 受让方
            data[2] = assetSmsContractBO.getAssignedSubject();
            // 客户姓名
            data[3] = assetSmsContractBO.getCusNam();
            // 客户手机号(脱敏)
            data[4] = PrivacyUtil.encryptMobile(assetSmsContractBO.getPhone());
            // 发送时间
            data[5] = DateUtils.format(assetSmsContractBO.getSendAt(), DateUtils.DATE_FORMAT_19);
            // 短信内容
            data[6] = assetSmsContractBO.getSmsContent();
            // 添加
            dataList.add(data);
        }
        return dataList;
    }

    /**
     * 生成协议记录
     *
     * @param assetBatchInfo 批次信息
     * @param contractType   协议类型
     * @return Long
     */
    private Long initBatchContractInfo(AssetBatchInfo assetBatchInfo, String contractType) {
        // 批次号
        String batchNo = assetBatchInfo.getBatchNo();
        // 当前用户
        SysUserBO sysUserBO = UserContext.get();
        // 初始化主协议记录
        ContractInfo contractInfo = new ContractInfo();
        // 批次信息
        contractInfo.setBatchNo(batchNo);
        contractInfo.setCompanyCode(assetBatchInfo.getCompanyCode());
        contractInfo.setCompanyShortName(assetBatchInfo.getCompanyShortName());
        contractInfo.setTransferSubject(assetBatchInfo.getTransferSubject());
        contractInfo.setAssignedSubject(assetBatchInfo.getAssignedSubject());
        contractInfo.setContractType(contractType);
        // 初始化
        contractInfo.setContractStatus(ContractStatus.INIT.getCode());
        contractInfo.setCreatedBy(sysUserBO.getRealName());
        contractInfo.setUpdatedBy(sysUserBO.getRealName());
        contractInfoDAO.insertSelective(contractInfo);
        return contractInfo.getId();
    }

    /**
     * 生成带table的Word
     *
     * @param contractNo            协议编号
     * @param templateFileLocalPath 模板本地地址
     * @param dataList              数据内容
     * @param params                模板替换参数
     * @return the string
     */
    private String generateContractWord(String contractNo,
                                        String templateFileLocalPath,
                                        List<String[]> dataList,
                                        Map<String, String> params) {
        // 生成文件名名称
        String generateFileName = IdUtil.fastSimpleUUID() + Constants.DOCX;
        // 临时文件
        String tempFilePath = Constants.TMP_CONTRACT_FOLDER + generateFileName;
        // 配置
        OssConfig ossConfig = configs.getOssConfig();
        try {
            // 渲染Word
            WordTableUtils.createWord(templateFileLocalPath, tempFilePath, params, dataList);
            // 读取本地临时文件
            File tempFileObj = new File(tempFilePath);
            // 上传Oss
            String generateFileOssPath = Constants.ASSET_OSS_CONTRACT_PATH + "/" + generateFileName;
            ossManager.tryUploadFile(Constants.HUAN_BEI, ossConfig.getHuanbeiBucketName(), Constants.ASSET_OSS_CONTRACT_PATH, tempFileObj);
            // 删除本地临时文件
            try {
                Files.delete(tempFileObj.toPath());
            } catch (Exception e) {
                log.error("delete temp file error,contractNo:{},tempFilePath:{}", contractNo, tempFilePath, e);
            }
            return generateFileOssPath;
        } catch (Exception e) {
            log.error("generate contract error,contractNo:{}", contractNo, e);
            throw new CjjClientException(ResponseCode.CONTRACT_CREATE_ERROR.getCode(), ResponseCode.CONTRACT_CREATE_ERROR.getMsg());
        }
    }

    /**
     * 下载模板文件到本地
     *
     * @return String 模板文件本地地址
     */
    private String downloadTemplateFile(String templateFileName) throws IOException {
        // 模板文件Oss地址
        String templateFileOssPath = Constants.OSS_CONTRACT_TEMPLATE_PATH + templateFileName;
        // 模板临时文件名
        String newFileName = IdUtil.fastSimpleUUID() + Constants.DOCX;
        // 模板临时文件Local地址
        String templateFileLocalPath = Constants.TMP_CONTRACT_FOLDER + newFileName;
        // 配置
        OssConfig ossConfig = configs.getOssConfig();
        // 下载模板到本地
        InputStream templateFileInputStream = ossManager.tryDownloadFile(Constants.HUAN_BEI, ossConfig.getHuanbeiBucketName(), templateFileOssPath);
        if (templateFileInputStream == null) {
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), ResponseCode.FILE_DOWNLOAD_ERROR.getMsg());
        }
        // 复制模板文件到本地
        FileUtil.copyFile(templateFileInputStream, templateFileLocalPath);
        return templateFileLocalPath;
    }

    /**
     * 生成并校验协议编号
     *
     * @param prefix prefix
     * @return String
     */
    private String generateContractNoAndCheck(String prefix) {
        // 协议编号
        String contractNo;
        int count;
        // 最多尝试3次
        int tryTimes = 3;
        for (int i = 0; i < tryTimes; i++) {
            // 生成合同号
            contractNo = UniqueNoUtil.generateContractNo(prefix);
            // 查询合同号是否已存在
            count = contractInfoDAO.countByContractNo(contractNo);
            if (count == 0) {
                return contractNo;
            }
        }
        // try 3 times fail
        throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "协议编号生成失败，请稍后重试");
    }

}
