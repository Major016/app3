package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusChildMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcViolationLevelMapper;
import cn.caijiajia.aresjob.config.DpOssConfig;
import cn.caijiajia.aresjob.config.JobConfig;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.converter.ViolationConverter;
import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.enums.Constants;
import cn.caijiajia.aresjob.error.ResponseCode;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.DpOssContext;
import cn.caijiajia.aresjob.model.DpPushResultBO;
import cn.caijiajia.aresjob.model.PlcViolationLevelBo;
import cn.caijiajia.aresjob.service.PlcBatchJobService;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.aresjob.util.JsonUtil;
import cn.caijiajia.aresjob.util.ShardingUtil;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionbase.manager.OssManager;
import cn.caijiajia.collectionbase.util.FileUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.common.StringUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * 违规导入服务
 */
@Service
@Slf4j
public class ViolationImportService extends CollectionAbstractService<DpOssContext, OSSObjectSummary> {
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private Configs configs;
    @Resource
    private OssManager ossManager;
    @Resource
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;
    @Resource
    private PlcBatchJobStatusChildMapper plcBatchJobStatusChildMapper;
    @Resource
    private PlcViolationLevelMapper plcViolationLevelMapper;
    @Resource
    private PlcBatchJobService plcBatchJobService;
    @Resource
    private ViolationConverter validationConverter;

    @Override
    public boolean isExecute(DpOssContext dpOssContext) {
        //加锁取一个信息
        String redisKey = RedisConstant.REDIS_KEY_PREFIX+RedisConstant.USER_VIOLATION_REDIS + dpOssContext.getBatchNo();
        boolean isLock =distributedLock.tryLock(redisKey);
        if(!isLock){
            return false;
        }
        try {
            boolean isDpTaskFinish = this.isDpTaskFinish(dpOssContext);
            if (!isDpTaskFinish) {
                log.info("dp is not finish");
                return false;
            }
            // 判断当前主job是否为空,空则初始化主job
            PlcBatchJobStatusExample parentExample = new PlcBatchJobStatusExample();
            parentExample.createCriteria()
                    .andBatchNoEqualTo(dpOssContext.getBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.VIOLATION_IMPORT_JOB.name());
            List<PlcBatchJobStatus> parentStatusList = plcBatchJobStatusMapper.selectByExample(parentExample);
            if (CollectionUtils.isEmpty(parentStatusList)) {
                // 初始化主job
                this.initParentJob(dpOssContext.getBatchNo(), CollectionJobEnum.VIOLATION_IMPORT_JOB.name(), Constants.SHE_HE);
            }
            // 判断当前子job是否正在运行中
            PlcBatchJobStatusChildExample childExample = new PlcBatchJobStatusChildExample();
            childExample.createCriteria().andBatchNoEqualTo(dpOssContext.getBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.VIOLATION_IMPORT_JOB.name())
                    .andShardingItemEqualTo(dpOssContext.getShardingItem() + "");
            List<PlcBatchJobStatusChild> childList = plcBatchJobStatusChildMapper.selectByExample(childExample);
            if (CollectionUtils.isEmpty(childList)) {
                // 初始化子job
                this.initChildJob(dpOssContext.getBatchNo(), CollectionJobEnum.VIOLATION_IMPORT_JOB.name(), dpOssContext.getShardingItem(), Constants.SHE_HE);
            } else {
                return false;
            }
        } catch (Exception e) {
            log.warn("ViolationImportService isExecute is fail", e);
            return false;
        } finally {
            distributedLock.unlock(redisKey);
        }
        return true;
    }

    /**
     * 获取批次号 并且设置数据源
     * @param context context
     * @return string
     */
    @Override
    public String getBatchNo(DpOssContext context) {
        String batchNo = context.getBatchNo();
        if(StringUtils.isNotEmpty(batchNo)){
            context.setDs(BatchNoUtil.getDsByBatchNo(batchNo));
        } else {
            batchNo = BatchNoUtil.getSimpleBatchNo();
            context.setBatchNo(batchNo);
            context.setDs(BatchNoUtil.getDsByBatchNo(context.getBatchNo()));
        }

        // dp
        final DpOssConfig dpOssConfig = configs.getDpOssConfig();
        context.setFlagTable(dpOssConfig.getViolationLevelResultDf());
        context.setDataTable(dpOssConfig.getViolationLevelPushDf());
        return batchNo;
    }

    @Override
    public List<OSSObjectSummary> getData(String batchNo, DpOssContext context) {
        DpOssConfig dpOssConfig = configs.getDpOssConfig();
        String account = dpOssConfig.getAccount();
        String bucketName = dpOssConfig.getBucketName();
        String tablePathPrefix = dpOssConfig.getPathPrefix() + Constants.SEPARATOR
                + context.getDataTable().getTableName() + Constants.SEPARATOR
                + dpOssConfig.getPartitionKey() + Constants.EQUAL + context.getDs() + Constants.SEPARATOR;
        ObjectListing objectListing = ossManager.tryListObjects(account, bucketName, tablePathPrefix);
        if (objectListing == null) {
            log.info("dataTable empty,context:{}", context);
            return null;
        }
        List<OSSObjectSummary> allObjectSummaries = objectListing.getObjectSummaries();
        if (CollectionUtils.isEmpty(allObjectSummaries)) {
            log.info("dataTable objectSummaries empty,context:{}", context);
            return null;
        }
        // 分片
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        return ShardingUtil.getCurrentShardingData(allObjectSummaries, shardingTotal, shardingItem);
    }

    @Override
    public void dealData(DpOssContext context, List<OSSObjectSummary> objectSummaries) {
        objectSummaries.forEach(ossObjectSummary -> {
            DpOssConfig dpOssConfig = configs.getDpOssConfig();
            String bucketName = dpOssConfig.getBucketName();
            String account = dpOssConfig.getAccount();
            List<String> fileContentList = ossManager.tryReadAllContent(account, bucketName, ossObjectSummary.getKey());
            log.info("dealSingleFileContent,context:{},size:{}", context, fileContentList.size());
            this.dealSingleFileContent(context, fileContentList);
        });
    }

    @Override
    public void postExecute(DpOssContext context) {
        String redisKey = RedisConstant.REDIS_KEY_PREFIX+RedisConstant.USER_VIOLATION_REDIS + context.getBatchNo() + Constants.DOWN;
        distributedLock.lock(redisKey);
        try {
            int shardingItem=context.getShardingItem();
            String batchNo = context.getBatchNo(),
                    type=CollectionJobEnum.VIOLATION_IMPORT_JOB.toString(),
                    tenantCode=Constants.SHE_HE;
            /*  1、更新子表
             */
            plcBatchJobService.updateByBatchNoAndJobTypeAndShardingItem(context.getCurrentShardingDataNum(),batchNo,type,shardingItem+"",tenantCode);
            /*  2、完成导入：更新主表
             */
            if (context.getShardingTotal()==plcBatchJobService.countByStatusAndBatchNoAndJobType(batchNo,type,tenantCode)){
                plcBatchJobService.updateByBatchNoAndJobType(context.getCurrentShardingDataNum(),batchNo,type,tenantCode);
            }
        }catch (Exception e) {
            log.error("违规导入，主子表更新异常：", e);
        }finally {
            distributedLock.unlock(redisKey);
        }
    }

    @Override
    public int dataSplitQuantity() {
        return 500;
    }

    /**
     * 判断dp任务是否完成
     * @param context context
     * @return 结果
     */
    private boolean isDpTaskFinish(DpOssContext context) {
        DpOssConfig.DpTableConfig flagTable = context.getFlagTable();
        List<String> allFileContentList = this.readDpTable(context.getDs(), flagTable.getTableName());
        return allFileContentList.stream()
                .anyMatch(fileContent -> {
                    String[] rowFields = fileContent.split(Constants.COMMA_EN);
                    if (rowFields.length >= flagTable.getColumnNum()) {
                        Map<String, String> fieldMap = this.parseLineContentFields(flagTable, rowFields);
                        DpPushResultBO dpPushResultBO = JsonUtil.readValue(JsonUtil.writeValueAsString(fieldMap), DpPushResultBO.class);
                        if(dpPushResultBO == null){
                            return false;
                        }
                        String dpBatchNo = dpPushResultBO.getBatchNo();
                        String dpBatchStatus = dpPushResultBO.getBatchStatus();
                        return context.getBatchNo().equals(dpBatchNo)
                                && CommonFlag.YES.getCode().equals(dpBatchStatus);
                    }
                    return false;
                });
    }

    /**
     * 读取DP表某个分区的全部数据
     *
     * @param ds    ds
     * @param table table
     * @return List<String>
     */
    private List<String> readDpTable(String ds, String table) {
        DpOssConfig dpOssConfig = configs.getDpOssConfig();
        String bucketName = dpOssConfig.getBucketName();
        String account = dpOssConfig.getAccount();
        String tablePathPrefix = dpOssConfig.getPathPrefix() + Constants.SEPARATOR
                + table + Constants.SEPARATOR
                + dpOssConfig.getPartitionKey() + Constants.EQUAL + ds + Constants.SEPARATOR;
        ObjectListing objectListing = ossManager.tryListObjects(account, bucketName, tablePathPrefix);
        if (objectListing == null) {
            log.info("table empty,ds:{},table:{}", ds, table);
            return Collections.emptyList();
        }
        List<OSSObjectSummary> objectSummaries = objectListing.getObjectSummaries();
        if (CollectionUtils.isEmpty(objectSummaries)) {
            log.info("table objectSummaries empty,ds:{},table:{}", ds, table);
            return Collections.emptyList();
        }
        List<String> allFileContentList = new ArrayList<>();
        objectSummaries.forEach(ossObjectSummary -> {
            InputStream inputStream = ossManager.tryDownloadFile(account, bucketName, ossObjectSummary.getKey());
            if (inputStream != null) {
                try {
                    List<String> fileContent = FileUtil.readFileInput(inputStream);
                    allFileContentList.addAll(fileContent);
                } catch (Exception e) {
                    log.error("error,ds:{},table:{}", ds, table, e);
                } finally {
                    try {
                        inputStream.close();
                    } catch (IOException e) {
                        log.error("error,ds:{},table:{}", ds, table, e);
                    }
                }
            }
        });
        return allFileContentList;
    }

    /**
     * 解析行数据字段
     *
     * @param dpTableConfig dpTableConfig
     * @param fields        fields
     * @return Map<String, String> map
     */
    protected Map<String, String> parseLineContentFields(DpOssConfig.DpTableConfig dpTableConfig, String[] fields) {
        Map<String, String> fieldMap = new HashMap<>(fields.length);
        List<DpOssConfig.DpTableColumnConfig> dpTableColumnConfigList = dpTableConfig.getDpTableColumnConfigs();
        dpTableColumnConfigList.stream()
                // 根据配置，需要的字段解析
                .filter(dpTableColumnConfig -> org.apache.commons.lang3.StringUtils.isNotBlank(dpTableColumnConfig.getFieldName()))
                .forEach(dpTableColumnConfig -> {
                    String fieldValue = fields[dpTableColumnConfig.getIndex()];
                    boolean isBlankOrNull = org.apache.commons.lang3.StringUtils.isBlank(fieldValue) || configs.getDpOssConfig().getEmptyValue().contains(fieldValue);
                    if (isBlankOrNull) {
                        // 默认值处理
                        boolean isHasDefaultValue = org.apache.commons.lang3.StringUtils.isNotBlank(dpTableColumnConfig.getDefaultValue());
                        if (isHasDefaultValue) {
                            fieldMap.put(dpTableColumnConfig.getFieldName(), dpTableColumnConfig.getDefaultValue());
                        }
                        return;
                    }
                    fieldMap.put(dpTableColumnConfig.getFieldName(), fieldValue);
                });
        return fieldMap;
    }

    /**
     * 处理单个文件数据
     *
     * @param context         context
     * @param fileContentList fileContentList
     */
    private void dealSingleFileContent(DpOssContext context, List<String> fileContentList) {
        DpOssConfig.DpTableConfig dataTable = context.getDataTable();
        // 成功数据量
        AtomicReference<Integer> successDataNum = new AtomicReference<>(0);
        // 失败数据量
        AtomicReference<Integer> failedDataNum = new AtomicReference<>(0);
        try {
            // 分批处理
            List<List<String>> list = Lists.partition(fileContentList, configs.getJobConfig().getSpiltSize());
            // 同步遍历处理
            list.forEach(fileContentPageList -> {
                // forkJoin拆分异步处理：当前小批次数据
                List<PlcViolationLevel> allList = fileContentPageList
                        .parallelStream()
                        .map(lineContent -> {
                            // 检查是否被中断
                            this.throwExceptionWhenInterrupt(context);
                            try {
                                // 解析单行数据
                                return this.parseLineContent(dataTable, lineContent);
                            } catch (Exception e) {
                                log.error("error,batchNo:{},jobType:{},lineContent:{}", context.getBatchNo(), CollectionJobEnum.VIOLATION_IMPORT_JOB.name(), lineContent, e);
                                // 更新当前小批次成功数据量
                                failedDataNum.set(failedDataNum.get() + 1);
                                return null;
                            }
                        })
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());
                // 插入DB
                this.saveSingleFileContent(allList);
                // 更新当前小批次成功数据量
                successDataNum.set(successDataNum.get() + allList.size());
            });
        } catch (Exception e) {
            log.error("error,batchNo:{},jobType:{}", context.getBatchNo(), CollectionJobEnum.VIOLATION_IMPORT_JOB.name(), e);
        }
        context.setCurrentShardingDataNum(context.getCurrentShardingDataNum() + fileContentList.size());
        // 更新成功数据量
        context.setSuccessDataNum(context.getSuccessDataNum() + successDataNum.get());
        // 更新失败数据量
        context.setFailedDataNum(context.getFailedDataNum() + failedDataNum.get());
    }

    /**
     * 中断
     *
     * @param context context
     * @throws CjjClientException throw CjjClientException when interrupt
     */
    protected void throwExceptionWhenInterrupt(DpOssContext context) {
        // Interrupt
        JobConfig jobConfig = configs.getJobConfig();
        if (jobConfig.getInterruptJobType().contains(CollectionJobEnum.VIOLATION_IMPORT_JOB.name())) {
            throw new CjjClientException(ResponseCode.JOB_INTERRUPT_ERROR.getCode(), ResponseCode.JOB_INTERRUPT_ERROR.getMsg());
        }
    }

    /**
     * 解析单行数据
     * @param dpTableConfig dpTableConfig
     * @param lineContent lineContent
     * @return PlcViolationLevel
     */
    protected PlcViolationLevel parseLineContent(DpOssConfig.DpTableConfig dpTableConfig, String lineContent) {
        String[] fields = lineContent.split(Constants.COMMA_EN);
        Integer columnNum = dpTableConfig.getColumnNum();
        if (fields.length < columnNum) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "column mismatch,length:" + fields.length + ",columnNum:" + +columnNum);
        }
        Map<String, String> fieldMap = parseLineContentFields(dpTableConfig, fields);
        String fieldMapJson = JsonUtil.writeValueAsString(fieldMap);
        if(StringUtils.isEmpty(fieldMapJson)){
            throw new CjjServerException(ResponseCode.COMMON_ERROR.getCode(), "json error,fieldMapJson is null");
        }
        PlcViolationLevelBo bo = JsonUtil.readValue(fieldMapJson, PlcViolationLevelBo.class);
        if (bo == null) {
            throw new CjjServerException(ResponseCode.COMMON_ERROR.getCode(), "json error,fieldMapJson:" + fieldMapJson);
        }

        return validationConverter.toPlcViolationLevel(bo);
    }

    protected void saveSingleFileContent(List<PlcViolationLevel> dataList) {
        plcViolationLevelMapper.batchInsertSelective(dataList);
    }
}
