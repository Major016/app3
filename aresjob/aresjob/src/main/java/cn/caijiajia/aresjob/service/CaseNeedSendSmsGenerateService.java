package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoRecord;
import cn.caijiajia.aresjob.ares.domain.PlcConstantConfig;
import cn.caijiajia.aresjob.ares.domain.PlcPersonalContact;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoRecordMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcPersonalContactMapper;
import cn.caijiajia.aresjob.common.req.SendEmailMsgReq;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.configuration.TianJinBinHaiConfig;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.enums.Constants;
import cn.caijiajia.aresjob.enums.ErrorResponseConstant;
import cn.caijiajia.aresjob.job.context.JobContext;
import cn.caijiajia.aresjob.model.SendSmsCaseDTO;
import cn.caijiajia.aresjob.repository.PlcConstantConfigRepository;
import cn.caijiajia.aresjob.util.*;
import cn.caijiajia.collectionbase.config.CollectionRedisKey;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionbase.resp.JobExecStatusResp;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.IRedisClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 短信文件生成
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class CaseNeedSendSmsGenerateService {
    @Resource
    private PlcConstantConfigRepository plcConstantConfigRepository;
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Resource
    private PlcPersonalContactMapper plcPersonalContactMapper;
    @Resource
    private Configs configs;
    @Resource(name = "aresJobObject")
    private IRedisClient<String, Object> redisClient;
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;
    @Resource
    private DistributedLock distributedLock;
    /**
     * 常量查询(滨海短信筛选规则码、滨海短信筛选电话码、滨海短信筛选组织机构、滨海短信回电号码)
     */
    private static final List<String> CONSTANT_CODE_LIST = Arrays.asList(cn.caijiajia.collectionbase.common.Constants.TJ_RULE_CODE,
            cn.caijiajia.collectionbase.common.Constants.TJ_PHONE_CODE,
            cn.caijiajia.collectionbase.common.Constants.TJ_DEPT_NAME,
            cn.caijiajia.collectionbase.common.Constants.TJ_CALL_BACK_NO);

    /**
     * 短信文件生成
     *
     * @param context 上下文
     */
    public void tryGenerateCaseSmsFile(JobContext context) {
        // 锁key
        String lockKey = RedisConstant.TIAN_JIN_BIN_HAI_CASE_SMS;
        // 批次号
        String batchNo = context.getBatchNo();
        // 加锁：此业务全局只能并发1个任务
        boolean isLock = distributedLock.tryLock(lockKey);
        // 是否加锁成功
        if (isLock) {
            try {
                // 短信文件生成
                this.generateCaseSmsFile(context);
            } catch (CjjException e) {
                log.error("check error error,batchNo:{}", batchNo, e);
                // 写入结果
                this.writeResult(batchNo, CommonFlag.NO, e.getMessage());
            } catch (Exception e) {
                log.error("run error,batchNo:{}", batchNo, e);
                // 写入结果
                this.writeResult(batchNo, CommonFlag.NO, "系统忙不过来啦，稍等一下！");
            } finally {
                distributedLock.unlock(lockKey);
            }
            return;
        }
        log.info("try lock fail,batchNo:{}", batchNo);
        // 写入结果
        this.writeResult(batchNo, CommonFlag.NO, "已有任务执行中，请稍后重试！");
    }

    /**
     * 短信文件生成
     *
     * @param context 上下文
     */
    public void generateCaseSmsFile(JobContext context) {
        // 批次号
        String batchNo = context.getBatchNo();
        // 常量数据准备
        Map<String, Map<String, String>> constantMap = this.prepareConstants();
        // 文件路径：/tmp/tianjinbinhai/c3e3993f-8cfd-4d61-baf9-80c7842a7994
        String rootTmpFilePath = StringUtils.joinWith(File.separator, Constants.TIAN_JIN_BIN_HAI_TMP_FILE_PATH, batchNo);
        // 生成CSV
        this.generateCsv(batchNo, rootTmpFilePath, constantMap);
        // 生成ZIP
        String password = RandomStringUtils.randomAlphanumeric(10);
        String zipFileName = this.zipCsv(batchNo, rootTmpFilePath, password);
        // 上传到sftp
        this.upload2Sftp(batchNo, rootTmpFilePath, zipFileName);
        // 发送邮件
        this.sendEmail(batchNo, zipFileName, password);
        // 写入结果
        this.writeResult(batchNo, CommonFlag.YES, "成功");
        // 删除本地临时文件
        this.deleteTmpFile(rootTmpFilePath, batchNo);
    }

    /**
     * 常量数据准备
     *
     * @return Map<String, Map < String, String>>
     */
    private Map<String, Map<String, String>> prepareConstants() {
        // 查询常量
        List<PlcConstantConfig> plcConstantConfigList = plcConstantConfigRepository.findByParentParamCode(CONSTANT_CODE_LIST);
        if (CollectionUtils.isEmpty(plcConstantConfigList)) {
            // 所有常量未配置
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "天津滨海所有常量未配置，请稍后重试！");
        }
        // 组装常量Map
        Map<String, Map<String, String>> constantMap = plcConstantConfigRepository.assembleParamNameAndParamValueMap(plcConstantConfigList);
        // Check常量
        if (constantMap.size() != CONSTANT_CODE_LIST.size()) {
            // 过滤未配置的常量
            Set<String> constantCodeSet = constantMap.keySet();
            List<String> missConfigList = CONSTANT_CODE_LIST.stream().filter(constantCode -> !constantCodeSet.contains(constantCode)).collect(Collectors.toList());
            // 存在常量未配置
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "天津滨海存在常量" + StringUtils.join(missConfigList, "、") + "未配置，请稍后重试！");
        }
        return constantMap;
    }

    /**
     * 生成CSV
     *
     * @param batchNo         批次号
     * @param rootTmpFilePath 临时文件地址
     * @param constantMap     常量Map
     */
    private void generateCsv(String batchNo, String rootTmpFilePath, Map<String, Map<String, String>> constantMap) {
        // 常量
        List<String> ruleCodesFilter = new ArrayList<>(constantMap.get(cn.caijiajia.collectionbase.common.Constants.TJ_RULE_CODE).values());
        List<String> phoneCodesFilter = new ArrayList<>(constantMap.get(cn.caijiajia.collectionbase.common.Constants.TJ_PHONE_CODE).values());
        // 初步圈选案件
        List<PlcCaseInfo> initPlcCaseInfoList = plcCaseInfoMapper.selectNeedSendSmsCase(ruleCodesFilter, phoneCodesFilter);
        if (CollectionUtils.isEmpty(initPlcCaseInfoList)) {
            // 无待处理案件
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "无待处理案件，请检查后重试！");
        }
        // 文件计数
        AtomicInteger fileIndex = new AtomicInteger();
        // 配置
        TianJinBinHaiConfig tianJinBinHaiConfig = configs.getTianJinBinHaiConfig();
        Integer sftpFileDataSize = tianJinBinHaiConfig.getSftpFileDataSize();
        // 单个sftp文件，临时存储数据
        List<SendSmsCaseDTO> singleFileDataList = new ArrayList<>(sftpFileDataSize);
        // 拆分数据处理
        Integer aresJobSqlBatchSize = configs.getAresJobSqlBatchSize();
        List<List<PlcCaseInfo>> lists = Lists.partition(initPlcCaseInfoList, aresJobSqlBatchSize);
        // 分组处理
        for (List<PlcCaseInfo> list : lists) {
            // 准备数据
            this.filterCase(batchNo, list, constantMap, singleFileDataList);
            // 是否可以写入csv:如果单个文件满了，则统一写入文件
            if (singleFileDataList.size() >= sftpFileDataSize) {
                // 切分sftp数据
                List<SendSmsCaseDTO> subList = singleFileDataList.subList(0, sftpFileDataSize);
                // 写入Csv
                this.writeCaseToCsv(batchNo, rootTmpFilePath, fileIndex, subList);
                // 清空内存数据
                singleFileDataList.removeAll(subList);
            }
        }
        // 是否可以写入csv:如果还有剩余数据，则写入文件
        if (CollectionUtils.isNotEmpty(singleFileDataList)) {
            // 写入Csv
            this.writeCaseToCsv(batchNo, rootTmpFilePath, fileIndex, singleFileDataList);
            // 清空内存数据
            singleFileDataList.clear();
        }
        // check文件是否生成过
        if (fileIndex.get() == 0) {
            // 无待处理案件
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "无待处理案件，请检查后重试！");
        }
    }

    /**
     * 进一步过滤案件
     *
     * @param batchNo            批次号
     * @param plcCaseInfoList    案件
     * @param constantMap        常量
     * @param singleFileDataList 单个sftp文件，临时存储数据
     */
    private void filterCase(String batchNo,
                            List<PlcCaseInfo> plcCaseInfoList,
                            Map<String, Map<String, String>> constantMap,
                            List<SendSmsCaseDTO> singleFileDataList) {
        // 常量
        List<String> deptNamesFilter = new ArrayList<>(constantMap.get(cn.caijiajia.collectionbase.common.Constants.TJ_DEPT_NAME).values());
        Map<String, String> deptNameAndCallBackNos = constantMap.get(cn.caijiajia.collectionbase.common.Constants.TJ_CALL_BACK_NO);
        // 客户号
        List<String> currentCaseNumbers = plcCaseInfoList.stream().map(PlcCaseInfo::getCaseNumber).collect(Collectors.toList());
        // 进一步过滤圈选案件: by 主催机构
        List<PlcCaseInfoRecord> caseFilterByDeptNameList = plcCaseInfoRecordMapper.selectSimpleByCaseNumberAndDeptName(currentCaseNumbers, deptNamesFilter);
        if (CollectionUtils.isEmpty(caseFilterByDeptNameList)) {
            // 无待处理案件
            log.info("filter deptNames result:no caseNumber,batchNo:{},deptNamesFilter:{},currentCaseNumbers:{}", batchNo, deptNamesFilter, currentCaseNumbers);
            return;
        }
        // 进一步过滤圈选案件: by 案件本人注册手机号
        currentCaseNumbers = caseFilterByDeptNameList.stream().map(PlcCaseInfoRecord::getCaseNumber).collect(Collectors.toList());
        List<PlcPersonalContact> caseFilterByPersonContactList = plcPersonalContactMapper.selectSimplePersonalContact(currentCaseNumbers);
        if (CollectionUtils.isEmpty(caseFilterByPersonContactList)) {
            // 无待处理案件
            log.info("filter personal contact result:no caseNumber,batchNo:{},currentCaseNumbers:{}", batchNo, currentCaseNumbers);
            return;
        }
        // 主催机构名称、主催姓名
        Map<String, List<PlcCaseInfoRecord>> caseNumberAndCaseInfoRecordMap = caseFilterByDeptNameList.stream()
                .collect(Collectors.groupingBy(PlcCaseInfoRecord::getCaseNumber));
        // 案件号、客户姓名
        Map<String, String> caseNumberAndCustomerNameMap = plcCaseInfoList.stream()
                .collect(Collectors.toMap(PlcCaseInfo::getCaseNumber, PlcCaseInfo::getCustomerName, (k1, k2) -> k2));
        // 组装数据
        caseFilterByPersonContactList.forEach(caseFilterByPersonContact -> {
            String caseNumber = caseFilterByPersonContact.getCaseNumber();
            // 主催机构名称、主催姓名
            List<PlcCaseInfoRecord> plcCaseInfoRecordList = caseNumberAndCaseInfoRecordMap.get(caseNumber);
            PlcCaseInfoRecord plcCaseInfoRecord = plcCaseInfoRecordList.get(0);
            String deptName = plcCaseInfoRecord.getDeptName();
            // 组装
            SendSmsCaseDTO sendSmsCaseDTO = new SendSmsCaseDTO();
            sendSmsCaseDTO.setCaseNumber(caseNumber);
            sendSmsCaseDTO.setCustomerName(caseNumberAndCustomerNameMap.get(caseNumber));
            sendSmsCaseDTO.setPhone(caseFilterByPersonContact.getContValue());
            sendSmsCaseDTO.setCollectorName(plcCaseInfoRecord.getCurrentCollectorRealName());
            sendSmsCaseDTO.setCollectorDeptName(deptName);
            sendSmsCaseDTO.setCollectorDeptPhone(deptNameAndCallBackNos.get(deptName));
            singleFileDataList.add(sendSmsCaseDTO);
        });
        log.info("filter case suc,batchNo:{},source:{},target:{}", batchNo, plcCaseInfoList.size(), singleFileDataList.size());
    }

    /**
     * 把案件写入文件
     *
     * @param batchNo            批次号
     * @param rootTmpFilePath    临时文件地址
     * @param fileIndex          文件索引
     * @param singleFileDataList 单个sftp文件，临时存储数据
     */
    private void writeCaseToCsv(String batchNo, String rootTmpFilePath, AtomicInteger fileIndex, List<SendSmsCaseDTO> singleFileDataList) {
        // 日期
        // 文件名称：天津滨海短信文件 + 批次号 + {序号}.csv
        String currentFileName = StringUtils.joinWith(Constants.UNDERLINE, Constants.TIAN_JIN_BIN_HAI, batchNo, fileIndex.incrementAndGet()) + ".csv";
        // 文件路径：/tmp/tianjinbinhai/c3e3993f-8cfd-4d61-baf9-80c7842a7994 + / + 天津滨海短信文件 + 日期(年月日时分) + {序号}.csv
        String currentFullFilePath = StringUtils.joinWith(File.separator, rootTmpFilePath, currentFileName);
        try {
            EasyExcelUtil.createCsv(FileUtils.openOutputStream(new File(currentFullFilePath)), SendSmsCaseDTO.class, singleFileDataList);
            log.info("generate csv suc,batchNo:{},currentFileName:{},row:{},currentFullFilePath:{}", batchNo, currentFileName, singleFileDataList.size(), currentFullFilePath);
        } catch (IOException e) {
            log.error("generate csv error,batchNo:{},currentFullFilePath:{}", batchNo, currentFullFilePath, e);
            // 生成csv失败
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "生成文件失败，请检查后重试！");
        }
    }

    /**
     * zip
     *
     * @param batchNo         批次号
     * @param rootTmpFilePath 临时文件地址
     * @param password        密码
     * @return String
     */
    private String zipCsv(String batchNo, String rootTmpFilePath, String password) {
        // 年月日时分
        Date now = new Date();
        String ymdhm = DateUtils.convert2Str(now, DateUtils.YMDHM2);
        // 文件名称：天津滨海短信文件 + _ + 日期(年月日时分).zip
        String zipFileName = StringUtils.joinWith(Constants.UNDERLINE, Constants.TIAN_JIN_BIN_HAI, ymdhm) + ".zip";
        String zipFilePath = StringUtils.joinWith(File.separator, rootTmpFilePath, zipFileName);
        // 压缩
        Zip4jUtil.zipFolderWithPassword(new File(rootTmpFilePath), zipFilePath, password);
        log.info("zip csv suc,batchNo:{},zipFilePath:{},password:{}", batchNo, zipFilePath, password);
        return zipFileName;
    }

    /**
     * sftp
     *
     * @param batchNo         批次号
     * @param rootTmpFilePath 临时文件地址
     * @param zipFileName     压缩包名称
     */
    private void upload2Sftp(String batchNo, String rootTmpFilePath, String zipFileName) {
        // Sftp文件路径：/tianjinbinhai
        TianJinBinHaiConfig tianJinBinHaiConfig = configs.getTianJinBinHaiConfig();
        String sftpPath = tianJinBinHaiConfig.getSftpPath();
        // 创建sftpServer
        SftpServer sftpServer = SftpServer.builder()
                .host(tianJinBinHaiConfig.getSftpHost())
                .port(Integer.parseInt(tianJinBinHaiConfig.getSftpPort()))
                .username(tianJinBinHaiConfig.getSftpAccount())
                .password(tianJinBinHaiConfig.getSftpPassword())
                .build();
        // 创建sftpServer
        SFTPUtil sftp = new SFTPUtil(sftpServer);
        try {
            String zipFilePath = StringUtils.joinWith(File.separator, rootTmpFilePath, zipFileName);
            log.info("sftp upload start,batchNo:{},zipFilePath:{}", batchNo, zipFilePath);
            // 读取压缩包
            InputStream zipInputStream = Files.newInputStream(Paths.get(zipFilePath));
            // sftp登陆
            sftp.login();
            // 删除上一次记录
            sftp.deleteDir(sftpPath);
            // 上传sftp
            boolean result = sftp.upload(sftpPath, zipFileName, zipInputStream);
            if (!result) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "sftp上传失败,请稍后重试！");
            }
            log.info("sftp upload suc,batchNo:{}", batchNo);
        } catch (Exception e) {
            log.error("sftp upload error,batchNo:{}", batchNo, e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "sftp上传失败,请稍后重试！");
        } finally {
            sftp.logout();
        }
    }

    /**
     * 发送邮件
     *
     * @param batchNo     批次号
     * @param zipFileName 压缩包名称
     * @param password    密码
     */
    private void sendEmail(String batchNo, String zipFileName, String password) {
        log.info("sendEmail-start,batchNo:{}", batchNo);
        TianJinBinHaiConfig tianJinBinHaiConfig = configs.getTianJinBinHaiConfig();
        // 发邮件
        SendEmailMsgReq req = new SendEmailMsgReq();
        req.setEmail(tianJinBinHaiConfig.getEmail());
        req.setTrigger(tianJinBinHaiConfig.getEmailTrigger());
        req.setUid(Constants.DEFAULT_UID);
        // 邮件内容变量
        req.setZipName(zipFileName);
        req.setPassword(password);
        rabbitTemplate.convertAndSend(tianJinBinHaiConfig.getEmailExchange(), null, JSON.toJSONString(req));
        log.info("sendEmail-end,batchNo:{},req:{}", batchNo, req);
    }

    /**
     * 写入处理结果
     *
     * @param batchNo     批次号
     * @param commonFlag  结果
     * @param description 描述
     */
    private void writeResult(String batchNo, CommonFlag commonFlag, String description) {
        // redis数据
        JobExecStatusResp resp = new JobExecStatusResp();
        resp.setResult(String.valueOf(commonFlag.getCodeIntValue()));
        resp.setDescription(description);
        String key = CollectionRedisKey.AresJobExecStatus.REDIS_KEY + batchNo;
        // 写入redis
        redisClient.set(key, resp);
        // 设置过期时间
        redisClient.getRedisOps().expire(key, CollectionRedisKey.AresJobExecStatus.EXPIRE_TIME, CollectionRedisKey.AresJobExecStatus.TIME_UNIT);
    }

    /**
     * 删除临时文件
     *
     * @param rootTmpFilePath 临时文件地址
     * @param batchNo         批次号
     */
    private void deleteTmpFile(String rootTmpFilePath, String batchNo) {
        try {
            FileUtils.deleteDirectory(new File(rootTmpFilePath));
        } catch (IOException e) {
            log.error("delete tmp file error,batchNo:{},rootTmpFilePath:{}", batchNo, rootTmpFilePath, e);
        }
    }
}
