package cn.caijiajia.collection.service.batch;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.collection.amque.domain.*;
import cn.caijiajia.collection.amque.mapper.TCustomerInfoExtMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerPhoneInfoMapper;
import cn.caijiajia.collection.bo.CustomerExceedInfo;
import cn.caijiajia.collection.bo.reminder.ReminderTaskBatchBo;
import cn.caijiajia.collection.common.constant.CollectionTaskBatchStatusEnum;
import cn.caijiajia.collection.common.constant.ReminderTaskStatusEnum;
import cn.caijiajia.collection.common.req.yundianmao.ImportCaseBaseInfoReq;
import cn.caijiajia.collection.common.req.yundianmao.UpdateCaseReq;
import cn.caijiajia.collection.common.resp.yundianmao.GetTokenResp;
import cn.caijiajia.collection.common.resp.yundianmao.ImportCaseBaseInfoResp;
import cn.caijiajia.collection.common.resp.yundianmao.UpdateCaseResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.ReminderTaskConf;
import cn.caijiajia.collection.configuration.SleepTime;
import cn.caijiajia.collection.delegator.YdmDelegator;
import cn.caijiajia.collection.domain.ReminderTaskBatch;
import cn.caijiajia.collection.domain.ReminderTaskBatchExample;
import cn.caijiajia.collection.mapper.ReminderTaskBatchMapper;
import cn.caijiajia.collection.service.OrderInfoService;
import cn.caijiajia.collection.service.PersonService;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.msg.RepayApplyResultMsg;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;


/**
 * @Auther: changyong
 * @Date: 2018/5/7 16:57
 * @Description: 推送外包数据
 */
@Service
@Slf4j
public class ReminderTaskService {

    @Autowired
    private ReminderTaskBatchMapper reminderTaskBatchMapper;

    @Autowired
    private TCustomerMapper tCustomerMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private OrderInfoService orderInfoService;

    @Autowired
    private TCustomerInfoExtMapper tCustomerInfoExtMapper;

    @Autowired
    private YdmDelegator ydmDelegator;

    @Autowired
    private TCustomerPhoneInfoMapper tCustomerPhoneInfoMapper;

    @Autowired
    private PersonService personService;

    /**
     * @auther: changyong
     * @date: 2018/5/9 下午4:04
     * @Description: 查询上传同步的task
     */
    public List<ReminderTaskBatch> getUploadedBatchData(BatchData<ReminderTaskBatch, ReminderTaskBatchBo> batchData) {

        ReminderTaskBatchBo reminderTaskBatchBo = batchData.getParam();

        //查询部分还款的和刚上传的
        List<String> status = new ArrayList<>();
        status.add(ReminderTaskStatusEnum.UPDATE_CASE.name());
        status.add(ReminderTaskStatusEnum.UPLOADED.name());
        status.add(ReminderTaskStatusEnum.UPDATE_CASE_PART_TRADE.name());

        List<ReminderTaskBatch> data = batchData.getData();
//        log.info("历史数据是{}",JSONObject.toJSONString(data));
        // 先获取分页处理的临界id
        // 上次处理的数据不为空，这次查询的临界值则为上次的最大id
        // 上次处理的数据为空，这次查询的临界值则为当前批次号的最小id
        Long criticalId = CollectionUtils.isNotEmpty(data)
                ? data.get(data.size() - 1).getId()
                : reminderTaskBatchMapper.getMinIdByBatchNo(reminderTaskBatchBo.getBatchNo()) - 1;

        ReminderTaskBatchExample example = new ReminderTaskBatchExample();
        example.setOrderByClause("id ASC LIMIT " + configs.getReminderTaskConf().getUpdateLimit());
        ReminderTaskBatchExample.Criteria criteria = example.createCriteria();
        criteria.andBatchNoEqualTo(reminderTaskBatchBo.getBatchNo())
                .andStatusIn(status)
                .andIdGreaterThan(criticalId);

        return reminderTaskBatchMapper.selectByExample(example);
    }

    /**
     * @auther: changyong
     * @date: 2018/5/10 下午8:09
     * @Description: 因为过期停催
     */
    public void stopCase(ReminderTaskBatch collectionTaskBatch) {

        UpdateCaseReq req = new UpdateCaseReq();

        //1、1  停催
        List<UpdateCaseReq.Case> list = new ArrayList<UpdateCaseReq.Case>();

        UpdateCaseReq.Case caseReq = UpdateCaseReq.Case
                .builder()
                .batchNo(collectionTaskBatch.getBatchNo())
                .caseId(collectionTaskBatch.getCusNo())
                .build();

        if (ReminderTaskStatusEnum.STOP_CASE_BY_OVERDUE.toString()
                .equals(collectionTaskBatch.getStatus())) {//过期停催
            caseReq.setCaseStatus("停催");
        } else if (ReminderTaskStatusEnum.STOP_CASE_BY_TRADE.toString()
                .equals(collectionTaskBatch.getStatus())) {
            caseReq.setCaseStatus("核实还款");
        }

        list.add(caseReq);

        req.setCases(list);

        //1、2 更新
        UpdateCaseResp res = ydmDelegator.updateCase(req);

        if (res.isSuccess()) {
            ReminderTaskBatch update = new ReminderTaskBatch();
            update.setId(collectionTaskBatch.getId());
            update.setStatus(collectionTaskBatch.getStatus());
            update.setEndDate(new Date());
            update.setRepAmt(new BigDecimal("0"));

            reminderTaskBatchMapper.updateByPrimaryKeySelective(update);
        } else {
            log.warn("调取鲲鲤M0更新接口异常：" + JSONObject.toJSONString(res));
        }

    }

    private void updateCaseByPlanInfo(ReminderTaskBatch collectionTaskBatch) {
        UpdateCaseReq.Case caseReq = UpdateCaseReq.Case
                .builder()
                .batchNo(collectionTaskBatch.getBatchNo())
                .caseId(collectionTaskBatch.getCusNo())
//                                .caseStatus("推送返回的更新参数值")
                .overdueAmount(collectionTaskBatch.getRepAmt().toPlainString())
                .build();

        //  通知云电猫停催的list
        List<UpdateCaseReq.Case> list = new ArrayList<UpdateCaseReq.Case>();
        list.add(caseReq);
        UpdateCaseReq req = new UpdateCaseReq();
        req.setCases(list);
        UpdateCaseResp res = ydmDelegator.updateCase(req);

        if (res.isSuccess()) {
            ReminderTaskBatch updateRecord = new ReminderTaskBatch();
            updateRecord.setRepAmt(collectionTaskBatch.getRepAmt());
            updateRecord.setId(collectionTaskBatch.getId());
            updateRecord.setStatus(ReminderTaskStatusEnum.UPDATE_CASE.toString());
            reminderTaskBatchMapper.updateByPrimaryKeySelective(updateRecord);
        } else  {
            log.warn("调取云鲲鲤M0更新接口异常：" + JSONObject.toJSONString(res));
        }

    }

    public void uploadTaskToYdmV2(ReminderTaskBatch reminderTaskBatch) {

        if (reminderTaskBatch != null) {//有在init的数据，就上传
            //3、调取云电猫上传接口，上传数据
            //3.1 封装请求参数
            ImportCaseBaseInfoReq importCaseReq = getImportCaseBaseInfoReq(reminderTaskBatch);

            if (CollectionUtils.isNotEmpty(importCaseReq.getCaseBaseInfoList())) {
                //3.2 获取令牌 token
                GetTokenResp getTokenResp = ydmDelegator.getToken();

                importCaseReq.setToken(getTokenResp.getData());
                importCaseReq.setBatchToken(reminderTaskBatch.getBatchNo());

                //3.4 调取上传接口
                ImportCaseBaseInfoResp importCaseBaseInfoResp = ydmDelegator.importCase(importCaseReq);
                //4、处理结果
                // 重复推送的案件处理
                List<Long> reCaseId = Lists.newArrayList();
                try {
                    ImportCaseBaseInfoResp.DataResp dataResp = importCaseBaseInfoResp.getData();
                    if (dataResp != null) {
                        Map<String, String> errorMsg = dataResp.getErrorMsg();
                        if (errorMsg != null && errorMsg.size() > 0) {
                            Iterator<String> iterator = errorMsg.keySet().iterator();
                            while (iterator.hasNext()) {
                                try {
                                    String next = iterator.next();
                                    log.warn("鲲鲤推送的提醒新案件失败：{}，{}", next, errorMsg.get(next));
                                    if ("同一个批次录入的案件进件号重复".equals(errorMsg.get(next))) {
                                        reCaseId.add(Long.parseLong(next));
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
                    //更新批次状态
                    reminderTaskBatch.setStatus(CollectionTaskBatchStatusEnum.UPLOADED.name());
                    reminderTaskBatch.setUploadAt(new Date());

                    reminderTaskBatchMapper.updateByPrimaryKeySelective(reminderTaskBatch);
                } else {
                    log.warn("鲲鲤推送的M0上传数据异常：{}", JSONObject.toJSONString(importCaseBaseInfoResp));
                }

                // 有重复推送的案件处理掉
                if (CollectionUtils.isNotEmpty(reCaseId)) {
                    if (reCaseId.contains(reminderTaskBatch.getCaseId())) {
                        //更新批次状态
                        reminderTaskBatch.setStatus(CollectionTaskBatchStatusEnum.UPLOADED.name());
                        reminderTaskBatch.setUploadAt(new Date());
                        reminderTaskBatchMapper.updateByPrimaryKeySelective(reminderTaskBatch);
                    }
                }

            } else {
                log.warn("鲲鲤推送的M0上传数据为空");
            }

        }

    }

    private ImportCaseBaseInfoReq getImportCaseBaseInfoReq(ReminderTaskBatch reminderTaskBatch) {

        // 需要清理的无效用户
        List<ReminderTaskBatch> tempCollectionTaskBatch = Lists.newArrayList();

        //4、记录案件详细的信息
        List<ImportCaseBaseInfoReq.CaseBaseInfoVo> caseBaseInfoList = new ArrayList<>();
        /**
         * 所需数据源
         */
        //客户信息
        TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(reminderTaskBatch.getCustId());
        if (tCustomer == null) {
            tempCollectionTaskBatch.add(reminderTaskBatch);
            log.warn("鲲鲤推送的M0客户信息为空：{}", JSONObject.toJSONString(reminderTaskBatch));
            reminderTaskBatch.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
            reminderTaskBatchMapper.updateByPrimaryKeySelective(reminderTaskBatch);
            return null;
        }
        //客户电话信息 is_cell_phone="Y"and is_default="Y" and is_available="Y"and is_deleted='N'
        TCustomerPhoneInfoExample example = new TCustomerPhoneInfoExample();
        example.createCriteria()
                .andCustIdEqualTo(reminderTaskBatch.getCustId())
                .andIsCellPhoneEqualTo("Y")
                .andIsDefaultEqualTo("Y")
                .andIsAvailableEqualTo("Y")
                .andIsDeletedEqualTo("N");
        List<TCustomerPhoneInfo> tCustomerPhoneInfoList = tCustomerPhoneInfoMapper.selectByExample(example);
        String mobile = null;
        if (CollectionUtils.isNotEmpty(tCustomerPhoneInfoList)) {
            mobile = tCustomerPhoneInfoList.get(0).getPhoneNumber();
        } else {// 没有跟风控获取
            log.warn("在TCustomerPhoneInfo推送的鲲鲤推送的M0手机信息为空：{}", JSONObject.toJSONString(reminderTaskBatch));

            TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
            tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomer.getId());

            List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);


            UserApplyInfoReq userApplyInfoReq = UserApplyInfoReq.builder().uid(tCustomerInfoExts.get(0).getUid()).build();

            List<UserApplyInfoResp> userApplyInfoResps = personService.getUserApplyInfo(userApplyInfoReq);

            if (CollectionUtils.isEmpty(userApplyInfoResps)) {
                log.error("在personas推送的客户手机信息为空：{}", JSONObject.toJSONString(reminderTaskBatch));
            } else {
                mobile = userApplyInfoResps.get(0).getAuditMobile();
            }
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
                        .overdueAmount(reminderTaskBatch.getOverdueAmount().doubleValue()) //逾期总额
                        .delegateAmount(reminderTaskBatch.getOverdueAmount().doubleValue()) //委托金额
                        .loanProductName("还呗") //借款产品名称
                        .totalPenalty(0.0) //罚滞总额
                        .overdueDates(0) //逾期天数（1 代表1天）
                        .idNo(reminderTaskBatch.getCertCode())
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
                        .aCaseId("" + reminderTaskBatch.getCaseId())
                        .caseVo(robotCaseVo)
                        .contactVoList(propertyContactVoList)
                        .build();

        //数据封装到list
        caseBaseInfoList.add(caseBaseInfoVo);

        ReminderTaskConf.OutSourceConf outSourceConf = configs.getReminderTaskConf().getOutSourceConfMap().get(reminderTaskBatch.getOutsourceId());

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
                //发送的模板id
//                .templateId(outSourceConf.getTemplateId())
                //是否将【templateId】对应的模板立即发送给所有本人：0，否，1是
                .isSendAllSelf(1)
                .build();

        return ImportCaseBaseInfoReq
                .builder()
                .caseBaseInfoList(caseBaseInfoList)//记录案件详细的信息
                .caseSettingVo(robotCaseSettingVo)//案件设置信息
                .build();
    }

    public void reminderM0V3(RepayApplyResultMsg repayApplyResultMsg) throws ParseException {

        RepayStatus status = repayApplyResultMsg.getStatus();
        if (CollectionUtils.isNotEmpty(repayApplyResultMsg.getStageOrderNoList())) {
            // 还款成功，过滤init状态的案件，已经推送的做还款操作
            if ("SUCCESS".equals(status.name())) {
                // 过滤init状态的案件，不再推送供应商
                ReminderTaskBatchExample example = new ReminderTaskBatchExample();
                example.createCriteria()
                        .andOrderNoIn(repayApplyResultMsg.getStageOrderNoList())
                        .andStatusEqualTo(ReminderTaskStatusEnum.INIT.name());
                ReminderTaskBatch record = new ReminderTaskBatch();
                record.setStatus(ReminderTaskStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                record.setEndDate(new Date());
                reminderTaskBatchMapper.updateByExampleSelective(record, example);

                // 已经推送kunli_99的案件，做还款操作，因为只有鲲鲤是接口推送，可以做到实时，其他的都是文件，无法实时
                List<String> statusList = new ArrayList<>();
                statusList.add(ReminderTaskStatusEnum.UPDATE_CASE.name());
                statusList.add(ReminderTaskStatusEnum.UPLOADED.name());
                statusList.add(ReminderTaskStatusEnum.UPDATE_CASE_PART_TRADE.name());
                ReminderTaskBatchExample exampleUpload = new ReminderTaskBatchExample();
                exampleUpload.createCriteria()
                        .andOrderNoIn(repayApplyResultMsg.getStageOrderNoList())
                        .andStatusIn(statusList)
                        .andOutsourceIdEqualTo("kunli_99");
                List<ReminderTaskBatch> collectionTaskBatchList = reminderTaskBatchMapper.selectByExample(exampleUpload);
                if (CollectionUtils.isNotEmpty(collectionTaskBatchList)) {
                    for (ReminderTaskBatch collectionTaskBatch : collectionTaskBatchList) {
                        CustomerExceedInfo customerExceedInfo = orderInfoService.getCusCurDayRepInfoNoPayoff(collectionTaskBatch.getOrderNo());

                        // 应还金额为0，就停止催收
                        if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                            collectionTaskBatch.setStatus(ReminderTaskStatusEnum.STOP_CASE_BY_TRADE.toString());
                            stopCase(collectionTaskBatch);
                        } else {
                            collectionTaskBatch.setRepAmt(customerExceedInfo.getLeftAmount());
                            updateCaseByPlanInfo(collectionTaskBatch);
                        }

                    }
                }


            } else {
                // 实时推送的只有99队列
                ReminderTaskBatchExample example = new ReminderTaskBatchExample();
                example.createCriteria()
                        .andOrderNoIn(repayApplyResultMsg.getStageOrderNoList())
                        .andStatusEqualTo(ReminderTaskStatusEnum.INIT.name())
                        .andOutsourceIdEqualTo("kunli_99");
                List<ReminderTaskBatch> collectionTaskBatchList = reminderTaskBatchMapper.selectByExample(example);
                if (CollectionUtils.isEmpty(collectionTaskBatchList)) {
                    return;
                }

                for (ReminderTaskBatch reminderTaskBatch : collectionTaskBatchList) {
                    // 到点了，就不处理消息了
                    ReminderTaskConf.OutSourceConf outSourceConf = configs.getReminderTaskConf().getOutSourceConfMap().get(reminderTaskBatch.getOutsourceId());
                    String stopMsgTimeStr = outSourceConf.getStopMsgTime();
                    String format = "HH:mm:ss";
                    SimpleDateFormat sf = new SimpleDateFormat(format);

                    Date stopMsgTime = new SimpleDateFormat(format).parse(stopMsgTimeStr);
                    Date curTime = new SimpleDateFormat(format).parse(sf.format(new Date()));

                    // 过了时间，就不处理消息了，直接批处理
                    long stopMsgTimeLong = stopMsgTime.getTime();
                    long curTimeLong = curTime.getTime();
                    if (curTimeLong >= stopMsgTimeLong) {
                        continue;
                    }

                    SleepTime sleepTime = configs.getSleepTime();
                    try {
                        Thread.sleep(sleepTime.getRepaySuccessForYdm());
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }

                    uploadTaskToYdmV2(reminderTaskBatch);
                }
            }


        }

    }

    public int update(ReminderTaskBatch taskBatch) {
        return reminderTaskBatchMapper.updateByPrimaryKeySelective(taskBatch);
    }

}
