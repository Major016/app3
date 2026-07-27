package cn.caijiajia.collectionmeasure.application.job;

import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.collectionmeasure.application.job.context.DpOssContext;
import cn.caijiajia.collectionmeasure.application.job.perform.config.DpOssConfigDTO;
import cn.caijiajia.collectionmeasure.application.utils.BatchNoUtil;
import cn.caijiajia.collectionmeasure.application.utils.NewDateUtil;
import cn.caijiajia.collectionmeasure.application.utils.OssUtil;
import cn.caijiajia.collectionmeasure.application.utils.ShardingUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.CommonFlag;
import cn.caijiajia.collectionmeasure.domain.enums.DpTableColumn;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * AbstractDpOssHandler<T, K>
 * T 上下文
 * K Dp表单行解析出来的对象
 *
 * @author shijianpeng
 */
@Slf4j
public abstract class AbstractDpOssHandler<T extends DpOssContext, K> extends AbstractJobHandler<T> {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    protected OssUtil ossUtil;
    @Lazy
    @Resource(name = "dpFileTaskExecutor")
    private ThreadPoolTaskExecutor dpFileTaskExecutor;

    /**
     * 初始化上下文:ds and batchNo
     *
     * @param context context
     */
    protected void prepareDsAndBatchNo(T context) {
        String batchNo = context.getBatchNo();
        if (StringUtils.isBlank(batchNo)) {
            batchNo = BatchNoUtil.getTodayBatchNo();
            context.setBatchNo(batchNo);
            context.setDs(BatchNoUtil.getDsByBatchNo(batchNo));
            context.setIsExecuteByManual(Boolean.FALSE);
            return;
        }
        context.setDs(BatchNoUtil.getDsByBatchNo(batchNo));
        context.setIsExecuteByManual(Boolean.TRUE);
    }

    /**
     * 初始化上下文:ds
     * @param context context
     */
    protected void prepareDs(T context) {
        String batchNo = context.getBatchNo();
        String scene = context.getTemporaryField();
        // 是否传入批次号
        if (StringUtils.isBlank(batchNo) && StringUtils.isBlank(scene)) {
            context.setDs(NewDateUtil.UUUUMMDD_FORMATTER_STRICT.format(LocalDate.now().minusDays(1)));
            // 设置非手动执行Job
            context.setIsExecuteByManual(Boolean.FALSE);
            return;
        }
        // 设置手动执行Job
        context.setDs(BatchNoUtil.getDsByBatchNoNew(batchNo));
        context.setIsExecuteByManual(Boolean.TRUE);
    }

    /**
     * job是否可以执行
     *
     * @param context context
     * @return boolean true 是 false 否
     */
    @Override
    protected boolean isExecute(T context) {
        // 判断dp任务是否完成
        boolean isDpTaskFinish = this.isDpTaskFinish(context);
        if (!isDpTaskFinish) {
            logger.info("dp is not finish,batchNo:{},jobType:{}", context.getBatchNo(), context.getJobType());
            return false;
        }
        Integer shardingTotal = context.getShardingTotal();
        // 分片
        if (shardingTotal != null && shardingTotal > 1) {
            // 判断job是否可以执行
            return super.isExecuteSharding(context);
        }
        // 判断job是否可以执行
        return super.isExecuteCommon(context);
    }

    /**
     * 处理数据
     *
     * @param context context
     */
    @Override
    protected void dealData(T context) {
        DpOssConfigDTO dpOssConfigDTO = super.configs.getDpOssConfigDTO();
        String account = dpOssConfigDTO.getAccount();
        String bucketName = dpOssConfigDTO.getBucketName();
        String tablePathPrefix = this.getTablePathPrefix(context, dpOssConfigDTO);
        ObjectListing objectListing = ossUtil.tryListObjects(account, bucketName, tablePathPrefix);
        if (objectListing == null) {
            logger.info("dataTable empty,context:{}", context);
            return;
        }
        List<OSSObjectSummary> allObjectSummaries = objectListing.getObjectSummaries();
        if (CollectionUtils.isEmpty(allObjectSummaries)) {
            logger.info("dataTable objectSummaries empty,context:{}", context);
            return;
        }
        //说明oss中有数据记录文件数量
        Integer dataTableCount = allObjectSummaries.size();
        //先判断是否大于配置长度
        Integer collectionmeasureOssMaxKeys = configs.getCollectionmeasureOssMaxKeys();
        if (dataTableCount == collectionmeasureOssMaxKeys) {
            //oss存在一次性取不完的情况
            String nextMarker = objectListing.getNextMarker();
            while(StringUtils.isNotEmpty(nextMarker)){
                ObjectListing objectListingByMarker = ossUtil.tryListObjectsByMarker(account, bucketName, tablePathPrefix, nextMarker);
                if(objectListingByMarker == null){
                    break;
                }
                if(CollectionUtils.isNotEmpty(objectListingByMarker.getObjectSummaries())){
                    //剔除nextMarker中key
                    List<OSSObjectSummary> objectSummaries = objectListingByMarker.getObjectSummaries();
                    String finalNextMarker = nextMarker;
                    objectSummaries = objectSummaries.stream().filter(objectSummary -> !objectSummary.getKey().equals(finalNextMarker)).collect(Collectors.toList());
                    allObjectSummaries.addAll(objectSummaries);
                }
                nextMarker = objectListingByMarker.getNextMarker();
            }
        }
        logger.info("dataTable objectSummaries size:{},jobType:{}", dataTableCount, context.getJobType());
        // 分片
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        List<OSSObjectSummary> objectSummaries = ShardingUtil.getCurrentShardingData(allObjectSummaries, shardingTotal, shardingItem);
        if (CollectionUtils.isEmpty(objectSummaries)) {
            logger.info("dataTable objectSummaries empty,context:{}", context);
            return;
        }
        // 统计
        CountDownLatch countDownLatch = new CountDownLatch(objectSummaries.size());
        // 处理
        objectSummaries.forEach(ossObjectSummary -> {
            // 读取文件内容
            List<String> fileContentList = ossUtil.tryReadAllContent(account, bucketName, ossObjectSummary.getKey());
            // 定义任务：处理文件内容
            Runnable runnable = () -> {
                if (CollectionUtils.isNotEmpty(fileContentList)) {
                    logger.info("dealSingleFileContent,context:{},size:{}", context, fileContentList.size());
                    this.dealSingleFileContent(context, fileContentList);
                }
                // 计数
                countDownLatch.countDown();
            };
            // 是否需要异步处理数据
            if (configs.getDpFileConf().contains(context.getJobType().getCode())) {
                // 线程池处理
                dpFileTaskExecutor.execute(runnable);
                return;
            }
            // 当前线程处理
            runnable.run();
        });
        try {
            // 等待所有完成
            countDownLatch.await();
        } catch (Exception e) {
            logger.error("多线程跑文件中断,batchNo:{},jobType:{}", context.getBatchNo(), context.getJobType(), e);
        }
    }

    /**
     *  因为费用类型导入的DP地址变了，所以抽成方法，不影响其他方法使用
     * @param context        context
     * @param dpOssConfigDTO dpOssConfigDTO
     * @return String 路径地址
     */
    protected String getTablePathPrefix(T context, DpOssConfigDTO dpOssConfigDTO) {
        return dpOssConfigDTO.getPathPrefix() + Constants.SEPARATOR
                + context.getDataTable().getTableName() + Constants.SEPARATOR
                + dpOssConfigDTO.getPartitionKey() + Constants.EQUAL + context.getDs() + Constants.SEPARATOR;
    }

    /**
     * 处理单个文件数据
     *
     * @param context         context
     * @param fileContentList fileContentList
     */
    private void dealSingleFileContent(T context, List<String> fileContentList) {
        // 成功数据量
        AtomicReference<Integer> successDataNum = new AtomicReference<>(0);
        // 失败数据量
        AtomicReference<Integer> failedDataNum = new AtomicReference<>(0);
        try {
            // 分批处理
            List<List<String>> list = Lists.partition(fileContentList, super.configs.getJobConfigDTO().getSpiltSize());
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
                                return this.parseLineContent(context, lineContent);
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
        // 更新成功数据量
        context.setSuccessDataNum(context.getSuccessDataNum() + successDataNum.get());
        // 更新失败数据量
        context.setFailedDataNum(context.getFailedDataNum() + failedDataNum.get());
    }

    /**
     * 解析行数据
     *
     * @param context     context
     * @param lineContent Dp单行数据
     * @return List<PerformBaseIndicator>
     */
    protected abstract K parseLineContent(T context, String lineContent);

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
        Integer shardingTotal = context.getShardingTotal();
        // 分片
        if (shardingTotal != null && shardingTotal > 1) {
            // 分片job后置处理
            super.postExecuteSharding(context);
            return;
        }
        // job后置处理
        super.postExecuteCommon(context);
    }

    /**
     * 解析行数据字段
     *
     * @param fields        fields
     * @param dpTableConfig dpTableConfig
     * @return Map<String, String>
     */
    protected Map<String, String> parseLineContentFields(String[] fields, DpOssConfigDTO.DpTableConfig dpTableConfig) {
        Map<String, String> fieldMap = new HashMap<>(fields.length);
        // DP表列配置
        List<DpOssConfigDTO.DpTableColumnConfig> dpTableColumnConfigList = dpTableConfig.getDpTableColumnConfigs();
        // 遍历DP表列配置
        dpTableColumnConfigList.forEach(dpTableColumnConfig -> {
            // 获取字段值
            String fieldValue = fields[dpTableColumnConfig.getIndex()];
            // 判断是否为空
            boolean isBlankOrNull = StringUtils.isBlank(fieldValue) || super.configs.getDpOssConfigDTO().getEmptyValue().contains(fieldValue);
            if (isBlankOrNull) {
                // 默认值处理
                boolean isHasDefaultValue = StringUtils.isNotBlank(dpTableColumnConfig.getDefaultValue());
                if (isHasDefaultValue) {
                    // 默认值
                    fieldMap.put(dpTableColumnConfig.getName(), dpTableColumnConfig.getDefaultValue());
                }
                return;
            }
            // 保存字段
            fieldMap.put(dpTableColumnConfig.getName(), fieldValue);
        });
        return fieldMap;
    }

    /**
     * dp任务是否完成
     *
     * @param context context
     * @return boolean true 是 false 否
     */
    private boolean isDpTaskFinish(T context) {
        DpOssConfigDTO.DpTableConfig flagTable = context.getFlagTable();
        List<String> allFileContentList = this.readDpTableAll(context.getDs(), flagTable.getTableName());
        return allFileContentList.stream()
                .anyMatch(fileContent -> {
                    String[] rowFields = fileContent.split(Constants.COMMA_EN);
                    // 判断是否DP表字段有所删除
                    if (rowFields.length < flagTable.getColumnNum()) {
                        logger.debug("rowFields length error,batchNo:{},jobType:{}", context.getBatchNo(), context.getJobType());
                        return false;
                    }
                    // 解析字段
                    Map<String, String> fieldMap = this.parseLineContentFields(rowFields, flagTable);
                    String dpBatchNo = fieldMap.get(DpTableColumn.batchNo.name());
                    // 判断是否是本批次
                    if (!context.getBatchNo().equals(dpBatchNo)) {
                        logger.debug("dpBatchNo not equal,batchNo:{},jobType:{}", context.getBatchNo(), context.getJobType());
                        return false;
                    }
                    String tableId = fieldMap.get(DpTableColumn.tableId.name());
                    // 判断是否是本表
                    if (null != context.getFlagTableId() && !context.getFlagTableId().name().equals(tableId)) {
                        logger.debug("tableId not equal,batchNo:{},jobType:{}", context.getBatchNo(), context.getJobType());
                        return false;
                    }
                    String dpBatchStatus = fieldMap.get(DpTableColumn.batchStatus.name());
                    // 判断是否完成
                    if (!CommonFlag.YES.getCode().equals(dpBatchStatus)) {
                        logger.debug("dpBatchStatus not done,batchNo:{},jobType:{}", context.getBatchNo(), context.getJobType());
                        return false;
                    }
                    return true;
                });
    }

    protected Map<String, String> isDpTaskFinishMany(T context) {
        DpOssConfigDTO.DpTableConfig flagTable = context.getFlagTable();
        List<String> allFileContentList = this.readDpTableAll(context.getDs(), flagTable.getTableName());
        Map<String, String> res = new HashMap<>(allFileContentList.size());
        allFileContentList.forEach(fileContent -> {
            String[] rowFields = fileContent.split(Constants.COMMA_EN);
            if (rowFields.length >= flagTable.getColumnNum()) {
                String dpBatchStatus = rowFields[1];
                if (CommonFlag.YES.getCode().equals(dpBatchStatus)) {
                    String dpBatchNo = rowFields[0];
                    String tableId = rowFields[2];
                    String merge = res.merge(tableId, dpBatchNo, (oldValue, newValue) -> {
                        //因为batchNo都是数字，所以直接对比,取最大的batchNo
                        if (newValue.compareTo(oldValue) > 0) {
                            return newValue;
                        }
                        return oldValue;
                    });
                }
            }
        });
        return res;
    }

    /**
     * 读取DP表某个分区的全部数据[适用于小表，如完成标识表]
     *
     * @param ds    ds
     * @param table table
     * @return List<String>
     */
    private List<String> readDpTableAll(String ds, String table) {
        DpOssConfigDTO dpOssConfigDTO = super.configs.getDpOssConfigDTO();
        String account = dpOssConfigDTO.getAccount();
        String bucketName = dpOssConfigDTO.getBucketName();
        String tablePathPrefix = dpOssConfigDTO.getPathPrefix() + Constants.SEPARATOR
                + table + Constants.SEPARATOR
                + dpOssConfigDTO.getPartitionKey() + Constants.EQUAL + ds + Constants.SEPARATOR;
        ObjectListing objectListing = ossUtil.tryListObjects(account, bucketName, tablePathPrefix);
        if (objectListing == null) {
            logger.info("table empty,ds:{},table:{}", ds, table);
            return Collections.emptyList();
        }
        List<OSSObjectSummary> objectSummaries = objectListing.getObjectSummaries();
        if (CollectionUtils.isEmpty(objectSummaries)) {
            logger.info("table objectSummaries empty,ds:{},table:{}", ds, table);
            return Collections.emptyList();
        }
        List<String> allFileContentList = new ArrayList<>();
        // 遍历文件
        objectSummaries.forEach(ossObjectSummary -> {
            // 读取文件内容
            List<String> fileContent = ossUtil.tryReadAllContent(account, bucketName, ossObjectSummary.getKey());
            if (CollectionUtils.isNotEmpty(fileContent)) {
                // 添加到结果集
                allFileContentList.addAll(fileContent);
            }
        });
        return allFileContentList;
    }

}