package cn.caijiajia.collection.service.pipeline.repayment_reminder.outsource;

import cn.caijiajia.collection.amque.domain.*;
import cn.caijiajia.collection.amque.mapper.TCollectionCaseMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerInfoExtMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerPhoneInfoMapper;
import cn.caijiajia.collection.bo.CustomerExceedInfo;
import cn.caijiajia.collection.bo.reminder.ReminderTaskBatchBo;
import cn.caijiajia.collection.collectionengine.domain.CollectionCaseInfo;
import cn.caijiajia.collection.collectionengine.mapper.CollectionCaseInfoMapper;
import cn.caijiajia.collection.common.constant.Col2OutsourceTaskStatusEnum;
import cn.caijiajia.collection.common.constant.CollectionTaskBatchStatusEnum;
import cn.caijiajia.collection.common.constant.DistributedLockConstant;
import cn.caijiajia.collection.common.req.yundianmao.ImportCaseBaseInfoReq;
import cn.caijiajia.collection.common.req.yundianmao.UpdateCaseReq;
import cn.caijiajia.collection.common.resp.yundianmao.GetBatchTokenResp;
import cn.caijiajia.collection.common.resp.yundianmao.GetTokenResp;
import cn.caijiajia.collection.common.resp.yundianmao.ImportCaseBaseInfoResp;
import cn.caijiajia.collection.common.resp.yundianmao.UpdateCaseResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.ReminderTaskConf;
import cn.caijiajia.collection.delegator.FeignClientDelegator;
import cn.caijiajia.collection.delegator.YdmDelegator;
import cn.caijiajia.collection.domain.ColOutsourceTaskMock;
import cn.caijiajia.collection.domain.ReminderTaskBatch;
import cn.caijiajia.collection.domain.ReminderTaskBatchExample;
import cn.caijiajia.collection.mapper.ColOutsourceTaskMockMapper;
import cn.caijiajia.collection.mapper.ReminderTaskBatchMapper;
import cn.caijiajia.collection.service.OrderInfoService;
import cn.caijiajia.collection.service.PersonService;
import cn.caijiajia.collection.service.ares.CaseInfoService;
import cn.caijiajia.collection.service.batch.ReminderTaskService;
import cn.caijiajia.collection.service.batch.TCollectionTaskService;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.DesensitizedUtils;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.druid.util.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.util.DateUtil.now;

/**
 *
 * @author changyong
 * @date 2019/7/1 | 7:33 PM
 *
 * @Description
 */
@Component
@Slf4j
public class KunliReminderHandle extends AbstractReminderHandle {

    @Autowired
    private YdmDelegator ydmDelegator;

    @Autowired
    private ReminderTaskBatchMapper reminderTaskBatchMapper;

    @Autowired
    private TCustomerMapper tCustomerMapper;

    @Autowired
    private TCustomerPhoneInfoMapper tCustomerPhoneInfoMapper;

    @Autowired
    private TCustomerInfoExtMapper tCustomerInfoExtMapper;

    @Autowired
    private PersonService personService;

    @Autowired
    private Configs configs;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private OrderInfoService orderInfoService;

    @Autowired
    private TCollectionCaseMapper tCollectionCaseMapper;

    @Autowired
    TCollectionTaskService tCollectionTaskService;

    @Autowired
    private ColOutsourceTaskMockMapper colOutsourceTaskMockMapper;
    @Autowired
    private CollectionCaseInfoMapper collectionCaseInfoMapper;
    @Autowired
    private CaseInfoService caseInfoService;

    @Autowired
    private ReminderTaskService reminderTaskService;

    @Override
    public int countReminderTask(ReminderTaskBatchBo taskBo, ReminderTaskConf.OutSourceConf outSourceConf) {
        int count =0;
        if(org.apache.commons.lang3.StringUtils.equalsIgnoreCase(outSourceConf.getCaseSource(),"amque")){
            count =tCollectionTaskService.countC2OTask(outSourceConf.getQueueId());
        }
        if(org.apache.commons.lang3.StringUtils.equalsIgnoreCase(outSourceConf.getCaseSource(),"ares")){
            count = collectionCaseInfoMapper.countC2OTaskByDate(DateUtils.getTimeAtStartOfDay(now()),
                    DateUtils.getTimeAtEndOfDay(now()),taskBo.getRuleCodes());
        }
        return count;
    }

    @Override
    public String getBatchNo(ReminderTaskBatchBo taskBatchBo) {
        GetBatchTokenResp batchToken = ydmDelegator.getBatchToken();
        Preconditions.checkArgument(batchToken.isSuccess());
        return batchToken.getData();
    }

    /**
     * @auther: changyong
     * @date: 2018/5/12 下午8:31
     * @Description: 把amque.t_collection_task的数据存储到collection.col_outsource_task
     */
    @Override
    public void saveTaskForCollection(TCollectionTask data, ReminderTaskBatchBo param) {
        Long custId = data.getCustId();

        //redis锁
        String key = DistributedLockConstant.REM_SAVE_TASK_LOCK + custId;

        try {
            //开启锁，防止重复入库
            distributedLock.lock(key);
            //1、查询客户信息
            ReminderTaskBatch batch = buildColOutsourceTaskInfo(data);

            //查询数据库是否存已经存储了该数据
            //collection.collection_task_batch中的t_collection_task_id为amque.t_collection_task中的id
            // 需要按客户催收，把订单按照cus_no合并了，这里需要去重
            ReminderTaskBatchExample example = new ReminderTaskBatchExample();
            example.createCriteria()
                    .andCusNoEqualTo(batch.getCusNo())
                    .andBatchNoEqualTo(param.getBatchNo());
            List<ReminderTaskBatch> reminderTaskBatchList = reminderTaskBatchMapper.selectByExample(example);

            //不存在则入库
            if (CollectionUtils.isEmpty(reminderTaskBatchList)) {
                batch.setBatchNo(param.getBatchNo());
                batch.setOutsourceId(param.getOutSourceId());
                batch.setStrategyCode(param.getStrategyCode());
                reminderTaskBatchMapper.insertSelective(batch);
            }
        } catch (Exception e) {
            log.warn("提醒还款推送-amq2rem数据异常：{}", JSONObject.toJSONString(data), e);
        } finally {
            //释放锁
            distributedLock.unlock(key);
        }
    }

    @Override
    public void saveAresTaskForCollection(CollectionCaseInfo data, ReminderTaskBatchBo param) {
        //redis锁
        String key = DistributedLockConstant.REM_SAVE_TASK_LOCK + data.getCustomerNo();

        try {
            //开启锁，防止重复入库
            distributedLock.lock(key);
            //1、查询客户信息
            ReminderTaskBatch batch = buildAresColOutsourceTaskInfo(data);

            //查询数据库是否存已经存储了该数据
            //collection.collection_task_batch中的t_collection_task_id为amque.t_collection_task中的id
            // 需要按客户催收，把订单按照cus_no合并了，这里需要去重
            ReminderTaskBatchExample example = new ReminderTaskBatchExample();
            example.createCriteria()
                    .andCusNoEqualTo(batch.getCusNo())
                    .andBatchNoEqualTo(param.getBatchNo());
            List<ReminderTaskBatch> reminderTaskBatchList = reminderTaskBatchMapper.selectByExample(example);

            //不存在则入库
            if (CollectionUtils.isEmpty(reminderTaskBatchList)) {
                batch.setBatchNo(param.getBatchNo());
                batch.setOutsourceId(param.getOutSourceId());
                batch.setStrategyCode(param.getStrategyCode());
                reminderTaskBatchMapper.insertSelective(batch);
            }
        } catch (Exception e) {
            log.warn("提醒还款推送-amq2rem数据异常：{}", JSONObject.toJSONString(data), e);
        } finally {
            //释放锁
            distributedLock.unlock(key);
        }

    }

    private ReminderTaskBatch buildAresColOutsourceTaskInfo(CollectionCaseInfo data) {
        ReminderTaskBatch batch = new ReminderTaskBatch();
        batch.settCollectionTaskId(data.getId());
        batch.setCaseId(data.getId());
        batch.setCustId(data.getId());
        batch.setCusNo(data.getCustomerNo());
        batch.setRuleCode(data.getRuleCode());

        //身份证保证同一个custId是一个，所以查询原来是否分派，分派即使用以前的，没有就新生成
        ReminderTaskBatchExample example = new ReminderTaskBatchExample();
        example.createCriteria().andCusNoEqualTo(data.getCustomerNo()).andCertCodeIsNotNull();
        List<ReminderTaskBatch> collectionTaskBatches = reminderTaskBatchMapper.selectByExample(example);
        if (collectionTaskBatches != null && collectionTaskBatches.size() > 0) {
            batch.setCertCode(collectionTaskBatches.get(0).getCertCode());
        } else {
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
            CustomerExceedInfo customerExceedInfo = orderInfoService.getPushCustT0Info(data.getUid());
            if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                batch.setEndDate(new Date());
            } else {
                batch.setStatus(Col2OutsourceTaskStatusEnum.INIT.name());
            }
            batch.setRepAmt(new BigDecimal("0.0"));

            // 需要提醒还款金额
            batch.setOverdueAmount(customerExceedInfo.getLeftAmount());
        } catch (Exception e) {
            log.warn("外包[鲲鲤]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
            batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_EXCEPTION.name());
            batch.setEndDate(new Date());
        }
        return batch;
    }

    private ReminderTaskBatch buildColOutsourceTaskInfo(TCollectionTask data) {
        ReminderTaskBatch batch = new ReminderTaskBatch();

        TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(data.getCustId());

        TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
        tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomer.getId());
        List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(tCustomerInfoExts)
                , "tCustomerInfoExts信息为空：" + JSONObject.toJSONString(data));

        batch.settCollectionTaskId(data.getId());
        batch.setCaseId(data.getCaseId());
        batch.setCustId(data.getCustId());
        batch.setCusNo(tCustomer.getCustomerCode());

        //身份证保证同一个custId是一个，所以查询原来是否分派，分派即使用以前的，没有就新生成
        ReminderTaskBatchExample example = new ReminderTaskBatchExample();
        example.createCriteria().andCustIdEqualTo(data.getCustId()).andCertCodeIsNotNull();
        List<ReminderTaskBatch> collectionTaskBatches = reminderTaskBatchMapper.selectByExample(example);
        if (collectionTaskBatches != null && collectionTaskBatches.size() > 0) {
            batch.setCertCode(collectionTaskBatches.get(0).getCertCode());
        } else {
            batch.setCertCode(DesensitizedUtils.desensitization(tCustomer.getCertCode()));
        }

        try {
            CustomerExceedInfo customerExceedInfo = orderInfoService.getPushCustT0Info(tCustomerInfoExts.get(0).getUid());
            if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                batch.setEndDate(new Date());
            } else {
                batch.setStatus(Col2OutsourceTaskStatusEnum.INIT.name());
            }

            batch.setRepAmt(new BigDecimal("0.0"));

            // 需要提醒还款金额
            batch.setOverdueAmount(customerExceedInfo.getLeftAmount());
        } catch (Exception e) {
            log.warn("外包[鲲鲤]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
            batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_EXCEPTION.name());
            batch.setEndDate(new Date());
        }

        return batch;
    }

    @Override
    public void uploadData(List<ReminderTaskBatch> data, ReminderTaskBatchBo taskBatchBo) {
        uploadTaskToYdmV2(data, taskBatchBo);
    }

    @Override
    public void uploadAresData(List<ReminderTaskBatch> data, ReminderTaskBatchBo taskBatchBo) {
        uploadTaskToYdmV2(data, taskBatchBo);
    }

    public void uploadTaskToYdmV2(List<ReminderTaskBatch> collectionTaskBatchList, ReminderTaskBatchBo taskBatchBo) {

        if (collectionTaskBatchList != null && collectionTaskBatchList.size() > 0) {//有在init的数据，就上传
            //3、调取云电猫上传接口，上传数据
            //3.1 封装请求参数
            ImportCaseBaseInfoReq importCaseReq = null;
            if (taskBatchBo.getCaseSource().equals("amque")){
                importCaseReq = getImportCaseBaseInfoReq(collectionTaskBatchList, taskBatchBo);
            }
            if (taskBatchBo.getCaseSource().equals("ares")){
                importCaseReq = getAresImportCaseBaseInfoReq(collectionTaskBatchList, taskBatchBo);
            }

            if (CollectionUtils.isNotEmpty(importCaseReq.getCaseBaseInfoList())) {
                //3.2 获取令牌 token
                GetTokenResp getTokenResp = ydmDelegator.getToken();

                importCaseReq.setToken(getTokenResp.getData());
                importCaseReq.setBatchToken(taskBatchBo.getBatchNo());

                //3.4 调取上传接口
                ImportCaseBaseInfoResp importCaseBaseInfoResp = ydmDelegator.importCase(importCaseReq);
                //4、处理结果
                // 重复推送的案件处理
                List<Long> reCustId = Lists.newArrayList();
                try {
                    ImportCaseBaseInfoResp.DataResp dataResp = importCaseBaseInfoResp.getData();
                    if (dataResp != null) {
                        Map<String, String> errorMsg = dataResp.getErrorMsg();
                        if (errorMsg != null && errorMsg.size() > 0) {
                            Iterator<String> iterator = errorMsg.keySet().iterator();
                            while (iterator.hasNext()) {
                                try {
                                    String next = iterator.next();
                                    log.warn("鲲鲤推送的M0新案件失败：{}，{}", next, errorMsg.get(next));
                                    if ("同一个批次录入的案件进件号重复".equals(errorMsg.get(next))) {
                                        reCustId.add(Long.parseLong(next));
                                    }

                                } catch (Exception e) {
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                }
                //循环处理所有任务
                if (importCaseBaseInfoResp.isSuccess()) {
                    for (ReminderTaskBatch batch : collectionTaskBatchList) {
                        //更新批次状态
                        batch.setStatus(CollectionTaskBatchStatusEnum.UPLOADED.name());
                        batch.setUploadAt(new Date());

                        reminderTaskBatchMapper.updateByPrimaryKeySelective(batch);
                    }
                } else {
                    log.error("鲲鲤推送的M0上传数据异常：{}", JSONObject.toJSONString(importCaseBaseInfoResp));
                }

                // 有重复推送的案件处理掉
                if (CollectionUtils.isNotEmpty(reCustId)) {
                    for (ReminderTaskBatch batch : collectionTaskBatchList) {
                        if (reCustId.contains(batch.getCustId())) {
                            //更新批次状态
                            batch.setStatus(CollectionTaskBatchStatusEnum.UPLOADED.name());
                            batch.setUploadAt(new Date());
                            reminderTaskBatchMapper.updateByPrimaryKeySelective(batch);
                        }
                    }
                }

                if (!importCaseBaseInfoResp.isSuccess()) {
                    throw new CjjServerException(1024, "M0提醒数据数据同步鲲鲤异常："+JSONObject.toJSONString(importCaseBaseInfoResp));
                }

            } else {
                log.error("鲲鲤推送的M0上传数据为空");
            }

        }

    }

    private ImportCaseBaseInfoReq getImportCaseBaseInfoReq(List<ReminderTaskBatch> reminderTaskBatchList, ReminderTaskBatchBo param) {

        // 需要清理的无效用户
        List<ReminderTaskBatch> tempCollectionTaskBatch = Lists.newArrayList();

        //4、记录案件详细的信息
        List<ImportCaseBaseInfoReq.CaseBaseInfoVo> caseBaseInfoList = new ArrayList<>();
        List<ColOutsourceTaskMock> colOutsourceTaskMockList = new ArrayList<>();
        for (ReminderTaskBatch ctb : reminderTaskBatchList) {
            Double overdueAmount = ctb.getOverdueAmount().doubleValue();
            Double delegateAmount = ctb.getOverdueAmount().doubleValue();
            /**
             * 所需数据源
             */
            //客户信息
            TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(ctb.getCustId());
            if (tCustomer == null) {
                tempCollectionTaskBatch.add(ctb);
                log.warn("鲲鲤推送的M0客户信息为空：{}", JSONObject.toJSONString(ctb));
                ctb.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                reminderTaskBatchMapper.updateByPrimaryKeySelective(ctb);
                continue;
            }
            //客户电话信息 is_cell_phone="Y"and is_default="Y" and is_available="Y"and is_deleted='N'
            TCustomerPhoneInfoExample example = new TCustomerPhoneInfoExample();
            example.createCriteria()
                    .andCustIdEqualTo(ctb.getCustId())
                    .andIsCellPhoneEqualTo("Y")
                    .andIsDefaultEqualTo("Y")
                    .andIsAvailableEqualTo("Y")
                    .andIsDeletedEqualTo("N");
            List<TCustomerPhoneInfo> tCustomerPhoneInfoList = tCustomerPhoneInfoMapper.selectByExample(example);
            String mobile = null;
            TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
            tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomer.getId());

            List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);
            if (CollectionUtils.isNotEmpty(tCustomerPhoneInfoList)) {
                mobile = tCustomerPhoneInfoList.get(0).getPhoneNumber();
            } else {// 没有跟风控获取
                log.warn("在TCustomerPhoneInfo推送的鲲鲤推送的M0手机信息为空：{}", JSONObject.toJSONString(ctb));

                UserApplyInfoReq userApplyInfoReq = UserApplyInfoReq.builder().uid(tCustomerInfoExts.get(0).getUid()).build();

                List<UserApplyInfoResp> userApplyInfoResps = personService.getUserApplyInfo(userApplyInfoReq);

                if (CollectionUtils.isEmpty(userApplyInfoResps)) {
                    log.error("在personas推送的客户手机信息为空：{}", JSONObject.toJSONString(ctb));
                } else {
                    mobile = userApplyInfoResps.get(0).getAuditMobile();
                }
            }


            CustomerExceedInfo customerExceedInfo = orderInfoService.getPushCustT0Info(tCustomerInfoExts.get(0).getUid());

            // 应还金额为0，就停止催收
            if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                tempCollectionTaskBatch.add(ctb);
                ctb.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                reminderTaskBatchMapper.updateByPrimaryKeySelective(ctb);
                continue;
            } else {
                delegateAmount = customerExceedInfo.getLeftAmount().doubleValue();
                overdueAmount = customerExceedInfo.getLeftAmount().doubleValue();
            }

            //4.1 本人基础信息
            ImportCaseBaseInfoReq.CaseBaseInfoVo.RobotCaseVo robotCaseVo =
                    ImportCaseBaseInfoReq.CaseBaseInfoVo.RobotCaseVo
                            .builder()
                            .name(tCustomer.getName())
                            .age(tCustomer.getAge())
                            .gender((tCustomer.getGender() == null || tCustomer.getGender() == 527) ? "男" : "女")
                            .mobile(mobile)
                            .loanInstitutions("还呗") //贷款机构
                            .overdueAmount(overdueAmount) //逾期总额
                            .delegateAmount(delegateAmount) //委托金额
                            .loanProductName("还呗") //借款产品名称
                            .totalPenalty(0.0) //罚滞总额
                            .overdueDates(0) //逾期天数（1 代表1天）
                            .idNo(ctb.getCertCode())
                            .build();

            //4.2 案件本人的通讯录等联系人信息
            List<ImportCaseBaseInfoReq.CaseBaseInfoVo.PropertyContactVo> propertyContactVoList = new ArrayList<ImportCaseBaseInfoReq.CaseBaseInfoVo.PropertyContactVo>();
            propertyContactVoList.add(ImportCaseBaseInfoReq.CaseBaseInfoVo.PropertyContactVo
                    .builder()
                    .name(robotCaseVo.getName())
                    .detail(robotCaseVo.getMobile())
                    .type("本人电话")
                    .remark("本人")
                    .build());

            //4.3 案件信息
            ImportCaseBaseInfoReq.CaseBaseInfoVo caseBaseInfoVo =
                    ImportCaseBaseInfoReq.CaseBaseInfoVo
                            .builder()
                            .aCaseId(ctb.getCusNo())
                            .caseVo(robotCaseVo)
                            .contactVoList(propertyContactVoList)
                            .build();

            if (configs.getSaveReqFlag() == 1) {
                try {
                    ColOutsourceTaskMock colOutsourceTaskMock = new ColOutsourceTaskMock();
                    colOutsourceTaskMock.setAcctUid(caseBaseInfoVo.getACaseId());
                    colOutsourceTaskMock.setEnterNumDate(Long.parseLong(DateUtils.convert2Str(new Date())));
                    colOutsourceTaskMock.setSourceId("KUNLI");
                    colOutsourceTaskMock.setType("old");
                    colOutsourceTaskMock.setUploadJson(JSON.toJSONString(caseBaseInfoVo));
                    colOutsourceTaskMockList.add(colOutsourceTaskMock);
                } catch (Exception e) {
                    log.error("colOutsourceTaskMock={}", e);
                }
            }
            //数据封装到list
            caseBaseInfoList.add(caseBaseInfoVo);
        }

        if (CollectionUtil.isNotEmpty(colOutsourceTaskMockList)) {
            try {
                colOutsourceTaskMockMapper.batchInsert(colOutsourceTaskMockList);
            } catch (Exception e) {
                log.error("colOutsourceTaskMock batchInsert ={}", e);
            }
        }

        ReminderTaskConf.OutSourceConf outSourceConf = configs.getReminderTaskConf().getOutSourceConfMap().get(param.getOutSourceId());

        //3、案件设置信息
        ImportCaseBaseInfoReq.RobotCaseSettingVo robotCaseSettingVo
                = ImportCaseBaseInfoReq.RobotCaseSettingVo
                .builder()
                //可发送模板的类型：‘0’，短信；‘1’语音和短信
                .sendType(1)
                //计划催收天数
                .planDays(1)
                //最高减免 传1，为1%
                .planDiscount(0)
                //可催收对象-对本人催收：0，否；1是
                .isSendObjectSelf(1)
                //可催收对象-对直系催收：0，否；1是
                .isSendObjectDirect(0)
                //可催收对象-对非直系催收：0，否；1是
                .isSendObjectNoDirect(0)
                //可催收对象-对直系催收：0，否；1是
                .isSendObjectLoseRepair(0)
                //是否立即发送：0，否("1)1,是
                .isSendNow(1)
                .groupId(outSourceConf.getGroupId())
                //发送的模板id，预提醒不用传
//                .templateId(outSourceConf.getTemplateId())
                //是否将【templateId】对应的模板立即发送给所有本人：0，否，1是
                .isSendAllSelf(1)
                .build();

        if (CollectionUtils.isNotEmpty(tempCollectionTaskBatch)) {
            reminderTaskBatchList.removeAll(tempCollectionTaskBatch);
        }

        return ImportCaseBaseInfoReq
                .builder()
                .caseBaseInfoList(caseBaseInfoList)//记录案件详细的信息
                .caseSettingVo(robotCaseSettingVo)//案件设置信息
                .build();
    }

    private ImportCaseBaseInfoReq getAresImportCaseBaseInfoReq(List<ReminderTaskBatch> reminderTaskBatchList, ReminderTaskBatchBo param) {

        // 需要清理的无效用户
        List<ReminderTaskBatch> tempCollectionTaskBatch = Lists.newArrayList();

        //4、记录案件详细的信息
        List<ImportCaseBaseInfoReq.CaseBaseInfoVo> caseBaseInfoList = new ArrayList<>();
        List<ColOutsourceTaskMock> colOutsourceTaskMockList = new ArrayList<>();
        for (ReminderTaskBatch ctb : reminderTaskBatchList) {
            Double overdueAmount = ctb.getOverdueAmount().doubleValue();
            Double delegateAmount = ctb.getOverdueAmount().doubleValue();
            /**
             * 所需数据源
             */

            UserApplyInfoReq userApplyInfoReq;
            String caseUid = caseInfoService.getCaseUid(ctb.getCusNo());
            if (!StringUtils.isEmpty(caseUid)) {
                userApplyInfoReq = UserApplyInfoReq.builder().uid(caseUid).build();
            } else {
                log.warn("AI推送查询uid异常，客户号：{}", ctb.getCusNo());
                ctb.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                reminderTaskService.update(ctb);
                continue;
            }

            List<UserApplyInfoResp> userApplyInfoResps = personService.getUserApplyInfo(userApplyInfoReq);
            if(CollectionUtils.isEmpty(userApplyInfoResps)){
                log.warn("AI推送查询uid异常，客户号：{}", ctb.getCusNo());
                continue;
            }
            UserApplyInfoResp userApplyInfoResp = userApplyInfoResps.get(0);
            String mobile = userApplyInfoResp.getMobile();


            CustomerExceedInfo customerExceedInfo = orderInfoService.getPushCustT0Info(userApplyInfoResp.getUid());
            log.info("客户M0应还金额leftAmount:{}",customerExceedInfo.getLeftAmount().toString());
            // 应还金额为0，就停止催收
            if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                tempCollectionTaskBatch.add(ctb);
                ctb.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                reminderTaskBatchMapper.updateByPrimaryKeySelective(ctb);
                continue;
            } else {
                delegateAmount = customerExceedInfo.getLeftAmount().doubleValue();
                overdueAmount = customerExceedInfo.getLeftAmount().doubleValue();
            }

            //4.1 本人基础信息
            ImportCaseBaseInfoReq.CaseBaseInfoVo.RobotCaseVo robotCaseVo =
                    ImportCaseBaseInfoReq.CaseBaseInfoVo.RobotCaseVo
                            .builder()
                            .name(userApplyInfoResp.getName())
//                            .age(customerResp.getAge())
                            .gender((StringUtils.equalsIgnoreCase(userApplyInfoResps.get(0).getSex(),"男")) ? "男" : "女")
                            .mobile(mobile)
                            .loanInstitutions("还呗") //贷款机构
                            .overdueAmount(overdueAmount) //逾期总额
                            .delegateAmount(delegateAmount) //委托金额
                            .loanProductName("还呗") //借款产品名称
                            .totalPenalty(0.0) //罚滞总额
                            .overdueDates(0) //逾期天数（1 代表1天）
                            .idNo(ctb.getCertCode())
                            .build();

            //4.2 案件本人的通讯录等联系人信息
            List<ImportCaseBaseInfoReq.CaseBaseInfoVo.PropertyContactVo> propertyContactVoList = new ArrayList<ImportCaseBaseInfoReq.CaseBaseInfoVo.PropertyContactVo>();
            propertyContactVoList.add(ImportCaseBaseInfoReq.CaseBaseInfoVo.PropertyContactVo
                    .builder()
                    .name(robotCaseVo.getName())
                    .detail(robotCaseVo.getMobile())
                    .type("本人电话")
                    .remark("本人")
                    .build());

            //4.3 案件信息
            ImportCaseBaseInfoReq.CaseBaseInfoVo caseBaseInfoVo =
                    ImportCaseBaseInfoReq.CaseBaseInfoVo
                            .builder()
                            .aCaseId(ctb.getCusNo())
                            .caseVo(robotCaseVo)
                            .contactVoList(propertyContactVoList)
                            .build();

//            if (configs.getSaveReqFlag() == 1) {
//                try {
//                    ColOutsourceTaskMock colOutsourceTaskMock = new ColOutsourceTaskMock();
//                    colOutsourceTaskMock.setAcctUid(caseBaseInfoVo.getACaseId());
//                    colOutsourceTaskMock.setEnterNumDate(Long.parseLong(DateUtils.convert2Str(new Date())));
//                    colOutsourceTaskMock.setSourceId("KUNLI");
//                    colOutsourceTaskMock.setType("old");
//                    colOutsourceTaskMock.setUploadJson(JSON.toJSONString(caseBaseInfoVo));
//                    colOutsourceTaskMockList.add(colOutsourceTaskMock);
//                } catch (Exception e) {
//                    log.error("colOutsourceTaskMock={}", e);
//                }
//            }
            //数据封装到list
            caseBaseInfoList.add(caseBaseInfoVo);
        }

        if (CollectionUtil.isNotEmpty(colOutsourceTaskMockList)) {
            try {
                colOutsourceTaskMockMapper.batchInsert(colOutsourceTaskMockList);
            } catch (Exception e) {
                log.error("colOutsourceTaskMock batchInsert ={}", e);
            }
        }

        ReminderTaskConf.OutSourceConf outSourceConf = configs.getReminderTaskConf().getOutSourceConfMap().get(param.getOutSourceId());

        //3、案件设置信息
        ImportCaseBaseInfoReq.RobotCaseSettingVo robotCaseSettingVo
                = ImportCaseBaseInfoReq.RobotCaseSettingVo
                .builder()
                //可发送模板的类型：‘0’，短信；‘1’语音和短信
                .sendType(1)
                //计划催收天数
                .planDays(1)
                //最高减免 传1，为1%
                .planDiscount(0)
                //可催收对象-对本人催收：0，否；1是
                .isSendObjectSelf(1)
                //可催收对象-对直系催收：0，否；1是
                .isSendObjectDirect(0)
                //可催收对象-对非直系催收：0，否；1是
                .isSendObjectNoDirect(0)
                //可催收对象-对直系催收：0，否；1是
                .isSendObjectLoseRepair(0)
                //是否立即发送：0，否("1)1,是
                .isSendNow(1)
                .groupId(outSourceConf.getGroupId())
                //发送的模板id，预提醒不用传
//                .templateId(outSourceConf.getTemplateId())
                //是否将【templateId】对应的模板立即发送给所有本人：0，否，1是
                .isSendAllSelf(1)
                .build();

        if (CollectionUtils.isNotEmpty(tempCollectionTaskBatch)) {
            reminderTaskBatchList.removeAll(tempCollectionTaskBatch);
        }

        return ImportCaseBaseInfoReq
                .builder()
                .caseBaseInfoList(caseBaseInfoList)//记录案件详细的信息
                .caseSettingVo(robotCaseSettingVo)//案件设置信息
                .build();
    }

    @Override
    public void updateOutsourceData(List<ReminderTaskBatch> data, ReminderTaskBatchBo taskBatchBo) {
        updateCaseV2(data, taskBatchBo);
    }

    /**
     * @author changyong
     * @date 2019/4/10 | 3:42 PM
     * @Description: 分批处理案件
     * @param:
     * @return:
     */
    public void updateCaseV2(List<ReminderTaskBatch> collectionTaskBatchList, ReminderTaskBatchBo ydmTaskBatchBo) {

        List<ReminderTaskBatch> result = Lists.newArrayList();

        UpdateCaseReq req = new UpdateCaseReq();

        ReminderTaskConf.OutSourceConf outSourceConf = configs.getReminderTaskConf().getOutSourceConfMap().get(ydmTaskBatchBo.getOutSourceId());
        Integer overdueHour = outSourceConf.getOverdueHour();
        //1、1  停催
        List<UpdateCaseReq.Case> list = new ArrayList<UpdateCaseReq.Case>();

        for (ReminderTaskBatch reminderTaskBatch : collectionTaskBatchList) {
            UpdateCaseReq.Case caseReq = UpdateCaseReq.Case
                    .builder()
                    .batchNo(reminderTaskBatch.getBatchNo())
                    .caseId(reminderTaskBatch.getCusNo())
                    .build();
            try {
                CustomerExceedInfo customerExceedInfo;
                String caseUid = caseInfoService.getCaseUid(reminderTaskBatch.getCusNo());
                if (!StringUtils.isEmpty(caseUid)) {
                    customerExceedInfo = orderInfoService.getPushCustT0Info(caseUid);
                    log.info("AI推送更新还款金额，客户号：{}，还款金额:{}", reminderTaskBatch.getCusNo(),customerExceedInfo.getLeftAmount().toString());
                } else {
                    log.warn("AI推送查询uid异常，客户号：{}", reminderTaskBatch.getCusNo());
                    reminderTaskBatch.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                    reminderTaskService.update(reminderTaskBatch);
                    continue;
                }

                // 应还金额为0，就停止催收
                if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                    caseReq.setCaseStatus("核实还款");
                    reminderTaskBatch.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE.toString());
                    reminderTaskBatch.setEndDate(new Date());
                    reminderTaskBatch.setRepAmt(new BigDecimal("0"));
                } else {
                    caseReq.setOverdueAmount(customerExceedInfo.getLeftAmount().toString());

                    reminderTaskBatch.setRepAmt(customerExceedInfo.getLeftAmount());
                    reminderTaskBatch.setStatus(CollectionTaskBatchStatusEnum.UPDATE_CASE.toString());
                }

            } catch (Exception e) {
                reminderTaskBatch.setStatus(CollectionTaskBatchStatusEnum.UPDATE_CASE.toString());
                log.error("鲲鲤M0案件异常：{}", JSONObject.toJSONString(reminderTaskBatch), e);
            }
            list.add(caseReq);

            result.add(reminderTaskBatch);
        }

        req.setCases(list);

        //1、2 更新
        log.info("更新前数据before:{}",JSON.toJSONString(req));
        UpdateCaseResp res = ydmDelegator.updateCase(req);
        log.info("更新后数据after:{}",JSON.toJSONString(res));
        if (res.isSuccess()) {

            // 更新成功处理他们的状态
            for (ReminderTaskBatch reminderTaskBatch : result) {
                reminderTaskBatch.setCreatedAt(null);
                reminderTaskBatch.setUpdatedAt(null);
                reminderTaskBatchMapper.updateByPrimaryKeySelective(reminderTaskBatch);
            }

        }else {
            log.error("调取鲲鲤M0停催接口异常：" + JSONObject.toJSONString(res));
        }

    }

}
