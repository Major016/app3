package cn.caijiajia.themis.application.job.mediate.impl;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.themis.application.converter.mediate.MediateCaseInfoConverter;
import cn.caijiajia.themis.application.job.context.MedContext;
import cn.caijiajia.themis.application.job.mediate.MedAbstractService;
import cn.caijiajia.themis.application.manager.file.OssManager;
import cn.caijiajia.themis.application.manager.general.MedCenterOperatingTenantManager;
import cn.caijiajia.themis.application.utils.EasyExcelUtil;
import cn.caijiajia.themis.application.utils.UniqueNoUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.JobStatus;
import cn.caijiajia.themis.domain.enums.MedOssTypeEnum;
import cn.caijiajia.themis.domain.med.MedCaseBO;
import cn.caijiajia.themis.dto.bo.mediate.MedMqOssMsgBo;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.MedContactInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCustInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.MedOrderInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.mapper.BatchJobStatusChildMapper;
import cn.caijiajia.themis.infrastructure.themis.mapper.BatchJobStatusMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 调解oss生成
 */
@Service
@Slf4j
public class MedGenerateOssService extends MedAbstractService<MedContext, String> {
    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private BatchJobStatusMapper batchJobStatusMapper;

    @Autowired
    private MedCaseInfoDAO medCaseInfoDAO;

    @Autowired
    private BatchJobStatusChildMapper batchJobStatusChildMapper;

    @Autowired
    private Configs configs;

    @Resource
    private OssManager ossManager;
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    @Autowired
    private MedContactInfoDAO medContactInfoDAO;

    @Autowired
    private MedOrderInfoDAO medOrderInfoDAO;

    @Autowired
    private MedCustInfoDAO medCustInfoDAO;
    @Resource
    private MediateCaseInfoConverter mediateCaseInfoConverter;
    @Autowired
    private MedCenterOperatingTenantManager medCenterOperatingTenantManager;

    /**
     * 是否可以执行
     * @param medContext medContext
     * @return boolean
     */
    @Override
    public boolean isExecute(MedContext medContext) {
        String key = getRedisKey(medContext);
        try{
            distributedLock.lock(key);
            //判断依赖job是否执行
            int doneNum = getDependenceNumByBatchNoJobChannel(medContext.getBatchNo(),medContext.getDependenceJobs(), medContext.getChannel());
            if(medContext.getDependenceJobs().size()!=doneNum){
                log.info("未产出数据:{}，跳过",medContext.getDependenceJobs());
                return false;
            }
            //判断当前job的状态
            String status = getStatusByBatchNoJobChannel(medContext.getBatchNo(),medContext.getMedJobTypeEnum().name(),medContext.getChannel());
            if(JobStatus.DONE.name().equals(status)){
                log.info("任务已完成，跳过");
                return false;
            }

            if(StringUtil.isBlank(status)){
                //初始化父任务
                initParentJob(medContext.getBatchNo(),medContext.getMedJobTypeEnum().name(),medContext.getChannel());
            }

            //判断当前子job是否完成
            String childStatus = getChildStatusByBatchNoJobChannel(medContext.getBatchNo(),medContext.getMedJobTypeEnum().name(),medContext.getChannel(),medContext.getShardingItem()+"");
            if(StringUtil.isBlank(childStatus)){
                //初始化子任务
                initChildJob(medContext.getBatchNo(),medContext.getMedJobTypeEnum().name(),medContext.getShardingItem(),medContext.getChannel());
                log.info("initChildJob, getShardingItem:{}",medContext.getShardingItem());
                return true;
            }else if(JobStatus.DONE.name().equals(childStatus)){
                log.info("子任务已完成，跳过");
                return false;
            }else if(JobStatus.RUNNING.name().equals(childStatus)){
                log.info("子任务运行中，跳过");
                return false;
            }else if(JobStatus.PAUSED.name().equals(childStatus)){
                //恢复子任务
                updateChildJobStatus(medContext.getBatchNo(),medContext.getMedJobTypeEnum().name(),medContext.getShardingItem(),medContext.getChannel(),JobStatus.RUNNING.name());
                log.info("恢复子任务");
                return true;
            }
        }finally {
            distributedLock.unlock(key);
        }
        return false;
    }

    /**
     * 获取批次号
     * @param context 上线文
     * @return String
     */
    @Override
    public String getBatchNo(MedContext context) {
        String batchNo = UniqueNoUtil.getTodayBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;
    }


    /**
     * 根据批次号和调解上下文获取数据
     * 此方法用于根据特定批次号和药物上下文环境检索相关数据
     *
     * @param batchNo 批次号，用于标识数据批次
     * @param context 上下文环境，包含检索数据所需的环境信息
     * @return 返回一个字符串列表，包含检索到的数据项
     */
    @Override
    public List<String> getData(String batchNo, MedContext context) {
        List<String> ruleCodes = new ArrayList<>();
        List<String> medRuleList = medCaseInfoDAO.queryMedRuleList(batchNo,context.getChannel());
        if(CollectionUtils.isEmpty(medRuleList)){
            return ruleCodes;
        }
        if(Objects.equals(context.getShardingTotal(), 1) || Objects.equals(context.getShardingTotal(), 0)){
            return medRuleList;
        }
        for(String ruleCode:medRuleList){
            if(Math.abs(ruleCode.hashCode()%context.getShardingTotal())==context.getShardingItem()){
                ruleCodes.add(ruleCode);
            }
        }
        return ruleCodes;
    }

    /**
     * 处理数据
     * @param context 上下文
     * @param list 数据
     */
    @Override
    public void dealData(MedContext context, List<String> list) {
        checkMkdir(Constants.TMP_MED_FOLDER);
        list.forEach(ruleCode->{
            try{
                // oss地址
                String ossFilePath = Constants.OSS_MED_FOLDER + DateUtil.today();
                // 生成案件信息文件
                String medCaseInfoFileName = this.createCsvAndUpload(context, ruleCode, ossFilePath, MedOssTypeEnum.MED_CASE_INFO);
                if (StringUtils.isBlank(medCaseInfoFileName)) {
                    log.info("no med case need sync to ares,ruleCode:{}", ruleCode);
                    return;
                }
                MedMqOssMsgBo medMqOssMsgBo = new MedMqOssMsgBo();
                medMqOssMsgBo.setBizSerial(context.getBatchNo()+ruleCode);
                medMqOssMsgBo.setFileBucket(configs.getOssConfig().getHuanbeiBucketName());
                medMqOssMsgBo.setFilePath(ossFilePath);
                Map<String, String> fileMap = new HashMap<>();
                fileMap.put(MedOssTypeEnum.MED_CASE_INFO.getCode(), medCaseInfoFileName);
                fileMap.put(MedOssTypeEnum.MED_CONTACT_INFO.getCode(),createCsvAndUpload(context,ruleCode,ossFilePath,MedOssTypeEnum.MED_CONTACT_INFO));
                fileMap.put(MedOssTypeEnum.MED_CUST_INFO.getCode(),createCsvAndUpload(context,ruleCode,ossFilePath,MedOssTypeEnum.MED_CUST_INFO));
                fileMap.put(MedOssTypeEnum.MED_ORDER_INFO.getCode(),createCsvAndUpload(context,ruleCode,ossFilePath,MedOssTypeEnum.MED_ORDER_INFO));
                medMqOssMsgBo.setFileMap(fileMap);
                //发消息
                rabbitTemplate.convertAndSend(Constants.MED_GENERATE_OSS_EXCHANGE,null, medMqOssMsgBo);
                context.getCompleteCount().getAndIncrement();
            }catch (Exception e){
                context.getErrorCount().getAndIncrement();
                log.error("oss生成dealDatafail:{}",ruleCode,e);
            }
        });

    }

    /**
     * 创建csv文件并上传
     * @param context context
     * @param ruleCode ruleCode
     * @param ossFilePath ossFilePath
     * @param fileType fileType
     * @return return
     */
    public String createCsvAndUpload(MedContext context,String ruleCode,String ossFilePath,MedOssTypeEnum fileType){
        List<?> dataList = null;
        Class<?> clazz = null;
        switch (fileType){
            case MED_CASE_INFO:
                List<MedCaseInfo> dbDataList = medCaseInfoDAO.selectFilingInfoByRuleCode(context.getBatchNo(), context.getChannel(), ruleCode);
                if (CollectionUtils.isEmpty(dbDataList)) {
                    // 无案件数据需要同步到作业系统
                    return StringUtils.EMPTY;
                }
                // 数据转化
                dataList = this.assembleMedCaseInfo(dbDataList);
                clazz = MedCaseBO.class;
                break;
            case MED_CONTACT_INFO:
                 dataList = medContactInfoDAO.selectOssInfoByRuleCode(context.getBatchNo(), context.getChannel(), ruleCode);
                 clazz = MedContactInfo.class;
                break;
            case MED_CUST_INFO:
                dataList = medCustInfoDAO.selectOssInfoByRuleCode(context.getBatchNo(), context.getChannel(), ruleCode);
                clazz = MedCustInfo.class;
                 break;
            case MED_ORDER_INFO:
                dataList = medOrderInfoDAO.selectOssInfoByRuleCode(context.getBatchNo(), context.getChannel(), ruleCode);
                clazz = MedOrderInfo.class;
                break;
            default:
               throw new CjjClientException(1000,"Unsupported file type: " + fileType);
        }
        String fileName = generateFileName(context.getBatchNo(), fileType.getCode(), dataList.size(), ruleCode);
        String tempPathName = Constants.TMP_MED_FOLDER + fileName;
        EasyExcelUtil.createCsvFile(tempPathName, clazz, dataList);
        File tempFile = new File(tempPathName);
        ossManager.tryUploadFile(Constants.HUAN_BEI, configs.getOssConfig().getHuanbeiBucketName(),ossFilePath,tempFile);
        try{
            Files.delete(tempFile.toPath());
        }catch (Exception fe){
            log.warn("ruleCode:{}",fileName,fe);
        }
        return fileName;
    }

    /**
     * 生成文件名字
     * @param batchNo batchNo
     * @param fileType fileType
     * @param num num
     * @param ruleCode ruleCode
     * @return return
     */
    public String generateFileName(String batchNo,String fileType,int num,String ruleCode){
        return batchNo +Constants.LINE+fileType+Constants.LINE+ruleCode+Constants.LINE+num+Constants.LINE+ RandomUtil.randomString(6)+Constants.CSV;
    }

    /**
     * 创建文件夹
     * @param path path
     */
    public void checkMkdir(String path){
        File folder = new File(path);
        if (!folder.exists()) {
            try {
                folder.mkdirs();
            } catch (Exception e) {
                throw new CjjServerException(e);
            }
        }
    }

    /**
     * 后缀处理
     * @param medContext 上下文对象
     */
    @Override
    public void postExecute(MedContext medContext) {
        // 更新子job状态
        BatchJobStatusChildExample childExample = new BatchJobStatusChildExample();
        childExample.createCriteria().andBatchNoEqualTo(medContext.getBatchNo())
                .andJobTypeEqualTo(medContext.getMedJobTypeEnum().name())
                .andChannelEqualTo(medContext.getChannel())
                .andShardingItemEqualTo(medContext.getShardingItem() + "");
        List<BatchJobStatusChild> batchJobStatusChildrens = batchJobStatusChildMapper.selectByExample(childExample);
        BatchJobStatusChild childJob = batchJobStatusChildrens.get(0);
        if (medContext.getErrorCount().intValue() >0) {//10可配置
            childJob.setStatus(JobStatus.PAUSED.name());
        }else{
            childJob.setStatus(JobStatus.DONE.name());
        }
        Date now = new Date();
        int succTotal=childJob.getSuccTotal()+medContext.getCompleteCount().intValue();
        childJob.setSuccTotal(succTotal);
        childJob.setFailedTotal(medContext.getErrorCount().intValue());
        childJob.setUpdatedAt(now);
        batchJobStatusChildMapper.updateByPrimaryKeySelective(childJob);

        // 更新父job状态
        // 分布式lock
        String key = getRedisKey(medContext);

        distributedLock.lock(key);
        try {
            // 查询子job状态为DONE的数量是否和shardingTotal相等
            childExample.clear();
            childExample.createCriteria().andBatchNoEqualTo(medContext.getBatchNo())
                    .andJobTypeEqualTo(medContext.getMedJobTypeEnum().name())
                    .andChannelEqualTo(medContext.getChannel())
                    .andStatusEqualTo(JobStatus.DONE.name());
            List<BatchJobStatusChild> childList = batchJobStatusChildMapper.selectByExample(childExample);

            if (childList.size() == medContext.getShardingTotal()) {
                BatchJobStatusExample parentExample = new BatchJobStatusExample();
                parentExample.createCriteria().andBatchNoEqualTo(medContext.getBatchNo())
                        .andChannelEqualTo(medContext.getChannel())
                        .andJobTypeEqualTo(medContext.getMedJobTypeEnum().name());
                List<BatchJobStatus> parentJobs = batchJobStatusMapper.selectByExample(parentExample);
                BatchJobStatus parentJobStatus = parentJobs.get(0);
                if(!Objects.equals(parentJobStatus.getStatus(), JobStatus.DONE.name())){
                    int successNum = childList.stream().mapToInt(BatchJobStatusChild::getSuccTotal).sum();
                    int failNum = childList.stream().mapToInt(BatchJobStatusChild::getFailedTotal).sum();
                    // 更新父job
                    parentJobStatus.setStatus(JobStatus.DONE.name());
                    parentJobStatus.setTotal(successNum + failNum);
                    parentJobStatus.setSuccTotal(successNum);
                    parentJobStatus.setFailedTotal(failNum);
                    parentJobStatus.setUpdatedAt(new Date());
                    parentJobStatus.setCompleteTime(now);
                    batchJobStatusMapper.updateByPrimaryKeySelective(parentJobStatus);
                }
            }
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 分片数量
     * @return return
     */
    @Override
    public int dataSplitQuantity() {
        return 10;
    }

    /**
     * 根据上下文对象生成Redis缓存键
     *
     * @param medContext 医疗上下文对象，包含用于生成Redis键的属性
     * @return 返回生成的Redis缓存键
     */
    public String getRedisKey(MedContext medContext){

        return Constants.THEMIS+Constants.COLON_EN + medContext.getMedJobTypeEnum().name() + "_" + medContext.getChannel();
    }

    /**
     * 调解案件数据转化
     *
     * @param medCaseInfoList 调解案件
     * @return List<MedCaseBO>
     */
    private List<MedCaseBO> assembleMedCaseInfo(List<MedCaseInfo> medCaseInfoList) {
        // 数据转化
        return medCaseInfoList.stream()
                .map(medCaseInfo -> {
                    MedCaseBO medCaseBO = mediateCaseInfoConverter.medCaseInfo2MedCaseBO(medCaseInfo);
                    // 调解中心
                    String medCenterCode = medCaseInfo.getMedCenterCode();
                    // 作业系统租户
                    String tenantCode = medCenterOperatingTenantManager.getOperatingTenantByMedCenter(medCenterCode);
                    medCaseBO.setTenantCode(tenantCode);
                    return medCaseBO;
                })
                .collect(Collectors.toList());
    }
}
