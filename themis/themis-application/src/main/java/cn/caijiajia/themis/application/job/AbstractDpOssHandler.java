package cn.caijiajia.themis.application.job;

import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.themis.application.job.context.DpOssContext;
import cn.caijiajia.themis.application.manager.file.OssManager;
import cn.caijiajia.themis.application.utils.UniqueNoUtil;
import cn.caijiajia.themis.application.utils.FileUtil;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.application.utils.ShardingUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.JobStatus;
import cn.caijiajia.themis.domain.law.DpPushResultBO;
import cn.caijiajia.themis.domain.config.DpOssConfig;
import cn.caijiajia.themis.infrastructure.themis.pojo.BatchJobStatus;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * AbstractDpOssHandler<T>
 *
 * @param <T> the type parameter
 * @author shijianpeng
 */
@Slf4j
public abstract class AbstractDpOssHandler<T extends DpOssContext, K> extends AbstractJobHandler<T> {
    @Resource
    private DistributedLock distributedLock;
    /**
     * The Oss manager.
     */
    @Resource
    protected OssManager ossManager;

    /**
     * 初始化上下文:ds and batchNo
     *
     * @param context context
     */
    protected void prepareDsAndBatchNo(T context) {
        String batchNo = context.getBatchNo();
        if (StringUtils.isBlank(batchNo)) {
            batchNo = UniqueNoUtil.getTodayBatchNo();
            context.setBatchNo(batchNo);
            context.setDs(UniqueNoUtil.getDsByBatchNo(batchNo));
            context.setIsExecuteByManual(Boolean.FALSE);
            return;
        }
        context.setDs(UniqueNoUtil.getDsByBatchNo(batchNo));
        context.setIsExecuteByManual(Boolean.TRUE);
    }

    /**
     * job是否可以执行-分片通用 现在DP默认分片
     *
     * @param context context
     * @return boolean true 是 false 否
     */
    @SuppressWarnings("Duplicates")
    @Override
    protected boolean isExecute(T context) {
        String key = context.getRedisLockKey().getCode();
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.debug("tryLock fail,context:{}", context);
            return false;
        }
        try {
            boolean isDpTaskFinish = this.isDpTaskFinish(context);
            if (!isDpTaskFinish) {
                log.debug("dp is not finish");
                return false;
            }

            Integer shardingItem = context.getShardingItem();
            String childJobType = context.getJobType().getCode() + Constants.UNDERLINE + shardingItem;
            String parentJobType = context.getJobType().getCode();
            // manual
            if (context.getIsExecuteByManual()) {
                // 子级Job是否初始化
                BatchJobStatus childBatchJobStatus = this.getJob(context.getBatchNo(), childJobType);
                if (childBatchJobStatus == null) {
                    this.initRunningJob(context.getBatchNo(), childJobType);
                } else {
                    if (JobStatus.RUNNING.getCode().equals(childBatchJobStatus.getStatus())) {
                        log.debug("job is running");
                        return false;
                    }
                    BatchJobStatus updateChildBatchJobStatus = new BatchJobStatus();
                    updateChildBatchJobStatus.setBatchNo(context.getBatchNo());
                    updateChildBatchJobStatus.setJobType(childJobType);
                    updateChildBatchJobStatus.setTotal(0);
                    updateChildBatchJobStatus.setSuccTotal(0);
                    updateChildBatchJobStatus.setFailedTotal(0);
                    updateChildBatchJobStatus.setStatus(JobStatus.RUNNING.getCode());
                    this.updateJobByBatchNoAndJobType(updateChildBatchJobStatus);
                }
                // 父级Job
                BatchJobStatus parentBatchJobStatus = this.getJob(context.getBatchNo(), parentJobType);
                if (parentBatchJobStatus == null) {
                    this.initRunningJob(context.getBatchNo(), parentJobType);
                } else {
                    BatchJobStatus updateParentBatchJobStatus = new BatchJobStatus();
                    updateParentBatchJobStatus.setBatchNo(context.getBatchNo());
                    updateParentBatchJobStatus.setJobType(parentJobType);
                    updateParentBatchJobStatus.setStatus(JobStatus.RUNNING.getCode());
                    this.updateJobByBatchNoAndJobType(updateParentBatchJobStatus);
                }
                return true;
            }
            // auto
            // 子级Job是否初始化
            boolean isChildJobExists = this.isJobExists(context.getBatchNo(), childJobType);
            if (isChildJobExists) {
                return false;
            }
            // 父级Job
            boolean isParentJobExists = this.isJobExists(context.getBatchNo(), parentJobType);
            if (!isParentJobExists) {
                // 初始化父级Job
                this.initRunningJob(context.getBatchNo(), parentJobType);
            }
            // 子级Job
            this.initRunningJob(context.getBatchNo(), childJobType);
            return true;
        } catch (Exception e) {
            log.error("error,context:{}", context, e);
            return false;
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * dealData
     *
     * @param context context
     */
    @Override
    protected void dealData(T context) {
        DpOssConfig dpOssConfig = super.configs.getDpOssConfig();
        String account = dpOssConfig.getAccount();
        String bucketName = dpOssConfig.getBucketName();
        String tablePathPrefix = dpOssConfig.getPathPrefix() + Constants.SEPARATOR
                + context.getDataTable().getTableName() + Constants.SEPARATOR
                + dpOssConfig.getPartitionKey() + Constants.EQUAL + context.getDs() + Constants.SEPARATOR;
        ObjectListing objectListing = ossManager.tryListObjects(account, bucketName, tablePathPrefix);
        if (objectListing == null) {
            log.debug("dataTable empty,context:{}", context);
            return;
        }
        List<OSSObjectSummary> allObjectSummaries = objectListing.getObjectSummaries();
        if (CollectionUtils.isEmpty(allObjectSummaries)) {
            log.debug("dataTable objectSummaries empty,context:{}", context);
            return;
        }
        // 分片
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        List<OSSObjectSummary> objectSummaries = ShardingUtil.getCurrentShardingData(allObjectSummaries, shardingTotal, shardingItem);
        objectSummaries.forEach(ossObjectSummary -> {
            List<String> fileContentList = ossManager.tryReadAllContent(account, bucketName, ossObjectSummary.getKey());
            log.debug("dealSingleFileContent,context:{},size:{}", context, fileContentList.size());
            this.dealSingleFileContent(context, fileContentList);
        });
    }

    /**
     * 处理单个文件数据
     *
     * @param context         context
     * @param fileContentList fileContentList
     */
    private void dealSingleFileContent(T context, List<String> fileContentList) {
        DpOssConfig.DpTableConfig dataTable = context.getDataTable();
        // 成功数据量
        AtomicReference<Integer> successDataNum = new AtomicReference<>(0);
        // 失败数据量
        AtomicReference<Integer> failedDataNum = new AtomicReference<>(0);
        try {
            // 分批处理
            List<List<String>> list = Lists.partition(fileContentList, super.configs.getJobConfig().getSpiltSize());
            // 同步遍历处理
            list.forEach(fileContentPageList -> {
                // forkJoin拆分异步处理：当前小批次数据
                List<K> allList = fileContentPageList
                        .parallelStream()
                        .map(lineContent -> {
                            // 检查是否被中断
                            super.throwExceptionWhenInterrupt(context);
                            try {
                                // 解析单行数据
                                K k = this.parseLineContent(dataTable, lineContent);
                                if (k == null) {
                                    successDataNum.set(successDataNum.get() + 1);
                                }
                                return k;
                            } catch (CjjException e) {
                                log.warn("error,batchNo:{},jobType:{},lineContent:{}", context.getBatchNo(), context.getJobType(), lineContent, e);
                                // 更新当前小批次成功数据量
                                failedDataNum.set(failedDataNum.get() + 1);
                                return null;
                            } catch (Exception e) {
                                log.error("error,batchNo:{},jobType:{},lineContent:{}", context.getBatchNo(), context.getJobType(), lineContent, e);
                                // 更新当前小批次成功数据量
                                failedDataNum.set(failedDataNum.get() + 1);
                                return null;
                            }
                        })
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());
                // 插入DB
                this.saveSingleFileContent(context, allList);
                // 更新当前小批次成功数据量
                successDataNum.set(successDataNum.get() + allList.size());
            });
        } catch (Exception e) {
            log.error("error,batchNo:{},jobType:{}", context.getBatchNo(), context.getJobType(), e);
        }
        context.setCurrentShardingDataNum(context.getCurrentShardingDataNum() + fileContentList.size());
        // 更新成功数据量
        context.setSuccessDataNum(context.getSuccessDataNum() + successDataNum.get());
        // 更新失败数据量
        context.setFailedDataNum(context.getFailedDataNum() + failedDataNum.get());
    }

    /**
     * 解析行数据
     *
     * @param dpTableConfig dpTableConfig
     * @param lineContent   Dp单行数据
     * @return List<PerformBaseIndicator>
     */
    @SuppressWarnings("Duplicates")
    protected abstract K parseLineContent(DpOssConfig.DpTableConfig dpTableConfig, String lineContent);

    /**
     * 保存单个文件数据
     *
     * @param context  context
     * @param dataList 数据
     */
    protected abstract void saveSingleFileContent(T context, List<K> dataList);

    /**
     * job后置处理
     *
     * @param context 上下文对象
     */
    @Override
    protected void postExecute(T context) {
        super.postExecuteSharding(context);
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
                .filter(dpTableColumnConfig -> StringUtils.isNotBlank(dpTableColumnConfig.getFieldName()))
                .forEach(dpTableColumnConfig -> {
                    String fieldValue = fields[dpTableColumnConfig.getIndex()];
                    boolean isBlankOrNull = StringUtils.isBlank(fieldValue) || super.configs.getDpOssConfig().getEmptyValue().contains(fieldValue);
                    if (isBlankOrNull) {
                        // 默认值处理
                        boolean isHasDefaultValue = StringUtils.isNotBlank(dpTableColumnConfig.getDefaultValue());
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
     * 移除不支持更新的字段
     *
     * @param dpTableConfig dp
     * @param fieldMap      fieldMap
     */
    protected void removeNoNeedUpdateFieldWhenUpdate(DpOssConfig.DpTableConfig dpTableConfig, Map<String, String> fieldMap) {
        List<DpOssConfig.DpTableColumnConfig> dpTableColumnConfigList = dpTableConfig.getDpTableColumnConfigs();
        dpTableColumnConfigList.stream()
                // 根据配置，需要的字段解析
                .filter(dpTableColumnConfig -> StringUtils.isNotBlank(dpTableColumnConfig.getFieldName()) && !dpTableColumnConfig.getUpdateFlag())
                .forEach(dpTableColumnConfig -> fieldMap.remove(dpTableColumnConfig.getFieldName()));
    }

    /**
     * dp任务是否完成
     *
     * @param context context
     * @return boolean true 是 false 否
     */
    private boolean isDpTaskFinish(T context) {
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
                        String completeCount = dpPushResultBO.getCompleteCount();
                        String tableId = dpPushResultBO.getTableId();
                        return context.getBatchNo().equals(dpBatchNo)
                                && CommonFlag.YES.getCode().equals(dpBatchStatus)
                                && context.getTableId().equals(tableId)
                                && Long.parseLong(completeCount) > 0;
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
        DpOssConfig dpOssConfig = super.configs.getDpOssConfig();
        String account = dpOssConfig.getAccount();
        String bucketName = dpOssConfig.getBucketName();
        String tablePathPrefix = dpOssConfig.getPathPrefix() + Constants.SEPARATOR
                + table + Constants.SEPARATOR
                + dpOssConfig.getPartitionKey() + Constants.EQUAL + ds + Constants.SEPARATOR;
        ObjectListing objectListing = ossManager.tryListObjects(account, bucketName, tablePathPrefix);
        if (objectListing == null) {
            log.debug("table empty,ds:{},table:{}", ds, table);
            return Collections.emptyList();
        }
        List<OSSObjectSummary> objectSummaries = objectListing.getObjectSummaries();
        if (CollectionUtils.isEmpty(objectSummaries)) {
            log.debug("table objectSummaries empty,ds:{},table:{}", ds, table);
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
}