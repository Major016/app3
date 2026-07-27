package cn.caijiajia.collection.service.pipeline.c2o.outsource;

import cn.caijiajia.collection.amque.domain.TCollectionTask;
import cn.caijiajia.collection.ares.domain.PlcCaseInfo;
import cn.caijiajia.collection.ares.domain.PlcCaseInfoExample;
import cn.caijiajia.collection.ares.mapper.PlcCaseInfoMapper;
import cn.caijiajia.collection.bo.CustomerExceedInfo;
import cn.caijiajia.collection.bo.c2o.C2OTaskBatchBo;
import cn.caijiajia.collection.collectionengine.domain.CollectionCaseInfo;
import cn.caijiajia.collection.common.constant.Col2OutsourceTaskStatusEnum;
import cn.caijiajia.collection.common.constant.CollectionTaskBatchStatusEnum;
import cn.caijiajia.collection.common.constant.DistributedLockConstant;
import cn.caijiajia.collection.common.req.yundianmao.ImportCaseBaseInfoReq;
import cn.caijiajia.collection.common.req.yundianmao.UpdateCaseReq;
import cn.caijiajia.collection.common.resp.yundianmao.GetBatchTokenResp;
import cn.caijiajia.collection.common.resp.yundianmao.GetTokenResp;
import cn.caijiajia.collection.common.resp.yundianmao.ImportCaseBaseInfoResp;
import cn.caijiajia.collection.common.resp.yundianmao.UpdateCaseResp;
import cn.caijiajia.collection.configuration.C2OParamConf;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectAiAssistCustomerDetailRoundoneDfMapper;
import cn.caijiajia.collection.delegator.FeignClientDelegator;
import cn.caijiajia.collection.delegator.YdmDelegator;
import cn.caijiajia.collection.domain.ColOutsourceTask;
import cn.caijiajia.collection.domain.ColOutsourceTaskExample;
import cn.caijiajia.collection.mapper.ColOutsourceTaskMapper;
import cn.caijiajia.collection.service.OrderInfoService;
import cn.caijiajia.collection.service.PersonService;
import cn.caijiajia.collection.service.batch.TCollectionTaskService;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.DesensitizedUtils;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

/**
 *
 * @author gufeng
 * @date 2021/5/26 | 10:33 AM
 *
 * @Description AI辅助
 */
@Component
@Slf4j
public class KunLiAssistTaskHandle extends AbstractOutSourceHandle {

    @Autowired
    private Configs configs;

    @Autowired
    TCollectionTaskService tCollectionTaskService;

    @Autowired
    private ColOutsourceTaskMapper colOutsourceTaskMapper;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private OrderInfoService orderInfoService;

    @Autowired
    private YdmDelegator ydmDelegator;

    @Autowired
    private PersonService personService;

    @Autowired
    private PlcCaseInfoMapper caseInfoMapper;

    @Autowired
    private AdsAppCollectAiAssistCustomerDetailRoundoneDfMapper customerDetailRoundoneDfMapper;


    @Override
    public int countC2OTask(C2OTaskBatchBo taskBo, C2OParamConf.OutSourceConf outSourceConf) {
        String dateStr = new DateTime(taskBo.getExecuteDate()).toString(DateUtils.YMD);
        long callRound = outSourceConf.getCallRound();
        return  customerDetailRoundoneDfMapper.countC2OManualTaskByDate(dateStr,callRound);
    }

    @Override
    public String getBatchNo(C2OTaskBatchBo taskBatchBo) {
        GetBatchTokenResp batchToken = ydmDelegator.getBatchToken();
        return batchToken.getData();
    }

    @Override
    public void saveTaskForCollection(TCollectionTask data, C2OTaskBatchBo param) {
        //redis锁
        String key =  DistributedLockConstant.C2O_SAVE_TASK_LOCK + data.getIsLongTerm();
        try {
            //开启锁，防止重复入库
            distributedLock.lock(key);
            //1、查询客户信息
            ColOutsourceTask batch = buildColOutsourceManualTaskInfo(data);
            ColOutsourceTaskExample example = new ColOutsourceTaskExample();
            example.createCriteria()
                    .andCusNoEqualTo(batch.getCusNo())
                    .andBatchNoEqualTo(param.getBatchNo());
            List<ColOutsourceTask> colOutsourceTaskList = colOutsourceTaskMapper.selectByExample(example);

            //不存在则入库
            if (CollectionUtils.isEmpty(colOutsourceTaskList)) {
                batch.setBatchNo(param.getBatchNo());
                batch.setOutsourceId(param.getOutSourceId());
                batch.setStrategyCode(param.getStrategyCode());
                colOutsourceTaskMapper.insertSelective(batch);
            }
        } catch (Exception e) {
            log.warn("外包[鲲鲤]推送-AI辅助数据异常：{}", JSONObject.toJSONString(data), e);
        } finally {
            //释放锁
            distributedLock.unlock(key);
        }
    }

    @Override
    public void saveDataToCollection(CollectionCaseInfo collectionCaseInfo, C2OTaskBatchBo param) {
    }



    private ColOutsourceTask buildColOutsourceManualTaskInfo(TCollectionTask data) {
        ColOutsourceTask batch = new ColOutsourceTask();
        batch.settCollectionTaskId(data.getId());
        batch.setCaseId(data.getId());
        batch.setCustId(data.getId());
        batch.setCusNo(data.getIsLongTerm());
        try {
            PlcCaseInfoExample caseExample = new PlcCaseInfoExample();
            caseExample.createCriteria().andCaseNumberEqualTo(data.getIsLongTerm());
            List<PlcCaseInfo> plcCaseInfos = caseInfoMapper.selectByExample(caseExample);
            PlcCaseInfo plcCaseInfo = plcCaseInfos.get(0);
            String caseUid = plcCaseInfo.getUid();
            ColOutsourceTaskExample example = new ColOutsourceTaskExample();
            example.createCriteria().andCusNoEqualTo(data.getIsLongTerm()).andCertCodeIsNotNull();
            List<ColOutsourceTask> collectionTaskBatches = colOutsourceTaskMapper.selectByExample(example);
            if (collectionTaskBatches != null && collectionTaskBatches.size() > 0) {
                batch.setCertCode(collectionTaskBatches.get(0).getCertCode());
            } else {
                List<UserApplyInfoResp> userInfoList = FeignClientDelegator.doDelegate(
                        () -> personService.getUserApplyInfo(UserApplyInfoReq.builder().uid(caseUid).build()),
                        "根据uid查询用户申请信息",
                        "collection:getUserApplyInfo:connectTimeout",
                        "collection:getUserApplyInfo:readTimeout");
                if (CollectionUtils.isNotEmpty(userInfoList)) {
                    UserApplyInfoResp userApplyInfoResp = userInfoList.get(0);
                    batch.setCertCode(DesensitizedUtils.desensitization(userApplyInfoResp.getIdentificationNo()));
                }
            }
            CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(caseUid);
            if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                batch.setEndDate(new Date());
            } else {
                batch.setStatus(Col2OutsourceTaskStatusEnum.INIT.name());
            }
            batch.setTemplateId(data.getTemplateId());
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
            log.warn("外包[鲲鲤]推送-AI辅助数据异常：{}", JSONObject.toJSONString(data), e);
            batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_EXCEPTION.name());
            batch.setEndDate(new Date());
        }
        return batch;
    }


    @Override
    public void uploadAresData(List<ColOutsourceTask> collectionTaskBatchList, C2OTaskBatchBo param) {
        C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get(param.getOutSourceId());
        if (CollectionUtils.isNotEmpty(collectionTaskBatchList)) {//有在init的数据，就上传
            //3、调取云电猫上传接口，上传数据
            //3.1 封装请求参数
            ImportCaseBaseInfoReq importCaseReq = getImportCaseBaseInfoReq(collectionTaskBatchList, param);

            if (CollectionUtils.isNotEmpty(importCaseReq.getCaseBaseInfoList())) {
                //3.2 获取令牌 token
                GetTokenResp getTokenResp = ydmDelegator.getToken();

                importCaseReq.setToken(getTokenResp.getData());
                importCaseReq.setBatchToken(param.getBatchNo());

                //3.4 调取上传接口
                ImportCaseBaseInfoResp importCaseBaseInfoResp = ydmDelegator.importCase(importCaseReq);
                //4、处理结果
                // 重复推送的案件处理
                List<String> reCustId = Lists.newArrayList();
                try {
                    ImportCaseBaseInfoResp.DataResp dataResp = importCaseBaseInfoResp.getData();
                    if (dataResp != null) {
                        Map<String, String> errorMsg = dataResp.getErrorMsg();
                        if (errorMsg != null && errorMsg.size() > 0) {
                            Iterator<String> iterator = errorMsg.keySet().iterator();
                            while (iterator.hasNext()) {
                                try {
                                    String next = iterator.next();
                                    log.warn("云电猫更新案件失败：{}，{}", next, errorMsg.get(next));
                                    if ("同一个批次录入的案件进件号重复".equals(errorMsg.get(next))) {
                                        reCustId.add(next);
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
                    for (ColOutsourceTask batch : collectionTaskBatchList) {
                        //更新批次状态
                        batch.setStatus(CollectionTaskBatchStatusEnum.UPLOADED.name());
                        batch.setUploadAt(new Date());

                        colOutsourceTaskMapper.updateByPrimaryKeySelective(batch);
                    }
                } else {
                    log.error("云电猫上传数据异常：{}", JSONObject.toJSONString(importCaseBaseInfoResp));
                }

                // 有重复推送的案件处理掉
                if (CollectionUtils.isNotEmpty(reCustId)) {
                    for (ColOutsourceTask batch : collectionTaskBatchList) {
                        if (reCustId.contains(batch.getCusNo())) {
                            //更新批次状态
                            batch.setStatus(CollectionTaskBatchStatusEnum.UPLOADED.name());
                            batch.setUploadAt(new Date());
                            colOutsourceTaskMapper.updateByPrimaryKeySelective(batch);
                        }
                    }
                }

            } else {
                log.error("云电猫上传数据为空");
            }
        }
    }

    @Override
    public void uploadData(List<ColOutsourceTask> collectionTaskBatchList, C2OTaskBatchBo taskBatchBo) {

    }


    private ImportCaseBaseInfoReq getImportCaseBaseInfoReq(List<ColOutsourceTask> collectionTaskBatchList, C2OTaskBatchBo param) {
        // 需要清理的无效用户
        List<ColOutsourceTask> tempCollectionTaskBatch = Lists.newArrayList();
        Map<String, C2OParamConf.OutSourceConf> outSourceConfMap = configs.getC2OParamConf().getOutSourceConfMap();
        C2OParamConf.OutSourceConf outSourceConf = outSourceConfMap.get(param.getOutSourceId());
        //4、记录案件详细的信息
        List<ImportCaseBaseInfoReq.CaseBaseInfoVo> caseBaseInfoList = new ArrayList<>();
        uploadManual(collectionTaskBatchList,caseBaseInfoList,tempCollectionTaskBatch);
        //3、案件设置信息
        ImportCaseBaseInfoReq.RobotCaseSettingVo robotCaseSettingVo
                = ImportCaseBaseInfoReq.RobotCaseSettingVo
                .builder()
                //可发送模板的类型：‘0’，短信；‘1’语音和短信
                .sendType(1)
                //计划催收天数
                .planDays(outSourceConf.getPlanDays())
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
                //发送的模板id
                .templateId(outSourceConf.getTemplateId())
                // 鲲鲤的分组策略id
                .groupId(Long.valueOf(outSourceConf.getGroupId()))
                //是否将【templateId】对应的模板立即发送给所有本人：0，否，1是
                .isSendAllSelf(1)
                .build();

        if (CollectionUtils.isNotEmpty(tempCollectionTaskBatch)) {
            collectionTaskBatchList.removeAll(tempCollectionTaskBatch);
        }

        return ImportCaseBaseInfoReq
                .builder()
                .caseBaseInfoList(caseBaseInfoList)//记录案件详细的信息
                .caseSettingVo(robotCaseSettingVo)//案件设置信息
                .build();
    }

    @Override
    public void updateOutsourceData(List<ColOutsourceTask> data, C2OTaskBatchBo taskBatchBo) {
        if (CollectionUtils.isNotEmpty(data)) {
            List<ColOutsourceTask> result = Lists.newArrayList();

            UpdateCaseReq req = new UpdateCaseReq();

            //1、1  停催
            List<UpdateCaseReq.Case> list = new ArrayList<UpdateCaseReq.Case>();

            for (ColOutsourceTask collectionTaskBatch : data) {
                UpdateCaseReq.Case caseReq = UpdateCaseReq.Case
                        .builder()
                        .batchNo(collectionTaskBatch.getBatchNo())
                        .caseId(collectionTaskBatch.getCusNo())
                        .build();
                try {
                    String caseUid = caseInfoMapper.getCaseUid(collectionTaskBatch.getCusNo());
                    if (StringUtils.isEmpty(caseUid)) {
                        collectionTaskBatch.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.toString());
                        colOutsourceTaskMapper.updateByPrimaryKeySelective(collectionTaskBatch);
                        log.warn("案件异常，无客户信息：{}", JSONObject.toJSONString(collectionTaskBatch));
                        continue;
                    }
                    CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(caseUid);
                    // 应还金额为0，就停止催收
                    if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                        caseReq.setCaseStatus("核实还款");
                        collectionTaskBatch.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE.toString());
                        collectionTaskBatch.setEndDate(new Date());
                        collectionTaskBatch.setRepAmt(new BigDecimal("0"));
                    } else {
                        caseReq.setOverdueAmount(customerExceedInfo.getLeftAmount().toString());
                        try {
//                                collectionTaskBatch.setExceedDate(customerExceedInfo.getLongestExceedDate());
                            caseReq.setOverdueDates(DateUtils.daysOfTwo(new Date(), customerExceedInfo.getLongestExceedDate()));
                            collectionTaskBatch.setOverdueDates(DateUtils.daysOfTwo(new Date(), customerExceedInfo.getLongestExceedDate()));
                        } catch (Exception e) {
                        }
                        collectionTaskBatch.setRepAmt(customerExceedInfo.getLeftAmount());
                        collectionTaskBatch.setStatus(CollectionTaskBatchStatusEnum.UPDATE_CASE.toString());
                    }

                } catch (Exception e) {
                    collectionTaskBatch.setStatus(CollectionTaskBatchStatusEnum.UPDATE_CASE.toString());
                    log.error("案件异常：{}", JSONObject.toJSONString(collectionTaskBatch), e);
                }
                list.add(caseReq);

                result.add(collectionTaskBatch);
            }

            req.setCases(list);

            //1、2 更新
            UpdateCaseResp res = ydmDelegator.updateCase(req);

            if (res.isSuccess()) {

                // 更新成功处理他们的状态
                for (ColOutsourceTask collectionTaskBatch : result) {
                    collectionTaskBatch.setCreatedAt(null);
                    collectionTaskBatch.setUpdatedAt(null);
                    colOutsourceTaskMapper.updateByPrimaryKeySelective(collectionTaskBatch);
                }

            } else {
                log.error("调取云电猫停催接口异常：" + JSONObject.toJSONString(res));
            }
        }
    }

    private void uploadManual(List<ColOutsourceTask> collectionTaskBatchList,List<ImportCaseBaseInfoReq.CaseBaseInfoVo> caseBaseInfoList,List<ColOutsourceTask> tempCollectionTaskBatch){
        for (ColOutsourceTask ctb : collectionTaskBatchList) {
            String caseUid = caseInfoMapper.getCaseUid(ctb.getCusNo());
            if (StringUtils.isEmpty(caseUid)) {
                log.warn("AI推送查询uid异常，客户号：{}", ctb.getCusNo());
                ctb.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                colOutsourceTaskMapper.updateByPrimaryKeySelective(ctb);
                continue;
            }
            UserApplyInfoReq userApplyInfoReq = UserApplyInfoReq.builder().uid(caseUid).build();
//            UserApplyInfoReq userApplyInfoReq = UserApplyInfoReq.builder().uid(customerResp.getUid()).build();

            List<UserApplyInfoResp> userApplyInfoResps = personService.getUserApplyInfo(userApplyInfoReq);
            if(CollectionUtils.isEmpty(userApplyInfoResps)){
                log.warn("AI推送查询uid异常，客户号：{}", ctb.getCusNo());
                continue;
            }
            UserApplyInfoResp userApplyInfoResp = userApplyInfoResps.get(0);
            String customerMobile = userApplyInfoResp.getMobile();
            CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(caseUid);
            //4.1 本人基础信息
            ImportCaseBaseInfoReq.CaseBaseInfoVo.RobotCaseVo robotCaseVo =
                    ImportCaseBaseInfoReq.CaseBaseInfoVo.RobotCaseVo
                            .builder()
                            .name(userApplyInfoResp.getName())
//                            .age(dataHubTask.get)//年龄非必须
                            .gender(StringUtils.equalsIgnoreCase(userApplyInfoResp.getSex(),"男") ? "男" : "女")
                            .mobile(customerMobile)
                            .loanInstitutions("还呗") //贷款机构
                            .overdueAmount(customerExceedInfo.getLeftAmount().doubleValue()) //逾期总额
                            .delegateAmount(customerExceedInfo.getLeftAmount().doubleValue()) //委托金额
                            .loanProductName("还呗") //借款产品名称
                            .totalPenalty(0.0) //罚滞总额
                            .overdueDates(ctb.getOverdueDates()) //逾期天数（1 代表1天）
                            .idNo(DesensitizedUtils.desensitization(userApplyInfoResp.getIdentificationNo()))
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
                            .aCaseId("" + ctb.getCusNo())
                            .caseVo(robotCaseVo)
                            .contactVoList(propertyContactVoList)
                            .build();

            //数据封装到list
            caseBaseInfoList.add(caseBaseInfoVo);
        }
    }

}
