package cn.caijiajia.collection.service.pipeline.repayment_reminder.outsource;

import static cn.caijiajia.collection.common.constant.BaiRongConstants.KEY_BAI_RONG_LOGIN;
import static cn.caijiajia.collection.common.constant.BaiRongConstants.KEY_BAI_RONG_LOGIN_TOKEN_ID_TIME_OUT;

import cn.caijiajia.collection.amque.domain.TCollectionCase;
import cn.caijiajia.collection.amque.domain.TCollectionTask;
import cn.caijiajia.collection.amque.domain.TCustomer;
import cn.caijiajia.collection.amque.domain.TCustomerInfoExt;
import cn.caijiajia.collection.amque.domain.TCustomerInfoExtExample;
import cn.caijiajia.collection.amque.domain.TCustomerPhoneInfo;
import cn.caijiajia.collection.amque.domain.TCustomerPhoneInfoExample;
import cn.caijiajia.collection.amque.mapper.TCollectionCaseMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerInfoExtMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerPhoneInfoMapper;
import cn.caijiajia.collection.bo.CustomerExceedInfo;
import cn.caijiajia.collection.bo.reminder.ReminderTaskBatchBo;
import cn.caijiajia.collection.common.constant.BaiRongDataHandlerCommonEnum;
import cn.caijiajia.collection.common.constant.BaiRongDataHandlerReturnCodeEnum;
import cn.caijiajia.collection.common.constant.BaiRongLoginReturnCodeEnum;
import cn.caijiajia.collection.common.constant.Col2OutsourceTaskStatusEnum;
import cn.caijiajia.collection.common.constant.CollectionTaskBatchStatusEnum;
import cn.caijiajia.collection.common.constant.DistributedLockConstant;
import cn.caijiajia.collection.common.req.bairong.BaiRongCaseReq;
import cn.caijiajia.collection.common.req.bairong.BaiRongQueryReq;
import cn.caijiajia.collection.common.resp.bairong.BaiRongCaseQueryResp;
import cn.caijiajia.collection.common.resp.bairong.BaiRongCaseResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.OutSourceParamConf;
import cn.caijiajia.collection.configuration.ReminderTaskConf;
import cn.caijiajia.collection.constant.outsourcing.SourceCodeEnum;
import cn.caijiajia.collection.delegator.BaiRongDelegator;
import cn.caijiajia.collection.delegator.LoanDelegator;
import cn.caijiajia.collection.domain.ReminderTaskBatch;
import cn.caijiajia.collection.domain.ReminderTaskBatchExample;
import cn.caijiajia.collection.collectionengine.domain.CollectionCaseInfo;
import cn.caijiajia.collection.mapper.ReminderTaskBatchMapper;
import cn.caijiajia.collection.service.OrderInfoService;
import cn.caijiajia.collection.service.batch.TCollectionTaskService;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.DesensitizedUtils;
import cn.caijiajia.collection.util.MD5Utils;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * BaiRongReminderHandler
 *
 * @Description : 百融AI催收提醒类处理类
 * @Author : XianFu Zhao
 * @Date : 2021/6/28 4:40 下午
 * @Version : 1.0.0
 */
@Slf4j
@Component
public class BaiRongReminderT0Handler extends AbstractReminderHandle {

    @Autowired
    private Configs configs;
    @Autowired
    private TCollectionTaskService tCollectionTaskService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private TCustomerMapper tCustomerMapper;
    @Autowired
    private ReminderTaskBatchMapper reminderTaskBatchMapper;
    @Autowired
    private TCustomerInfoExtMapper tCustomerInfoExtMapper;
    @Autowired
    private TCustomerPhoneInfoMapper tCustomerPhoneInfoMapper;
    @Autowired
    private OrderInfoService orderInfoService;
    @Autowired
    private LoanDelegator loanFeignDelegator;
    @Autowired
    private TCollectionCaseMapper tCollectionCaseMapper;
    @Autowired
    private BaiRongDelegator baiRongDelegator;
    @Resource(name = "collectionRedisClient")
    private RedisClient redisClient;

    public static final String DEVELOPER_MSG = "百融 - ";
    public static final String UPLOAD_DEVELOPER_REMARK = "百融ai推送";

    /**
     * 根据queueId,task_opt_status,enterDate为当日,获取批次推送的订单数量
     *
     * @param reminderTaskBatchBo {@link ReminderTaskBatchBo}
     * @param outSourceConf {@link ReminderTaskConf.OutSourceConf}
     * @return {@link Integer}
     */
    @Override
    public int countReminderTask(ReminderTaskBatchBo reminderTaskBatchBo,
            ReminderTaskConf.OutSourceConf outSourceConf) {
        return tCollectionTaskService.countC2OTask(outSourceConf.getQueueId());
    }

    /**
     * 生成批次号,outSourceId_日期(yyyyMMdd)
     *
     * @param reminderTaskBatchBo {@link ReminderTaskBatchBo}
     * @return {@link String}
     */
    @Override
    public String getBatchNo(ReminderTaskBatchBo reminderTaskBatchBo) {
        return reminderTaskBatchBo.getOutSourceId() + "_" + new DateTime(new Date()).toString(DateUtils.YMD);
    }

    /**
     * 保存colOutsourceTask信息
     *
     * @param tCollectionTask {@link TCollectionTask}
     * @param reminderTaskBatchBo {@link ReminderTaskBatchBo}
     */
    @Override
    public void saveTaskForCollection(TCollectionTask tCollectionTask, ReminderTaskBatchBo reminderTaskBatchBo) {

        //redis锁
        String key = DistributedLockConstant.REM_SAVE_TASK_LOCK + tCollectionTask.getCaseId();

        try {
            //开启锁,防止重复入库
            this.distributedLock.lock(key);
            //查询客户信息并且构造reminderTaskBatch
            ReminderTaskBatch reminderTaskBatch = this.buildReminderTaskInfo(tCollectionTask);

            //查询数据库是否存已经存储了该数据
            //collection.reminderTaskBatch中的t_collection_task_id为amque.t_collection_task中的id
            // 需要按客户催收,把订单按照cus_no合并了,这里需要去重
            ReminderTaskBatchExample example = new ReminderTaskBatchExample();
            example.createCriteria()
                    .andCusNoEqualTo(reminderTaskBatch.getCusNo())
                    .andBatchNoEqualTo(reminderTaskBatchBo.getBatchNo());
            List<ReminderTaskBatch> reminderTaskBatchList = this.reminderTaskBatchMapper.selectByExample(example);

            //不存在则入库
            if (CollectionUtils.isEmpty(reminderTaskBatchList)) {
                reminderTaskBatch.setBatchNo(reminderTaskBatchBo.getBatchNo());
                reminderTaskBatch.setOutsourceId(reminderTaskBatchBo.getOutSourceId());
                reminderTaskBatch.setStrategyCode(reminderTaskBatchBo.getStrategyCode());
                this.reminderTaskBatchMapper.insertSelective(reminderTaskBatch);
            }
        } catch (Exception e) {
            log.error("外包[百融]推送-saveTaskForCollection异常,tCollectionTask: {}", JSON.toJSONString(tCollectionTask), e);
        } finally {
            //释放锁
            this.distributedLock.unlock(key);
        }
    }

    @Override
    public void saveAresTaskForCollection(CollectionCaseInfo data, ReminderTaskBatchBo param) {

    }

    /**
     * 查询客户信息并且构建ReminderTaskBatch
     *
     * @param tCollectionTask {@link TCollectionTask}
     * @return {@link ReminderTaskBatch}
     */
    private ReminderTaskBatch buildReminderTaskInfo(TCollectionTask tCollectionTask) {

        //提醒类外包催收任务
        ReminderTaskBatch reminderTaskBatch = new ReminderTaskBatch();
        try {
            //查询客户相关的信息(通过custId)
            TCustomer tCustomer = this.tCustomerMapper.selectByPrimaryKey(tCollectionTask.getCustId());

            TCollectionCase tCollectionCase =
                    this.tCollectionCaseMapper.selectByPrimaryKey(tCollectionTask.getCaseId());
            Preconditions.checkArgument(tCollectionCase != null,
                    "tCollectionCase信息为空,caseId: +" + tCollectionTask.getCaseId());
            reminderTaskBatch.setOrderNo(tCollectionCase.getCaseCode());
            reminderTaskBatch.settCollectionTaskId(tCollectionTask.getId());
            reminderTaskBatch.setCaseId(tCollectionTask.getCaseId());
            reminderTaskBatch.setCustId(tCollectionTask.getCustId());
            reminderTaskBatch.setCusNo(tCustomer.getCustomerCode());

            //身份证号
            //身份证保证同一个custId是一个,所以查询原来是否分派,分派即使用以前的,没有就新生成的随机身份证号
            ReminderTaskBatchExample example = new ReminderTaskBatchExample();
            example.createCriteria().andCustIdEqualTo(tCollectionTask.getCustId()).andCertCodeIsNotNull();
            List<ReminderTaskBatch> collectionTaskBatches = this.reminderTaskBatchMapper.selectByExample(example);
            if (CollectionUtils.isNotEmpty(collectionTaskBatches)) {
                reminderTaskBatch.setCertCode(collectionTaskBatches.get(0).getCertCode());
            }
            if (CollectionUtils.isEmpty(collectionTaskBatches) && StringUtils.isNotBlank(tCustomer.getCertCode())) {
                reminderTaskBatch.setCertCode(DesensitizedUtils.desensitization(tCustomer.getCertCode()));
            }

            TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
            tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomer.getId());
            List<TCustomerInfoExt> tCustomerInfoExts = this.tCustomerInfoExtMapper.selectByExample(
                    tCustomerInfoExtExample);
            Preconditions.checkArgument(CollectionUtils.isNotEmpty(tCustomerInfoExts),
                    "tCustomerInfoExts信息为空,reminderTaskBatch: " + JSON.toJSONString(reminderTaskBatch));
            CustomerExceedInfo customerExceedInfo = this.orderInfoService.getPushCustT0Info(tCustomerInfoExts.get(0)
                    .getUid());
            //未上传停催
            if (BigDecimal.ZERO.compareTo(customerExceedInfo.getLeftAmount()) == 0) {
                reminderTaskBatch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                reminderTaskBatch.setEndDate(new Date());
            } else {
                reminderTaskBatch.setStatus(Col2OutsourceTaskStatusEnum.INIT.name());
            }
            reminderTaskBatch.setRepAmt(customerExceedInfo.getLeftAmount());
            //需要提醒还款金额
            reminderTaskBatch.setOverdueAmount(customerExceedInfo.getLeftAmount());
        } catch (Exception e) {
            log.error("外包[百融]AI提醒-查询客户信息并且构建ReminderTaskBatch异常,tCollectionTask: {}",
                    JSON.toJSONString(tCollectionTask),
                    e);
            reminderTaskBatch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_EXCEPTION.name());
            reminderTaskBatch.setEndDate(new Date());
        }
        return reminderTaskBatch;
    }

    /**
     * 上传数据
     *
     * @param reminderTaskBatchList {@link List<ReminderTaskBatch>}
     * @param reminderTaskBatchBo {@link ReminderTaskBatchBo}
     */
    @Override
    public void uploadData(List<ReminderTaskBatch> reminderTaskBatchList, ReminderTaskBatchBo reminderTaskBatchBo) {
        ReminderTaskConf.OutSourceConf outSourceConf = configs.getReminderTaskConf().getOutSourceConfMap().get(reminderTaskBatchBo.getOutSourceId());
        OutSourceParamConf outSourceParamConf = this.configs.getOutSourceParamConfMap()
                .get(SourceCodeEnum.BAI_RONG.getFullName());

        List<BaiRongCaseReq.Info> infoList = Lists.newArrayList();
        // 异常订单
        List<ReminderTaskBatch> errorIds = Lists.newArrayList();
        // 推送期间还款了，就停止推送
        List<ReminderTaskBatch> paymentIds = Lists.newArrayList();
        List<ReminderTaskBatch> successIds = Lists.newArrayList();
        for (ReminderTaskBatch reminderTaskBatch : reminderTaskBatchList) {
            try {
                //获取客户相关的信息
                TCustomer tCustomer = this.tCustomerMapper.selectByPrimaryKey(reminderTaskBatch.getCustId());
                //获取手机号
                String mobileNum = this.getMobileNum(reminderTaskBatch);
                //客户额外信息
                TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
                tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomer.getId());
                List<TCustomerInfoExt> tCustomerInfoExts = this.tCustomerInfoExtMapper.selectByExample(
                        tCustomerInfoExtExample);
                Preconditions.checkArgument(CollectionUtils.isNotEmpty(tCustomerInfoExts),
                        "tCustomerInfoExts信息为空,reminderTaskBatch: " + JSON.toJSONString(reminderTaskBatch));
                //获取当天需要还款客户信息
                CustomerExceedInfo customerExceedInfo = this.orderInfoService.getPushCustT0Info(tCustomerInfoExts.get(0)
                        .getUid());
                //未上传停催
                if (BigDecimal.ZERO.compareTo(customerExceedInfo.getLeftAmount()) == 0) {
                    //过滤
                    paymentIds.add(reminderTaskBatch);
                    continue;
                } else {
                    BaiRongCaseReq.Info info = BaiRongCaseReq.Info.builder()
                            //案件编号: 数禾客户号（cusNo）+ 当日上传时间戳
                            .caseNumber(tCustomer.getCustomerCode() + DateUtils.convert2Str(new Date(), DateUtils.YMD))
                            //客户姓名
                            .customerName(tCustomer.getName())
                            //身份证号
                            .idCard(reminderTaskBatch.getCertCode())
                            //手机号
                            .phone(mobileNum)
                            //逾期应还总额
                            .debtAmount(customerExceedInfo.getLeftAmount())
                            //逾期开始日期
                            .overdueDate(DateUtils.convert2Str(customerExceedInfo.getMinRepaymentDate(), DateUtils.YMD2))
                            .gender(tCustomer.getGender() == 527 ? "先生" : "女士")
                            .repaymentdays(String.valueOf(DateUtils.daysBt(new Date(), customerExceedInfo.getMinRepaymentDate())))
                            .build();
                    infoList.add(info);
                    successIds.add(reminderTaskBatch);
                }
            } catch (Exception e) {
                errorIds.add(reminderTaskBatch);
                log.warn("组装上传百融案件异常：{}", JSONObject.toJSONString(reminderTaskBatch), e);
            }
        }

        if (!CollectionUtils.isEmpty(infoList)) {
            try {
                BaiRongCaseReq.JsonData jsonData = BaiRongCaseReq.JsonData.builder()
                        .info(infoList)
                        .method(BaiRongDataHandlerCommonEnum.CASE_ADD.getMethod())
                        //专案名称
                        .specialCaseName(outSourceConf.getBaiRongSpecialCaseName())
                        //案源机构ID
                        .sourceCompanyId(outSourceConf.getBaiRongSourceCompanyId())
                        //策略编号
                        .strategyNumber(outSourceConf.getBaiRongStrategyNumber())
                        //1自动执行，2手动触发，默认1
                        .isAutoRunStrategy(1)
                        .build();
                BaiRongCaseResp baiRongCaseResp = this.dataHandlerCommonAndRetry(outSourceParamConf, jsonData);
                int no = 0;
                if (baiRongCaseResp != null && BaiRongDataHandlerReturnCodeEnum.SUCCESS.getCode().equals(baiRongCaseResp.getCode()) &&
                        baiRongCaseResp.getData().getString("uploadTaskNumber") != null) {
                    BaiRongQueryReq.Info info = new BaiRongQueryReq.Info();
                    info.setUploadTaskNumber(baiRongCaseResp.getData().getString("uploadTaskNumber"));
                    BaiRongQueryReq.Param queryJsonData = BaiRongQueryReq.Param.builder()
                            .info(info)
                            .method(BaiRongDataHandlerCommonEnum.UPLOAD_RESULT.getMethod())
                            .build();
                    BaiRongCaseQueryResp baiRongCaseQueryResp = this.dataQueryAndRetry(outSourceParamConf, queryJsonData);
                    log.info("调用查询上传接口响应{}", JSONObject.toJSONString(baiRongCaseQueryResp));
                    while ("RUNING".equals(baiRongCaseQueryResp.getData().getString("result"))
                            || "UPLOAD".equals(baiRongCaseQueryResp.getData().getString("result"))) {
                        //查询
                        Thread.sleep(2000);
                        baiRongCaseQueryResp = this.dataQueryAndRetry(outSourceParamConf, queryJsonData);
                        if (no++ > 300) {
                            log.warn(UPLOAD_DEVELOPER_REMARK + " - 批次号：{} - 查询上传入催数据超时：{}", reminderTaskBatchBo.getBatchNo(), JSONObject.toJSONString(baiRongCaseQueryResp));
                            throw new CjjServerException(100013, UPLOAD_DEVELOPER_REMARK + " - 批次号：" + reminderTaskBatchBo.getBatchNo() + " - 查询上传入催数据超时：" + JSONObject.toJSONString(baiRongCaseQueryResp));
                        }
//                        if("FAIL".equals(baiRongCaseQueryResp.getData().getResult())){
//                            //增加异常案件，移除成功案件，TODO
//                            String errorMessage = baiRongCaseQueryResp.getData().getErrorMessage();
//                            List<JSONObject> jsonObjects = JSONArray.parseArray(errorMessage, JSONObject.class);
//                            List<String> collect = jsonObjects.stream().map(a -> a.getString("案件编号").substring(0, a.getString("案件编号").length() - 13)).collect(Collectors.toList());
//                            log.info("查询上传百融案件存在失败案例，{}",JSONObject.toJSONString(collect));
//                        }else if("ERROR".equals(baiRongCaseQueryResp.getData().getResult())){//系统异常，清空成功列表
//                            log.warn("查询上传百融案件状态异常,百融返回任务流水号{}",baiRongCaseResp.getData().getUploadTaskNumber());
//                            successIds.clear();
//                        }
                    }
                    if ("FAIL".equals(baiRongCaseQueryResp.getData().getString("result")) ||
                            "ERROR".equals(baiRongCaseQueryResp.getData().getString("result"))) {
                        //查询上传结果返回te失败状态，更新记录状态
                        errorIds.addAll(successIds);
                        successIds.clear();
                        log.warn("上传百融案件失败,查询百融返回失败,返回状态是{}，批次号是{}", baiRongCaseQueryResp.getData().getString("result"), reminderTaskBatchBo.getBatchNo());
                    }
                } else {
                    errorIds.addAll(successIds);
                    successIds.clear();
                    log.warn("上传百融案件接口失败,百融未返回案件编号");
                }
            } catch (Exception e) {

                log.warn("上传百融案件异常", e);
                throw new CjjClientException(1, DEVELOPER_MSG + "上传百融案件异常");
            }
        }

        try {
            for (ReminderTaskBatch a : reminderTaskBatchList) {
                //更新批次状态
                ReminderTaskBatch temp = new ReminderTaskBatch();
                temp.setId(a.getId());

                if (errorIds.stream().filter(error -> error.getCusNo().equals(a.getCusNo())).collect(Collectors.toList()).size() > 0 ) {
                    temp.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                    temp.setEndDate(new Date());
                }
                if(paymentIds.stream().filter(error -> error.getCusNo().equals(a.getCusNo())).collect(Collectors.toList()).size() > 0) {
                    temp.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                    temp.setEndDate(new Date());
                }
                if (successIds.stream().filter(error -> error.getCusNo().equals(a.getCusNo())).collect(Collectors.toList()).size() > 0){
                    temp.setStatus(CollectionTaskBatchStatusEnum.UPLOADED.name());
                    temp.setUploadAt(new Date());
                }
                log.info("百融异常案件为{},结清案件为{},成功案件为{}",JSONObject.toJSONString(errorIds),JSONObject.toJSONString(paymentIds),JSONObject.toJSONString(successIds));
                reminderTaskBatchMapper.updateByPrimaryKeySelective(temp);
            }
        } catch (Exception e) {
            log.warn("更新上传百融案件失败" ,e);
            throw new CjjClientException(1, DEVELOPER_MSG + "更新案件数据异常");
        }
    }

    @Override
    public void uploadAresData(List<ReminderTaskBatch> data, ReminderTaskBatchBo taskBatchBo) {

    }

    /**
     * 更新催收数据到百融外包商
     *
     * @param reminderTaskBatchList {@link List<ReminderTaskBatch>}
     * @param reminderTaskBatchBo {@link ReminderTaskBatchBo}
     */
    @Override
    public void updateOutsourceData(List<ReminderTaskBatch> reminderTaskBatchList,
            ReminderTaskBatchBo reminderTaskBatchBo) {

        if (CollectionUtils.isEmpty(reminderTaskBatchList)) {
            return;
        }

        OutSourceParamConf outSourceParamConf = this.configs.getOutSourceParamConfMap()
                .get(SourceCodeEnum.BAI_RONG.getFullName());
        ReminderTaskConf.OutSourceConf outSourceConf = this.configs.getReminderTaskConf()
                .getOutSourceConfMap()
                .get(reminderTaskBatchBo.getOutSourceId());
        Integer overdueHour = outSourceConf.getOverdueHour();

        //初始化更新及其结案的数据集合
        List<BaiRongCaseReq.Info> updateInfoList = Lists.newArrayList();
        List<BaiRongCaseReq.Info> caseEndInfoList = Lists.newArrayList();
        List<BaiRongCaseReq.Info> caseOverdueEndInfoList = Lists.newArrayList();
        List<BaiRongCaseReq.Info> errorIds = Lists.newArrayList();
        try {
            for (ReminderTaskBatch reminderTaskBatch : reminderTaskBatchList) {
                //获取手机号
                String mobileNum = this.getMobileNum(reminderTaskBatch);
                TCustomer tCustomer = this.tCustomerMapper.selectByPrimaryKey(reminderTaskBatch.getCustId());
                TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
                tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomer.getId());
                List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);
                Preconditions.checkArgument(CollectionUtils.isNotEmpty(tCustomerInfoExts), "客户扩展信息为空");
                CustomerExceedInfo customerExceedInfo = orderInfoService.getPushCustT0Info(tCustomerInfoExts.get(0).getUid());
                //收款停催
                if (BigDecimal.ZERO.compareTo(customerExceedInfo.getLeftAmount()) == 0) {
                    reminderTaskBatch.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE.toString());
                    reminderTaskBatch.setEndDate(new Date());
                    reminderTaskBatch.setRepAmt(BigDecimal.ZERO);

                    BaiRongCaseReq.Info info = BaiRongCaseReq.Info.builder()
                            //案件编号: 数禾客户号（cusNo）+ 当日上传时间戳
                            .caseNumber(tCustomer.getCustomerCode() + DateUtils.convert2Str(new Date(), DateUtils.YMD)).build();
                    caseEndInfoList.add(info);
                    //更新
                } else {
                    BaiRongCaseReq.Info info = BaiRongCaseReq.Info.builder()
                            //案件编号: 数禾客户号（cusNo）+ 当日上传时间戳
                            .caseNumber(tCustomer.getCustomerCode() + DateUtils.convert2Str(new Date(), DateUtils.YMD))
                            //手机号
                            .phone(mobileNum)
                            //逾期应还总额
                            .debtAmount(customerExceedInfo.getLeftAmount()).build();
                    updateInfoList.add(info);
                }
            }
                if (CollectionUtils.isNotEmpty(updateInfoList)) {
                    BaiRongCaseReq.JsonData jsonData = BaiRongCaseReq.JsonData.builder()
                            .info(updateInfoList)
                            .method(BaiRongDataHandlerCommonEnum.CASE_UPDATE.getMethod())
                            //模版编号
                            .modelNumber(outSourceParamConf.getBaiRongModelNumber())
                            //1自动执行，2手动触发，默认1
                            .isAutoRunStrategy(1)
                            .build();
                    this.dataHandlerCommonAndRetry(outSourceParamConf, jsonData);
                    //更新无需增加查询步骤
                    for (BaiRongCaseReq.Info info:updateInfoList) {
                        List<ReminderTaskBatch> collect = reminderTaskBatchList.stream().filter(a -> info.getCaseNumber().substring(0, info.getCaseNumber().length() - 8).equals(a.getCusNo())).collect(Collectors.toList());
                        ReminderTaskBatch reminderTask = collect.get(0);
                        reminderTask.setStatus(CollectionTaskBatchStatusEnum.UPDATE_CASE.name());
                        reminderTask.setRepAmt(info.getDebtAmount());
                        reminderTask.setEndDate(new Date());
                        reminderTask.setCreatedAt(null);
                        reminderTask.setUpdatedAt(null);
                        this.reminderTaskBatchMapper.updateByPrimaryKeySelective(reminderTask);
                    }
                }
            if (CollectionUtils.isNotEmpty(caseEndInfoList)) {
                BaiRongCaseReq.JsonData jsonData = BaiRongCaseReq.JsonData.builder()
                        .info(caseEndInfoList)
                        .method(BaiRongDataHandlerCommonEnum.CASE_END.getMethod())
                        //专案名称
                        .specialCaseName(outSourceConf.getBaiRongSpecialCaseName())
                        //案源机构ID
                        .sourceCompanyId(outSourceConf.getBaiRongSourceCompanyId())
                        //策略编号
                        .strategyNumber(outSourceConf.getBaiRongStrategyNumber())
                        //1自动执行，2手动触发，默认1
                        .isAutoRunStrategy(1)
                        .build();
                BaiRongCaseResp baiRongCaseResp = this.dataHandlerCommonAndRetry(outSourceParamConf, jsonData);
                //根据返回的流水号查询结案结果
                int no = 0;
                if (baiRongCaseResp != null && BaiRongDataHandlerReturnCodeEnum.SUCCESS.getCode().equals(baiRongCaseResp.getCode()) &&
                        baiRongCaseResp.getData().getString("uploadTaskNumber") != null) {
                    BaiRongQueryReq.Info info = new BaiRongQueryReq.Info();
                    info.setUploadTaskNumber(baiRongCaseResp.getData().getString("uploadTaskNumber"));
                    BaiRongQueryReq.Param queryJsonData = BaiRongQueryReq.Param.builder()
                            .info(info)
                            .method(BaiRongDataHandlerCommonEnum.UPLOAD_RESULT.getMethod())
                            .build();
                    BaiRongCaseQueryResp baiRongCaseQueryResp = this.dataQueryAndRetry(outSourceParamConf, queryJsonData);
                    while ("UPLOAD".equals(baiRongCaseQueryResp.getData().getString("result"))) {
                        //查询,逻辑具体看数据返回内容修改，TODO
                        Thread.sleep(2000);
                        baiRongCaseQueryResp = this.dataQueryAndRetry(outSourceParamConf, queryJsonData);
                        if (no++ > 600) {
                            log.warn(UPLOAD_DEVELOPER_REMARK + " - 批次号：{} - 查询结案结果超时：{}", reminderTaskBatchBo.getBatchNo(), JSONObject.toJSONString(baiRongCaseQueryResp));
                            throw new CjjServerException(100013, UPLOAD_DEVELOPER_REMARK + " - 批次号：" + reminderTaskBatchBo.getBatchNo() + " - 查询上传入催数据超时：" + JSONObject.toJSONString(baiRongCaseQueryResp));
                        }
                    }
                    if ("FAIL".equals(baiRongCaseQueryResp.getData().getString("result")) ||
                            "ERROR".equals(baiRongCaseQueryResp.getData().getString("result"))) {
                        //查询上传结果返回te失败状态，更新记录状态
                        errorIds.addAll(caseEndInfoList);
                        caseEndInfoList.clear();
                        log.warn("百融结清停催案件失败,查询百融返回失败,返回状态是{}，批次号是{}", baiRongCaseQueryResp.getData().getString("result"), reminderTaskBatchBo.getBatchNo());
                    }

                }
                for (BaiRongCaseReq.Info info : caseEndInfoList) {
                    List<ReminderTaskBatch> reminderTaskBatches = reminderTaskBatchList.stream().filter(a -> info.getCaseNumber().substring(0, info.getCaseNumber().length() - 8).equals(a.getCusNo())).collect(Collectors.toList());
                    ReminderTaskBatch reminderTask = reminderTaskBatches.get(0);
                    reminderTask.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE.name());
                    reminderTask.setRepAmt(info.getDebtAmount());
                    reminderTask.setEndDate(new Date());
                    reminderTask.setCreatedAt(null);
                    reminderTask.setUpdatedAt(null);
                    this.reminderTaskBatchMapper.updateByPrimaryKeySelective(reminderTask);
                }
            }

                if (CollectionUtils.isNotEmpty(caseOverdueEndInfoList)) {
                    BaiRongCaseReq.JsonData jsonData = BaiRongCaseReq.JsonData.builder()
                            .info(caseOverdueEndInfoList)
                            .method(BaiRongDataHandlerCommonEnum.CASE_END.getMethod())
                            //专案名称
                            .specialCaseName(outSourceConf.getBaiRongSpecialCaseName())
                            //案源机构ID
                            .sourceCompanyId(outSourceConf.getBaiRongSourceCompanyId())
                            //策略编号
                            .strategyNumber(outSourceConf.getBaiRongStrategyNumber())
                            //1自动执行，2手动触发，默认1
                            .isAutoRunStrategy(1)
                            .build();
                    BaiRongCaseResp baiRongCaseResp = this.dataHandlerCommonAndRetry(outSourceParamConf, jsonData);
                    //根据返回的流水号查询结案结果
                    int no = 0;
                    if (baiRongCaseResp != null && BaiRongDataHandlerReturnCodeEnum.SUCCESS.getCode().equals(baiRongCaseResp.getCode()) &&
                            baiRongCaseResp.getData().getString("uploadTaskNumber") != null) {
                        BaiRongQueryReq.Info info = new BaiRongQueryReq.Info();
                        info.setUploadTaskNumber(baiRongCaseResp.getData().getString("uploadTaskNumber"));
                        BaiRongQueryReq.Param queryJsonData = BaiRongQueryReq.Param.builder()
                                .info(info)
                                .method(BaiRongDataHandlerCommonEnum.UPLOAD_RESULT.getMethod())
                                .build();
                        BaiRongCaseQueryResp baiRongCaseQueryResp = this.dataQueryAndRetry(outSourceParamConf, queryJsonData);
                        while ("UPLOAD".equals(baiRongCaseQueryResp.getData().getString("result"))) {
                            //查询,逻辑具体看数据返回内容修改，TODO
                            Thread.sleep(2000);
                            baiRongCaseQueryResp = this.dataQueryAndRetry(outSourceParamConf, queryJsonData);
                            if (no++ > 600) {
                                log.warn(UPLOAD_DEVELOPER_REMARK + " - 批次号：{} - 查询结案结果超时：{}", reminderTaskBatchBo.getBatchNo(), JSONObject.toJSONString(baiRongCaseQueryResp));
                                throw new CjjServerException(100013, UPLOAD_DEVELOPER_REMARK + " - 批次号：" + reminderTaskBatchBo.getBatchNo() + " - 查询上传入催数据超时：" + JSONObject.toJSONString(baiRongCaseQueryResp));
                            }
                        }
                        if ("FAIL".equals(baiRongCaseQueryResp.getData().getString("result")) ||
                                "ERROR".equals(baiRongCaseQueryResp.getData().getString("result"))) {
                            //查询上传结果返回te失败状态，更新记录状态
                            errorIds.addAll(caseOverdueEndInfoList);
                            caseOverdueEndInfoList.clear();
                            log.warn("百融到期停催案件失败,查询百融返回失败,返回状态是{}，批次号是{}", baiRongCaseQueryResp.getData().getString("result"), reminderTaskBatchBo.getBatchNo());
                        }

                    }
                    for (BaiRongCaseReq.Info info : caseOverdueEndInfoList) {
                        List<ReminderTaskBatch> reminderTaskBatches = reminderTaskBatchList.stream().filter(a -> info.getCaseNumber().substring(0, info.getCaseNumber().length() - 8).equals(a.getCusNo())).collect(Collectors.toList());
                        ReminderTaskBatch reminderTask = reminderTaskBatches.get(0);
                        reminderTask.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_OVERDUE.name());
                        reminderTask.setRepAmt(info.getDebtAmount());
                        reminderTask.setEndDate(new Date());
                        reminderTask.setCreatedAt(null);
                        reminderTask.setUpdatedAt(null);
                        this.reminderTaskBatchMapper.updateByPrimaryKeySelective(reminderTask);
                    }
                }
                for (BaiRongCaseReq.Info info : errorIds) {
                    List<ReminderTaskBatch> reminderTaskBatches = reminderTaskBatchList.stream().filter(a -> info.getCaseNumber().substring(0, info.getCaseNumber().length() - 8).equals(a.getCusNo())).collect(Collectors.toList());
                    ReminderTaskBatch reminderTask = reminderTaskBatches.get(0);
                    reminderTask.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                    reminderTask.setRepAmt(info.getDebtAmount());
                    reminderTask.setEndDate(new Date());
                    reminderTask.setCreatedAt(null);
                    reminderTask.setUpdatedAt(null);
                    this.reminderTaskBatchMapper.updateByPrimaryKeySelective(reminderTask);
                }

            } catch (Exception e){
                log.error(UPLOAD_DEVELOPER_REMARK + " - 批次号：{} - 更新案件状态异常：{}", reminderTaskBatchBo.getBatchNo(), e);
                throw new CjjServerException(100013, UPLOAD_DEVELOPER_REMARK + " - 批次号：" + reminderTaskBatchBo.getBatchNo() + " - 更新案件异常");

            }
    }

    /**
     * dataHandlerCommonAndRetry,数据处理并重试通用方法
     *
     * @param outSourceParamConf {@link OutSourceParamConf}
     * @param jsonData {@link BaiRongCaseReq.JsonData}
     */
    private BaiRongCaseResp dataHandlerCommonAndRetry(OutSourceParamConf outSourceParamConf,
                                                      BaiRongCaseReq.JsonData jsonData) {

        //调用通用数据处理接口
        BaiRongCaseResp baiRongCaseResp = this.dataHandlerCommon(outSourceParamConf, jsonData);
        //重试一次调用通用数据处理接口
        return this.retryDataHandlerCommon(outSourceParamConf, jsonData, baiRongCaseResp);
    }

    /**
     * retryDataHandlerCommon,重试一次,构建百荣案件新增,案件更新,案件结案请求体及其调用
     *
     * @param outSourceParamConf {@link OutSourceParamConf}
     * @param jsonData {@link BaiRongCaseReq.JsonData}
     * @param baiRongCaseResp {@link BaiRongCaseResp}
     * @return {@link BaiRongCaseResp}
     */
    private BaiRongCaseResp retryDataHandlerCommon(OutSourceParamConf outSourceParamConf,
            BaiRongCaseReq.JsonData jsonData, BaiRongCaseResp baiRongCaseResp) {

        if (BaiRongLoginReturnCodeEnum.ERROR5.getCode().equals(baiRongCaseResp.getCode())) {
            String newTokenId = this.getTokenId(false);
            BaiRongCaseReq baiRongCaseReqAgain = BaiRongCaseReq.builder()
                    .apiCode(outSourceParamConf.getApiBairongCode())
                    .tokenid(newTokenId)
                    .jsonData(JSON.toJSONString(jsonData))
                    .checkCode(this.generateCheckCode(jsonData, outSourceParamConf.getApiBairongCode(), newTokenId))
                    .build();
            BaiRongCaseResp rongCaseResp = this.baiRongDelegator.dataHandlerCommon(baiRongCaseReqAgain);
            if (!BaiRongDataHandlerReturnCodeEnum.SUCCESS.getCode().equals(rongCaseResp.getCode())) {
                log.error("重试一次调用百融接口出现异常,请检查,Req: {},Resp: {}",
                        JSON.toJSONString(baiRongCaseReqAgain),
                        JSON.toJSONString(rongCaseResp));
                throw new CjjServerException(500,
                        "重试一次调用百融接口出现异常,请检查,Req: " + JSON.toJSONString(baiRongCaseReqAgain) + ",Resp: "
                                + JSON.toJSONString(rongCaseResp));
            } else {
                return rongCaseResp;
            }
        } else {
            return baiRongCaseResp;
        }
    }

    /**
     * dataHandlerCommon,构建百融案件新增,案件更新,案件结案请求体及其调用
     *
     * @param outSourceParamConf {@link OutSourceParamConf}
     * @param jsonData {@link BaiRongCaseReq.JsonData}
     * @return {@link BaiRongCaseResp}
     */
    private BaiRongCaseResp dataHandlerCommon(OutSourceParamConf outSourceParamConf, BaiRongCaseReq.JsonData jsonData) {

        String tokenId = this.getTokenId(true);
        BaiRongCaseReq baiRongCaseReq = BaiRongCaseReq.builder()
                .apiCode(outSourceParamConf.getApiBairongCode())
                .tokenid(tokenId)
                .jsonData(JSON.toJSONString(jsonData))
                .checkCode(this.generateCheckCode(jsonData, outSourceParamConf.getApiBairongCode(), tokenId))
                .build();

        return this.baiRongDelegator.dataHandlerCommon(baiRongCaseReq);
    }

    /**
     * getMobileNum,获取客户手机号
     *
     * @param reminderTaskBatch {@link ReminderTaskBatch}
     * @return mobile {@link String}
     */
    private String getMobileNum(ReminderTaskBatch reminderTaskBatch) {

        //客户电话信息 is_cell_phone="Y"and is_default="Y" and is_available="Y"and is_deleted='N'
        TCustomerPhoneInfoExample example = new TCustomerPhoneInfoExample();
        example.createCriteria()
                .andCustIdEqualTo(reminderTaskBatch.getCustId())
                .andIsCellPhoneEqualTo("Y")
                .andIsDefaultEqualTo("Y")
                .andIsAvailableEqualTo("Y")
                .andIsDeletedEqualTo("N");
        //先去amque去查询相关的客户手机信息
        List<TCustomerPhoneInfo> tCustomerPhoneInfoList = this.tCustomerPhoneInfoMapper.selectByExample(example);
        String mobile;
        if (CollectionUtils.isNotEmpty(tCustomerPhoneInfoList)) {
            mobile = tCustomerPhoneInfoList.get(0).getPhoneNumber();
            //否则去核心去查询相关的客户手机信息
        } else {
            CustomerResp customerResp = this.loanFeignDelegator.getByCustomerNo(reminderTaskBatch.getCusNo());
            mobile = customerResp.getMobile();
        }
        return mobile;
    }

    /**
     * getTokenId,针对于第一次获取tokenid,存储到redis / 1h之内直接从redis中获取tokenid / 当携带tokenid报错的时候重新取tokenid,存储到redis
     *
     * @return {@link String} tokenId
     */
    private String getTokenId(boolean flag) {

        String tokenId = StringUtils.EMPTY;
        if (flag) {
            tokenId = this.redisClient.getRedisOps().opsForValue().get(KEY_BAI_RONG_LOGIN);
        }
        if (StringUtils.isBlank(tokenId) || !flag) {
            String loginTokenId = this.baiRongDelegator.login();
            this.redisClient.getRedisOps()
                    .opsForValue()
                    .set(KEY_BAI_RONG_LOGIN, loginTokenId, KEY_BAI_RONG_LOGIN_TOKEN_ID_TIME_OUT, TimeUnit.HOURS);
            tokenId = loginTokenId;
        }
        return tokenId;
    }

    /**
     * 校验码,MD5(jsonData+MD5(apiCode+tokenid))注：MD5为32位小写
     *
     * @return {@link String} 校验码
     */
    private String generateCheckCode(BaiRongCaseReq.JsonData jsonData, String apiCode, String tokenId) {

        String md5 = MD5Utils.MD5(apiCode + tokenId);
        return MD5Utils.MD5(JSON.toJSONString(jsonData) + md5);
    }

    private String generateQueryCheckCode(BaiRongQueryReq.Param jsonData, String apiCode, String tokenId) {

        String md5 = MD5Utils.MD5(apiCode + tokenId);
        String result = MD5Utils.MD5(JSON.toJSONString(jsonData) + md5);
        return result;
    }

    private BaiRongCaseQueryResp dataQueryAndRetry(OutSourceParamConf outSourceParamConf,
                                                   BaiRongQueryReq.Param jsonData) {

        //调用通用数据处理接口
        BaiRongCaseQueryResp baiRongCaseQueryResp = this.dataQueryCommon(outSourceParamConf, jsonData);
        //重试一次调用通用数据处理接口
        return this.retryDataQueryCommon(outSourceParamConf, jsonData, baiRongCaseQueryResp);
    }

    private BaiRongCaseQueryResp retryDataQueryCommon(OutSourceParamConf outSourceParamConf,
                                                      BaiRongQueryReq.Param jsonData, BaiRongCaseQueryResp baiRongCaseQueryRespRaw) {

        if (BaiRongLoginReturnCodeEnum.ERROR5.getCode().equals(baiRongCaseQueryRespRaw.getCode())) {
            String newTokenId = this.getTokenId(false);
            BaiRongQueryReq baiRongQueryReq = BaiRongQueryReq.builder()
                    .apiCode(outSourceParamConf.getApiBairongCode())
                    .tokenid(newTokenId)
                    .jsonData(JSON.toJSONString(jsonData))
                    .checkCode(this.generateQueryCheckCode(jsonData, outSourceParamConf.getApiBairongCode(), newTokenId))
                    .build();
            BaiRongCaseQueryResp baiRongCaseQueryResp = this.baiRongDelegator.queryUploadResult(baiRongQueryReq);
            if (!BaiRongDataHandlerReturnCodeEnum.SUCCESS.getCode().equals(baiRongCaseQueryResp.getCode())) {
                log.error("重试一次调用百融接口出现异常,请检查,Req: {},Resp: {}",
                        JSON.toJSONString(baiRongQueryReq),
                        JSON.toJSONString(baiRongCaseQueryResp));
                throw new CjjServerException(500,
                        "重试一次调用百融接口出现异常,请检查,Req: " + JSON.toJSONString(baiRongQueryReq) + ",Resp: "
                                + JSON.toJSONString(baiRongCaseQueryResp));
            } else {
                return baiRongCaseQueryResp;
            }
        } else {
            return baiRongCaseQueryRespRaw;
        }
    }

    private BaiRongCaseQueryResp dataQueryCommon(OutSourceParamConf outSourceParamConf, BaiRongQueryReq.Param jsonData) {

        String tokenId = this.getTokenId(true);
        BaiRongQueryReq baiRongQueryReq = BaiRongQueryReq.builder()
                .apiCode(outSourceParamConf.getApiBairongCode())
                .tokenid(tokenId)
                .jsonData(JSON.toJSONString(jsonData))
                .checkCode(this.generateQueryCheckCode(jsonData, outSourceParamConf.getApiBairongCode(), tokenId))
                .build();

        return this.baiRongDelegator.queryUploadResult(baiRongQueryReq);
    }
}
