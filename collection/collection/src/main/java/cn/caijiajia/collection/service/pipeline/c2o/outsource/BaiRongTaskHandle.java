package cn.caijiajia.collection.service.pipeline.c2o.outsource;

import cn.caijiajia.collection.amque.domain.*;
import cn.caijiajia.collection.amque.mapper.TCollectionCaseMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerInfoExtMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerPhoneInfoMapper;
import cn.caijiajia.collection.bo.CustomerExceedInfo;
import cn.caijiajia.collection.bo.c2o.C2OTaskBatchBo;
import cn.caijiajia.collection.collectionengine.domain.CollectionCaseInfo;
import cn.caijiajia.collection.collectionengine.domain.CollectionCaseInfoExample;
import cn.caijiajia.collection.collectionengine.mapper.CollectionCaseInfoMapper;
import cn.caijiajia.collection.common.constant.*;
import cn.caijiajia.collection.common.req.bairong.BaiRongCaseReq;
import cn.caijiajia.collection.common.req.bairong.BaiRongQueryReq;
import cn.caijiajia.collection.common.resp.bairong.BaiRongCaseQueryResp;
import cn.caijiajia.collection.common.resp.bairong.BaiRongCaseResp;
import cn.caijiajia.collection.configuration.C2OParamConf;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.OutSourceParamConf;
import cn.caijiajia.collection.constant.outsourcing.SourceCodeEnum;
import cn.caijiajia.collection.delegator.BaiRongDelegator;
import cn.caijiajia.collection.delegator.FeignClientDelegator;
import cn.caijiajia.collection.delegator.LoanDelegator;
import cn.caijiajia.collection.domain.ColOutsourceTask;
import cn.caijiajia.collection.domain.ColOutsourceTaskExample;
import cn.caijiajia.collection.mapper.ColOutsourceTaskMapper;
import cn.caijiajia.collection.service.OrderInfoService;
import cn.caijiajia.collection.service.PersonService;
import cn.caijiajia.collection.service.batch.TCollectionTaskService;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.DesensitizedUtils;
import cn.caijiajia.collection.util.MD5Utils;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.caijiajia.collection.common.constant.BaiRongConstants.KEY_BAI_RONG_LOGIN;
import static cn.caijiajia.collection.common.constant.BaiRongConstants.KEY_BAI_RONG_LOGIN_TOKEN_ID_TIME_OUT;

/**
 * @author gufeng
 * @date 2021/6/23 | 7:33 PM
 * @Description: 百融AI催收类处理类
 */
@Slf4j
@Component
public class BaiRongTaskHandle extends AbstractOutSourceHandle {

    @Autowired
    private Configs configs;
    @Autowired
    private TCollectionTaskService tCollectionTaskService;
    @Autowired
    private ColOutsourceTaskMapper colOutsourceTaskMapper;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private TCustomerMapper tCustomerMapper;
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
    @Autowired
    private TCustomerInfoExtMapper tCustomerInfoExtMapper;
    @Autowired
    private CollectionCaseInfoMapper collectionCaseInfoMapper;
    @Autowired
    private PersonService personService;


    public static final String DEVELOPER_MSG = "百融 - ";
    public static final String UPLOAD_DEVELOPER_REMARK = "百融ai推送";
    private static final String DateIndex ="20210103";

    /**
     * 根据queueId,task_opt_status,enterDate为当日,获取批次推送的订单数量
     *
     * @param taskBo {@link C2OTaskBatchBo}
     * @param outSourceConf {@link C2OParamConf.OutSourceConf}
     * @return {@link Integer}
     */
    @Override
    public int countC2OTask(C2OTaskBatchBo taskBo, C2OParamConf.OutSourceConf outSourceConf) {
        return this.tCollectionTaskService.countC2OTaskOnOrder(outSourceConf.getQueueId());
    }

    /**
     * 生成批次号,outSourceId_日期(yyyyMMdd)
     *
     * @param taskBatchBo {@link C2OTaskBatchBo}
     * @return {@link String}
     */
    @Override
    public String getBatchNo(C2OTaskBatchBo taskBatchBo) {
        return taskBatchBo.getOutSourceId() + "_" + new DateTime(new Date()).toString(DateUtils.YMD);
    }

    /**
     * 保存colOutsourceTask信息
     *
     * @param tCollectionTask {@link TCollectionTask}
     * @param c2OTaskBatchBo {@link C2OTaskBatchBo}
     */
    @Override
    public void saveTaskForCollection(TCollectionTask tCollectionTask, C2OTaskBatchBo c2OTaskBatchBo) {

        //redis锁
        String key = DistributedLockConstant.C2O_SAVE_TASK_LOCK + tCollectionTask.getCaseId();
        try {
            //开启锁,防止重复入库
            this.distributedLock.lock(key);
            //查询客户信息并且构造colOutsourceTask
            ColOutsourceTask colOutsourceTask = this.buildColOutsourceTaskInfo(tCollectionTask);

            //查询数据库表collection.collection_task_batch是否存存储了该批次数据
            //需要按客户催收,把订单按照cus_no合并了,这里需要去重
            ColOutsourceTaskExample example = new ColOutsourceTaskExample();
            example.createCriteria()
                    .andCusNoEqualTo(colOutsourceTask.getCusNo())
                    .andBatchNoEqualTo(c2OTaskBatchBo.getBatchNo());
            List<ColOutsourceTask> colOutsourceTaskList = this.colOutsourceTaskMapper.selectByExample(example);
            //不存在则入库
            if (CollectionUtils.isEmpty(colOutsourceTaskList)) {
                colOutsourceTask.setBatchNo(c2OTaskBatchBo.getBatchNo());
                colOutsourceTask.setOutsourceId(c2OTaskBatchBo.getOutSourceId());
                colOutsourceTask.setStrategyCode(c2OTaskBatchBo.getStrategyCode());
                this.colOutsourceTaskMapper.insertSelective(colOutsourceTask);
            }

        } catch (Exception e) {
            log.error("外包[百融]推送-saveTaskForCollection异常,tCollectionTask: {}", JSON.toJSONString(tCollectionTask), e);
        } finally {
            //释放锁
            this.distributedLock.unlock(key);
        }
    }

    @Override
    public void saveDataToCollection(CollectionCaseInfo collectionCaseInfo, C2OTaskBatchBo param) {
        //redis锁
        String key = DistributedLockConstant.C2O_SAVE_TASK_LOCK + collectionCaseInfo.getCustomerNo();
        try {
            //开启锁,防止重复入库
            this.distributedLock.lock(key);
            //查询客户信息并且构造colOutsourceTask
            ColOutsourceTask colOutsourceTask = this.buildAresColOutsourceTaskInfo(param,collectionCaseInfo);

            //查询数据库表collection.collection_task_batch是否存存储了该批次数据
            //需要按客户催收,把订单按照cus_no合并了,这里需要去重
            ColOutsourceTaskExample example = new ColOutsourceTaskExample();
            example.createCriteria()
                    .andCusNoEqualTo(collectionCaseInfo.getCustomerNo())
                    .andBatchNoEqualTo(param.getBatchNo());
            List<ColOutsourceTask> colOutsourceTaskList = colOutsourceTaskMapper.selectByExample(example);

            //不存在则入库
            if (CollectionUtils.isEmpty(colOutsourceTaskList)) {
                colOutsourceTask.setBatchNo(param.getBatchNo());
                colOutsourceTask.setOutsourceId(param.getOutSourceId());
                colOutsourceTaskMapper.insertSelective(colOutsourceTask);
            }

        } catch (Exception e) {
            log.error("外包[百融]推送-saveDataToCollection异常,collectionCaseInfo: {}", JSON.toJSONString(collectionCaseInfo), e);
        } finally {
            //释放锁
            this.distributedLock.unlock(key);
        }

    }

    private ColOutsourceTask buildAresColOutsourceTaskInfo(C2OTaskBatchBo param, CollectionCaseInfo data) {

        ColOutsourceTask batch = new ColOutsourceTask();

        batch.setCusNo(data.getCustomerNo());

        //身份证保证同一个custId是一个，所以查询原来是否分派，分派即使用以前的，没有就新生成
        ColOutsourceTaskExample example = new ColOutsourceTaskExample();
        example.createCriteria().andCusNoEqualTo(data.getCustomerNo()).andCertCodeIsNotNull();
        List<ColOutsourceTask> collectionTaskBatches = colOutsourceTaskMapper.selectByExample(example);
        if (collectionTaskBatches != null && collectionTaskBatches.size() > 0) {
            batch.setCertCode(collectionTaskBatches.get(0).getCertCode());
        } else {
            // 查询用户基本信息
            List<UserApplyInfoResp> userInfoList = FeignClientDelegator.doDelegate(
                    () -> personService.getUserApplyInfo(UserApplyInfoReq.builder().uid(data.getUid()).build()),
                    "根据uid查询用户申请信息",
                    "collection:getUserApplyInfo:connectTimeout",
                    "collection:getUserApplyInfo:readTimeout");
            if (CollectionUtils.isNotEmpty(userInfoList)) {
                UserApplyInfoResp userApplyInfoResp = userInfoList.get(0);
                batch.setCertCode(DesensitizedUtils.desensitization(userApplyInfoResp.getIdentificationNo()));
            }
        }

        try {
            CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(data.getUid());
            if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                batch.setEndDate(new Date());
            } else {
                batch.setStatus(Col2OutsourceTaskStatusEnum.INIT.name());
            }
//            batch.setTemplateId(param.getTemplateId());
            batch.setExceedDate(customerExceedInfo.getLongestExceedDate());
            batch.setRepAmt(customerExceedInfo.getLeftAmount());

            //取 欠款金额 为预期总额
            batch.setOverdueAmount(customerExceedInfo.getLeftAmount());
            try {
                batch.setOverdueDates(DateUtils.daysOfTwo(new Date(), customerExceedInfo.getLongestExceedDate()));
            } catch (Exception e) {
                batch.setOverdueDates(1);
            }
        } catch (Exception e) {
            log.warn("外包[94智能]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
            batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_EXCEPTION.name());
            batch.setEndDate(new Date());
        }
        return batch;
    }

    /**
     * 查询客户信息并且构建ColOutsourceTask
     *
     * @param tCollectionTask {@link TCollectionTask}
     * @return {@link ColOutsourceTask}
     */
    private ColOutsourceTask buildColOutsourceTaskInfo(TCollectionTask tCollectionTask) {

        //外包催收任务
        TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(tCollectionTask.getCustId());

        TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
        tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomer.getId());

        List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(tCustomerInfoExts)
                , "tCustomerInfoExts信息为空：" + JSONObject.toJSONString(tCollectionTask));
        ColOutsourceTask batch = new ColOutsourceTask();

        batch.settCollectionTaskId(tCollectionTask.getId());
        batch.setCaseId(tCollectionTask.getCaseId());
        batch.setCustId(tCollectionTask.getCustId());
        batch.setCusNo(tCustomer.getCustomerCode());

        //身份证保证同一个custId是一个，所以查询原来是否分派，分派即使用以前的，没有就新生成
        ColOutsourceTaskExample example = new ColOutsourceTaskExample();
        example.createCriteria().andCustIdEqualTo(tCollectionTask.getCustId()).andCertCodeIsNotNull();
        List<ColOutsourceTask> collectionTaskBatches = colOutsourceTaskMapper.selectByExample(example);
        if (collectionTaskBatches != null && collectionTaskBatches.size() > 0) {
            batch.setCertCode(collectionTaskBatches.get(0).getCertCode());
        } else {
            batch.setCertCode(DesensitizedUtils.desensitization(tCustomer.getCertCode()));
        }

        try {
            CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(tCustomerInfoExts.get(0).getUid());
//            if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
//                batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
//                batch.setEndDate(new Date());
//            } else {
                batch.setStatus(Col2OutsourceTaskStatusEnum.INIT.name());
//            }
            batch.setTemplateId(tCollectionTask.getTemplateId());
            batch.setExceedDate(customerExceedInfo.getLongestExceedDate());
            batch.setRepAmt(customerExceedInfo.getLeftAmount());

            //取 欠款金额 为预期总额
            batch.setOverdueAmount(customerExceedInfo.getLeftAmount());
            try {
                batch.setOverdueDates(DateUtils.daysOfTwo(new Date(), customerExceedInfo.getLongestExceedDate()));
            } catch (Exception e) {
                batch.setOverdueDates(1);
            }
        } catch (Exception e) {
            log.error("外包[百融]推送-查询客户信息并且构建ColOutsourceTask异常,tCollectionTask: {}",
                    JSON.toJSONString(tCollectionTask),
                    e);
            batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_EXCEPTION.name());
            batch.setEndDate(new Date());
        }
        return batch;
    }

    /**
     * 上传数据
     *
     * @param colOutsourceTaskList {@link List<ColOutsourceTask>}
     * @param c2OTaskBatchBo {@link C2OTaskBatchBo}
     */
    @Override
    public void uploadData(List<ColOutsourceTask> colOutsourceTaskList, C2OTaskBatchBo c2OTaskBatchBo) {

        OutSourceParamConf outSourceParamConf = this.configs.getOutSourceParamConfMap()
                .get(SourceCodeEnum.BAI_RONG.getFullName());

        // 异常订单
        List<ColOutsourceTask> errorIds = Lists.newArrayList();
        // 推送期间还款了，就停止推送
        List<ColOutsourceTask> paymentIds = Lists.newArrayList();
        List<ColOutsourceTask> successIds = Lists.newArrayList();
        List<BaiRongCaseReq.Info> infoList = Lists.newArrayList();//批量案件
        for (ColOutsourceTask colOutsourceTask : colOutsourceTaskList) {
            try{
                //获取客户相关的信息
                TCustomer tCustomer = this.tCustomerMapper.selectByPrimaryKey(colOutsourceTask.getCustId());
                //获取手机号
                String mobileNum = this.getMobileNum(colOutsourceTask);
                //客户扩展信息
                TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
                tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomer.getId());
                List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);
                Preconditions.checkArgument(CollectionUtils.isNotEmpty(tCustomerInfoExts), "客户扩展信息为空");
                //获取逾期订单要偿还信息领域对象
                CustomerExceedInfo customerExceedInfo =
                        this.orderInfoService.getCustomerExceedInfo(tCustomerInfoExts.get(0).getUid());
//                customerExceedInfo.setLeftAmount(new BigDecimal(100));
//                Date assignDate = DateUtils.getAssignDate("2020-07-05");
//                customerExceedInfo.setLongestExceedDate(assignDate);
                log.info("百融调用查询客户{}的逾期信息，返回结果{}",tCustomerInfoExts.get(0).getUid(),JSONObject.toJSONString(customerExceedInfo));
                //未上传停催
                if (BigDecimal.ZERO.compareTo(customerExceedInfo.getLeftAmount()) == 0) {
                    //过滤
                    paymentIds.add(colOutsourceTask);
                    continue;
                } else {
                    BaiRongCaseReq.Info info = BaiRongCaseReq.Info.builder()
                            //案件编号: 数禾客户号（cusNo）+ 当日上传时间戳
//                            .caseNumber(tCustomer.getCustomerCode() + DateIndex)
                            .caseNumber(tCustomer.getCustomerCode() + DateUtils.convert2Str(new Date(),DateUtils.YMD))
                            //客户姓名
                            .customerName(tCustomer.getName())
                            //身份证号
                            .idCard(colOutsourceTask.getCertCode())
                            //手机号
                            .phone(mobileNum)
                            //逾期应还总额
                            .debtAmount(customerExceedInfo.getLeftAmount())
                            //逾期开始日期
                            .overdueDate(DateUtils.convert2Str(customerExceedInfo.getLongestExceedDate(), DateUtils.YMD2))
                            .gender(tCustomer.getGender() == 527 ? "先生": "女士")
                            .repaymentdays(String.valueOf(DateUtils.daysBt(new Date(), customerExceedInfo.getLongestExceedDate())))
                            .build();
                    infoList.add(info);
                    successIds.add(colOutsourceTask);
                }
            }catch (Exception e) {
                errorIds.add(colOutsourceTask);
                log.warn("组装上传百融案件异常：{}", JSONObject.toJSONString(colOutsourceTask) ,e);
            }
        }

        if (!CollectionUtils.isEmpty(infoList)) {
            try {
                BaiRongCaseReq.JsonData jsonData = BaiRongCaseReq.JsonData.builder()
                        .info(infoList)
                        .method(BaiRongDataHandlerCommonEnum.CASE_ADD.getMethod())
                        //专案名称
                        .specialCaseName(outSourceParamConf.getBaiRongSpecialCaseName())
                        //案源机构ID
                        .sourceCompanyId(outSourceParamConf.getBaiRongSourceCompanyId())
                        //策略编号
                        .strategyNumber(outSourceParamConf.getBaiRongStrategyNumber())
                        //可选，1自动执行，2手动触发，默认1
                        .isAutoRunStrategy(1)
                        .build();
                BaiRongCaseResp baiRongCaseResp = this.dataHandlerCommonAndRetry(outSourceParamConf, jsonData);//百融异步返回成功
                //调用上传接口，百融返回流水号，查询接口获取上传结果
                int no = 0;
                if(baiRongCaseResp != null && BaiRongDataHandlerReturnCodeEnum.SUCCESS.getCode().equals(baiRongCaseResp.getCode()) &&
                        baiRongCaseResp.getData().getString("uploadTaskNumber") != null){
                    BaiRongQueryReq.Info info =new BaiRongQueryReq.Info();
                    info.setUploadTaskNumber(baiRongCaseResp.getData().getString("uploadTaskNumber"));
                    BaiRongQueryReq.Param queryJsonData = BaiRongQueryReq.Param.builder()
                            .info(info)
                            .method(BaiRongDataHandlerCommonEnum.UPLOAD_RESULT.getMethod())
                            .build();
                    BaiRongCaseQueryResp baiRongCaseQueryResp = this.dataQueryAndRetry(outSourceParamConf, queryJsonData);
                    log.info("调用查询上传接口响应{}",JSONObject.toJSONString(baiRongCaseQueryResp));
                    while("RUNING".equals(baiRongCaseQueryResp.getData().getString("result"))
                            || "UPLOAD".equals(baiRongCaseQueryResp.getData().getString("result"))){
                        //查询
                        Thread.sleep(2000);
                        baiRongCaseQueryResp = this.dataQueryAndRetry(outSourceParamConf, queryJsonData);
                        if (no++ > 300) {
                          log.warn(UPLOAD_DEVELOPER_REMARK + " - 批次号：{} - 查询上传入催数据超时：{}", c2OTaskBatchBo.getBatchNo(), JSONObject.toJSONString(baiRongCaseQueryResp));
                            throw new CjjServerException(100013, UPLOAD_DEVELOPER_REMARK + " - 批次号：" + c2OTaskBatchBo.getBatchNo() + " - 查询上传入催数据超时：" + JSONObject.toJSONString(baiRongCaseQueryResp));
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
                    if("FAIL".equals(baiRongCaseQueryResp.getData().getString("result")) ||
                        "ERROR".equals(baiRongCaseQueryResp.getData().getString("result"))){
                        //查询上传结果返回te失败状态，更新记录状态
                        errorIds.addAll(successIds);
                        successIds.clear();
                        log.warn("上传百融案件失败,查询百融返回失败,返回状态是{}，批次号是{}",baiRongCaseQueryResp.getData().getString("result"),c2OTaskBatchBo.getBatchNo());
                    }
                } else {
                    errorIds.addAll(successIds);
                    successIds.clear();
                    log.warn("上传百融案件接口失败,百融未返回案件编号");
                }

            } catch (Exception e) {

                log.warn("上传百融案件异常" ,e);
                throw new CjjClientException(1, DEVELOPER_MSG + "上传百融案件异常");
            }
        }

        try {
            for (ColOutsourceTask a : colOutsourceTaskList) {
                //更新批次状态
                ColOutsourceTask temp = new ColOutsourceTask();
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
                colOutsourceTaskMapper.updateByPrimaryKeySelective(temp);
            }
        } catch (Exception e) {
            log.warn("更新上传百融案件失败" ,e);
            throw new CjjClientException(1, DEVELOPER_MSG + "更新案件数据异常");
        }
    }

    @Override
    public void uploadAresData(List<ColOutsourceTask> colOutsourceTaskList, C2OTaskBatchBo taskBatchBo) {
        OutSourceParamConf outSourceParamConf = this.configs.getOutSourceParamConfMap()
                .get(SourceCodeEnum.BAI_RONG.getFullName());

        // 异常订单
        List<ColOutsourceTask> errorIds = Lists.newArrayList();
        // 推送期间还款了，就停止推送
        List<ColOutsourceTask> paymentIds = Lists.newArrayList();
        List<ColOutsourceTask> successIds = Lists.newArrayList();
        List<BaiRongCaseReq.Info> infoList = Lists.newArrayList();//批量案件
        for (ColOutsourceTask colOutsourceTask : colOutsourceTaskList) {
            try{
                CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(colOutsourceTask.getCusNo());
                //获取手机号
                String mobileNum = this.getMobileNum(colOutsourceTask);


                CollectionCaseInfoExample example = new CollectionCaseInfoExample();
                example.createCriteria().andCustomerNoEqualTo(colOutsourceTask.getCusNo());
                List<CollectionCaseInfo> collectionCaseInfos = collectionCaseInfoMapper.selectByExample(example);
                //获取逾期订单要偿还信息领域对象
                CustomerExceedInfo customerExceedInfo =
                        this.orderInfoService.getCustomerExceedInfo(collectionCaseInfos.get(0).getUid());
                // 查询用户基本信息
                List<UserApplyInfoResp> userInfoList = FeignClientDelegator.doDelegate(
                        () -> personService.getUserApplyInfo(UserApplyInfoReq.builder().uid(collectionCaseInfos.get(0).getUid()).build()),
                        "根据uid查询用户申请信息",
                        "collection:getUserApplyInfo:connectTimeout",
                        "collection:getUserApplyInfo:readTimeout");

                UserApplyInfoResp userApplyInfoResp = userInfoList.get(0);
                log.info("百融调用查询客户{}的逾期信息，返回结果{}",collectionCaseInfos.get(0).getUid(),JSONObject.toJSONString(customerExceedInfo));
                //未上传停催
                if (BigDecimal.ZERO.compareTo(customerExceedInfo.getLeftAmount()) == 0) {
                    //过滤
                    paymentIds.add(colOutsourceTask);
                    continue;
                } else {
                    BaiRongCaseReq.Info info = BaiRongCaseReq.Info.builder()
                            //案件编号: 数禾客户号（cusNo）+ 当日上传时间戳
//                            .caseNumber(tCustomer.getCustomerCode() + DateIndex)
                            .caseNumber(colOutsourceTask.getCusNo() + DateUtils.convert2Str(new Date(),DateUtils.YMD))
                            //客户姓名
                            .customerName(customerResp.getName())
                            //身份证号
                            .idCard(DesensitizedUtils.desensitization(colOutsourceTask.getCertCode()))
                            //手机号
                            .phone(mobileNum)
                            //逾期应还总额
                            .debtAmount(customerExceedInfo.getLeftAmount())
                            //逾期开始日期
                            .overdueDate(DateUtils.convert2Str(customerExceedInfo.getLongestExceedDate(), DateUtils.YMD2))
                            .gender(StringUtils.equalsIgnoreCase(userApplyInfoResp.getSex(),"男") ? "先生": "女士")
                            .repaymentdays(String.valueOf(DateUtils.daysBt(new Date(), customerExceedInfo.getLongestExceedDate())))
                            .build();
                    infoList.add(info);
                    successIds.add(colOutsourceTask);
                }
            }catch (Exception e) {
                errorIds.add(colOutsourceTask);
                log.warn("组装上传百融案件异常：{}", JSONObject.toJSONString(colOutsourceTask) ,e);
            }
        }

        if (!CollectionUtils.isEmpty(infoList)) {
            try {
                BaiRongCaseReq.JsonData jsonData = BaiRongCaseReq.JsonData.builder()
                        .info(infoList)
                        .method(BaiRongDataHandlerCommonEnum.CASE_ADD.getMethod())
                        //专案名称
                        .specialCaseName(outSourceParamConf.getBaiRongSpecialCaseName())
                        //案源机构ID
                        .sourceCompanyId(outSourceParamConf.getBaiRongSourceCompanyId())
                        //策略编号
                        .strategyNumber(outSourceParamConf.getBaiRongStrategyNumber())
                        //可选，1自动执行，2手动触发，默认1
                        .isAutoRunStrategy(1)
                        .build();
                BaiRongCaseResp baiRongCaseResp = this.dataHandlerCommonAndRetry(outSourceParamConf, jsonData);//百融异步返回成功
                //调用上传接口，百融返回流水号，查询接口获取上传结果
                int no = 0;
                if(baiRongCaseResp != null && BaiRongDataHandlerReturnCodeEnum.SUCCESS.getCode().equals(baiRongCaseResp.getCode()) &&
                        baiRongCaseResp.getData().getString("uploadTaskNumber") != null){
                    BaiRongQueryReq.Info info =new BaiRongQueryReq.Info();
                    info.setUploadTaskNumber(baiRongCaseResp.getData().getString("uploadTaskNumber"));
                    BaiRongQueryReq.Param queryJsonData = BaiRongQueryReq.Param.builder()
                            .info(info)
                            .method(BaiRongDataHandlerCommonEnum.UPLOAD_RESULT.getMethod())
                            .build();
                    BaiRongCaseQueryResp baiRongCaseQueryResp = this.dataQueryAndRetry(outSourceParamConf, queryJsonData);
                    log.info("调用查询上传接口响应{}",JSONObject.toJSONString(baiRongCaseQueryResp));
                    while("RUNING".equals(baiRongCaseQueryResp.getData().getString("result"))
                            || "UPLOAD".equals(baiRongCaseQueryResp.getData().getString("result"))){
                        //查询
                        Thread.sleep(2000);
                        baiRongCaseQueryResp = this.dataQueryAndRetry(outSourceParamConf, queryJsonData);
                        if (no++ > 300) {
                            log.warn(UPLOAD_DEVELOPER_REMARK + " - 批次号：{} - 查询上传入催数据超时：{}", taskBatchBo.getBatchNo(), JSONObject.toJSONString(baiRongCaseQueryResp));
                            throw new CjjServerException(100013, UPLOAD_DEVELOPER_REMARK + " - 批次号：" + taskBatchBo.getBatchNo() + " - 查询上传入催数据超时：" + JSONObject.toJSONString(baiRongCaseQueryResp));
                        }
                    }
                    if("FAIL".equals(baiRongCaseQueryResp.getData().getString("result")) ||
                            "ERROR".equals(baiRongCaseQueryResp.getData().getString("result"))){
                        //查询上传结果返回te失败状态，更新记录状态
                        errorIds.addAll(successIds);
                        successIds.clear();
                        log.warn("上传百融案件失败,查询百融返回失败,返回状态是{}，批次号是{}",baiRongCaseQueryResp.getData().getString("result"),taskBatchBo.getBatchNo());
                    }
                } else {
                    errorIds.addAll(successIds);
                    successIds.clear();
                    log.warn("上传百融案件接口失败,百融未返回案件编号");
                }

            } catch (Exception e) {

                log.warn("上传百融案件异常" ,e);
                throw new CjjClientException(1, DEVELOPER_MSG + "上传百融案件异常");
            }
        }

        try {
            for (ColOutsourceTask a : colOutsourceTaskList) {
                //更新批次状态
                ColOutsourceTask temp = new ColOutsourceTask();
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
                colOutsourceTaskMapper.updateByPrimaryKeySelective(temp);
            }
        } catch (Exception e) {
            log.warn("更新上传百融案件失败" ,e);
            throw new CjjClientException(1, DEVELOPER_MSG + "更新案件数据异常");
        }

    }

    /**
     * 更新催收数据到百融外包商
     *
     * @param colOutsourceTaskList {@link List<ColOutsourceTask>}
     * @param c2OTaskBatchBo {@link C2OTaskBatchBo}
     */
    @Override
    public void updateOutsourceData(List<ColOutsourceTask> colOutsourceTaskList, C2OTaskBatchBo c2OTaskBatchBo) {

        if (CollectionUtils.isEmpty(colOutsourceTaskList)) {
            return;
        }

        OutSourceParamConf outSourceParamConf = this.configs.getOutSourceParamConfMap()
                .get(SourceCodeEnum.BAI_RONG.getFullName());
        C2OParamConf.OutSourceConf outSourceConf = this.configs.getC2OParamConf()
                .getOutSourceConfMap()
                .get(c2OTaskBatchBo.getOutSourceId());

        //初始化更新及其结案的数据集合
        List<BaiRongCaseReq.Info> updateInfoList = Lists.newArrayList();
        List<BaiRongCaseReq.Info> caseEndInfoList = Lists.newArrayList();
        List<BaiRongCaseReq.Info> caseOverdueEndInfoList = Lists.newArrayList();
        List<BaiRongCaseReq.Info> errorIds = Lists.newArrayList();

        try {
            for (ColOutsourceTask colOutsourceTask : colOutsourceTaskList) {
                String mobileNum = this.getMobileNum(colOutsourceTask);
                String uid  ="";
                String customerCode  ="";

                if (c2OTaskBatchBo.getCaseSource().equals("amque")){
                    TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(colOutsourceTask.getCustId());
                    TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
                    tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomer.getId());
                    List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);
                    Preconditions.checkArgument(CollectionUtils.isNotEmpty(tCustomerInfoExts), "客户扩展信息为空");
                    uid = tCustomerInfoExts.get(0).getUid();
                }
                if (c2OTaskBatchBo.getCaseSource().equals("ares")){
                    CollectionCaseInfoExample example = new CollectionCaseInfoExample();
                    example.createCriteria().andCustomerNoEqualTo(colOutsourceTask.getCusNo());
                    List<CollectionCaseInfo> collectionCaseInfos = collectionCaseInfoMapper.selectByExample(example);
                    uid = collectionCaseInfos.get(0).getUid();

                }
                CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(uid);
                //应还金额为0,就停止催收
                if (BigDecimal.ZERO.compareTo(customerExceedInfo.getLeftAmount()) == 0) {

                    BaiRongCaseReq.Info info = BaiRongCaseReq.Info.builder()
                            //案件编号
                            .caseNumber(colOutsourceTask.getCusNo() + DateUtils.convert2Str(new Date(), DateUtils.YMD)).build();
//                                .caseNumber(tCustomer.getCustomerCode() + DateIndex).build();
                    caseEndInfoList.add(info);
                } else {
                    BaiRongCaseReq.Info info = BaiRongCaseReq.Info.builder()
                            //案件编号: 数禾客户号（cusNo）+ 当日上传时间戳
//                                .caseNumber(tCustomer.getCustomerCode() + DateIndex)
                            .caseNumber(colOutsourceTask.getCusNo() + DateUtils.convert2Str(new Date(), DateUtils.YMD))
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
                    List<ColOutsourceTask> collect = colOutsourceTaskList.stream().filter(a -> info.getCaseNumber().substring(0, info.getCaseNumber().length() - 8).equals(a.getCusNo())).collect(Collectors.toList());
                    ColOutsourceTask colOutsourceTask = collect.get(0);
                    colOutsourceTask.setStatus(CollectionTaskBatchStatusEnum.UPDATE_CASE.name());
                    colOutsourceTask.setRepAmt(info.getDebtAmount());
                    colOutsourceTask.setEndDate(new Date());
                    colOutsourceTask.setCreatedAt(null);
                    colOutsourceTask.setUpdatedAt(null);
                    this.colOutsourceTaskMapper.updateByPrimaryKeySelective(colOutsourceTask);
                }

            }

            //还款停催
            if (CollectionUtils.isNotEmpty(caseEndInfoList)) {
                BaiRongCaseReq.JsonData jsonData = BaiRongCaseReq.JsonData.builder()
                        .info(caseEndInfoList)
                        .method(BaiRongDataHandlerCommonEnum.CASE_END.getMethod())
                        //专案名称
                        .specialCaseName(outSourceParamConf.getBaiRongSpecialCaseName())
                        //案源机构ID
                        .sourceCompanyId(outSourceParamConf.getBaiRongSourceCompanyId())
                        //策略编号
                        .strategyNumber(outSourceParamConf.getBaiRongStrategyNumber())
                        //1自动执行，2手动触发，默认1
                        .isAutoRunStrategy(1)
                        .build();
                BaiRongCaseResp baiRongCaseResp = this.dataHandlerCommonAndRetry(outSourceParamConf, jsonData);
                //根据返回的流水号查询结案结果
                int no = 0;
                if(baiRongCaseResp != null && BaiRongDataHandlerReturnCodeEnum.SUCCESS.getCode().equals(baiRongCaseResp.getCode()) &&
                        baiRongCaseResp.getData().getString("uploadTaskNumber") != null){
                    BaiRongQueryReq.Info info = new BaiRongQueryReq.Info();
                    info.setUploadTaskNumber(baiRongCaseResp.getData().getString("uploadTaskNumber"));
                    BaiRongQueryReq.Param queryJsonData = BaiRongQueryReq.Param.builder()
                            .info(info)
                            .method(BaiRongDataHandlerCommonEnum.UPLOAD_RESULT.getMethod())
                            .build();
                    BaiRongCaseQueryResp baiRongCaseQueryResp = this.dataQueryAndRetry(outSourceParamConf, queryJsonData);
                    while("UPLOAD".equals(baiRongCaseQueryResp.getData().getString("result"))){
                        //查询,逻辑具体看数据返回内容修改，TODO
                        Thread.sleep(2000);
                        baiRongCaseQueryResp = this.dataQueryAndRetry(outSourceParamConf, queryJsonData);
                        if (no++ > 600) {
                            log.warn(UPLOAD_DEVELOPER_REMARK + " - 批次号：{} - 查询结案结果超时：{}", c2OTaskBatchBo.getBatchNo(), JSONObject.toJSONString(baiRongCaseQueryResp));
                            throw new CjjServerException(100013, UPLOAD_DEVELOPER_REMARK + " - 批次号：" + c2OTaskBatchBo.getBatchNo() + " - 查询上传入催数据超时：" + JSONObject.toJSONString(baiRongCaseQueryResp));
                        }
                    }
                    if("FAIL".equals(baiRongCaseQueryResp.getData().getString("result")) ||
                            "ERROR".equals(baiRongCaseQueryResp.getData().getString("result"))){
                        //查询上传结果返回te失败状态，更新记录状态
                        errorIds.addAll(caseEndInfoList);
                        caseEndInfoList.clear();
                        log.warn("百融到期停催案件失败,查询百融返回失败,返回状态是{}，批次号是{}",baiRongCaseQueryResp.getData().getString("result"),c2OTaskBatchBo.getBatchNo());
                    }

                }
                for (BaiRongCaseReq.Info info:caseEndInfoList) {
                    List<ColOutsourceTask> collect = colOutsourceTaskList.stream().filter(a -> info.getCaseNumber().substring(0, info.getCaseNumber().length() - 8).equals(a.getCusNo())).collect(Collectors.toList());
                    ColOutsourceTask colOutsourceTask = collect.get(0);
                    colOutsourceTask.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE.name());
                    colOutsourceTask.setRepAmt(BigDecimal.ZERO);
                    colOutsourceTask.setEndDate(new Date());
                    colOutsourceTask.setCreatedAt(null);
                    colOutsourceTask.setUpdatedAt(null);
                    this.colOutsourceTaskMapper.updateByPrimaryKeySelective(colOutsourceTask);
                }

            }
            //到期停催
            if (CollectionUtils.isNotEmpty(caseOverdueEndInfoList)) {
                BaiRongCaseReq.JsonData jsonData = BaiRongCaseReq.JsonData.builder()
                        .info(caseOverdueEndInfoList)
                        .method(BaiRongDataHandlerCommonEnum.CASE_END.getMethod())
                        //专案名称
                        .specialCaseName(outSourceParamConf.getBaiRongSpecialCaseName())
                        //案源机构ID
                        .sourceCompanyId(outSourceParamConf.getBaiRongSourceCompanyId())
                        //策略编号
                        .strategyNumber(outSourceParamConf.getBaiRongStrategyNumber())
                        //1自动执行，2手动触发，默认1
                        .isAutoRunStrategy(1)
                        .build();
                BaiRongCaseResp baiRongCaseResp = this.dataHandlerCommonAndRetry(outSourceParamConf, jsonData);
                //根据返回的流水号查询结案结果
                int no = 0;
                if(baiRongCaseResp != null && BaiRongDataHandlerReturnCodeEnum.SUCCESS.getCode().equals(baiRongCaseResp.getCode()) &&
                        baiRongCaseResp.getData().getString("uploadTaskNumber") != null){
                    BaiRongQueryReq.Info info = new BaiRongQueryReq.Info();
                    info.setUploadTaskNumber(baiRongCaseResp.getData().getString("uploadTaskNumber"));
                    BaiRongQueryReq.Param queryJsonData = BaiRongQueryReq.Param.builder()
                            .info(info)
                            .method(BaiRongDataHandlerCommonEnum.UPLOAD_RESULT.getMethod())
                            .build();
                    BaiRongCaseQueryResp baiRongCaseQueryResp = this.dataQueryAndRetry(outSourceParamConf, queryJsonData);
                    while("UPLOAD".equals(baiRongCaseQueryResp.getData().getString("result"))){
                        //查询
                        Thread.sleep(2000);
                        baiRongCaseQueryResp = this.dataQueryAndRetry(outSourceParamConf, queryJsonData);
                        if (no++ > 600) {
                            log.warn(UPLOAD_DEVELOPER_REMARK + " - 批次号：{} - 查询结清结案结果超时：{}", c2OTaskBatchBo.getBatchNo(), JSONObject.toJSONString(baiRongCaseQueryResp));
                            throw new cn.caijiajia.mvc.exceptions.CjjServerException(100013, UPLOAD_DEVELOPER_REMARK + " - 批次号：" + c2OTaskBatchBo.getBatchNo() + " - 查询上传入催数据超时：" + JSONObject.toJSONString(baiRongCaseQueryResp));
                        }
                    }
                    if("FAIL".equals(baiRongCaseQueryResp.getData().getString("result")) ||
                            "ERROR".equals(baiRongCaseQueryResp.getData().getString("result"))){
                        //查询上传结果返回te失败状态，更新记录状态
                        errorIds.addAll(caseOverdueEndInfoList);
                        caseOverdueEndInfoList.clear();
                        log.warn("百融结清停催案件失败,查询百融返回失败,返回状态是{}，批次号是{}",baiRongCaseQueryResp.getData().getString("result"),c2OTaskBatchBo.getBatchNo());
                    }

                }
                for (BaiRongCaseReq.Info info:caseOverdueEndInfoList) {
                    List<ColOutsourceTask> collect = colOutsourceTaskList.stream().filter(a -> info.getCaseNumber().substring(0, info.getCaseNumber().length() - 8).equals(a.getCusNo())).collect(Collectors.toList());
                    ColOutsourceTask colOutsourceTask = collect.get(0);
                    colOutsourceTask.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_OVERDUE.name());
                    colOutsourceTask.setRepAmt(info.getDebtAmount());
                    colOutsourceTask.setEndDate(new Date());
                    colOutsourceTask.setCreatedAt(null);
                    colOutsourceTask.setUpdatedAt(null);
                    this.colOutsourceTaskMapper.updateByPrimaryKeySelective(colOutsourceTask);
                }
            }
            for (BaiRongCaseReq.Info info:errorIds) {
                List<ColOutsourceTask> collect = colOutsourceTaskList.stream().filter(a -> info.getCaseNumber().substring(0, info.getCaseNumber().length() - 8).equals(a.getCusNo())).collect(Collectors.toList());
                ColOutsourceTask colOutsourceTask = collect.get(0);
                colOutsourceTask.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                colOutsourceTask.setRepAmt(info.getDebtAmount());
                colOutsourceTask.setEndDate(new Date());
                colOutsourceTask.setCreatedAt(null);
                colOutsourceTask.setUpdatedAt(null);
                this.colOutsourceTaskMapper.updateByPrimaryKeySelective(colOutsourceTask);
            }
        } catch (Exception e) {
            log.error(UPLOAD_DEVELOPER_REMARK + " - 批次号：{} - 更新案件状态异常：{}", c2OTaskBatchBo.getBatchNo(),e);
            throw new CjjServerException(100013, UPLOAD_DEVELOPER_REMARK + " - 批次号：" + c2OTaskBatchBo.getBatchNo() + " - 更新案件异常");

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
     * dataHandlerCommonAndRetry,数据处理并重试通用方法
     *
     * @param outSourceParamConf {@link OutSourceParamConf}
     * @param jsonData {@link BaiRongCaseReq.JsonData}
     */
    private BaiRongCaseQueryResp dataQueryAndRetry(OutSourceParamConf outSourceParamConf,
                                              BaiRongQueryReq.Param jsonData) {

        //调用通用数据处理接口
        BaiRongCaseQueryResp baiRongCaseQueryResp = this.dataQueryCommon(outSourceParamConf, jsonData);
        //重试一次调用通用数据处理接口
        return this.retryDataQueryCommon(outSourceParamConf, jsonData, baiRongCaseQueryResp);
    }

    /**
     * retryDataHandlerCommon,重试一次,构建百荣案件新增,案件更新,案件结案请求体及其调用
     *
     * @param outSourceParamConf {@link OutSourceParamConf}
     * @param jsonData {@link BaiRongCaseReq.JsonData}
     * @param baiRongCaseQueryRespRaw {@link BaiRongCaseResp}
     * @return {@link BaiRongCaseResp}
     */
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

    /**
     * dataHandlerCommon,构建百融案件新增,案件更新,案件结案请求体及其调用
     *
     * @param outSourceParamConf {@link OutSourceParamConf}
     * @param jsonData {@link BaiRongQueryReq.Param}
     * @return {@link BaiRongCaseQueryResp}
     */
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

    /**
     * getMobileNum,获取客户手机号
     *
     * @param colOutsourceTask {@link ColOutsourceTask}
     * @return mobile {@link String}
     */
    private String getMobileNum(ColOutsourceTask colOutsourceTask) {

        //客户电话信息 is_cell_phone="Y"and is_default="Y" and is_available="Y"and is_deleted='N'
        TCustomerPhoneInfoExample example = new TCustomerPhoneInfoExample();
        example.createCriteria()
                .andCustIdEqualTo(colOutsourceTask.getCustId())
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
            CustomerResp customerResp = this.loanFeignDelegator.getByCustomerNo(colOutsourceTask.getCusNo());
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
        String result= MD5Utils.MD5(JSON.toJSONString(jsonData) + md5);
        return result;
    }
    private String generateQueryCheckCode(BaiRongQueryReq.Param jsonData, String apiCode, String tokenId) {

        String md5 = MD5Utils.MD5(apiCode + tokenId);
        String result = MD5Utils.MD5(JSON.toJSONString(jsonData) + md5);
        return result;
    }

}
