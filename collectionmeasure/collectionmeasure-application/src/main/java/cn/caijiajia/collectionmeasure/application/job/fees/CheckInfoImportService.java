package cn.caijiajia.collectionmeasure.application.job.fees;

import cn.caijiajia.collectionmeasure.application.converter.fees.CheckInfoConverter;
import cn.caijiajia.collectionmeasure.application.converter.fees.FeeCheckInfoMiddleConverter;
import cn.caijiajia.collectionmeasure.application.job.AbstractDpOssHandler;
import cn.caijiajia.collectionmeasure.application.job.context.DpOssContext;
import cn.caijiajia.collectionmeasure.application.job.perform.config.DpOssConfigDTO;
import cn.caijiajia.collectionmeasure.application.utils.BatchNoUtil;
import cn.caijiajia.collectionmeasure.application.utils.BigDecimalUtil;
import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.application.utils.JsonUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.*;
import cn.caijiajia.collectionmeasure.dto.req.CheckInfoImportReq;
import cn.caijiajia.collectionmeasure.infrastructure.dao.CheckInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeeCheckInfoMiddleDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeeTypeInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.StatementAccountDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.*;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * @author wangdayong
 */
@Slf4j
@Service
public class CheckInfoImportService extends AbstractDpOssHandler<DpOssContext, CheckInfoImportReq>{
    @Resource
    private CheckInfoDAO checkInfoDAO;
    @Resource
    private FeeCheckInfoMiddleConverter middleConverter;
    @Resource
    private FeeCheckInfoMiddleDAO checkInfoMiddleDAO;
    @Resource
    private FeeCheckInfoCommonService commonService;
    @Resource
    private CheckInfoConverter checkInfoConverter;
    @Resource
    private StatementAccountDAO statementAccountDAO;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private FeeTypeInfoDAO typeInfoDAO;

    //因为对账单Id数量少，且每个Job所跑的数据只会跑一次，所以用CaffeineCache缓存
    private final Cache<String, Boolean> cache = Caffeine.newBuilder().maximumSize(60).expireAfterWrite(5, TimeUnit.MINUTES).build();

    private void batchSaveOrUpdateExtra(List<FeeCheckInfoMiddle> extraList) {
        //查询是否存在
        List<FeeCheckInfoMiddle> insertList = new ArrayList<>();
        List<FeeCheckInfoMiddle> updateList = new ArrayList<>();
        for (FeeCheckInfoMiddle feeCheckInfoExtra : extraList) {
            if (checkBizId(feeCheckInfoExtra.getBizId(), feeCheckInfoExtra.getBizScene())) {
                updateList.add(feeCheckInfoExtra);
            } else {
                insertList.add(feeCheckInfoExtra);
            }
        }
        if (CollectionUtils.isNotEmpty(insertList)) {
            checkInfoMiddleDAO.batchSaveExtraInfo(insertList);
        }
        if (CollectionUtils.isNotEmpty(updateList)) {
            checkInfoMiddleDAO.batchUpdateExtraInfo(updateList);
        }
    }

    @Override
    protected void prepareContext(DpOssContext context) {
        context.setJobType(JobType.FEE_CHECK_INFO_IMPORT_JOB);
        context.setRedisLockKey(RedisLockKey.FEE_CHECK_INFO_IMPORT_JOB);
        // dp
        context.setFlagTable(super.configs.getDpOssConfigDTO().getCheckInfoImportResultDf());
        context.setDataTable(super.configs.getDpOssConfigDTO().getCheckInfoImportDf());
//        context.setCheckBatchNo(commonService.checkBatchNo());
        // 因为逻辑修改的原因：只能确定触发时间，但是BatchNo要根据DP的数据来确定
        super.prepareDs(context);
    }

    /**
     * 解析行数据
     *
     * @param context     context
     * @param lineContent Dp单行数据
     * @return CheckInfoImportReq
     */
    @Override
    protected CheckInfoImportReq parseLineContent(DpOssContext context, String lineContent) {
        // dp config
        DpOssConfigDTO.DpTableConfig dataTable = context.getDataTable();
        // 获取字段数量
        Integer columnNum = dataTable.getColumnNum();
        // demo: 20230714001,20230401,M1_S1AI队列,0.676722,2023-07-14 09:00:07.326
        String[] fields = lineContent.split(Constants.COMMA_EN);
        if (fields.length < columnNum) {
            log.info("column mismatch,length:{},columnNum:{}", fields.length, columnNum);
            return null;
        }
        // 解析字段
        Map<String, String> contentFields = super.parseLineContentFields(fields, dataTable);
        //业务场景
        String scene = contentFields.get(CheckInfoImportKey.SCENE.getCode());
        //唯一id
        String bizId = contentFields.get(CheckInfoImportKey.SCENE_KEY.getCode());
        //供应商简称
        String supplierName = contentFields.get(CheckInfoImportKey.SUPPLIER_NAME.getCode());
        //费用类型
        String feeTypeName =contentFields.get(CheckInfoImportKey.FEE_TYPE_NAME.getCode());
        //计费数
        String chargingCount =contentFields.get(CheckInfoImportKey.CHARGING_COUNT.getCode());
        //uid
        String uid =contentFields.get(CheckInfoImportKey.UID.getCode());
        //关联业务单号
        String businessNo =contentFields.get(CheckInfoImportKey.BUSINESS_NO.getCode());
        //业务发生时间
        String time =contentFields.get(CheckInfoImportKey.BUSINESS_TIME.getCode());
        //经办
        String operator =contentFields.get(CheckInfoImportKey.OPERATOR.getCode());
        //计费金额
        String chargingAmount = contentFields.get(CheckInfoImportKey.CHARGING_AMOUNT.getCode());
        //佣金比例
        String commisionRate =contentFields.get(CheckInfoImportKey.COMMISION_RATE.getCode());
        //队列
        String queueName =contentFields.get(CheckInfoImportKey.QUEUE_NAME.getCode());
        //额外费用
        String extraFee =contentFields.get(CheckInfoImportKey.EXTRA_FEE.getCode());
        Date businessTime = DateUtils.getExecuteDate(time,DateUtils.YMDHMSS_FORMATTER2);
        CheckInfoImportReq feeCheckInfo = new CheckInfoImportReq();
        feeCheckInfo.setBusinessTime(businessTime);
        feeCheckInfo.setBatchNo(context.getCheckBatchNo());
        String feeCode=commonService.queryFeeCodeByName(supplierName,feeTypeName);
        feeCheckInfo.setFeeCode(feeCode);
        feeCheckInfo.setChargingCount(chargingCount);
        feeCheckInfo.setBusinessNo(businessNo);
        feeCheckInfo.setPrice(commonService.getPrice(feeCode,businessTime));
        feeCheckInfo.setCreatedBy(Constants.SYSTEM);
        feeCheckInfo.setUpdatedBy(Constants.SYSTEM);
        feeCheckInfo.setCheckCode(BatchNoUtil.getCheckCode());
        feeCheckInfo.setBizId(bizId);
        feeCheckInfo.setUid(uid);
        feeCheckInfo.setStaffName(operator);
        feeCheckInfo.setBizScene(scene);
        feeCheckInfo.setSupplierName(supplierName);
        feeCheckInfo.setFeeTypeName(feeTypeName);
        feeCheckInfo.setExtraFee(StringUtils.isEmpty(extraFee) ? Constants.ZERO_STR : extraFee);
        feeCheckInfo.setCommissionRate(commisionRate);
        feeCheckInfo.setQueue(queueName);
        feeCheckInfo.setChargingAmount(chargingAmount);
        return feeCheckInfo;
    }

    @Override
    protected void saveSingleFileContent(DpOssContext context, List<CheckInfoImportReq> dataList) {
        //根据费用类型计算每个批次的费用
        List<FeeCheckInfo> insertList = new ArrayList<>();
        List<FeeCheckInfo> updateList = new ArrayList<>();
        List<FeeCheckInfoMiddle> extraList = new ArrayList<>();
        List<FeeCheckInfoMiddle> updateExtraList = new ArrayList<>();
        String batchNo = context.getBatchNo();
        boolean isUpdateMiddle = Constants.OO_1.equals(batchNo.substring(batchNo.length() - 3));
        for (CheckInfoImportReq checkInfoImportReq : dataList) {
            FeeCheckInfo checkInfo = commonService.checkVosId(checkInfoImportReq.getBizId(), checkInfoImportReq.getBizScene());
            boolean infoIsExist = Objects.nonNull(checkInfo);
            //2024.4.29 新需求：账单明细不为空，对账单Id不为空，且对账单状态不是初始化，则跳过
            if (infoIsExist && StringUtils.isNotEmpty(checkInfo.getStatementAccountCode())) {
                boolean res = checkStatementAccountWhetherInit(checkInfo.getStatementAccountCode());
                if (!res) {
                    log.info("账单已纳入的对账单已经不是初始化状态，不能更新。checkInfo:{}", JSON.toJSONString(checkInfo));
                    continue;
                }
            }
            //费用类型或单价为空写入临时表
            if (!isCheckInfoImport(checkInfoImportReq)) {
                extraList.add(middleConverter.toFeeCheckInfoMiddle(checkInfoImportReq));
                continue;
            }
            FeeCheckInfo feeCheckInfo = checkInfoConverter.importReqToCheckInfo(checkInfoImportReq);
            buildFeeCheckInfo(feeCheckInfo, checkInfoImportReq);
            //可能会出现一种情况，batchNo为001时，数据落到中间表中，然后batchNo为002时，数据落在账单表中，这样账单补偿的时候001把002的数据覆盖掉。
            //为了防止这种情况的出现，batchNo不为001的时候，生成账单数据时也生成一个中间表数据
            if (!isUpdateMiddle && checkBizId(feeCheckInfo.getBizId(), feeCheckInfo.getBizScene())) {
                //说明生成账单的bizId和scene在中间表也有，从逻辑上来说是中间表上的数据是错误的，需要更新。而且已经有了账单，所以中间表状态要为1
                FeeCheckInfoMiddle infoMiddle = middleConverter.toFeeCheckInfoMiddle(checkInfoImportReq);
                infoMiddle.setStatus(FeeCheckInfoMiddleStatus.GENERATED.getCode());
                updateExtraList.add(infoMiddle);
            }
            //为空新增 不为空更新
            if (infoIsExist) {
                updateList.add(feeCheckInfo);
            } else {
                insertList.add(feeCheckInfo);
            }
        }
        if (CollectionUtils.isNotEmpty(insertList)) {
            super.throwExceptionWhenInterrupt(context);
            checkInfoDAO.batchInsertSelective(insertList);
        }
        if (CollectionUtils.isNotEmpty(updateList)) {
            super.throwExceptionWhenInterrupt(context);
            checkInfoDAO.batchUpdateByBizId(updateList);
        }
        if (CollectionUtils.isNotEmpty(extraList)) {
            super.throwExceptionWhenInterrupt(context);
            //更新或插入临时表
            this.batchSaveOrUpdateExtra(extraList);
        }
        //新逻辑，要把新增账单关联时候的中间表数据更新
        if (CollectionUtils.isNotEmpty(updateExtraList)) {
            checkInfoMiddleDAO.batchUpdateExtraInfo(updateExtraList);
        }
        log.info("账单生成记录条数num:{}", dataList.size());
    }

    public void buildFeeCheckInfo(FeeCheckInfo feeCheckInfo,CheckInfoImportReq req){
        BigDecimal multiply;
        if(StringUtils.isNotEmpty(req.getPrice())){
            multiply = new BigDecimal(req.getPrice()).multiply(new BigDecimal(req.getChargingCount()));
        } else {
            multiply = new BigDecimal(req.getChargingAmount()).multiply(new BigDecimal(req.getCommissionRate()));
            //单价字段为必填，所以要填充
            feeCheckInfo.setPrice(Constants.ZERO_STR);
        }
        if(StringUtils.isNotEmpty(req.getExtraFee())){
            multiply = multiply.add(new BigDecimal(req.getExtraFee()));
        }
        multiply = multiply.setScale(2, RoundingMode.HALF_UP);
        //保留两位小数
        feeCheckInfo.setCheckUpdatedTime(new Date());
        feeCheckInfo.setStatus(StatementAccountStatus.INIT.getCode());
        feeCheckInfo.setCheckAmount(BigDecimalUtil.format(multiply));
        feeCheckInfo.setChargingNum(req.getChargingCount());
    }

    /**
     *新的规则，不再判断是否是日结。现阶段有单价模式和佣金模式
     * @param req req
     * @return boolean 是否符合
     */
    public boolean isCheckInfoImport(CheckInfoImportReq req){
        if(StringUtils.isEmpty(req.getFeeCode())){
            log.warn("费用类型未配置req:{}",JSON.toJSONString(req));
            return false;
        }
        FeeTypeInfoExample infoExample =new FeeTypeInfoExample();
        infoExample.createCriteria().andFeeCodeEqualTo(req.getFeeCode());
        List<FeeTypeInfo> feeTypeInfos = typeInfoDAO.selectByExample(infoExample);
        if(!feeTypeInfos.get(0).getBillingFrequency().equals(FrequencyEnum.BY_DAY.getCode())){
            log.warn("费用类型不是按日生成feeCode:{}",req.getFeeCode());
            return false;
        }
        //判断是否配置了单价(单价模式的必要条件)，或者佣金(佣金模式的必要条件：佣金比例和佣金金额)
        if(StringUtils.isEmpty(req.getPrice()) && StringUtils.isAnyEmpty(req.getChargingAmount(), req.getCommissionRate())){
            log.warn("费用单价或者佣金未配置feeCode:{}",req.getFeeCode());
            return false;
        }
        return true;
    }

    /**
     * 根据bizId，bizScene判断中间表是否有相同数据
     * @param bizId bizId
     * @param bizScene bizScene
     * @return boolean
     */
    public boolean checkBizId(String bizId,String bizScene){
        FeeCheckInfoMiddleExample example=new FeeCheckInfoMiddleExample();
        example.createCriteria().andBizIdEqualTo(bizId).andBizSceneEqualTo(bizScene);
        return checkInfoMiddleDAO.countByExample(example)>0;
    }

    /**
     * 根据对账单单号和状态获取是否已初始化
     * @param statementAccountCode 对账单号
     * @return 是否存在
     */
    public boolean checkStatementAccountWhetherInit(String statementAccountCode){
        //先判断本地缓存中有没有
        return Boolean.TRUE.equals(cache.get(statementAccountCode, key -> {
            FeeStatementAccountInfoExample example = new FeeStatementAccountInfoExample();
            example.createCriteria().andStatementAccountCodeEqualTo(key)
                    .andStatusEqualTo(StatementAccountStatus.INIT.getCode());
            return statementAccountDAO.countByExample(example) > 0;
        }));
    }

    @Override
    public String getTablePathPrefix(DpOssContext context, DpOssConfigDTO dpOssConfigDTO){
        return dpOssConfigDTO.getPathPrefix() + Constants.SEPARATOR
                + context.getDataTable().getTableName() + Constants.SEPARATOR
                + dpOssConfigDTO.getPartitionKey() + Constants.EQUAL + context.getDs()
                + Constants.SEPARATOR + Constants.SCENE + Constants.EQUAL + context.getTemporaryField() + Constants.SEPARATOR;
    }

    @Override
    public void runSingleJob(DpOssContext context){
        // 准备Context数据
        log.debug("prepareContext start,context:{}", context);
        this.prepareContext(context);
        // job是否可以运行
        Map<String, String> executes = this.isExecutes(context);
        if(MapUtils.isEmpty(executes)){
            return;
        }
        executes.forEach((k, v) -> {
            DpOssContext dpOssContext = JsonUtil.convertValue(context, DpOssContext.class);
            dpOssContext.setBatchNo(v);
            dpOssContext.setTemporaryField(k);
            dpOssContext.setCheckBatchNo(v);
            try {
                // 执行Job
                this.dealData(dpOssContext);
            } catch (Exception e) {
                log.error("error,context:{}", dpOssContext, e);
            }
            log.debug("dealData end,context:{}", dpOssContext);
            // Job后置
            this.postExecute(dpOssContext);
            log.debug("postExecute end,context:{}", dpOssContext);
        });
    }

    protected Map<String, String> isExecutes(DpOssContext context){
        String key = context.getRedisLockKey().getCode();
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.info("tryLock fail,context:{}", context);
            return null;
        }
        try {
            Map<String, String> dpTaskFinishMany = this.isDpTaskFinishMany(context);
            if (MapUtils.isEmpty(dpTaskFinishMany)) {
                log.info("dp is not finish");
                return null;
            }
            Map<String, String> res = new HashMap<>();
            // manual
            if (context.getIsExecuteByManual()) {
                //判断context中的scene是否为空，如果不为空说明指定了具体业务场景
                String scene = context.getTemporaryField();
                String batchNo = context.getBatchNo();
                if(Constants.ALL.equals(scene)){
                    // 没有指定业务场景,就遍历所有业务场景
                    dpTaskFinishMany.forEach((k, v) -> {
                        String jobType = k + Constants.AND + context.getJobType().getCode();
                        checkSceneIsExecutes(jobType, v, k, res, context.getShardingItem());
                    });
                } else if(StringUtils.isNotEmpty(dpTaskFinishMany.get(scene))){
                    String jobType = scene + Constants.AND + context.getJobType().getCode();
                    if(StringUtils.isEmpty(batchNo)){
                        batchNo = dpTaskFinishMany.get(scene);
                    }
                    checkSceneIsExecutes(jobType, batchNo, scene, res, context.getShardingItem());
                }
                return res;
            }
            // auto 就遍历所有业务场景
            dpTaskFinishMany.forEach((k, v) -> {
                String jobType =k + Constants.AND + context.getJobType().getCode();
                if(super.isExecuteSharding(context, jobType, v)){
                    res.put(k, v);
                }
            });
            return res;
        } catch (Exception e) {
            log.error("error,context:{}", context, e);
            return null;
        } finally {
            distributedLock.unlock(key);
        }
    }

    private void checkSceneIsExecutes(String jobCode, String batchNo, String scene,
                                      Map<String, String> res, Integer shardingItem) {
        // 构造子级Job编码，格式为: parentJobType + "_" + shardingItem
        String childJobType = jobCode + Constants.UNDERLINE + shardingItem;
        // 查询父级Job是否存在
        BatchJobStatus batchJobStatus = super.getJob(batchNo, jobCode);
        if (batchJobStatus == null) {
            // 首次执行：同时初始化父级和子级Job记录，状态均为RUNNING
            super.initRunningJob(batchNo, jobCode);
            super.initRunningJob(batchNo, childJobType);
            res.put(scene, batchNo);
            return;
        }
        // 父级Job正在执行中，跳过避免重复执行
        if (JobStatus.RUNNING.getCode().equals(batchJobStatus.getStatus())) {
            log.info("job is running. jobCode:{},batchNo:{}", jobCode, batchNo);
            return;
        }
        // 父级Job已完成(DONE)，需要重置为RUNNING以支持重跑
        BatchJobStatus updateBatchJobStatus = new BatchJobStatus();
        updateBatchJobStatus.setBatchNo(batchNo);
        updateBatchJobStatus.setJobType(jobCode);
        updateBatchJobStatus.setCompleteCount(0);
        updateBatchJobStatus.setStatus(JobStatus.RUNNING.getCode());
        super.updateJobByBatchNoAndJobType(updateBatchJobStatus);
        // 同步重置或初始化子级Job，确保postExecuteSharding能正确更新分片状态
        BatchJobStatus childBatchJobStatus = super.getJob(batchNo, childJobType);
        if (childBatchJobStatus == null) {
            // 子级Job不存在（历史数据缺失），补充初始化
            super.initRunningJob(batchNo, childJobType);
        } else {
            // 子级Job已存在，重置为RUNNING
            BatchJobStatus updateChild = new BatchJobStatus();
            updateChild.setBatchNo(batchNo);
            updateChild.setJobType(childJobType);
            updateChild.setCompleteCount(0);
            updateChild.setStatus(JobStatus.RUNNING.getCode());
            super.updateJobByBatchNoAndJobType(updateChild);
        }
        res.put(scene, batchNo);
    }

    @Override
    protected void postExecute(DpOssContext context) {
        // 更新当前Job为Done
        String parentJobType = context.getTemporaryField() + Constants.AND + context.getJobType().getCode();
        super.postExecuteSharding(context, parentJobType);
    }
}
