package cn.caijiajia.collectioncore.service.aidecision;

import cn.caijiajia.collectioncore.domain.bo.aidecision.BizCaseBo;
import cn.caijiajia.collectioncore.domain.bo.aidecision.BizCaseInfo;
import cn.caijiajia.collectioncore.domain.config.aidecision.DpOssConfig;
import cn.caijiajia.collectioncore.domain.context.aidecision.DpOssContext;
import cn.caijiajia.collectioncore.domain.enums.aidecision.InitStatus;
import cn.caijiajia.collectioncore.manager.aidecision.BrainOssManager;
import cn.caijiajia.collectioncore.repository.aidecision.BizCaseRepository;
import com.alibaba.fastjson.JSON;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * DataPhin OSS 处理器
 * <p>
 * 独立于 BrainProxy，参考 themis 的 AbstractDpOssHandler 模式。
 * 负责所有 DataPhin OSS 数据读取逻辑：
 * <ul>
 *   <li>isDpTaskFinish() — 检查 DataPhin 推送完成标识</li>
 *   <li>readCaseListFromOss() — 从 OSS 读取案件数据并解析</li>
 * </ul>
 * </p>
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
@Slf4j
@Component
public class DpOssHandler {

    private static final String COMMA = ",";

    @Value("${dp.oss.account:bigdata}")
    private String dpOssAccount;

    @Value("${dp.oss.bucketName:lattebank-bigdata-dp-ads-app-collect}")
    private String dpOssBucketName;

    @Value("${dp.oss.pathPrefix:dp_ads_app_collect.db}")
    private String dpOssPathPrefix;

    @Autowired
    private BrainOssManager brainOssManager;

    @Autowired
    private BizCaseRepository bizCaseRepository;

    /**
     * 检查 DataPhin 推送是否完成
     * <p>
     * 读取 OSS flag 表（push_result_df），解析每行记录，
     * 匹配条件：batchNo == 当日批次号 AND batchStatus == "1" AND completeCount > 0。
     * </p>
     *
     * @param context OSS 上下文（含 ds、batchNo、flagTable 配置）
     * @return true=推送完成，false=未完成
     */
    public boolean isDpTaskFinish(DpOssContext context) {
        if (context == null || context.getFlagTable() == null || StringUtils.isBlank(context.getDs())) {
            log.warn("isDpTaskFinish: context 或 flagTable 或 ds 为空");
            return false;
        }

        DpOssConfig dpOssConfig = getDpOssConfig();
        String tablePathPrefix = buildTablePathPrefix(dpOssConfig, context.getFlagTable().getTableName(), context.getDs());

        List<OSSObjectSummary> summaries = brainOssManager.tryListObjects(
                dpOssConfig.getAccount(), dpOssConfig.getBucketName(), tablePathPrefix);

        if (summaries == null || summaries.isEmpty()) {
            log.info("isDpTaskFinish: flag 表无文件, ds={}", context.getDs());
            return false;
        }

        for (OSSObjectSummary summary : summaries) {
            List<String> lines = brainOssManager.tryReadAllContent(
                    dpOssConfig.getAccount(), dpOssConfig.getBucketName(), summary.getKey());

            for (String line : lines) {
                String[] fields = line.split(COMMA, -1);
                if (fields.length < context.getFlagTable().getColumnNum()) {
                    continue;
                }

                Map<String, String> fieldMap = parseLineContentFields(dpOssConfig, context.getFlagTable(), fields);
                log.info("isDpTaskFinish: 推送完成记录, rawLine={}, fieldMap={}, expectBatchNo={}, ds={}",
                        line, JSON.toJSONString(fieldMap), context.getBatchNo(), context.getDs());
                String batchNo = fieldMap.get("batchNo");
                String batchStatus = fieldMap.get("batchStatus");
                String completeCount = fieldMap.get("completeCount");

                long completeCountValue = 0L;
                try {
                    completeCountValue = StringUtils.isNotBlank(completeCount) ? Long.parseLong(completeCount) : 0L;
                } catch (NumberFormatException e) {
                    log.warn("isDpTaskFinish: completeCount 格式异常, value={}", completeCount);
                }

                if (context.getBatchNo().equals(batchNo)
                        && "1".equals(batchStatus)
                        && completeCountValue > 0) {
                    log.info("isDpTaskFinish: 推送完成, batchNo={}, batchStatus={}, completeCount={}",
                            batchNo, batchStatus, completeCount);
                    return true;
                }
            }
        }

        log.info("isDpTaskFinish: 未找到匹配的推送完成记录, batchNo={}, ds={}", context.getBatchNo(), context.getDs());
        return false;
    }

    /**
     * 从 OSS 读取案件列表并解析为 BizCaseInfo
     * <p>
     * 流程：
     * 1. 构建 OSS 路径 {pathPrefix}/{tableName}/ds={ds}/
     * 2. 列出该路径下所有 OSS 对象
     * 3. 分片过滤：每个分片处理 index % shardingTotal == shardingItem 的文件
     * 4. 逐文件读取并解析每行 → 映射为 BizCaseInfo
     * </p>
     *
     * @param context OSS 上下文
     * @return 解析后的案件信息列表
     */
    public List<BizCaseInfo> readCaseListFromOss(DpOssContext context) {
        if (context == null || context.getDataTable() == null || StringUtils.isBlank(context.getDs())) {
            log.warn("readCaseListFromOss: context 或 dataTable 或 ds 为空");
            return Collections.emptyList();
        }

        DpOssConfig dpOssConfig = getDpOssConfig();
        String tablePathPrefix = buildTablePathPrefix(dpOssConfig, context.getDataTable().getTableName(), context.getDs());

        List<OSSObjectSummary> allSummaries = brainOssManager.tryListObjects(
                dpOssConfig.getAccount(), dpOssConfig.getBucketName(), tablePathPrefix);

        if (allSummaries.isEmpty()) {
            log.warn("readCaseListFromOss: 案件表无文件, ds={}", context.getDs());
            return Collections.emptyList();
        }

        // 分片过滤
        List<OSSObjectSummary> shardingSummaries = filterBySharding(allSummaries,
                context.getShardingTotal(), context.getShardingItem());

        log.info("readCaseListFromOss: 总文件数={}, 分片后文件数={}, shard={}/{}",
                allSummaries.size(), shardingSummaries.size(),
                context.getShardingItem(), context.getShardingTotal());

        List<BizCaseInfo> result = new ArrayList<>();
        for (OSSObjectSummary summary : shardingSummaries) {
            List<String> lines = brainOssManager.tryReadAllContent(
                    dpOssConfig.getAccount(), dpOssConfig.getBucketName(), summary.getKey());

            for (String line : lines) {
                BizCaseInfo bizCaseInfo = parseCaseInfoLine(dpOssConfig, context.getDataTable(), line);
                if (bizCaseInfo != null && StringUtils.isNotBlank(bizCaseInfo.getCustomerNo())) {
                    result.add(bizCaseInfo);
                }
            }
        }

        log.info("readCaseListFromOss: 解析完成, 案件数={}, ds={}", result.size(), context.getDs());
        return result;
    }

    /**
     * 将 OSS 解析的案件列表写入 biz_case 表
     * <p>
     * 流程：
     * 1. BizCaseInfo → BizCaseBo 转换（含 bizContextJson 全量字段序列化）
     * 2. 批量幂等写入 biz_case（INSERT ON DUPLICATE KEY UPDATE）
     * 3. 更新上下文统计信息
     * </p>
     *
     * @param caseInfoList 从 OSS 解析的案件列表
     * @param context      OSS 上下文（用于更新统计）
     * @return 成功写入数
     */
    public int writeCasesToDb(List<BizCaseInfo> caseInfoList, DpOssContext context) {
        if (caseInfoList == null || caseInfoList.isEmpty()) {
            log.info("writeCasesToDb: 案件列表为空");
            return 0;
        }

        List<BizCaseBo> boList = new ArrayList<>();
        for (BizCaseInfo caseInfo : caseInfoList) {
            BizCaseBo bo = convertToBizCaseBo(caseInfo);
            if (bo != null) {
                boList.add(bo);
            }
        }

        if (boList.isEmpty()) {
            log.warn("writeCasesToDb: 转换后无有效案件");
            return 0;
        }

        int total = boList.size();
        int successCount = bizCaseRepository.batchInsertOrUpdate(boList);
        int failedCount = Math.max(total - successCount, 0);

        if (context != null) {
            context.setCurrentShardingDataNum(total);
            context.setSuccessDataNum(successCount);
            context.setFailedDataNum(failedCount);
        }

        log.info("writeCasesToDb: total={}, success={}, failed={}, ds={}",
                total, successCount, failedCount, context != null ? context.getDs() : "unknown");
        return successCount;
    }

    // ==================== 内部方法 ====================

    /**
     * 解析单行案件数据为 BizCaseInfo
     * <p>
     * 参考 themis parseLineContent 模式：CSV 切分 → parseLineContentFields → JSON 转换
     * </p>
     */
    private BizCaseInfo parseCaseInfoLine(DpOssConfig dpOssConfig, DpOssConfig.DpTableConfig tableConfig, String line) {
        if (StringUtils.isBlank(line)) {
            return null;
        }

        String[] fields = line.split(COMMA, -1);
        if (fields.length < tableConfig.getColumnNum()) {
            log.warn("parseCaseInfoLine: 列数不匹配, expected={}, actual={}, line={}",
                    tableConfig.getColumnNum(), fields.length, line);
            return null;
        }

        Map<String, String> fieldMap = parseLineContentFields(dpOssConfig, tableConfig, fields);
        return JSON.parseObject(JSON.toJSONString(fieldMap), BizCaseInfo.class);
    }

    /**
     * 将 CSV 字段数组映射为 fieldName → value 的 Map
     * <p>
     * 参考 themis parseLineContentFields：按 index 和 fieldName 映射，
     * 过滤空值标记（\N），应用 defaultValue。
     * </p>
     */
    private Map<String, String> parseLineContentFields(DpOssConfig dpOssConfig,
                                                       DpOssConfig.DpTableConfig tableConfig, String[] fields) {
        Map<String, String> fieldMap = new LinkedHashMap<>();
        List<String> emptyValues = dpOssConfig != null && dpOssConfig.getEmptyValue() != null
                ? dpOssConfig.getEmptyValue() : Collections.singletonList("\\N");

        for (DpOssConfig.DpTableColumnConfig columnConfig : tableConfig.getColumnConfigs()) {
            if (columnConfig.getIndex() >= fields.length) {
                continue;
            }

            String value = fields[columnConfig.getIndex()].trim();
            if (StringUtils.isBlank(value) || emptyValues.contains(value)) {
                value = columnConfig.getDefaultValue();
            }

            if (StringUtils.isNotBlank(columnConfig.getFieldName()) && value != null) {
                fieldMap.put(columnConfig.getFieldName(), value);
            }
        }

        return fieldMap;
    }

    /**
     * 分片过滤：round-robin 模式，index % shardingTotal == shardingItem
     */
    private List<OSSObjectSummary> filterBySharding(List<OSSObjectSummary> allSummaries,
                                                     Integer shardingTotal, Integer shardingItem) {
        if (shardingTotal == null || shardingTotal <= 1 || shardingItem == null) {
            return allSummaries;
        }

        List<OSSObjectSummary> result = new ArrayList<>();
        for (int i = 0; i < allSummaries.size(); i++) {
            if (i % shardingTotal == shardingItem) {
                result.add(allSummaries.get(i));
            }
        }
        return result;
    }

    /**
     * 构建 OSS 表路径前缀
     * 格式：{pathPrefix}/{tableName}/{partitionKey}={ds}/
     */
    private String buildTablePathPrefix(DpOssConfig config, String tableName, String ds) {
        return config.getPathPrefix() + "/" + tableName + "/" + config.getPartitionKey() + "=" + ds + "/";
    }

    /**
     * BizCaseInfo → BizCaseBo 转换
     * <p>
     * 映射规则：
     * <ul>
     *   <li>customerNo → caseId（案件号）</li>
     *   <li>uid → uid（用户ID）</li>
     *   <li>batchNo → batchNo（批次号）</li>
     *   <li>bizType 默认 "DH"（贷后）</li>
     *   <li>initStatus = PENDING_INIT</li>
     *   <li>bizContextJson = BizCaseInfo 全量字段 JSON（金额单位保持分，不做转换）</li>
     * </ul>
     * </p>
     */
    private BizCaseBo convertToBizCaseBo(BizCaseInfo caseInfo) {
        if (caseInfo == null || StringUtils.isBlank(caseInfo.getCustomerNo())) {
            return null;
        }

        BizCaseBo bo = new BizCaseBo();
        bo.setCaseId(caseInfo.getCustomerNo());
        bo.setUid(caseInfo.getUid());
        bo.setBatchNo(caseInfo.getBatchNo());
        bo.setBizType("DH");
        bo.setInitStatus(InitStatus.PENDING_INIT.getCode());
        bo.setBizContextJson(JSON.toJSONString(caseInfo));
        bo.setCreatedBy("SYS");
        bo.setUpdatedBy("SYS");
        return bo;
    }

    /**
     * 获取 DpOssConfig
     * <p>
     * 从 Spring @Value 配置注入，后续接入 bizconfig 后改为从 Configs 读取。
     * </p>
     */
    private DpOssConfig getDpOssConfig() {
        DpOssConfig config = DpOssConfig.defaultConfig();
        config.setAccount(dpOssAccount);
        config.setBucketName(dpOssBucketName);
        config.setPathPrefix(dpOssPathPrefix);
        return config;
    }
}
