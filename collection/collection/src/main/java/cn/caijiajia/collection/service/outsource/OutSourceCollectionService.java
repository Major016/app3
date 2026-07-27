package cn.caijiajia.collection.service.outsource;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardsWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.collection.amque.domain.*;
import cn.caijiajia.collection.amque.mapper.*;
import cn.caijiajia.collection.bo.OutSourceBeginTaskBo;
import cn.caijiajia.collection.bo.outsource.ContractInfoBo;
import cn.caijiajia.collection.bo.outsource.CustomerInfoBo;
import cn.caijiajia.collection.bo.sftp.SftpServer;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.common.constant.RabbitMqConstants;
import cn.caijiajia.collection.common.constant.outsource.BatchStatusEnum;
import cn.caijiajia.collection.common.constant.outsource.CustomerStatusEnum;
import cn.caijiajia.collection.common.req.OutsourceCompanyReq;
import cn.caijiajia.collection.common.req.outsource.CustomerBatchDeleteReq;
import cn.caijiajia.collection.common.req.outsource.OutsourceCustomerReq;
import cn.caijiajia.collection.common.resp.OutsourceCompanyResp;
import cn.caijiajia.collection.common.resp.outsource.OutsourceBatchResp;
import cn.caijiajia.collection.common.resp.outsource.OutsourceCustomerDetailResp;
import cn.caijiajia.collection.common.resp.outsource.OutsourceCustomerResp;
import cn.caijiajia.collection.common.utils.PriceFormatUtils;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.OutSourceParamConf;
import cn.caijiajia.collection.configuration.SwitchConfigs;
import cn.caijiajia.collection.datahub.domain.CollectionFZxUidList202006;
import cn.caijiajia.collection.datahub.mapper.CollectionFZxUidList202006Mapper;
import cn.caijiajia.collection.delegator.FeignClientDelegator;
import cn.caijiajia.collection.delegator.LoanDelegator;
import cn.caijiajia.collection.domain.*;
import cn.caijiajia.collection.dto.OutsourceCustomerAmountDto;
import cn.caijiajia.collection.dto.PageWrapper;
import cn.caijiajia.collection.form.CommonResult;
import cn.caijiajia.collection.mapper.*;
import cn.caijiajia.collection.producer.OutsourceProducer;
import cn.caijiajia.collection.service.PersonService;
import cn.caijiajia.collection.service.pipeline.PipelineTaskService;
import cn.caijiajia.collection.service.pipeline.outsource.OutSourceCollectionProcess;
import cn.caijiajia.collection.service.sftp.SftpService;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.FileUtils;
import cn.caijiajia.collection.util.Zip4jUtil;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.QueryCondition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.listhub.common.vo.ListContentBo;
import cn.caijiajia.listhub.common.vo.ListContentPageVo;
import cn.caijiajia.listhub.feignclient.ListhubFeignclient;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.base.Joiner;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.beanutils.PropertyUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.EnumUtils;
import org.joda.time.DateTime;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.time.DateTimeException;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;

/**
 *
 */
@Service
@Slf4j
public class OutSourceCollectionService {

    @Autowired
    private Configs configs;

    @Autowired
    private PipelineTaskService pipelineTaskService;

    @Autowired
    private OutSourceBatchMapper outSourceBatchMapper;

    @Autowired
    private OutSourceBatchInfoMapper outSourceBatchInfoMapper; // 委外自动化--批次管理

    @Autowired
    private OutSourceCustomerInfoMapper outSourceCustomerInfoMapper; // 委外自动化--委外客户

    @Autowired
    private CollectionFZxUidList202006Mapper collectionFZxUidList202006Mapper;

    @Autowired
    private TOutSourceBatchMapper tOutSourceBatchMapper; // AmQue--委外批次表

    @Autowired
    private TOutSourceCusMapper tOutSourceCusMapper; // AmQue--委外客户数据表

    @Autowired
    private TCustomerMapper tCustomerMapper;

    @Autowired
    private TCustContactLinkInfoMapper tCustContactLinkInfoMapper;

    @Autowired
    @Qualifier("outsourceExecutor")
    private TaskExecutor outsourceExecutor;

    @Autowired
    private OutsourceProducer outsourceProducer;

    @Autowired
    private LoanDelegator loanFeignDelegator;

    @Autowired
    private PersonService personService;

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    @Autowired
    private CardFeignClient cardFeignClient;
    @Resource
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;
    @Resource
    private SwitchConfigs switchConfigs;
    @Autowired
    private TCollectionUnitMapper tCollectionUnitMapper; // AmQue--t_collection_unit 表

    @Autowired
    private OutSourceCompanyMapper outSourceCompanyMapper;

    @Autowired
    private OutSourceHandsMapper outSourceHandsMapper;

    @Autowired
    private OutSourceCollectionProcess outSourceCollectionProcess;

    @Autowired
    private ComplainPointMapper complainPointMapper;

    private static final String TASK_NAME = "OUT_SOURCE_COLLECTION_BEGINNING";

    private static final List<String> SPECIAL = Lists.newArrayList("Y", "N");

    @Autowired
    private SftpService sftpService;

    @Autowired
    private DistributedLock distributedLock;

    @Value("${aws.s3.bucketName.outsource}")
    private String outsourceBucketName;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private ListhubFeignclient listhubFeignclient;

    @Autowired
    private OutSourceOrderInfoMapper outSourceOrderInfoMapper;
    @Autowired
    private TnqBillClientV2 tnqBillClientV2;

    @Autowired
    private AmqueMapper amqueMapper;


    public void executeJob(String externalData) {

        Date executeDate = new Date();
        if (StringUtils.isNotEmpty(externalData)) {
            executeDate = DateUtils.getExecuteDate(externalData, DateUtils.YMDHMSS_FORMATTER);
        }
        String dateStr = new DateTime(executeDate).toString(DateUtils.YMDHMS);

        String serial = TASK_NAME + "_" + dateStr;
        OutSourceBeginTaskBo taskBo = OutSourceBeginTaskBo.builder().uploadDate(executeDate).build();
        pipelineTaskService.startPipelineTask(serial, TASK_NAME, outSourceCollectionProcess, taskBo);

    }

    public OutSourceBatch getOutSourceBatch(Long outSourceBatchId) {
        Preconditions.checkNotNull(outSourceBatchId);
        OutSourceBatchExample example = new OutSourceBatchExample();
        example.createCriteria().andOutSourceBatchIdEqualTo(outSourceBatchId);
        List<OutSourceBatch> outSourceBatches = outSourceBatchMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(outSourceBatches)) {
            return outSourceBatches.get(0);
        }
        return null;
    }


    // ****** 催收委外自动化--批次管理 ****

    /**
     * 查询批次管理分页数据
     *
     * @param batchCode 批次号
     * @param status 状态
     * @param startTime 委外时间
     * @param endTime 委外时间
     * @param pageSize 页面大小
     * @param pageNo 页码
     */
    public Object getBatchForDataPage(String batchCode, String status, Integer handCount, Integer unitId, Long startTime, Long endTime, Integer pageSize, Integer pageNo) {

        if (startTime != null && endTime != null && startTime > endTime) {
            throw new CjjClientException(30011, "委外时间的查询范围有误：开始时间不能大于结束时间");
        }

        PageHelper.startPage(pageNo, pageSize);
        Condition<OutSourceBatchInfo> condition = new Condition<>(OutSourceBatchInfo.class);
        QueryCondition<OutSourceBatchInfo> queryCondition = condition.and().andEqual(OutSourceBatchInfo::getDeletedFlag, 0);
        if (StringUtils.isNotBlank(batchCode)) {
            queryCondition.andEqual(OutSourceBatchInfo::getBatchCode, batchCode);
        }
        if (StringUtils.isNotBlank(status)) {
            BatchStatusEnum statusEnum = EnumUtils.getEnum(BatchStatusEnum.class, status);
            if (statusEnum == null) {
                throw new CjjClientException(30010, "未知批次状态");
            }
            queryCondition.andEqual(OutSourceBatchInfo::getStatus, status);
        }
        if (startTime != null) {
            queryCondition.andGreaterThanEqual(OutSourceBatchInfo::getSendTime, new Date(startTime));
        }
        if (endTime != null) {
            queryCondition.andLessThanEqual(OutSourceBatchInfo::getSendTime, new Date(endTime));
        }
        if (handCount != null) {
            queryCondition.andEqual(OutSourceBatchInfo::getBatchCount, handCount);
        }
        if (unitId != null) {
            queryCondition.andEqual(OutSourceBatchInfo::getUnitId, unitId);
        }

        Hints hints = new Hints();
        hints.ignoreNullValue(true);
        hints.addSort("id", Direction.DESC);
        List<OutSourceBatchInfo> outSourceBatchInfoList = outSourceBatchInfoMapper.findAllByConditionHints(condition, hints);
        if (CollectionUtils.isEmpty(outSourceBatchInfoList)) {
            return new OutsourceBatchResp();
        }
        PageInfo<OutSourceBatchInfo> pageInfo = new PageInfo<>(outSourceBatchInfoList);

        HashMap<Long, String> companyMap = Maps.newHashMap();
        List<OutsourceBatchResp.Info> infoList = outSourceBatchInfoList.stream().map(each -> {
            BatchStatusEnum batchStatusEnum = EnumUtils.getEnum(BatchStatusEnum.class, each.getStatus());

            String companyName = "";
            if (StringUtils.isBlank(companyMap.get(each.getUnitId()))) {
                OutSourceCompanyExample outSourceCompanyExample = new OutSourceCompanyExample();
                outSourceCompanyExample.createCriteria().andIsDeletedEqualTo("N").andUnitIdEqualTo(each.getUnitId());
                List<OutSourceCompany> outSourceCompanies = outSourceCompanyMapper.selectByExample(outSourceCompanyExample);
                companyName = CollectionUtils.isNotEmpty(outSourceCompanies) ? outSourceCompanies.get(0).getUnitName() : null;
                companyMap.put(each.getUnitId(), companyName);
            } else {
                companyName = companyMap.get(each.getUnitId());
            }

            return OutsourceBatchResp.Info.builder()
                    .id(each.getId())
                    .batchCode(each.getBatchCode())
                    .tOutSourceBatchId(each.getTOutSourceBatchId())
                    .count(each.getCount())
                    .numSuccess(each.getNumSuccess())
                    .failureReason(each.getFailureReason())
                    .status(batchStatusEnum != null ? batchStatusEnum.getLabel() : null)
                    .batchCreatedAt(each.getBatchCreatedAt() != null ? each.getBatchCreatedAt().getTime() : null)
                    .sendTime(each.getSendTime() != null ? each.getSendTime().getTime() : null)
                    // 20201009新增
                    .batchCount(each.getBatchCount())
                    .companyName(companyName)
                    .allExceedAmount(each.getAllExceedAmount())
                    .exceedAmount(each.getExceedAmount())
                    .lastRepostTime(each.getLastRepostTime() != null ? each.getLastRepostTime().getTime() : null)
                    .build();
        }).collect(Collectors.toList());

        return OutsourceBatchResp.builder()
                .infoList(infoList)
                .recordTotalCount(pageInfo.getTotal())
                .pages(pageInfo.getPages())
                .build();
    }

    /**
     * 同步批次
     */
    public Object syncBatch() {

        // 查询已同步最大批次号
        Condition<OutSourceBatchInfo> condition = new Condition<>(OutSourceBatchInfo.class);
        condition.and().andEqual(OutSourceBatchInfo::getDeletedFlag, 0);
        Hints hints = new Hints();
        hints.ignoreNullValue(true);
        hints.addSort("t_out_source_batch_id", Direction.DESC);
        PageHelper.startPage(1, 1, false);
        List<OutSourceBatchInfo> outSourceBatchInfoList = outSourceBatchInfoMapper.findAllByConditionHints(condition, hints);

        Long maxTOutsourceBatchId = CollectionUtils.isNotEmpty(outSourceBatchInfoList) ?
                outSourceBatchInfoList.get(0).getTOutSourceBatchId() : configs.getMaxOutsourceBatchId();

        TOutSourceBatchExample tOutSourceBatchExample = new TOutSourceBatchExample();
        tOutSourceBatchExample.createCriteria().andIdGreaterThan(maxTOutsourceBatchId).andStatusEqualTo(470L);
        List<TOutSourceBatch> tOutSourceBatchList = tOutSourceBatchMapper.selectByExample(tOutSourceBatchExample);

        String name = ParameterThreadLocal.getName();
        List<OutSourceBatchInfo> batchInfoList = tOutSourceBatchList.stream()
                .map(echo -> {
                    OutSourceBatchInfo info = new OutSourceBatchInfo();

                    info.setTOutSourceBatchId(echo.getId());
                    info.setBatchCode(echo.getBatchCode());
                    info.setStatus(BatchStatusEnum.INIT.getValue());
                    info.setCount(echo.getCaseCount());
                    info.setBatchCreatedAt(echo.getCreateDate());
                    info.setUnitId(echo.getUnitId());
                    info.setCreatedBy(name);

                    // 2020.10.09新增 手别
                    info.setBatchCount(echo.getBatchCount());

                    return info;
                })
                .collect(Collectors.toList());

        // 批量导入批次数据
        if (CollectionUtils.isNotEmpty(batchInfoList)) {
            Hints batchInsertHints = new Hints();
            batchInsertHints.ignoreNullValue(true);
            outSourceBatchInfoMapper.saveAllByHints(batchInfoList, batchInsertHints);
        }

        return true;
    }

    /**
     * 作废指定批次
     *
     * @param id
     * @return
     */
    public Object deleteBatchById(Long id) {
        if (id == null) {
            throw new CjjClientException(30020, "无效id");
        }
        OutSourceBatchInfo outSourceBatchInfo = outSourceBatchInfoMapper.findByPrimaryKey(id);
        if (outSourceBatchInfo == null) {
            throw new CjjClientException(30021, "指定批次不存在");
        }

        BatchStatusEnum batchStatusEnum = EnumUtils.getEnum(BatchStatusEnum.class, outSourceBatchInfo.getStatus());
        if (batchStatusEnum == null) {
            throw new CjjClientException(30022, "指定批次状态异常");
        }

        switch (batchStatusEnum) {
            case INIT:
            case OUTSOURCING_FAILURE:
            case SYNC_FAILURE:
            case SYNC_COMPLETE:
                // 做数据软删除处理
                this.softDeleteData(outSourceBatchInfo);
                break;
            case OUTSOURCED:
                // 做数据软删除处理，同时删除sftp中的数据
                this.softDeleteData(outSourceBatchInfo);
                this.deleteSftpFiles(outSourceBatchInfo);
                break;
            case SYNCING:
            case OUTSOURCING:
            case DELETE:
                throw new CjjClientException(30023, batchStatusEnum.getLabel() + "状态无法作废");
            default:
                break;
        }
        return "DONE";
    }

    /**
     * 软删除批次相关数据
     * @param outSourceBatchInfo
     */
    private void softDeleteData(OutSourceBatchInfo outSourceBatchInfo) {
        String name = ParameterThreadLocal.getName();
        // 软删除批次数据
        OutSourceBatchInfo updateRecord = new OutSourceBatchInfo();
        updateRecord.setId(outSourceBatchInfo.getId());
        updateRecord.setStatus(BatchStatusEnum.DELETE.getValue());
        updateRecord.setUpdatedBy(name);

        Hints hints = new Hints();
        hints.ignoreNullValue(true);
        outSourceBatchInfoMapper.updateByPrimaryKeyHints(updateRecord, hints);
        // 软删除批次相关客户数据
        OutSourceCustomerInfo record = new OutSourceCustomerInfo();
        record.setDeletedFlag(1);
        record.setUpdatedBy(name);
        OutSourceCustomerInfoExample example = new OutSourceCustomerInfoExample();
        example.createCriteria().andBatchCodeEqualTo(outSourceBatchInfo.getBatchCode()).andDeletedFlagEqualTo(0);
        outSourceCustomerInfoMapper.updateByExampleSelective(record, example);
    }


    /**
     * 删除sftp文件
     * @param outSourceBatchInfo
     */
    public void deleteSftpFiles(OutSourceBatchInfo outSourceBatchInfo) {

        TOutSourceBatchExample tOutSourceBatchExample = new TOutSourceBatchExample();
        tOutSourceBatchExample.createCriteria().andBatchCodeEqualTo(outSourceBatchInfo.getBatchCode());
        List<TOutSourceBatch> tOutSourceBatchList = tOutSourceBatchMapper.selectByExample(tOutSourceBatchExample);
        if (CollectionUtils.isEmpty(tOutSourceBatchList)) {
            throw new CjjClientException(30100, "待删除sftp文件委外批次不存在");
        }

        TOutSourceBatch tOutSourceBatch = tOutSourceBatchList.get(0);

        OutSourceHandsExample outSourceHandsExample = new OutSourceHandsExample();
        outSourceHandsExample.createCriteria().andHandCountEqualTo(tOutSourceBatch.getBatchCount().toString()).andUnitIdEqualTo(tOutSourceBatch.getUnitId());
        List<OutSourceHands> outSourceHandsList = outSourceHandsMapper.selectByExample(outSourceHandsExample);
        if (CollectionUtils.isEmpty(outSourceHandsList)) {
            throw new CjjClientException(30101, "手别未配置");
        }
        OutSourceHands outSourceHands = outSourceHandsList.get(0);
        SftpServer sftpServer = SftpServer.builder()
                .host(outSourceHands.getSftpHost())
                .port(outSourceHands.getSftpPort())
                .username(outSourceHands.getSftpAccount())
                .password(outSourceHands.getSftpPwd())
                .build();
        sftpService.deleteForFile(sftpServer, outSourceHands.getSftpPath(), tOutSourceBatch.getBatchCode() + "_" + tOutSourceBatch.getBatchCount() + ".csv");
    }


    /**
     * 同步指定批次
     *
     * @param batchCode 批次号
     */
    public Object syncBatchByCode(String batchCode) {
        if (StringUtils.isBlank(batchCode)) {
            throw new CjjClientException(3000, "指定批次号不能为空");
        }
        // 确定该批次存在
        OutSourceBatchInfo entity = OutSourceBatchInfo.builder().batchCode(batchCode).deletedFlag(0).build();
        Hints hints = new Hints();
        hints.ignoreNullValue(true);
        List<OutSourceBatchInfo> outSourceBatchInfoList = outSourceBatchInfoMapper.findAllByEntityHints(entity, hints);

        if (CollectionUtils.isEmpty(outSourceBatchInfoList) || outSourceBatchInfoList.size() > 1) {
            throw new CjjClientException(ErrorResponseConstants.OUT_SOURCE_BATCH_INFO_COUNT_ERROR_CODE, ErrorResponseConstants.OUT_SOURCE_BATCH_INFO_COUNT_ERROR_MSG);
        }

        // 检验该批次状态，非初始化状态及同步失败状态批次无法同步
        OutSourceBatchInfo batchInfo = outSourceBatchInfoList.get(0);
        String status = batchInfo.getStatus();
        if (!BatchStatusEnum.INIT.getValue().equals(status)
                && !BatchStatusEnum.SYNC_FAILURE.getValue().equals(status)) {
            throw new CjjClientException(30002, "非初始化状态及同步失败状态批次无法同步！");
        }

        // 开始同步数据,同步发生异常则删除
        TOutSourceBatchExample tOutSourceBatchExample = new TOutSourceBatchExample();
        tOutSourceBatchExample.createCriteria().andBatchCodeEqualTo(batchCode);
        List<TOutSourceBatch> tOutSourceBatchList = tOutSourceBatchMapper.selectByExample(tOutSourceBatchExample);

        if (CollectionUtils.isEmpty(tOutSourceBatchList) || tOutSourceBatchList.size() > 1) {
            throw new CjjClientException(30004, "查询自动化委外批次发生异常");
        }

        // 异步更新该批次所有委外客户数据
        outsourceExecutor.execute(() -> this.updateOutsourceCusInfo(tOutSourceBatchList.get(0)));

        return true;
    }


    /**
     * 根据批次号更新批次状态(分布式锁)
     *
     * @param batchCode 批次号
     * @param record 待更新数据
     */
    private void updateBatchStatus(String batchCode, OutSourceBatchInfo record) {

        String lockKey = "COLLECTION:OUTSOURCE_BATCH:" + batchCode;
        try {
            distributedLock.lock(lockKey);
            // 更新
            record.setUpdatedBy(ParameterThreadLocal.getName());

            Condition<OutSourceBatchInfo> condition = new Condition<>(OutSourceBatchInfo.class);
            condition.and().andEqual(OutSourceBatchInfo::getBatchCode, batchCode);
            Hints hints = new Hints();
            hints.ignoreNullValue(true);
            outSourceBatchInfoMapper.updateByHints(record, condition, hints);
        } catch (Exception e) {
            throw new CjjClientException(30003, "更新委外批次状态发生异常，batchCode = " + batchCode);
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 通过批次id异步地同步委外批次客户数据
     *
     * @param tOutSourceBatch amque委外批次
     */
    private void updateOutsourceCusInfo(TOutSourceBatch tOutSourceBatch) {

        String batchCode = tOutSourceBatch.getBatchCode();
        log.info("同步委外客户数据开始，batchCode：{}", batchCode);

        // 创建对象做数据更新用
        OutSourceBatchInfo record = new OutSourceBatchInfo();

        String name = ParameterThreadLocal.getName();
        try {
            record.setStatus(BatchStatusEnum.SYNCING.getValue());
            // 修改批次状态为同步中
            this.updateBatchStatus(batchCode, record);

            Map<String, String> dataColsMap = this.getDataColsByBatchCode(batchCode);
            /*
             * 1、首先校验是否已存在该批次数据，捞取数量做对比
             * 2、分批次处理数据，每个批次1000条，由于单条数据需要查询外系统做数据融合，故效率很低(暂无其他方案)
             * 3、此批次数据将不做数据库事务处理，因为同步的代价很大，故不会做回滚操作
             */
            // 捞取该批次已同步数量
            OutSourceCustomerInfoExample outSourceCustomerInfoExample = new OutSourceCustomerInfoExample();
            outSourceCustomerInfoExample.createCriteria().andBatchCodeEqualTo(batchCode).andDeletedFlagEqualTo(0);
            int count = outSourceCustomerInfoMapper.countByExample(outSourceCustomerInfoExample);

            // 当数量一致时进入更新的逻辑
            if (count == tOutSourceBatch.getCaseCount()) {
                // 查询所有未同步成功的批次客户信息
                outSourceCustomerInfoExample.getOredCriteria().get(0).andStatusEqualTo(CustomerStatusEnum.SYNC_FAILURE.getValue());
                int failureNum = outSourceCustomerInfoMapper.countByExample(outSourceCustomerInfoExample);
                // 同步失败的数量大于0时,则需要重新开始同步更新
                if (failureNum > 0) {
                    List<OutSourceCustomerInfo> infoList;
                    Long infoId = null;
                    while (CollectionUtils.isNotEmpty(infoList =
                            this.queryCustomerInfoFromOriginal(batchCode, infoId))) {
                        // 取最大id
                        infoId = infoList.get(infoList.size() - 1).getId();
                        for (OutSourceCustomerInfo info : infoList) {
                            // 数据融合
                            this.customerDataFusion(info);
                            // 暂时无批量更新
                            info.setUpdatedBy(name);
                            info.setUpdatedAt(null);
                            outSourceCustomerInfoMapper.updateByPrimaryKeySelective(info);
                        }
                    }
                }
            } else {
                // 当数量不一致时，需要软删除之前同步的数据，重新同步一次
                if (count != 0) {
                    OutSourceCustomerInfo updateRecord = OutSourceCustomerInfo.builder().deletedFlag(1).build();
                    outSourceCustomerInfoMapper.updateByExampleSelective(updateRecord, outSourceCustomerInfoExample);
                    //软删除订单信息
                    OutSourceOrderInfoExample outSourceOrderInfoExample = new OutSourceOrderInfoExample();
                    outSourceOrderInfoExample.createCriteria().andBatNoEqualTo(batchCode).andDeletedFlagEqualTo(0);
                    OutSourceOrderInfo outSourceOrderInfo = OutSourceOrderInfo.builder().deletedFlag(1).build();
                    outSourceOrderInfoMapper.updateByExampleSelective(outSourceOrderInfo,outSourceOrderInfoExample);
                }

                Long tOutSourceCusId = null;
                List<TOutSourceCus> tOutSourceCusList;

                while (CollectionUtils.isNotEmpty(tOutSourceCusList =
                        this.queryCustomerInfoFromTOutSourceCus(tOutSourceBatch.getId(), tOutSourceCusId))) {
                    // 取最大id
                    tOutSourceCusId = tOutSourceCusList.get(tOutSourceCusList.size() - 1).getId();

                    // 当list不为空，证明仍有数据待同步
                    List<OutSourceCustomerInfo> insertList = Lists.newArrayList();

                    for (TOutSourceCus tOutSourceCus : tOutSourceCusList) {

                        OutSourceCustomerInfo info = new OutSourceCustomerInfo();
                        info.settOutSourceCusId(tOutSourceCus.getId()); // 设置amque委外批次客户表主键id
                        info.setHandCount(tOutSourceCus.getHandCount()); // 设置手别
                        info.setCustId(tOutSourceCus.getCustId()); // 客户id
                        info.setBatchCode(batchCode);

                        // 数据融合
                        this.customerDataFusion(info);

                        info.setCreatedBy(name);
                        insertList.add(info);
                    }

                    outSourceCustomerInfoMapper.insertList(insertList);
                }
            }

            // 更新完成后查询同步成功数量是否等于批次数量
            outSourceCustomerInfoExample.clear();
            outSourceCustomerInfoExample.createCriteria()
                    .andDeletedFlagEqualTo(0)
                    .andStatusEqualTo(CustomerStatusEnum.SYNC_COMPLETE.getValue())
                    .andBatchCodeEqualTo(batchCode);
            int successNum = outSourceCustomerInfoMapper.countByExample(outSourceCustomerInfoExample);

            String value = successNum == tOutSourceBatch.getCaseCount() ?
                    BatchStatusEnum.SYNC_COMPLETE.getValue() : BatchStatusEnum.SYNC_FAILURE.getValue();
            record.setStatus(value);
            record.setNumSuccess(successNum);

        } catch (Exception e) {
            log.warn("同步委外客户数据发生异常，batchCode：{}", batchCode, e);
            // 发生异常，则将批次状态置为同步失败
            record.setStatus(BatchStatusEnum.SYNC_FAILURE.getValue());
        }

        OutsourceCustomerAmountDto outsourceCustomerAmountDto = outSourceCustomerInfoMapper.countAmount(batchCode,
                Lists.newArrayList(CustomerStatusEnum.SYNC_COMPLETE.getValue(), CustomerStatusEnum.EDIT_COMPLETE.getValue()));
        record.setAllExceedAmount(outsourceCustomerAmountDto != null ? outsourceCustomerAmountDto.getAllExceedAmount() : 0);
        record.setExceedAmount(outsourceCustomerAmountDto != null ? outsourceCustomerAmountDto.getExceedAmount() : 0);
        this.updateBatchStatus(batchCode, record);

        log.info("同步委外客户数据结束，batchCode：{}", batchCode);
    }

    /**
     * 客户数据融合
     *
     * @param info 客户信息
     */
    private void customerDataFusion(OutSourceCustomerInfo info) {

        CustomerInfoBo customerInfoBo = tCustomerMapper.selectCustomerInfo(info.getCustId());
        if (customerInfoBo == null) {
            info.setStatus(CustomerStatusEnum.SYNC_FAILURE.getValue()); // 设置为同步失败
            info.setFailureReason("根据custId查询委外客户uid及客户号信息为空");
            return;
        }

        info.setCustomerNo(customerInfoBo.getCustomerNo());
        info.setUid(customerInfoBo.getUid());

        boolean isSuccess = true;
        List<String> failureReasonList = Lists.newArrayList();
        try {
            // 查询用户基本信息
            List<UserApplyInfoResp> userInfoList = FeignClientDelegator.doDelegate(
                    () -> personService.getUserApplyInfo(UserApplyInfoReq.builder().uid(customerInfoBo.getUid()).build()),
                    "根据uid查询用户申请信息",
                    "collection:getUserApplyInfo:connectTimeout",
                    "collection:getUserApplyInfo:readTimeout");

            if (CollectionUtils.isNotEmpty(userInfoList)) {
                UserApplyInfoResp userApplyInfoResp = userInfoList.get(0);
                info.setName(userApplyInfoResp.getName()); // 客户姓名
                info.setMobile(userApplyInfoResp.getMobile()); // 手机号
                info.setIdentificationNo(userApplyInfoResp.getIdentificationNo()); // 身份证号
                // 3手需要字段
                info.setCompanyName(userApplyInfoResp.getCompanyName()); // 公司名称
                info.setIdentAddress(userApplyInfoResp.getIdentAddress()); // 身份证地址
            } else {
                isSuccess = false;
                failureReasonList.add("查询用户基本信息为空");
            }

            // 联系人姓名、联系人手机号
            List<ContractInfoBo> linkInfoList = tCustContactLinkInfoMapper.selectOutsourceContractInfo(info.getCustId());
            if (CollectionUtils.isNotEmpty(linkInfoList)) {
                for (ContractInfoBo contractInfoBo : linkInfoList) {
                    Long relationship = contractInfoBo.getRelationship();
                    if (relationship == null) {
                        continue;
                    }
                    if ("530".equals(relationship.toString())) { // 紧急联系人
                        info.setCloseName(contractInfoBo.getName());
                        info.setCloseMobile(contractInfoBo.getPhoneNumber());
                    } else { // 一般联系人
                        info.setCommonName(contractInfoBo.getName());
                        info.setCommonMobile(contractInfoBo.getPhoneNumber());
                    }
                }
            }

            // 当前逾期状态,客户逾期状态改成订单最大逾期状态
            /*CustomerResp customerResp = FeignClientDelegator.doDelegate(() -> loanCustomerFeignClient.getCustomerByUid(customerInfoBo.getUid()),
                    "查询客户当前状态",
                    "collection:getCustomerByUid:connectTimeout",
                    "collection:getCustomerByUid:readTimeout");
            if (customerResp != null) {
                info.setExceedStatus(customerResp.getCurrentStatus());
            } else {
                isSuccess = false;
                failureReasonList.add("查询客户逾期状态失败");

                info.setExceedStatus("M0");
            }*/
            String channelFlag  = "N";
            // 查询逾期订单信息
            StageOrdersResp stageOrdersResp = FeignClientDelegator.doDelegate(
                    () -> loanFeignDelegator.getOrdersInfo(customerInfoBo.getUid(),
                            true, Lists.newArrayList( "LENDING", "EXCEED"), null, null),
                    "查询客户订单信息",
                    "collection:getOrdersInfo:connectTimeout",
                    "collection:getOrdersInfo:readTimeout"
            );
//            log.info("调用loan,api:{},响应结果:{}","getOrdersInfo",JSON.toJSONString(stageOrdersResp));
            // 对订单数据进行过滤，排除轻资产订单
            if (stageOrdersResp != null
                    && CollectionUtils.isNotEmpty(stageOrdersResp.getOrdersInfoList()) ) {
                ArrayList<String> busList = Lists.newArrayList("TT_CASH", "TRAFFIC_TRANSFER", "FOCUS_LOAN_CORE", "JXD", "JXD_API");
                List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
                int orderSize = ordersInfoList.size();
                //根据开关判断是否开启订单过滤
                String switchOrderStatus = configs.getOrderFilterStatusSwitch();
                if("1".equals(switchOrderStatus)){
                    String lawConfigCode = configs.getListLawConfigCode();
                    String soldConfigCode = configs.getListSoldConfigCode();
                    ArrayList<String> orderSoldStatusList = this.getOrderStatusList(switchOrderStatus,lawConfigCode,soldConfigCode, info.getUid());
                    ordersInfoList = ordersInfoList.stream().filter(s-> !orderSoldStatusList.contains(s.getOrderNo())).collect(Collectors.toList());
                }
                int allExceedAmount = 0; // 逾期及未来金额（未来金额代表仍在还款中状态的订单未还金额）
                int amount = 0; // 贷款总金额（包括还款中状态的订单）
                int principal = 0; // 放款本金（所有订单的放款本金）
                Date firstLoanAt = null; // 首次借款时间
                int exceedDays = 0; // 最大逾期天数
                int maxStage = 0; // 逾期最大期数
                int exceedAmount = 0; // 逾期金额(包括利息)
                int exceedQuantity = 0; // 逾期笔数
                String exceedStatus  ="M0";
                List<OutSourceOrderInfo> outOrderInfoList = new ArrayList<>();
                for (OrdersInfo ordersInfo : ordersInfoList) {
                    if (busList.contains(ordersInfo.getBusinessType())) {
                        continue;
                    }
                    if ("EXCEED".equals(ordersInfo.getLendStatus())) {
                        firstLoanAt = firstLoanAt == null ? ordersInfo.getCreatedAt() : ordersInfo.getCreatedAt().before(firstLoanAt) ? ordersInfo.getCreatedAt() : firstLoanAt;
                        exceedDays = ordersInfo.getExceedDay() > exceedDays ? ordersInfo.getExceedDay() : exceedDays;
                        //maxStage = ordersInfo.getStage() > maxStage ? ordersInfo.getStage() : maxStage;
                        exceedQuantity ++;
                    }
                    //产品确定改成订单金额汇总
                    amount += (ordersInfo.getOrderAmount() != null ? ordersInfo.getOrderAmount() : 0);
                    principal += (ordersInfo.getPrincipal() != null ? ordersInfo.getPrincipal() : 0);
                    List<OrdersInfo.PlanInfo> planInfoList = ordersInfo.getPlanInfoList();
                    if (CollectionUtils.isEmpty(planInfoList)) {
                        continue;
                    }

                    int orderExceedAmount = 0; // 订单逾期金额(包括利息)
                    int orderAllExceedAmount = 0; // 订单逾期及未来金额（未来金额代表仍在还款中状态的订单未还金额）
                    for (OrdersInfo.PlanInfo planInfo : planInfoList) {
                        // 判断
                        switch (planInfo.getLendStatus()) {
                            // 第三方支付代扣中及还款中状态代表分期未还
                            // 第三方支付代扣中
                            case "THIRD_PAYING":
                                // 还款中
                            case "LENDING":
                                // 逾期状态不为M0,则代表该分期逾期
                                if (!"M0".equals(planInfo.getExceedStatus())) {
                                    exceedAmount += (planInfo.getLeftAmount() != null ? planInfo.getLeftAmount() : 0);
                                    orderExceedAmount += (planInfo.getLeftAmount() != null ? planInfo.getLeftAmount() : 0);
                                }
                                allExceedAmount += (planInfo.getLeftAmount() != null ? planInfo.getLeftAmount() : 0);
                                orderAllExceedAmount += (planInfo.getLeftAmount() != null ? planInfo.getLeftAmount() : 0);
                                break;
                            default:
                                break;

                        }

                    }
                    //判断订单是否是逾期状态
//                    if("EXCEED".equals(ordersInfo.getLendStatus())){
                        OutSourceOrderInfo outSourceOrderInfo = OutSourceOrderInfo.builder().customerNo(info.getCustomerNo()).uid(info.getUid()).batNo(info.getBatchCode())
                                .orderNo(ordersInfo.getOrderNo()).exceedStatus(ordersInfo.getExceedStatus()).amount(ordersInfo.getOrderAmount()).principal(ordersInfo.getPrincipal())
                                .allExceedAmount(orderAllExceedAmount).exceedAmount(orderExceedAmount).deletedFlag(0).isDelevery("1").createdAt(new Date())
                                .createdAt(new Date()).updatedAt(new Date()).build();
                        //根据计划中的repaymentDate排序取，
                        if(!CollectionUtils.isEmpty(planInfoList)){
                            List<OrdersInfo.PlanInfo> planInfos = planInfoList.stream().filter(s -> !"PAY-OFF".equals(s.getLendStatus())).collect(Collectors.toList());
                            if(!planInfos.isEmpty() ){
                                // 存在有一期产品
                                if(planInfos.size() >1){
                                    Collections.sort(planInfos, new Comparator<OrdersInfo.PlanInfo>() {
                                        @Override
                                        public int compare(OrdersInfo.PlanInfo o1, OrdersInfo.PlanInfo o2) {
                                            int flag = o2.getRepaymentDate().compareTo(o1.getRepaymentDate());
                                            return flag;
                                        }
                                    });
                                }
                                outSourceOrderInfo.setMaxExceedStage(planInfos.get(0).getStageNo());
                            }
                        }
                        //调用loan接口获取订单数据
                    TNQBillReqFeign req = new TNQBillReqFeign();
                    List<String> billNos =  new ArrayList<>();
                    billNos.add(ordersInfo.getOrderNo());
                    req.setUid(customerInfoBo.getUid());
                    req.setRange("T");
                    req.setBillNos(billNos);
                    TnqBillRespFeignV2 tnqBillRespFeignV2 = tnqBillClientV2.tnqBillV2(req);
//                    log.info("调用核心loancore,api:{},响应结果:{}","tnqBillV2",JSON.toJSONString(tnqBillRespFeignV2));
                    if (tnqBillRespFeignV2 != null
                            && CollectionUtils.isNotEmpty(tnqBillRespFeignV2.getLoanList()) ) {
                        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = tnqBillRespFeignV2.getLoanList().get(0);
                        outSourceOrderInfo.setOverDueDays(loanInfoNewItemFeignV2.getOverDueDays());
                        outSourceOrderInfo.setLoanListLoanTerm(loanInfoNewItemFeignV2.getLoanTerm());
                        outSourceOrderInfo.setLoanListWithdrawDate(loanInfoNewItemFeignV2.getWithdrawDate());
                        outSourceOrderInfo.setLoanListBank(loanInfoNewItemFeignV2.getBank());
                        outSourceOrderInfo.setChannel(loanInfoNewItemFeignV2.getChannel());
                        Integer  overDuePrin = getLoanLeftAmt(BnpTypeEnum.PRINCIPAL, loanInfoNewItemFeignV2);
                        Integer  overDueGuarantee = getLoanLeftAmt(BnpTypeEnum.GUARANTEE_FEE, loanInfoNewItemFeignV2);//担保费
                        Integer  overDueLateFee = getLoanLeftAmt(BnpTypeEnum.LATE_FEE, loanInfoNewItemFeignV2);
                        Integer  interest = getLoanLeftAmt(BnpTypeEnum.INTEREST, loanInfoNewItemFeignV2);//利息，业务描述手续费
                        Integer  penalty = getLoanLeftAmt(BnpTypeEnum.PENALTY, loanInfoNewItemFeignV2);//罚息
                        outSourceOrderInfo.setOverDuePrin(overDuePrin);
                        outSourceOrderInfo.setOverDueInt(penalty);//罚息
                        outSourceOrderInfo.setOverDueLateFee(overDueLateFee);
                        outSourceOrderInfo.setInterest(interest);//剩余利息
                        outSourceOrderInfo.setGuaranteeFee(overDueGuarantee);//剩余担保费
                        if(StringUtils.equalsIgnoreCase("API_ASSET_SELF",loanInfoNewItemFeignV2.getProductCd())){
                            channelFlag ="Y";
                        }

                    }
                    outOrderInfoList.add(outSourceOrderInfo);
                        if(ordersInfo.getExceedStatus().startsWith("M") && ordersInfo.getExceedStatus().length() > 1 ){
                            exceedStatus = (Integer.parseInt(ordersInfo.getExceedStatus().substring(1)) > Integer.parseInt(exceedStatus.substring(1)))
                                    ? ordersInfo.getExceedStatus() :exceedStatus;
                        }
//                    }
                }
                //根据订单重新计算客户最大逾期期数
                if(!outOrderInfoList.isEmpty()){
                    Collections.sort(outOrderInfoList, new Comparator<OutSourceOrderInfo>() {
                        @Override
                        public int compare(OutSourceOrderInfo o1, OutSourceOrderInfo o2) {
                            int flag = o2.getMaxExceedStage().compareTo(o1.getMaxExceedStage());
                            return flag;
                        }
                    });
                    maxStage =outOrderInfoList.get(0).getMaxExceedStage();
                }
                info.setExceedStatus(exceedStatus);
                info.setExceedQuantity(exceedQuantity);
                info.setFirstLoanAt(firstLoanAt);
                info.setExceedDay(exceedDays);
                info.setMaxExceedStage(maxStage);
                info.setExceedAmount(exceedAmount);
                info.setAllExceedAmount(allExceedAmount);
                info.setAmount(amount);
                info.setPrincipal(principal);
                info.setCustomerIdentification(channelFlag);
                //资产标识处理
//                if (orderSize == ordersInfoList.size()) {
//                    info.setPrpRmk("N");
//                } else if (0 == ordersInfoList.size()) {
//                    info.setPrpRmk("A");
//                } else if (ordersInfoList.size() >0 && orderSize > ordersInfoList.size()) {
//                    info.setPrpRmk("P");
//                }
                OutSourceOrderInfoExample outSourceOrderInfoExample = new OutSourceOrderInfoExample();
                outSourceOrderInfoExample.createCriteria().andBatNoEqualTo(info.getBatchCode()).andCustomerNoEqualTo(info.getCustomerNo()).andDeletedFlagEqualTo(0);
                int count = outSourceOrderInfoMapper.countByExample(outSourceOrderInfoExample);
                if (count > 0){
                    //软删除之前手动同步时，可能存在只同步成功部分数据
                    OutSourceOrderInfo outSourceOrderInfoSelect = OutSourceOrderInfo.builder().deletedFlag(1).build();
                    outSourceOrderInfoMapper.updateByExampleSelective(outSourceOrderInfoSelect,outSourceOrderInfoExample);
                }
                if(!outOrderInfoList.isEmpty()){
                    outSourceOrderInfoMapper.batchInsert(outOrderInfoList);
                }
            } else {
                failureReasonList.add("查询订单信息为空");
                isSuccess = false;

                // 均设置默认值
                info.setExceedQuantity(0);
                info.setExceedDay(0);
                info.setMaxExceedStage(0);
                info.setExceedAmount(0);
                info.setAllExceedAmount(0);
                info.setAmount(0);
                info.setPrincipal(0);
            }

            // 信用额度
            List<GetLimitResp> limitRespList = FeignClientDelegator.doDelegate(() -> creditAccountFeignClient.
                            listLimits(customerInfoBo.getUid(), Lists.newArrayList("HB_LV0"), false),
                    "查询客户额度",
                    "collection:listLimits:connectTimeout",
                    "collection:listLimits:readTimeout");
            if (CollectionUtils.isNotEmpty(limitRespList)) {
                info.setCreditLimit(limitRespList.get(0).getRiskCreditAcl()); // 信用额度
            } else {
                info.setCreditLimit(0); // 信用额度查询失败时置为0
                isSuccess = false;
                failureReasonList.add("查询客户额度为空");
            }

            Function[] functions = { Function.BALANCE_TRANSFER };
            CardType[] cardTypes = { CardType.CREDIT };
            Callable<CardsWrapper> callable = ()->{
                CardsWrapper cardsWrapper = customerCardFeignClientProxy.getCards(customerInfoBo.getUid(), functions,
                        cardTypes, Boolean.FALSE, Boolean.FALSE);
                return cardsWrapper;
            };
            CardsWrapper cardsWrapper = FeignClientDelegator.doDelegate(callable,
                    "查询客户信用卡为空",
                    "collection:getCards:connectTimeout",
                    "collection:getCards:readTimeout");

            String creditCardNo = null;
            if (cardsWrapper != null
                    && CollectionUtils.isNotEmpty(cardsWrapper.getCards())) {
                List<String> cardNoList = cardsWrapper.getCards().stream().map(CardVo::getCardNo).collect(Collectors.toList());
                creditCardNo = Joiner.on(",").skipNulls().join(cardNoList);
            }
            info.setCreditCardNo(creditCardNo);

            try {
                Condition<CollectionFZxUidList202006> condition = new Condition<>(CollectionFZxUidList202006.class);
                condition.and().andEqual(CollectionFZxUidList202006::getUid, customerInfoBo.getUid());
                long count = collectionFZxUidList202006Mapper.countByCondition(condition);
                if (count > 0) {
                    info.setSpecial("Y");
                } else {
                    info.setSpecial("N");
                }
            } catch (Exception e) {
                log.warn("查询是否属于专项用户时失败", e);
            }

            // 查询投诉点
            try {
                Condition<ComplainPoint> condition = new Condition<>(ComplainPoint.class);
                condition.and().andEqual(ComplainPoint::getUid, customerInfoBo.getUid());
                ComplainPoint complainPoint = complainPointMapper.findOne(condition);
                if (complainPoint != null) {
                    info.setComplainPoint(complainPoint.getCmpPot());
                }
            } catch (Exception e) {
                log.warn("查询客户投诉点信息失败", e);
            }
        } catch (Exception e) {
            log.warn("同步客户信息发生异常，custId为{}", info.getCustId(), e);
            isSuccess = false;
            failureReasonList.add("未知原因，请联系开发确认");
        }

        if (!isSuccess) {
            info.setStatus(CustomerStatusEnum.SYNC_FAILURE.getValue()); // 设置为同步失败
            info.setFailureReason(CollectionUtils.isEmpty(failureReasonList)
                    ? "" : Joiner.on(";").skipNulls().join(failureReasonList));
        } else {
            info.setStatus(CustomerStatusEnum.SYNC_COMPLETE.getValue()); // 设置为同步成功
        }
    }


    /**
     * 根据委外批次id及委外批次客户id查询大于该客户id的客户数据
     *
     * @param tOutSourceBatchId 委外批次id
     * @param tOutSourceCusId 委外批次客户id
     */
    private List<TOutSourceCus> queryCustomerInfoFromTOutSourceCus(Long tOutSourceBatchId, Long tOutSourceCusId) {
        // 根据客户信息表中已同步的最小id，开始同步数据，如果id为null，则需全部同步
        TOutSourceCusExample example = new TOutSourceCusExample();
        example.createCriteria().andOutSourceBatchIdEqualTo(tOutSourceBatchId);
        if (tOutSourceCusId != null) {
            example.getOredCriteria().get(0).andIdGreaterThan(tOutSourceCusId);
        }
        example.setOrderByClause("id ASC LIMIT " + 1000);
        return tOutSourceCusMapper.selectByExample(example);
    }


    /**
     * 获得同步失败数据
     *
     * @param batchCode 批次code
     * @param infoId 主键id
     */
    private List<OutSourceCustomerInfo> queryCustomerInfoFromOriginal(String batchCode, Long infoId) {

        // 根据客户信息表中同步失败数据中的最小id，开始同步数据，如果id为null，则需全部同步
        OutSourceCustomerInfoExample example = new OutSourceCustomerInfoExample();
        example.createCriteria()
                .andBatchCodeEqualTo(batchCode)
                .andStatusEqualTo(CustomerStatusEnum.SYNC_FAILURE.getValue())
                .andDeletedFlagEqualTo(0);
        if (infoId != null) {
            example.getOredCriteria().get(0).andIdGreaterThan(infoId);
        }
        example.setOrderByClause("id ASC LIMIT " + 1000);
        return outSourceCustomerInfoMapper.selectByExample(example);
    }

    // ****** 催收委外自动化--客户管理 ****

    /**
     * 查询委外客户分页数据
     *
     * @param batchCode 批次号
     * @param customerNo 客户号
     * @param mobile 手机号
     * @param status 状态
     * @param leftExceedDay 逾期天数--左边界
     * @param rightExceedDay 逾期天数--由边界
     * @param pageSize 页面大小
     * @param pageNo 页码
     */
    public Object getCustomerDataPage(String batchCode, String customerNo, String mobile, String status,
                                      Integer leftExceedDay, Integer rightExceedDay, Integer handCount,
                                      Long startTime, Long endTime,Integer pageSize, Integer pageNo) {
        if (leftExceedDay != null && rightExceedDay != null && leftExceedDay > rightExceedDay) {
            throw new CjjClientException(30022, "逾期天数有误：最小逾期天数不能大于最大逾期天数");
        }

        // 当批次号为空时，默认查询当天数据
        List<String> batchCodeList;
        if (StringUtils.isBlank(batchCode)) {
            // 只有在批次号为空的情况才考虑handCount, startTime, outsourceEndTime条件
            // 当handCount, startTime, outsourceEndTime中有不为空的值时，搜索批次号
            LocalDate lessDate = LocalDate.now();
            LocalDate greaterDate = LocalDate.now().plusDays(1);
            if (handCount != null || (startTime != null && endTime != null)) {
                Condition<OutSourceBatchInfo> condition = new Condition<>(OutSourceBatchInfo.class);
                QueryCondition<OutSourceBatchInfo> queryCondition = condition.and();
                if (handCount != null) {
                    queryCondition.andEqual(OutSourceBatchInfo::getBatchCount, handCount);
                }
                if (startTime != null && endTime != null) {
                    queryCondition.andGreaterThanEqual(OutSourceBatchInfo::getSendTime, new Date(startTime))
                            .andLessThanEqual(OutSourceBatchInfo::getSendTime, new Date(endTime));
                } else {
                    queryCondition.andGreaterThanEqual(OutSourceBatchInfo::getBatchCreatedAt, lessDate.toDate())
                            .andLessThanEqual(OutSourceBatchInfo::getBatchCreatedAt, greaterDate.toDate());
                }
                queryCondition.andEqual(OutSourceBatchInfo::getDeletedFlag, 0);

                Hints hints = new Hints();
                hints.ignoreNullValue(true);
                List<OutSourceBatchInfo> outSourceBatchInfoList = outSourceBatchInfoMapper.findAllByConditionHints(condition, hints);
                batchCodeList = outSourceBatchInfoList.stream().map(OutSourceBatchInfo::getBatchCode).collect(Collectors.toList());
            } else {
                Condition<OutSourceBatchInfo> condition = new Condition<>(OutSourceBatchInfo.class);
                condition.and().andEqual(OutSourceBatchInfo::getDeletedFlag, 0)
                        .andGreaterThanEqual(OutSourceBatchInfo::getBatchCreatedAt, lessDate.toDate())
                        .andLessThanEqual(OutSourceBatchInfo::getBatchCreatedAt, greaterDate.toDate());
                Hints hints = new Hints();
                hints.ignoreNullValue(true);
                List<OutSourceBatchInfo> outSourceBatchInfoList = outSourceBatchInfoMapper.findAllByConditionHints(condition, hints);
                if (CollectionUtils.isEmpty(outSourceBatchInfoList)) {
                    return new OutsourceCustomerResp();
                }
                batchCodeList = outSourceBatchInfoList.stream().map(OutSourceBatchInfo::getBatchCode).collect(Collectors.toList());
            }
        } else {
            batchCodeList = Lists.newArrayList(batchCode);
        }

        if (CollectionUtils.isEmpty(batchCodeList)) {
            return OutsourceCustomerResp.builder()
                    .infoList(Lists.newArrayList())
                    .recordTotalCount(0L)
                    .pages(0)
                    .build();
        }

        // 分页查询
        OutSourceCustomerInfoExample outSourceCustomerInfoExample = new OutSourceCustomerInfoExample();
        outSourceCustomerInfoExample.createCriteria().andBatchCodeIn(batchCodeList);
        if (StringUtils.isNotBlank(customerNo)) {
            outSourceCustomerInfoExample.getOredCriteria().get(0).andCustomerNoEqualTo(customerNo);
        }
        if (StringUtils.isNotBlank(mobile)) {
            outSourceCustomerInfoExample.getOredCriteria().get(0).andMobileEqualTo(mobile);
        }
        if (StringUtils.isNotBlank(status)) {
            outSourceCustomerInfoExample.getOredCriteria().get(0).andStatusEqualTo(status);
        }
        if (leftExceedDay != null) {
            outSourceCustomerInfoExample.getOredCriteria().get(0).andExceedDayGreaterThanOrEqualTo(leftExceedDay);
        }
        if (rightExceedDay != null) {
            outSourceCustomerInfoExample.getOredCriteria().get(0).andExceedDayLessThanOrEqualTo(rightExceedDay);
        }

        PageHelper.startPage(pageNo, pageSize);
        List<OutSourceCustomerInfo> outSourceCustomerInfoList = outSourceCustomerInfoMapper.selectByExample(outSourceCustomerInfoExample);
        if (CollectionUtils.isEmpty(outSourceCustomerInfoList)) {
            return new OutsourceCustomerResp();
        }
        PageInfo<OutSourceCustomerInfo> pageInfo = new PageInfo<>(outSourceCustomerInfoList);

        List<OutsourceCustomerDetailResp> infoList = Lists.newArrayList();
        Map<String, Long> sendTimeMap = Maps.newHashMap();
        for (OutSourceCustomerInfo info : outSourceCustomerInfoList) {
            OutsourceCustomerDetailResp resp = this.dataTransfer(info);
            if (sendTimeMap.get(info.getBatchCode()) == null) {
                Condition<OutSourceBatchInfo> condition = new Condition<>(OutSourceBatchInfo.class);
                condition.and().andEqual(OutSourceBatchInfo::getBatchCode, info.getBatchCode()).andEqual(OutSourceBatchInfo::getDeletedFlag, 0);
                Hints hints = new Hints();
                hints.ignoreNullValue(true);
                List<OutSourceBatchInfo> outSourceBatchInfoList = outSourceBatchInfoMapper.findAllByConditionHints(condition, hints);
                if (CollectionUtils.isNotEmpty(outSourceBatchInfoList) && outSourceBatchInfoList.get(0).getSendTime() != null) {
                    long sendTime = outSourceBatchInfoList.get(0).getSendTime().getTime();
                    resp.setSendTime(sendTime);
                    sendTimeMap.put(info.getBatchCode(), sendTime);
                }
            } else {
                resp.setSendTime(sendTimeMap.get(info.getBatchCode()));
            }
            infoList.add(resp);
        }


        return OutsourceCustomerResp.builder()
                .infoList(infoList)
                .recordTotalCount(pageInfo.getTotal())
                .pages(pageInfo.getPages())
                .build();
    }

    /**
     * 根据id查询委外客户信息
     *
     * @param id 客户案件编号
     */
    public Object getCustomerById(Long id) {
        if (id == null) {
            throw new CjjClientException(30020, "无效id");
        }

        OutSourceCustomerInfo info = outSourceCustomerInfoMapper.selectByPrimaryKey(id);

        return this.dataTransfer(info);
    }

    /**
     * 同步指定客户数据
     * @param id 客户案件编号
     */
    public Object syncCustomer(Long id) {
        if (id == null) {
            throw new CjjClientException(30020, "无效id");
        }

        OutSourceCustomerInfo info = outSourceCustomerInfoMapper.selectByPrimaryKey(id);
        if (!CustomerStatusEnum.SYNC_FAILURE.getValue().equals(info.getStatus())) {
            throw new CjjClientException(30021, "非同步失败客户数据无法再次同步");
        }

        // 同步数据
        Map<String, String> dataColsMap = this.getDataColsByBatchCode(info.getBatchCode());
        this.customerDataFusion(info);

        info.setUpdatedBy(ParameterThreadLocal.getName());
        outSourceCustomerInfoMapper.updateByPrimaryKeySelective(info);

        // 同步失败不需要再有任何操作
        if (CustomerStatusEnum.SYNC_FAILURE.getValue().equals(info.getStatus())) {
            return "DONE";
        }

        OutSourceBatchInfo record = new OutSourceBatchInfo();

        // 同步成功数据数量计算
        OutSourceCustomerInfoExample outSourceCustomerInfoExample = new OutSourceCustomerInfoExample();
        outSourceCustomerInfoExample.createCriteria()
                .andDeletedFlagEqualTo(0)
                .andStatusIn(Lists.newArrayList(CustomerStatusEnum.SYNC_COMPLETE.getValue(), CustomerStatusEnum.EDIT_COMPLETE.getValue()))
                .andBatchCodeEqualTo(info.getBatchCode());
        record.setNumSuccess(outSourceCustomerInfoMapper.countByExample(outSourceCustomerInfoExample));

        // 当没有同步失败的数据时即更新批次状态为同步完成
        outSourceCustomerInfoExample.clear();
        outSourceCustomerInfoExample.createCriteria()
                .andDeletedFlagEqualTo(0)
                .andStatusEqualTo(CustomerStatusEnum.SYNC_FAILURE.getValue())
                .andBatchCodeEqualTo(info.getBatchCode());
        int failureNum = outSourceCustomerInfoMapper.countByExample(outSourceCustomerInfoExample);
        if (failureNum == 0) {
            record.setStatus(BatchStatusEnum.SYNC_COMPLETE.getValue());
        }

        OutsourceCustomerAmountDto outsourceCustomerAmountDto = outSourceCustomerInfoMapper.countAmount(info.getBatchCode(),
                Lists.newArrayList(CustomerStatusEnum.SYNC_COMPLETE.getValue(), CustomerStatusEnum.EDIT_COMPLETE.getValue()));
        record.setAllExceedAmount(outsourceCustomerAmountDto.getAllExceedAmount());
        record.setExceedAmount(outsourceCustomerAmountDto.getExceedAmount());
        this.updateBatchStatus(info.getBatchCode(), record);

        return "DONE";
    }

    /**
     * 数据转换--OutSourceCustomerInfo -》 OutsourceCustomerDetailResp
     * @param info OutSourceCustomerInfo
     */
    private OutsourceCustomerDetailResp dataTransfer(OutSourceCustomerInfo info) {
        CustomerStatusEnum customerStatusEnum = EnumUtils.getEnum(CustomerStatusEnum.class, info.getStatus());
        return OutsourceCustomerDetailResp.builder()
                .id(info.getId())
                .handCount(info.getHandCount())
                .batchCode(info.getBatchCode())
                .status(customerStatusEnum != null ? customerStatusEnum.getLabel() : info.getStatus())
                .uid(info.getUid())
                .failureReason(info.getFailureReason())
                .customerNo(info.getCustomerNo())
                .name(info.getName())
                .mobile(info.getMobile())
                .identificationNo(info.getIdentificationNo())
                .exceedQuantity(info.getExceedQuantity())
                .firstLoanAt(info.getFirstLoanAt() != null ? DateUtils.convert2Str(info.getFirstLoanAt(), DateUtils.YMDHMS2) : null)
                .exceedDay(info.getExceedDay())
                .creditLimit(info.getCreditLimit() != null ? info.getCreditLimit().toString() : null)
                .amount(info.getAmount() != null ? info.getAmount().toString() : null)
                .principal(info.getPrincipal() != null ? info.getPrincipal().toString() : null)
                .allExceedAmount(info.getAllExceedAmount() != null ? info.getAllExceedAmount().toString() : null)
                .maxExceedStage(info.getMaxExceedStage())
                .exceedStatus(info.getExceedStatus())
                .exceedAmount(info.getExceedAmount() != null ? info.getExceedAmount().toString() : null)
                .closeName(info.getCloseName())
                .closeMobile(info.getCloseMobile())
                .commonMobile(info.getCommonMobile())
                .commonName(info.getCommonName())
                .companyName(info.getCompanyName())
                .identAddress(info.getIdentAddress())
                .creditCardNo(info.getCreditCardNo())
                .special(info.getSpecial())
                .complainPoint(info.getComplainPoint())
                .build();
    }

    /**
     * 编辑修改指定委外客户信息
     *
     * @param id 主键id
     * @param req 参数
     */
    public Object updateCustomer(Long id, OutsourceCustomerReq req) {
        if (id == null) {
            throw new CjjClientException(30020, "无效id");
        }

        // 由于脱敏的关系，前端无法获得真实手机号。所以目前前端向后端传输数据时只会传修改的字段，所以后端不再对请求参数进行校验

        OutSourceCustomerInfo oldRecord = outSourceCustomerInfoMapper.selectByPrimaryKey(id);
        if (CustomerStatusEnum.DELETE.getValue().equals(oldRecord.getStatus())) {
            throw new CjjClientException(30022, "已删除状态客户无法被编辑");
        }

        // 判断是否有修改字段 (所有可修改字段传过来的都是 String 类型)
        if (req.isAllStringFieldsNull()) {
            throw new CjjClientException(30023, "未对数据做任何修改");
        }

        try {
            // 处理金额传值 (传值为 "" 的字段会先被置为 -1，然后在 mapper 中置为 null)
            Integer amount = req.getAmount() == null ? null : ("".equals(req.getAmount()) ? -1 : PriceFormatUtils.getIntegerFormatValue(req.getAmount(), false));
            Integer principal = req.getPrincipal() == null ? null : ("".equals(req.getPrincipal()) ? -1 : PriceFormatUtils.getIntegerFormatValue(req.getPrincipal(), false));
            Integer exceedAmount = req.getExceedAmount() == null ? null : ("".equals(req.getExceedAmount()) ? -1 : PriceFormatUtils.getIntegerFormatValue(req.getExceedAmount(), false));
            Integer allExceedAmount = req.getAllExceedAmount() == null ? null : ("".equals(req.getAllExceedAmount()) ? -1 : PriceFormatUtils.getIntegerFormatValue(req.getAllExceedAmount(), false));
            Integer creditLimit = req.getCreditLimit() == null ? null : ("".equals(req.getCreditLimit()) ? -1 : PriceFormatUtils.getIntegerFormatValue(req.getCreditLimit(), false));
            // 处理正整数传值 (传值为 "" 的字段会先被置为 -1，然后在 mapper 中置为 null)
            Integer exceedQuantity = req.getExceedQuantity() == null ? null : ("".equals(req.getExceedQuantity()) ? -1 : Integer.parseInt(req.getExceedQuantity()));
            Integer maxExceedStage = req.getMaxExceedStage() == null ? null : ("".equals(req.getMaxExceedStage()) ? -1 : Integer.parseInt(req.getMaxExceedStage()));
            // 处理整数传值 (传值为 "" 的字段会先被置为 -2147483648<Integer.MAX_VALUE>，然后在 mapper 中置为 null)
            Integer exceedDay = req.getExceedDay() == null ? null : ("".equals(req.getExceedDay()) ? 2147483647 : Integer.parseInt(req.getExceedDay()));
            // 处理时间字符串传值 (传值为 "" 的字段会先被置为 new Date(0)，然后在 mapper 中置为 null)
            Date firstLoanAt = null;
            if (req.getFirstLoanAt() != null) {
                if ("".equals(req.getFirstLoanAt())) {
                    firstLoanAt = new Date(0);
                } else {
                    String firstLoanAtStr = req.getFirstLoanAt();
                    if (firstLoanAtStr.matches("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}$")) {
                        firstLoanAt = DateUtils.getExecuteDate(firstLoanAtStr, DateUtils.YMDHMSS_FORMATTER2);
                    } else {
                        throw new DateTimeException("时间格式错误 (yyyy-MM-dd HH:mm:ss)");
                    }
                }
            }
            String special = req.getSpecial();
            if (special != null && !SPECIAL.contains(special)) {
                throw new CjjClientException(500, "【专项客户】字段需设置为\"Y\"或\"N\"");
            }

            OutSourceCustomerInfo info = OutSourceCustomerInfo.builder()
                    .id(id)
                    .name(req.getName())
                    .mobile(req.getMobile())
                    .identificationNo(req.getIdentificationNo())
                    .exceedQuantity(exceedQuantity)
                    .firstLoanAt(firstLoanAt)
                    .exceedDay(exceedDay)
                    .creditLimit(creditLimit)
                    .amount(amount)
                    .principal(principal)
                    .allExceedAmount(allExceedAmount)
                    .maxExceedStage(maxExceedStage)
                    .exceedStatus(req.getExceedStatus())
                    .exceedAmount(exceedAmount)
                    .closeName(req.getCloseName())
                    .closeMobile(req.getCloseMobile())
                    .commonName(req.getCommonName())
                    .commonMobile(req.getCommonMobile())
                    .companyName(req.getCompanyName())
                    .identAddress(req.getIdentAddress())
                    .creditCardNo(req.getCreditCardNo())
                    .updatedBy(ParameterThreadLocal.getName())
                    .status(CustomerStatusEnum.EDIT_COMPLETE.getValue())
                    .special(special)
                    .build();

            outSourceCustomerInfoMapper.updateByPrimaryKeySelectiveForEdit(info);
        } catch(Exception e) {
            throw new CjjClientException(500, String.format("数据格式错误：%s", e.getMessage()));
        }


        if (!CustomerStatusEnum.SYNC_FAILURE.getValue().equals(oldRecord.getStatus())) {
            return "DONE";
        }

        // 判断是否还存在同步失败的数据，如果不存在，则将批次置为同步成功
        OutSourceBatchInfo record = new OutSourceBatchInfo();

        OutSourceCustomerInfoExample outSourceCustomerInfoExample = new OutSourceCustomerInfoExample();
        outSourceCustomerInfoExample.createCriteria()
                .andDeletedFlagEqualTo(0)
                .andStatusEqualTo(CustomerStatusEnum.SYNC_FAILURE.getValue())
                .andBatchCodeEqualTo(oldRecord.getBatchCode());
        int failureNum = outSourceCustomerInfoMapper.countByExample(outSourceCustomerInfoExample);
        if (failureNum == 0) {
            record.setStatus(BatchStatusEnum.SYNC_COMPLETE.getValue());
        }

        outSourceCustomerInfoExample.clear();
        outSourceCustomerInfoExample.createCriteria()
                .andDeletedFlagEqualTo(0)
                .andStatusIn(Lists.newArrayList(CustomerStatusEnum.SYNC_COMPLETE.getValue(), CustomerStatusEnum.EDIT_COMPLETE.getValue()))
                .andBatchCodeEqualTo(oldRecord.getBatchCode());
        int success = outSourceCustomerInfoMapper.countByExample(outSourceCustomerInfoExample);
        record.setNumSuccess(success);

        OutsourceCustomerAmountDto outsourceCustomerAmountDto = outSourceCustomerInfoMapper.countAmount(oldRecord.getBatchCode(),
                Lists.newArrayList(CustomerStatusEnum.SYNC_COMPLETE.getValue(), CustomerStatusEnum.EDIT_COMPLETE.getValue()));
        record.setAllExceedAmount(outsourceCustomerAmountDto.getAllExceedAmount());
        record.setExceedAmount(outsourceCustomerAmountDto.getExceedAmount());
        this.updateBatchStatus(oldRecord.getBatchCode(), record);

        return "DONE";
    }

    /**
     * 批量删除
     * @param customerBatchDeleteReq 请求体
     * @return 删除
     */
    public Object batchDeleteCustomer(CustomerBatchDeleteReq customerBatchDeleteReq) {

        List<CustomerBatchDeleteReq.Info> infoList = customerBatchDeleteReq.getInfoList();

        try {
            Preconditions.checkState(CollectionUtils.isNotEmpty(infoList), "待删除数据为空");
        } catch (Exception e) {
            throw new CjjClientException(30041, e.getMessage());
        }

        List<String> batchCodeList = Lists.newArrayList();
        List<Long> deleteList = Lists.newArrayList();
        for (CustomerBatchDeleteReq.Info info : infoList) {
            if (info == null || info.getId() == null) {
                continue;
            }

            String batchCode = info.getBatchCode();
            if (StringUtils.isBlank(batchCode)) {
                OutSourceCustomerInfo oldRecord = outSourceCustomerInfoMapper.selectByPrimaryKey(info.getId());
                batchCode = oldRecord.getBatchCode();
            }

            if (!batchCodeList.contains(batchCode)) {
                OutSourceBatchInfo entity = OutSourceBatchInfo.builder()
                        .batchCode(batchCode)
                        .deletedFlag(0)
                        .build();
                Hints hints = new Hints();
                hints.ignoreNullValue(true);
                List<OutSourceBatchInfo> outSourceBatchInfoList = outSourceBatchInfoMapper.findAllByEntityHints(entity, hints);
                OutSourceBatchInfo outSourceBatchInfo = outSourceBatchInfoList.get(0);
                if (BatchStatusEnum.SYNCING.getValue().equals(outSourceBatchInfo.getStatus())) {
                    throw new CjjClientException(30040, "同步中或同步失败批次的客户信息不能删除：" + info.getId());
                }
            }

            deleteList.add(info.getId());
            batchCodeList.add(batchCode);
        }

        if (CollectionUtils.isNotEmpty(deleteList)) {
            List<List<Long>> idGroup = Lists.partition(deleteList, 500);
            OutSourceCustomerInfo record = OutSourceCustomerInfo.builder()
                    .status(CustomerStatusEnum.DELETE.getValue())
                    .updatedBy(ParameterThreadLocal.getName())
                    .build();
            OutSourceCustomerInfoExample example = new OutSourceCustomerInfoExample();
            for (List<Long> idList : idGroup) {
                example.clear();
                example.createCriteria().andDeletedFlagEqualTo(0).andIdIn(idList);
                outSourceCustomerInfoMapper.updateByExampleSelective(record, example);
            }
        }

        if (CollectionUtils.isNotEmpty(batchCodeList)) {
            OutSourceCustomerInfoExample outSourceCustomerInfoExample = new OutSourceCustomerInfoExample();
            for (String batchCode : batchCodeList) {
                // 判断是否还存在同步失败的数据，如果不存在，则将批次置为同步成功
                outSourceCustomerInfoExample.clear();
                outSourceCustomerInfoExample.createCriteria()
                        .andDeletedFlagEqualTo(0)
                        .andStatusEqualTo(CustomerStatusEnum.SYNC_FAILURE.getValue())
                        .andBatchCodeEqualTo(batchCode);
                int failureNum = outSourceCustomerInfoMapper.countByExample(outSourceCustomerInfoExample);
                OutSourceBatchInfo record = new OutSourceBatchInfo();
                if (failureNum == 0) {
                    record.setStatus(BatchStatusEnum.SYNC_COMPLETE.getValue());
                }

                outSourceCustomerInfoExample.clear();
                outSourceCustomerInfoExample.createCriteria()
                        .andDeletedFlagEqualTo(0)
                        .andStatusIn(Lists.newArrayList(CustomerStatusEnum.SYNC_COMPLETE.getValue(), CustomerStatusEnum.EDIT_COMPLETE.getValue()))
                        .andBatchCodeEqualTo(batchCode);
                int success = outSourceCustomerInfoMapper.countByExample(outSourceCustomerInfoExample);
                record.setNumSuccess(success);

                OutsourceCustomerAmountDto outsourceCustomerAmountDto = outSourceCustomerInfoMapper.countAmount(batchCode,
                        Lists.newArrayList(CustomerStatusEnum.SYNC_COMPLETE.getValue(), CustomerStatusEnum.EDIT_COMPLETE.getValue()));
                if(outsourceCustomerAmountDto != null){
                    record.setAllExceedAmount(outsourceCustomerAmountDto.getAllExceedAmount());
                    record.setExceedAmount(outsourceCustomerAmountDto.getExceedAmount());
                    this.updateBatchStatus(batchCode, record);
                }
            }
        }

        return "DONE";
    }

    /**
     * @param id 主键id
     * @return 删除
     */
    public Object deleteCustomer(Long id) {
        // 修改客户状态为已删除
        if (id == null) {
            throw new CjjClientException(30020, "无效id");
        }

        OutSourceCustomerInfo oldRecord = outSourceCustomerInfoMapper.selectByPrimaryKey(id);
        String batchCode = oldRecord.getBatchCode();

        OutSourceBatchInfo entity = OutSourceBatchInfo.builder()
                .batchCode(batchCode)
                .deletedFlag(0)
                .build();
        Hints hints = new Hints();
        hints.ignoreNullValue(true);
        List<OutSourceBatchInfo> outSourceBatchInfoList = outSourceBatchInfoMapper.findAllByEntityHints(entity, hints);
        OutSourceBatchInfo outSourceBatchInfo = outSourceBatchInfoList.get(0);
        if (BatchStatusEnum.SYNCING.getValue().equals(outSourceBatchInfo.getStatus())) {
            throw new CjjClientException(30040, "同步中或同步失败批次的客户信息不能删除");
        }

        OutSourceCustomerInfo info = OutSourceCustomerInfo.builder()
                .id(id)
                .status(CustomerStatusEnum.DELETE.getValue())
                .updatedBy(ParameterThreadLocal.getName())
                .build();
        outSourceCustomerInfoMapper.updateByPrimaryKeySelective(info);

        if (!BatchStatusEnum.SYNC_FAILURE.getValue().equals(outSourceBatchInfo.getStatus())) {
            return "DONE";
        }

        // 判断是否还存在同步失败的数据，如果不存在，则将批次置为同步成功
        OutSourceCustomerInfoExample outSourceCustomerInfoExample = new OutSourceCustomerInfoExample();
        outSourceCustomerInfoExample.createCriteria()
                .andDeletedFlagEqualTo(0)
                .andStatusEqualTo(CustomerStatusEnum.SYNC_FAILURE.getValue())
                .andBatchCodeEqualTo(batchCode);
        int failureNum = outSourceCustomerInfoMapper.countByExample(outSourceCustomerInfoExample);

        OutSourceBatchInfo record = new OutSourceBatchInfo();
        if (failureNum == 0) {
            record.setStatus(BatchStatusEnum.SYNC_COMPLETE.getValue());
        }

        outSourceCustomerInfoExample.clear();
        outSourceCustomerInfoExample.createCriteria()
                .andDeletedFlagEqualTo(0)
                .andStatusIn(Lists.newArrayList(CustomerStatusEnum.SYNC_COMPLETE.getValue(), CustomerStatusEnum.EDIT_COMPLETE.getValue()))
                .andBatchCodeEqualTo(batchCode);
        int success = outSourceCustomerInfoMapper.countByExample(outSourceCustomerInfoExample);
        record.setNumSuccess(success);

        OutsourceCustomerAmountDto outsourceCustomerAmountDto = outSourceCustomerInfoMapper.countAmount(batchCode,
                Lists.newArrayList(CustomerStatusEnum.SYNC_COMPLETE.getValue(), CustomerStatusEnum.EDIT_COMPLETE.getValue()));
        record.setAllExceedAmount(outsourceCustomerAmountDto.getAllExceedAmount());
        record.setExceedAmount(outsourceCustomerAmountDto.getExceedAmount());
        this.updateBatchStatus(batchCode, record);

        return "DONE";
    }


    /**
     * 根据批次号查询批次手别对应的字段
     *
     * @param batchCode 批次号
     */
    private Map<String, String> getDataColsByBatchCode(String batchCode) {

        // 根据批次号获得批次信息
        Condition<OutSourceBatchInfo> condition = new Condition<>(OutSourceBatchInfo.class);
        condition.and().andEqual(OutSourceBatchInfo::getBatchCode, batchCode)
                .andNotEqual(OutSourceBatchInfo::getStatus, BatchStatusEnum.DELETE.getValue())
                .andEqual(OutSourceBatchInfo::getDeletedFlag, 0);
        Hints hints = new Hints();
        hints.ignoreNullValue(true);
        List<OutSourceBatchInfo> outSourceBatchInfoList = outSourceBatchInfoMapper.findAllByConditionHints(condition, hints);
        if (CollectionUtils.isEmpty(outSourceBatchInfoList)) {
            return null;
        }

        TOutSourceBatchExample tOutSourceBatchExample = new TOutSourceBatchExample();
        tOutSourceBatchExample.createCriteria().andBatchCodeEqualTo(batchCode);
        List<TOutSourceBatch> tOutSourceBatchList = tOutSourceBatchMapper.selectByExample(tOutSourceBatchExample);
        if (CollectionUtils.isEmpty(tOutSourceBatchList)) {
            return null;
        }

        // 判断该公司手别信息是否准备好
        OutSourceHandsExample oshExample = new OutSourceHandsExample();
        oshExample.createCriteria()
                .andUnitIdEqualTo(outSourceBatchInfoList.get(0).getUnitId())
                .andHandCountEqualTo(tOutSourceBatchList.get(0).getBatchCount().toString());
        List<OutSourceHands> outSourceHandsList = outSourceHandsMapper.selectByExample(oshExample);
        if (CollectionUtils.isEmpty(outSourceHandsList)) {
            return null;
        }

        //noinspection unchecked
        return JSON.parseObject(outSourceHandsList.get(0).getDataCols(), Map.class);
    }

    /**
     *
     * @author changyong
     * @date 2020/3/4 | 9:37 PM
     *
     * @Description:
     *  同步批次数据到对应公司的sftp文件夹上去
     *
     * @param:
     * @return:
     */
    public void syncBatch2Sftp(String batchCode) {

        // 1、查询该批次状态，看是否可以推送
        Condition<OutSourceBatchInfo> condition = new Condition<>(OutSourceBatchInfo.class);
        condition.and().andEqual(OutSourceBatchInfo::getBatchCode, batchCode)
                .andNotEqual(OutSourceBatchInfo::getStatus, BatchStatusEnum.DELETE.getValue())
                .andEqual(OutSourceBatchInfo::getDeletedFlag, 0);
        Hints hints = new Hints();
        hints.ignoreNullValue(true);
        List<OutSourceBatchInfo> outSourceBatchInfoList = outSourceBatchInfoMapper.findAllByConditionHints(condition, hints);
        if (CollectionUtils.isEmpty(outSourceBatchInfoList)) {
            throw new CjjClientException(30004, String.format("批次%s推送sftp异常，无该批次", batchCode));
        }

        TOutSourceBatchExample tOutSourceBatchExample = new TOutSourceBatchExample();
        tOutSourceBatchExample.createCriteria().andBatchCodeEqualTo(batchCode);
        List<TOutSourceBatch> tOutSourceBatchList = tOutSourceBatchMapper.selectByExample(tOutSourceBatchExample);
        if (CollectionUtils.isEmpty(tOutSourceBatchList)) {
            throw new CjjClientException(30004, String.format("批次%s推送sftp异常，无该批次", batchCode));
        }

        List<String> syncCode = Lists.newArrayList(BatchStatusEnum.SYNC_COMPLETE.getValue(), BatchStatusEnum.OUTSOURCING_FAILURE.getValue());

        OutSourceBatchInfo outSourceBatchInfo = outSourceBatchInfoList.get(0);
        // 该状态下才可以做同步到sftp上,否则抛错
        if (!syncCode.contains(outSourceBatchInfo.getStatus())) {
            throw new CjjClientException(30004, String.format("批次%s推送sftp异常，批次状态异常", batchCode));
        }

        OutSourceCompanyExample outSourceCompanyExample = new OutSourceCompanyExample();
        outSourceCompanyExample.createCriteria().andIsDeletedEqualTo("N").andUnitIdEqualTo(outSourceBatchInfo.getUnitId());
        List<OutSourceCompany> outSourceCompanies = outSourceCompanyMapper.selectByExample(outSourceCompanyExample);
        if (CollectionUtils.isEmpty(outSourceCompanies)) {
            throw new CjjClientException(30004, String.format("批次%s推送sftp异常，未查询到批次对应委外公司信息", batchCode));
        }

        TOutSourceBatch tOutSourceBatch = tOutSourceBatchList.get(0); // amque原批次信息

        // 判断该公司手别信息是否准备好
        OutSourceHandsExample oshExample = new OutSourceHandsExample();
        oshExample.createCriteria().andUnitIdEqualTo(outSourceBatchInfo.getUnitId()).andHandCountEqualTo(tOutSourceBatch.getBatchCount().toString());
        List<OutSourceHands> outSourceHandsList = outSourceHandsMapper.selectByExample(oshExample);
        if (CollectionUtils.isEmpty(outSourceHandsList)) {
            throw new CjjClientException(30004, String.format("批次%s推送sftp异常，该公司对应批次手别信息未配置", batchCode));
        }

        // 存放手别对应信息供查询使用
        OutSourceHands outSourceHands = outSourceHandsList.get(0);

        if (StringUtils.isBlank(outSourceHands.getSftpHost())
                || StringUtils.isBlank(outSourceHands.getSftpAccount())
                || StringUtils.isBlank(outSourceHands.getSftpPwd())
                || StringUtils.isBlank(outSourceHands.getSftpPath())
                || StringUtils.isBlank(outSourceHands.getDataCols())) {
            throw new CjjClientException(30004, String.format("批次%s推送sftp异常，手别配置不完整", batchCode));
        }

        // 更新结果的，该地方执行时间较久，可能需要异步，给批次结果状态
        // =====================处理数据开始=======================
        // 更新批次状态
        OutSourceBatchInfo info = new OutSourceBatchInfo();
        info.setStatus(BatchStatusEnum.OUTSOURCING.getValue());
        this.updateBatchStatus(batchCode, info);

        @SuppressWarnings("unchecked") Map<String, String> colMaps = JSON.parseObject(outSourceHands.getDataCols(), Map.class);
        LinkedHashMap<String, String> outsourceHandCountField = configs.getOutsourceHandCountField();

        LinkedHashMap<String, String> linkedColMap = Maps.newLinkedHashMap();
        for (Map.Entry<String, String> entry : outsourceHandCountField.entrySet()) {
            if (StringUtils.isBlank(colMaps.get(entry.getKey()))) {
                continue;
            }
            linkedColMap.put(entry.getKey(), entry.getValue());
        }

        try {
            List<OutSourceCustomerInfo> outSourceCustomerInfoList;
            Long id = null;

            List<String> amountField = Lists.newArrayList("amount", "allExceedAmount", "exceedAmount", "principal","overDuePrin","interest","overDueLateFee","overDueInt","guaranteeFee");
            StringBuilder sb = new StringBuilder();

            // 空的时候，把cvs文件的head标题加进去
            for (Map.Entry<String, String> entry : linkedColMap.entrySet()) {
                sb.append(entry.getValue());
                sb.append(",");
            }
            sb.deleteCharAt(sb.lastIndexOf(","));
            sb.append("\r\n");

            StringBuilder orderSb = new StringBuilder();
            //把cvs文件的head标题加进去
            LinkedHashMap<String, String> outsourceOrderField = configs.getOutsourceOrderField();
            for (Map.Entry<String, String> entry : outsourceOrderField.entrySet()) {
                orderSb.append(entry.getValue());
                orderSb.append(",");
            }
            orderSb.deleteCharAt(orderSb.lastIndexOf(","));
            orderSb.append("\r\n");

            while (CollectionUtils.isNotEmpty(outSourceCustomerInfoList = this.getCustomerInfoListLimit(batchCode, id))) {

                for (OutSourceCustomerInfo customerInfo : outSourceCustomerInfoList) {
                    for (Map.Entry<String, String> entry : linkedColMap.entrySet()) {
                        String append = "";

                        Field declaredField = OutSourceCustomerInfo.class.getDeclaredField(entry.getKey());
                        Class<?> type = declaredField.getType();
                        if (type == Date.class) {
                            Date objVal = (Date) PropertyUtils.getProperty(customerInfo, entry.getKey());
                            if (objVal != null) {
                                SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                append = format.format(objVal);
                            }
                        } else if (amountField.contains(entry.getKey())
                                && type == Integer.class) {
                            Integer objVal = (Integer) PropertyUtils.getProperty(customerInfo, entry.getKey());
                            if (objVal != null) {
                                append = PriceFormatUtils.getStringFormatValue(objVal, true);
                            }
                        } else {
                            append = BeanUtils.getProperty(customerInfo, entry.getKey());
                        }

                        sb.append(StringUtils.isBlank(append) || "null".equals(append) ? "" : append);
                        sb.append(",");
                    }
                    sb.deleteCharAt(sb.lastIndexOf(","));
                    sb.append("\r\n");
                }
                //对订单进行处理
                handleOrderFileData(orderSb,outSourceCustomerInfoList,outsourceOrderField);

                // 继续取客户数据循环，直到为空取完
                id = outSourceCustomerInfoList.get(outSourceCustomerInfoList.size() - 1).getId();
            }

            //客户订单文件生成上传
            String cvsStr = sb.toString();
            if (StringUtils.isNotBlank(cvsStr)) {
                String fileBaseName = batchCode + "_" + outSourceCompanies.get(0).getUnitName() + "_" + outSourceHands.getHandCount() ;
                String fileName = fileBaseName + ".csv";

                try (InputStream inputStream = new ByteArrayInputStream(cvsStr.getBytes())) {
                    // （批次号前8位或委案日期）日期_外包公司名称_手別
                    String folderName = configs.getOutsourceFolderName();
                    Preconditions.checkState(s3Service.uploadFile(outsourceBucketName, folderName, fileName, inputStream, null), String.format("上传文件到s3失败；文件名 = %s, s3目录 = %s", fileName, folderName));
                } catch (Exception e) {
                    log.warn("上传文件至s3发生异常", e);
                    info.setFailureReason("上传文件至s3发生异常，联系开发解决");
                    throw e;
                }
                SftpServer sftpServer = SftpServer.builder()
                        .host(outSourceHands.getSftpHost())
                        .port(outSourceHands.getSftpPort())
                        .username(outSourceHands.getSftpAccount())
                        .password(outSourceHands.getSftpPwd())
                        .build();
                OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("weiwai");
                List<String> weiwaiEncodeAccounts = outSourceParamConf.getWeiwaiEncodeAccounts();
                String zipFileName = fileBaseName + ".zip";

                // 创建临时文件夹存放中间文件
                File folder = new File(CollectionConstants.TMP_WEIWAI_FOLDER);
                if (!folder.exists()) {
                    try {
                        folder.mkdirs();
                    } catch (Exception e) {
                        throw new CjjServerException(e);
                    }
                }

                String csvFilePath = CollectionConstants.TMP_WEIWAI_FOLDER + "/" + fileName;
                String zipFilePath = CollectionConstants.TMP_WEIWAI_FOLDER + "/" + zipFileName;

                try {
                    if(outSourceParamConf.isWeiwaiEncodeOpening() || weiwaiEncodeAccounts.contains(outSourceHands.getSftpAccount())){
                        FileUtils.writeStringToFile(csvFilePath,cvsStr);
                        String weiwaiEncodeRules = outSourceParamConf.getWeiwaiEncodeRules()+outSourceHands.getSftpAccount();
                        Zip4jUtil.zipFileWithPassword(csvFilePath,zipFilePath,weiwaiEncodeRules);
                        InputStream zipInput = new FileInputStream(zipFilePath);
                        log.info("委外客户文件加密完成:{}",zipFilePath);

                        Preconditions.checkState(sftpService.uploadForIs(sftpServer, zipInput, outSourceHands.getSftpPath(), zipFileName), "上传文件至sftp失败");
                    }else {
                        Preconditions.checkState(sftpService.uploadForByte(sftpServer, cvsStr.getBytes(), outSourceHands.getSftpPath(), fileName), "上传订单文件至sftp失败");
                    }
                }catch (Exception e) {
                    log.warn("上传文件至sftp发生异常", e);
                    String failureReason = e.getMessage();
                    info.setFailureReason(StringUtils.isNotBlank(failureReason) && failureReason.length() > 100 ? "上传文件至sftp发生异常，请联系开发查明具体原因" : failureReason);
                    throw new CjjClientException(500, "上传文件至sftp失败");
                }finally {
                    FileUtils.deleteFile(csvFilePath);
                    FileUtils.deleteFile(zipFilePath);
                }

                info.setStatus(BatchStatusEnum.OUTSOURCED.getValue());
                info.setFailureReason("");
                info.setSendTime(new Date());
            } else {
                info.setStatus(BatchStatusEnum.OUTSOURCING_FAILURE.getValue());
                info.setFailureReason("待上传客户数据为空");
            }
            //订单文件生成上传
            String orderFileStr = orderSb.toString();
            if(StringUtils.isNotBlank(orderFileStr)){
                orderFileUpload(orderFileStr,batchCode, outSourceCompanies,outSourceHands,info);
            }else{
                info.setStatus(BatchStatusEnum.OUTSOURCING_FAILURE.getValue());
                info.setFailureReason("待上传客户数据为空");
            }
            // 5、更新批次表状态out_source_batch_info为推送sftp完成
            // 6、添加批次推送结果记录
            this.updateBatchStatus(batchCode, info);

        } catch (Exception e) {
            log.warn("批次{}委外发生异常", batchCode, e);
            info.setStatus(BatchStatusEnum.OUTSOURCING_FAILURE.getValue());
            this.updateBatchStatus(batchCode, info);
        }
        // =====================处理数据结束=======================
    }

    private void handleOrderFileData(StringBuilder orderCsv,List<OutSourceCustomerInfo> outSourceCustomerInfoList,LinkedHashMap<String, String> outsourceOrderField) throws Exception{
        //遍历用户，查询每个用户名下需要推送的订单
        List<String> amountField = Lists.newArrayList("amount", "allExceedAmount", "exceedAmount", "principal","overDuePrin","interest","overDueLateFee","overDueInt","guaranteeFee");
        List<String> bankField = Lists.newArrayList("loanListBank");
        for (OutSourceCustomerInfo customerInfo : outSourceCustomerInfoList) {
            OutSourceOrderInfoExample outSourceOrderInfoExample = new OutSourceOrderInfoExample();
            outSourceOrderInfoExample.createCriteria().andBatNoEqualTo(customerInfo.getBatchCode()).andCustomerNoEqualTo(customerInfo.getCustomerNo())
                    .andDeletedFlagEqualTo(0);
            List<OutSourceOrderInfo> orderInfoList = outSourceOrderInfoMapper.selectByExample(outSourceOrderInfoExample);
            for (OutSourceOrderInfo outSourceOrderInfo : orderInfoList) {
                for (Map.Entry<String, String> entry : outsourceOrderField.entrySet()) {
                    String append = "";

                    Field declaredField = OutSourceOrderInfo.class.getDeclaredField(entry.getKey());
                    Class<?> type = declaredField.getType();
                    if (type == Date.class) {
                        Date objVal = (Date) PropertyUtils.getProperty(outSourceOrderInfo, entry.getKey());
                        if (objVal != null) {
                            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            append = format.format(objVal);
                        }
                    } else if (amountField.contains(entry.getKey())
                            && type == Integer.class) {
                        Integer objVal = (Integer) PropertyUtils.getProperty(outSourceOrderInfo, entry.getKey());
                        if (objVal != null) {
                            append = PriceFormatUtils.getStringFormatValue(objVal, true);
                        }
                    } else if (bankField.contains(entry.getKey())) {
                        String objVal = (String) PropertyUtils.getProperty(outSourceOrderInfo, entry.getKey());
                        if (StringUtils.isNotBlank(objVal)) {
                            append = BankEnum.valueOf(objVal).getBankName();
                        }
                    }else {
                        append = BeanUtils.getProperty(outSourceOrderInfo, entry.getKey());
                    }

                    orderCsv.append(StringUtils.isBlank(append) || "null".equals(append) ? "" : append);
                    orderCsv.append(",");
                }
                orderCsv.deleteCharAt(orderCsv.lastIndexOf(","));
                orderCsv.append("\r\n");
            }

        }
    }

    private void orderFileUpload(String cvsStr, String batchCode, List<OutSourceCompany> outSourceCompanies,OutSourceHands outSourceHands,OutSourceBatchInfo info) throws Exception{
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmss");
        String fileBaseName = batchCode + "_" + outSourceCompanies.get(0).getUnitName() + "_" + format.format(info.getSendTime()) +"_order" ;
        String fileName = fileBaseName + ".csv";

        try (InputStream inputStream = new ByteArrayInputStream(cvsStr.getBytes())) {
            // （批次号前8位或委案日期）日期_外包公司名称_手別
            String folderName = configs.getOutsourceFolderName();
            Preconditions.checkState(s3Service.uploadFile(outsourceBucketName, folderName, fileName, inputStream, null), String.format("上传订单文件到s3失败；文件名 = %s, s3目录 = %s", fileName, folderName));
        } catch (Exception e) {
            log.warn("上传订单文件至s3发生异常", e);
            info.setFailureReason("上传订单文件至s3发生异常，联系开发解决");
            throw e;
        }
        SftpServer sftpServer = SftpServer.builder()
                .host(outSourceHands.getSftpHost())
                .port(outSourceHands.getSftpPort())
                .username(outSourceHands.getSftpAccount())
                .password(outSourceHands.getSftpPwd())
                .build();
        String zipFileName = fileBaseName + ".zip";
        String csvFilePath = CollectionConstants.TMP_WEIWAI_FOLDER + "/" + fileName;
        String zipFilePath = CollectionConstants.TMP_WEIWAI_FOLDER + "/" + zipFileName;
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("weiwai");
        List<String> weiwaiEncodeAccounts = outSourceParamConf.getWeiwaiEncodeAccounts();

        try {
            if(outSourceParamConf.isWeiwaiEncodeOpening() || weiwaiEncodeAccounts.contains(outSourceHands.getSftpAccount())){
                FileUtils.writeStringToFile(csvFilePath,cvsStr);
                String weiwaiEncodeRules = outSourceParamConf.getWeiwaiEncodeRules()+outSourceHands.getSftpAccount();
                Zip4jUtil.zipFileWithPassword(csvFilePath,zipFilePath,weiwaiEncodeRules);
                InputStream zipInput = new FileInputStream(zipFilePath);
                log.info("委外客户订单文件加密完成:{}",zipFilePath);

                Preconditions.checkState(sftpService.uploadForIs(sftpServer, zipInput, outSourceHands.getSftpPath(), zipFileName), "上传订单文件至sftp失败");
            }else {
                Preconditions.checkState(sftpService.uploadForByte(sftpServer, cvsStr.getBytes(), outSourceHands.getSftpPath(), fileName), "上传订单文件至sftp失败");
            }
        } catch (Exception e) {
            log.warn("上传订单文件至sftp发生异常", e);
            String failureReason = e.getMessage();
            info.setFailureReason(StringUtils.isNotBlank(failureReason) && failureReason.length() > 100 ? "上传订单文件至sftp发生异常，请联系开发查明具体原因" : failureReason);
            throw new CjjClientException(500, "上传订单文件至sftp失败");
        }finally {
            FileUtils.deleteFile(csvFilePath);
            FileUtils.deleteFile(zipFilePath);
        }
    }

    /**
     * 根据批次号查询批次手别对应的字段
     *
     * @param batchCode 批次号
     */
    public void repostBatch2Sftp(String batchCode) {
        Condition<OutSourceBatchInfo> condition = new Condition<>(OutSourceBatchInfo.class);
        condition.and().andEqual(OutSourceBatchInfo::getBatchCode, batchCode)
                .andNotEqual(OutSourceBatchInfo::getStatus, BatchStatusEnum.DELETE.getValue())
                .andEqual(OutSourceBatchInfo::getDeletedFlag, 0);
        Hints hints = new Hints();
        hints.ignoreNullValue(true);
        List<OutSourceBatchInfo> outSourceBatchInfoList = outSourceBatchInfoMapper.findAllByConditionHints(condition, hints);
        if (CollectionUtils.isEmpty(outSourceBatchInfoList)) {
            throw new CjjClientException(30004, String.format("批次%s补推sftp异常，无该批次", batchCode));
        }

        OutSourceBatchInfo outSourceBatchInfo = outSourceBatchInfoList.get(0);
        // 该状态下才可以补推文件,否则抛错
        List<String> syncCode = Lists.newArrayList(BatchStatusEnum.OUTSOURCED.getValue(), BatchStatusEnum.REPOST_COMPLETE.getValue());
        if (!syncCode.contains(outSourceBatchInfo.getStatus())) {
            throw new CjjClientException(30004, String.format("批次%s补推sftp异常，仅委外完成及补推成功状态可补传文件", batchCode));
        }

        OutSourceCompanyExample outSourceCompanyExample = new OutSourceCompanyExample();
        outSourceCompanyExample.createCriteria().andIsDeletedEqualTo("N").andUnitIdEqualTo(outSourceBatchInfo.getUnitId());
        List<OutSourceCompany> outSourceCompanies = outSourceCompanyMapper.selectByExample(outSourceCompanyExample);
        if (CollectionUtils.isEmpty(outSourceCompanies)) {
            throw new CjjClientException(30004, String.format("批次%s补推sftp异常，未查询到批次对应委外公司信息", batchCode));
        }

        // 判断该公司手别信息是否准备好
        OutSourceHandsExample oshExample = new OutSourceHandsExample();
        oshExample.createCriteria().andUnitIdEqualTo(outSourceBatchInfo.getUnitId()).andHandCountEqualTo(outSourceBatchInfo.getBatchCount().toString());
        List<OutSourceHands> outSourceHandsList = outSourceHandsMapper.selectByExample(oshExample);
        if (CollectionUtils.isEmpty(outSourceHandsList)) {
            throw new CjjClientException(30004, String.format("批次%s补推sftp异常，该公司对应批次手别信息未配置", batchCode));
        }

        final OutSourceHands outSourceHands = outSourceHandsList.get(0);

        SftpServer sftpServer = SftpServer.builder()
                .host(outSourceHands.getSftpHost())
                .port(outSourceHands.getSftpPort())
                .username(outSourceHands.getSftpAccount())
                .password(outSourceHands.getSftpPwd())
                .build();
        String folderName = configs.getOutsourceFolderName();
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("weiwai");
        String weiwaiEncodeRules = outSourceParamConf.getWeiwaiEncodeRules()+outSourceHands.getSftpAccount();
        List<String> weiwaiEncodeAccounts = outSourceParamConf.getWeiwaiEncodeAccounts();

        OutSourceBatchInfo info = new OutSourceBatchInfo();

        String custBaseName = batchCode + "_" + outSourceCompanies.get(0).getUnitName() + "_" + outSourceHands.getHandCount() ;
        String custFileName = custBaseName + ".csv";
        String custZipFileName = custBaseName + ".zip";
        String custFilePath = CollectionConstants.TMP_WEIWAI_FOLDER + "/" + custFileName;
        String custZipFilePath = CollectionConstants.TMP_WEIWAI_FOLDER + "/" + custZipFileName;

        // 创建临时文件夹存放中间文件
        File folder = new File(CollectionConstants.TMP_WEIWAI_FOLDER);
        if (!folder.exists()) {
            try {
                folder.mkdirs();
            } catch (Exception e) {
                throw new CjjServerException(e);
            }
        }

        try (InputStream inputStream = s3Service.downloadFile(outsourceBucketName, folderName, custFileName)) {
            Preconditions.checkState(inputStream != null, "未查询到oss中留存sftp文件");
            if(outSourceParamConf.isWeiwaiEncodeOpening() || weiwaiEncodeAccounts.contains(outSourceHands.getSftpAccount())){
                FileUtils.copyFile(inputStream,custFilePath);
                Zip4jUtil.zipFileWithPassword(custFilePath,custZipFilePath,weiwaiEncodeRules);
                InputStream zipInput = new FileInputStream(custZipFilePath);
                log.info("委外补推客户文件加密完成:{}",custZipFilePath);
                Preconditions.checkState(sftpService.uploadForIs(sftpServer, zipInput, outSourceHands.getSftpPath(), custZipFileName), "补推文件至sftp失败");
            }else {
                Preconditions.checkState(sftpService.uploadForIs(sftpServer, inputStream, outSourceHands.getSftpPath(), custFileName), "补推文件至sftp失败");
            }
            info.setStatus(BatchStatusEnum.REPOST_COMPLETE.getValue());
            info.setFailureReason("");
            info.setLastRepostTime(new Date());
        } catch (Exception e) {
            String failureReason = e.getMessage();
            info.setFailureReason(StringUtils.isNotBlank(failureReason) && failureReason.length() > 100 ? "补推文件失败，请联系开发查明具体原因" : failureReason);
            info.setStatus(BatchStatusEnum.REPOST_FAILURE.getValue());
        }finally {
            FileUtils.deleteFile(custFilePath);
            FileUtils.deleteFile(custZipFilePath);
        }

        //补推订单文件
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmss");
        String orderBaseName = batchCode + "_" + outSourceCompanies.get(0).getUnitName() + "_" + format.format(outSourceBatchInfo.getSendTime()) +"_order";
        String orderFileName = orderBaseName + ".csv";
        String orderZipFileName = orderBaseName + ".zip";
        String orderFilePath = CollectionConstants.TMP_WEIWAI_FOLDER + "/" + orderFileName;
        String orderZipFilePath = CollectionConstants.TMP_WEIWAI_FOLDER + "/" + orderZipFileName;

        try (InputStream inputStream = s3Service.downloadFile(outsourceBucketName, folderName, orderFileName)) {
            Preconditions.checkState(inputStream != null, "未查询到oss中留存sftp订单文件");
            if(outSourceParamConf.isWeiwaiEncodeOpening() || weiwaiEncodeAccounts.contains(outSourceHands.getSftpAccount())){
                FileUtils.copyFile(inputStream,orderFilePath);
                Zip4jUtil.zipFileWithPassword(orderFilePath,orderZipFilePath,weiwaiEncodeRules);
                InputStream zipInput = new FileInputStream(orderZipFilePath);
                log.info("委外补推客户订单文件加密完成:{}",orderZipFilePath);
                Preconditions.checkState(sftpService.uploadForIs(sftpServer, zipInput, outSourceHands.getSftpPath(), orderZipFileName), "补推订单文件至sftp失败");
            }else {
                Preconditions.checkState(sftpService.uploadForIs(sftpServer, inputStream, outSourceHands.getSftpPath(), orderFileName), "补推订单文件至sftp失败");
            }
        } catch (Exception e) {
            String failureReason = e.getMessage();
            info.setFailureReason(StringUtils.isNotBlank(failureReason) && failureReason.length() > 100 ? "补推订单文件失败，请联系开发查明具体原因" : failureReason);
            info.setStatus(BatchStatusEnum.REPOST_FAILURE.getValue());
        }finally {
            FileUtils.deleteFile(orderFilePath);
            FileUtils.deleteFile(orderZipFilePath);
        }
        this.updateBatchStatus(batchCode, info);
    }

    /**
     * sftp:分批查询委外客户信息
     * @param batchCode
     * @param id
     * @return
     */
    private List<OutSourceCustomerInfo> getCustomerInfoListLimit(String batchCode, Long id) {

        OutSourceCustomerInfoExample exampleCusSel = new OutSourceCustomerInfoExample();
        exampleCusSel.createCriteria()
                .andBatchCodeEqualTo(batchCode)
                .andStatusIn(Lists.newArrayList(CustomerStatusEnum.SYNC_COMPLETE.getValue(), CustomerStatusEnum.EDIT_COMPLETE.getValue()))
                .andDeletedFlagEqualTo(0);
        if (id != null) {
            exampleCusSel.getOredCriteria().get(0).andIdGreaterThan(id);
        }
        exampleCusSel.setOrderByClause("id ASC LIMIT 100");
        return outSourceCustomerInfoMapper.selectByExample(exampleCusSel);
    }

    /**
     *
     * @author changyong
     * @date 2020/3/4 | 9:38 PM
     *
     * @Description:
     *  同步文件到sftp之后，发送邮件给对方
     *
     * @param:
     * @return:
     */
    public void sendEmail2OSCom (String batchCode, String theme) {
        if (StringUtils.isBlank(batchCode)) {
            throw new CjjClientException(3000, "指定批次号不能为空");
        }

        OutSourceBatchInfo entity = OutSourceBatchInfo.builder()
                .batchCode(batchCode)
                .deletedFlag(0)
                .build();
        Hints hints = new Hints();
        hints.ignoreNullValue(true);
        List<OutSourceBatchInfo> outSourceBatchInfoList = outSourceBatchInfoMapper.findAllByEntityHints(entity, hints);
        if (CollectionUtils.isEmpty(outSourceBatchInfoList)) {
            throw new CjjClientException(3001, "指定批次不存在");
        }

        ArrayList<String> statusList = Lists.newArrayList(BatchStatusEnum.OUTSOURCED.getValue(), BatchStatusEnum.REPOST_COMPLETE.getValue());
        if (!statusList.contains(outSourceBatchInfoList.get(0).getStatus())) {
            throw new CjjClientException(3001, "委外完成或补推完成的批次才能发送邮件");
        }

        TOutSourceBatchExample tOutSourceBatchExample = new TOutSourceBatchExample();
        tOutSourceBatchExample.createCriteria().andBatchCodeEqualTo(batchCode);
        List<TOutSourceBatch> tOutSourceBatchList = tOutSourceBatchMapper.selectByExample(tOutSourceBatchExample);
        if (CollectionUtils.isEmpty(tOutSourceBatchList)) {
            throw new CjjClientException(3001, "指定批次不存在");
        }

        TOutSourceBatch tOutSourceBatch = tOutSourceBatchList.get(0); // 批次信息
        LocalDate endDate = LocalDate.fromDateFields(new Date(tOutSourceBatch.getEndDate().getTime() - (24 * 60 * 60 * 1000)));

        // 查询委外公司信息
        OutSourceCompanyExample outSourceCompanyExample = new OutSourceCompanyExample();
        outSourceCompanyExample.createCriteria().andUnitIdEqualTo(tOutSourceBatch.getUnitId()).andIsDeletedEqualTo("N");
        List<OutSourceCompany> outSourceCompanyList = outSourceCompanyMapper.selectByExample(outSourceCompanyExample);
        if (CollectionUtils.isEmpty(outSourceCompanyList)) {
            throw new CjjClientException(3002, "当前委外批次对应委外公司不存在");
        }
        OutSourceCompany outSourceCompany = outSourceCompanyList.get(0);
        List<String> adminEmailList = configs.getOutsourceAdminEmailList();

        OutSourceHandsExample outSourceHandsExample = new OutSourceHandsExample();
        outSourceHandsExample.createCriteria().andUnitIdEqualTo(tOutSourceBatch.getUnitId()).andHandCountEqualTo(tOutSourceBatch.getBatchCount().toString());
        List<OutSourceHands> outSourceHandsList = outSourceHandsMapper.selectByExample(outSourceHandsExample);
        if (CollectionUtils.isEmpty(outSourceHandsList)) {
            throw new CjjClientException(3003, "当前委外批次对应委外公司手别配置未设置");
        }
        OutSourceHands hands = outSourceHandsList.get(0);

        String allEmail = Joiner.on(",").skipNulls().join(adminEmailList);
        if (StringUtils.isNotBlank(outSourceCompany.getEmail())) {
            allEmail += "," + outSourceCompany.getEmail().replaceAll("\\n", ",");
        }

        Map<String, Object> messageMap = Maps.newHashMap();
        messageMap.put("trigger", RabbitMqConstants.EXCHANGE_OUTSOURCE_EMAIL_TOPIC); // trigger
        messageMap.put("theme", theme); // 邮件主题填充
        messageMap.put("unitName", outSourceCompany.getUnitName()); // 委外公司名称
        messageMap.put("email", allEmail); // 邮箱地址
        messageMap.put("now", LocalDate.now().toString("yyyy年MM月dd日")); // 时间
        messageMap.put("uid", "0000-0000-0000-0000"); // 默认uid

        messageMap.put("endDate", endDate.toString("yyyy年MM月dd日")); // 委外结束日期
        messageMap.put("user", hands.getSftpAccount()); // 用户名
        messageMap.put("password", hands.getSftpPwd()); // 密码

        outsourceProducer.sendEmailMsg(messageMap);
    }

    /**
     * 获取委外公司列表
     */
    public Object getCompanyList(
            String unitName,
            Integer pageSize,
            Integer pageNum
    ) {
        OutSourceCompanyExample example = new OutSourceCompanyExample();
        if (StringUtils.isNotBlank(unitName)) {
            example.createCriteria().andIsDeletedEqualTo("N").andUnitNameLike("%" + unitName + "%");
        } else {
            example.createCriteria().andIsDeletedEqualTo("N");
        }
        example.setOrderByClause("CONVERT (unit_name USING gbk) COLLATE gbk_chinese_ci"); // 按中文拼音排序

        PageHelper.startPage(pageNum, pageSize);
        List<OutSourceCompany> outSourceCompanies = outSourceCompanyMapper.selectByExample(example);

        List<OutsourceCompanyResp> resps = outSourceCompanies.stream()
                .map(item -> OutsourceCompanyResp.builder()
                        .id(item.getId())
                        .email(item.getEmail())
                        .orgCode(item.getOrgCode())
                        .orgName(item.getOrgName())
                        .unitCode(item.getUnitCode())
                        .unitName(item.getUnitName())
                        .createdDate(item.getCreatedDate())
                        .lastModifiedDate(item.getLastModifiedDate())
                        .build()).collect(Collectors.toList());
        return new PageWrapper<>(((Page<OutSourceCompany>) outSourceCompanies).getTotal(), resps);
    }

    /**
     * 修改委外公司信息
     */
    public int updateCompanyById(OutsourceCompanyReq req) {
        OutSourceCompany company = new OutSourceCompany();
        company.setId(req.getId());
        company.setEmail(req.getEmail());

        return outSourceCompanyMapper.updateByPrimaryKeySelective(company);
    }

    /**
     * 从 amque 同步委外公司列表
     * 前提1：amque.t_collection_unit 表每一条记录均有 creation_date 和 last_modify_date
     * 前提2：amque.t_collection_unit 表通过 is_deleted 字段作软删除
     */
    public Object syncCompanyList() {
        // 取得 amque.t_collection_unit 表中最近创建和修改的时间点
        Date tLastCreatedDate = tCollectionUnitMapper.selectLastCreatedRecord();
        Date tLastUpdatedDate = tCollectionUnitMapper.selectLastUpdatedRecord();
        // 取得 out_source_company 表中最近创建和修改的时间点
        Date lastCreatedDate = outSourceCompanyMapper.selectLastCreatedRecord();
        Date lastUpdatedDate = outSourceCompanyMapper.selectLastUpdatedRecord();

        // 无数据可同步
        if (tLastCreatedDate == null) {
            throw new CjjClientException(500, "【同步失败】暂无数据可同步");
        }

        // 同步"超前"
        if ((lastCreatedDate != null && lastCreatedDate.after(tLastCreatedDate)) || (lastUpdatedDate != null && lastUpdatedDate.after(tLastUpdatedDate))) {
            throw new CjjClientException(500, "【同步失败】请联系开发人员处理");
        }

        int insertCount = 0; // 新增数据计数
        int updateCount = 0; // 修改旧有数据计数

        // 已同步至最新状态
        if (tLastCreatedDate.equals(lastCreatedDate) && tLastUpdatedDate.equals(lastUpdatedDate)) {
            return new CommonResult(true, 200, String.format("【同步成功】新增 %d 条记录，修改 %d 条旧有记录", insertCount, updateCount));
        }

        // 由于 amque.t_collection_unit 目前只有 20+ 数据，增长也不会很大，故直接采取同步方法
        // （1）更新老数据
        if (lastCreatedDate != null) {
            List<TCollectionUnit> oldUpdatedRecords = tCollectionUnitMapper.selectOldUpdatedRecords(lastUpdatedDate, lastCreatedDate);
            if (CollectionUtils.isNotEmpty(oldUpdatedRecords)) {
                for (TCollectionUnit item : oldUpdatedRecords) {
                    OutSourceCompany target = this.getCompanyObject(item);
                    updateCount += outSourceCompanyMapper.updateByUnitIdSelective(target);
                }
            }
        }

        // （2）插入新数据
        List<TCollectionUnit> newCreatedRecords = tCollectionUnitMapper.selectNewCreatedRecords(lastCreatedDate);
        if (CollectionUtils.isNotEmpty(newCreatedRecords)) {
            for (TCollectionUnit item : newCreatedRecords) {
                OutSourceCompany target = this.getCompanyObject(item);
                insertCount += outSourceCompanyMapper.insertSelective(target);
            }
        }

        return new CommonResult(true, 200, String.format("【同步成功】新增 %d 条记录，修改 %d 条旧有记录", insertCount, updateCount));
    }

    private OutSourceCompany getCompanyObject(TCollectionUnit source) {
        OutSourceCompany target = new OutSourceCompany();
        target.setAiOutsource(source.getAiOutsource());
        target.setCollectionSetId(source.getCollectionSetId());
        target.setCreatedBy(source.getCreator());
        target.setCreatedDate(source.getCreationDate());
        target.setIsArbitrate(source.getIsArbitrate());
        target.setIsDeleted(source.getIsDeleted());
        target.setIsForOutsource(source.getIsForOutsource());
        target.setLastModifiedDate(source.getLastModifyDate());
        target.setOpenNodeType(source.getOpenNodeType());
        target.setOrgCode(source.getOrgCode());
        target.setOrgName(source.getOrgFullName());
        target.setParentUnitId(source.getParentUnitId());
        target.setCollectionSetId(source.getCollectionSetId());
        target.setUnitCategory(source.getUnitCategory());
        target.setUnitCode(source.getUnitCode());
        target.setUnitId(source.getId());
        target.setUnitName(source.getUnitName());
        target.setUpdatedBy(source.getLastUpdater());

        return target;
    }


    /**
     *调用名单平台,根据uid获取用户订单状态
     *
     *
     */
    private ArrayList<String> getOrderStatusList(String switchOrderStatus,String lawConfigCode,String configCode ,String uid){
        ArrayList<String> orderStatusList = new ArrayList<>();
        // 查询名单平台法诉及待出让信息
        ListContentPageVo listContentPageVo = FeignClientDelegator.doDelegate(
                () -> listhubFeignclient.getContentList(1, 1000, configCode, null, uid, null),
                "查询名单平台待出让信息",
                "collection:getContentList:connectTimeout",
                "collection:getContentList:readTimeout"
        );
        for (ListContentBo listContentBo : listContentPageVo.getContentList()) {
            //判断level满足
            if ("1".equals(listContentBo.getLevel())) {
                orderStatusList.add(listContentBo.getContent());
            }
        }
        ListContentPageVo listLawContentPageVo = FeignClientDelegator.doDelegate(
                () -> listhubFeignclient.getContentList(1, 1000, lawConfigCode, null, uid, null),
                "查询名单平台待出让信息",
                "collection:getContentList:connectTimeout",
                "collection:getContentList:readTimeout"
        );
        for (ListContentBo listContentBo : listLawContentPageVo.getContentList()) {
            //判断level满足
            if ("1".equals(listContentBo.getLevel())) {
                orderStatusList.add(listContentBo.getContent());
            }
        }
        return orderStatusList;
    }

    private Integer getLoanLeftAmt(BnpTypeEnum bnpType,LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(term -> getBnpLeftAmt(bnpType,term))
                .sum();
    }

    private Integer getBnpLeftAmt(BnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItemFeignV2::getUnpaidAmt)
                .orElse(0);
    }

    private  LoanBnpNewItemFeignV2 getBnp(String bnpType, LoanTermNewItemFeignV2 term) {
        if (term == null || CollectionUtils.isEmpty(term.getBnpList())) {
            return null;
        }
        return term.getBnpList().stream()
                .filter(bnp -> bnp.getBnpType().equals(bnpType))
                .findFirst()
                .orElse(null);

    }

    public String queryCustSpecialFlag(String uid) {
        Condition<CollectionFZxUidList202006> condition = new Condition<>(CollectionFZxUidList202006.class);
        condition.and().andEqual(CollectionFZxUidList202006::getUid, uid);
        long count = collectionFZxUidList202006Mapper.countByCondition(condition);
        if (count > 0) {
            return "Y";
        } else {
            return "N";
        }
    }

    public String queryCustComplainPoint(String uid) {
        Condition<ComplainPoint> condition = new Condition<>(ComplainPoint.class);
        condition.and().andEqual(ComplainPoint::getUid, uid);
        ComplainPoint complainPoint = complainPointMapper.findOne(condition);
        if (complainPoint != null) {
            return complainPoint.getCmpPot();
        }
        return "";
    }


    public Map<String,Object> queryOutCaseInfo(String uid){
        return amqueMapper.getAmqOutCaseInfo(uid);
    }

}
