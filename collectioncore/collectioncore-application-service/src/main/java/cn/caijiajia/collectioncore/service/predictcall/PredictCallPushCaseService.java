package cn.caijiajia.collectioncore.service.predictcall;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectioncore.common.resp.PredictCallBlackListResultResp;
import cn.caijiajia.collectioncore.common.resp.PredictCallPushCase2YiXunResp;
import cn.caijiajia.collectioncore.domain.bo.PredictCallPushCaseContext;
import cn.caijiajia.collectioncore.domain.enums.ContactTypeEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallPushCaseInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallRoundStrategyConf;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallStopStrategyConf;
import cn.caijiajia.collectioncore.repository.PredictCallPushCaseInfoBoRepository;
import cn.caijiajia.collectioncore.repository.PredictCallRoundStrategyConfBoRepository;
import cn.caijiajia.collectioncore.repository.PredictCallStopStrategyConfBoRepository;
import cn.caijiajia.collectioncore.service.feign.AresFeignClient;
import cn.caijiajia.collectioncore.service.feign.EgressgatewayFeignClient;
import cn.caijiajia.collectioncore.util.FileUtil;
import cn.caijiajia.fundgwcommon.util.ObjectUtil;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;

import static cn.caijiajia.collectioncore.domain.enums.PredictCallPushCaseFailMsgEnum.BLACKLIST;
import static cn.caijiajia.collectioncore.domain.enums.PredictCallPushCaseFailMsgEnum.REPAY;
import static cn.caijiajia.collectioncore.domain.enums.PredictCallPushCaseFailMsgEnum.STOP_STRATEGY;
import static cn.caijiajia.collectioncore.domain.enums.PredictCallPushCaseStatusEnum.FILTERED;
import static cn.caijiajia.collectioncore.domain.enums.PredictCallPushCaseStatusEnum.PUSHING;
import static cn.caijiajia.collectioncore.domain.enums.PredictCallPushCaseStatusEnum.PUSH_FAIL;
import static cn.caijiajia.collectioncore.domain.enums.PredictCallPushCaseStatusEnum.PUSH_SUCCESS;
import static cn.caijiajia.collectioncore.domain.enums.PredictCallPushCaseStatusEnum.WAIT_PUSH;
import static cn.caijiajia.collectioncore.domain.enums.PredictCallStopStrategyTypeEnum.STOP_CUSTOMER;

@Service
@Slf4j
public class PredictCallPushCaseService {

    @Autowired
    private PredictCallPushCaseInfoBoRepository predictCallPushCaseInfoBoRepository;

    @Autowired
    private PredictCallRoundStrategyConfBoRepository predictCallRoundStrategyConfBoRepository;

    @Autowired
    private PredictCallStopStrategyConfBoRepository predictCallStopStrategyConfBoRepository;

    @Autowired
    private PredictCallStopStrategyService predictCallStopStrategyService;

    @Resource
    private TnqBillClientV2 tnqBillClientV2;

    @Resource
    private AresFeignClient aresFeignClient;

    @Resource
    private EgressgatewayFeignClient egressgatewayFeignClient;



    /**
     * 过滤推送案件
     */
    public void filterPushCase(PredictCallPushCaseInfo predictCallPushCaseInfo, PredictCallPushCaseContext predictCallPushCaseContext){
        String batchNo = predictCallPushCaseInfo.getBatchNo();
        String customerNo = predictCallPushCaseInfo.getCustomerNo();
        String phone = predictCallPushCaseInfo.getPhone();
        String activeFlag = predictCallPushCaseInfo.getActiveFlag();
        // 查询案件是否已还款
        TNQBillReqFeign billReq = new TNQBillReqFeign();
        billReq.setUid(predictCallPushCaseInfo.getUid());
        billReq.setRange("L");
        List<String> status = Lists.newArrayList("O", "T");
        billReq.setStatuses(status);
        TnqBillRespFeignV2 tnqBillRespFeignV2 = null;
        try {
            tnqBillRespFeignV2 = tnqBillClientV2.tnqBillV2(billReq);
        } catch (Exception e) {
            log.error("查询用户是否已还款失败,uid:{}", predictCallPushCaseInfo.getUid(), e);
        }
        if (tnqBillRespFeignV2 != null && CollectionUtils.isEmpty(tnqBillRespFeignV2.getLoanList())) {
            predictCallPushCaseInfoBoRepository.update(batchNo, customerNo, WAIT_PUSH.name(), FILTERED.name(), REPAY.getDesc());
        }
        // 判断案件号码是否是停呼号码或红警名单
        PredictCallBlackListResultResp resp = null;
        try {
            resp = aresFeignClient.getBlackListResult(customerNo, phone, predictCallPushCaseInfo.getContactType());
        } catch (Exception e) {
            log.error("查询用户是否黑名单失败，uid:{}", predictCallPushCaseInfo.getUid(), e);
        }
        if (resp != null && (resp.isRedPhone() || resp.isStopPhone())) {
            // 更新案件状态为已过滤，失败原因为黑名单
            predictCallPushCaseInfoBoRepository.updateByQueryIdAndStatus(predictCallPushCaseInfo.getId(),WAIT_PUSH.name(),FILTERED.name(), BLACKLIST.getDesc());
        }
        // 查询案件是否是停呼客户
        if (resp != null && resp.isStopCase()) {
            // 更新案件状态为已过滤，失败原因为黑名单
            predictCallPushCaseInfoBoRepository.update(batchNo, customerNo, WAIT_PUSH.name(), FILTERED.name(), BLACKLIST.getDesc());
        }
        String city="",roundCity="";
        if("Y".equals(activeFlag)){
            try {
                city = aresFeignClient.getZhuCuiCity(predictCallPushCaseInfo.getCustomerNo());//获取主催城市
            } catch (Exception e) {
                log.error("查询经办主催失败,uid:{}", predictCallPushCaseInfo.getUid(), e);
            }
            List<PredictCallRoundStrategyConf> list=predictCallRoundStrategyConfBoRepository.getRoundStrategyByRoundNumberAndStrategyCode(predictCallPushCaseInfo.getRoundNumber(),
                    predictCallPushCaseInfo.getStrategyCode());
            if(!ObjectUtil.isNull(list)){
                roundCity=list.get(0).getCity();
            }
            if(!ObjectUtil.isNull(city)&&!ObjectUtil.isNull(roundCity)){
                if(roundCity.contains(city)){//仅更新城市
                    log.info("更新城市：city:{},roundCity:{},customerNo:{}",city,roundCity,predictCallPushCaseInfo.getCustomerNo());
                    predictCallPushCaseInfoBoRepository.updateCity(predictCallPushCaseInfo.getId(),WAIT_PUSH.name(),city);
                }else {//活动是上海，主催是重庆
                    log.info("更新城市：city:{},roundCity:{},customerNo:{}",city,roundCity,predictCallPushCaseInfo.getCustomerNo());
                    predictCallPushCaseInfoBoRepository.updateCityAndStatus(predictCallPushCaseInfo.getId(),city,WAIT_PUSH.name());
                }
            }else {//有活动有城市，查不到主催城市(没主催，有主催没城市)
                log.info("更新城市：city:{},roundCity:{},customerNo:{}",city,roundCity,predictCallPushCaseInfo.getCustomerNo());
                predictCallPushCaseInfoBoRepository.updateCityAndStatus(predictCallPushCaseInfo.getId(),"",WAIT_PUSH.name());
            }
        }
        // 查询案件是否命中停催策略
        String phoneCode = null;
        try {
            phoneCode = aresFeignClient.getLatestPhoneCode(customerNo, phone);
        } catch (Exception e) {
            log.error("查询用户最新电话码失败,customerNo:{},phone:{}", customerNo, phone, e);
        }
        List<PredictCallStopStrategyConf> stopStrategyConfs = predictCallStopStrategyConfBoRepository.select(predictCallPushCaseInfo.getStrategyCode());
        // 执行停催策略
        String result = predictCallStopStrategyService.executeStopStrategy(phoneCode, stopStrategyConfs);
        if (StringUtils.isBlank(result)) {
            // 将案件放入推送队列中
            predictCallPushCaseContext.getPushQueue().add(predictCallPushCaseInfo);
        } else if (STOP_CUSTOMER.name().equals(result)) {
            log.info("预测外呼停呼客户过滤,customerNo:{}, 轮次号:{}, strategyCode:{}", customerNo, predictCallPushCaseInfo.getRoundNumber(), predictCallPushCaseInfo.getStrategyCode());
            predictCallPushCaseInfoBoRepository.update(batchNo, customerNo, WAIT_PUSH.name(), FILTERED.name(), STOP_STRATEGY.getDesc());
        } else {
            log.info("预测外呼停呼过滤,customerNo:{}, 轮次号:{}, strategyCode:{}", customerNo, predictCallPushCaseInfo.getRoundNumber(), predictCallPushCaseInfo.getStrategyCode());
            predictCallPushCaseInfoBoRepository.updateByQueryIdAndStatus(predictCallPushCaseInfo.getId(), WAIT_PUSH.name(),FILTERED.name(), STOP_STRATEGY.getDesc());
        }
    }


    /**
     * 构建推送文件
     *
     * @param predictCallPushCaseContext
     * @return
     */
    public File buildPushFile(PredictCallPushCaseContext predictCallPushCaseContext) {
        List<Long> pushCaseIds = predictCallPushCaseContext.getPushCaseIds();
        pushCaseIds.clear();
        ConcurrentLinkedQueue<PredictCallPushCaseInfo> pushQueue = predictCallPushCaseContext.getPushQueue();
        if(pushQueue.isEmpty()){
            return null;
        }
        List<Long> ids = pushQueue.stream().map(v -> v.getId()).collect(Collectors.toList());
        List<PredictCallPushCaseInfo> predictCallPushCaseInfos = predictCallPushCaseInfoBoRepository.findIds(ids);//predict_call_push_case_info
        pushQueue=predictCallPushCaseInfos.stream()
                .sorted(Comparator.comparing(PredictCallPushCaseInfo::getSortNumber))
                .collect(Collectors.toCollection(ConcurrentLinkedQueue::new));
        predictCallPushCaseContext.getPushQueue().clear();
        StringBuilder builder = new StringBuilder();
        long timestamps = System.currentTimeMillis();
        File file = new File("PDS_" + timestamps + ".csv");
        PredictCallPushCaseInfo caseInfo = null;
        try (FileWriter writer = new FileWriter(file)) {
            while ((caseInfo = pushQueue.poll()) != null) {
                builder.setLength(0);
                builder.append(caseInfo.getBatchNo()).append(",")
                        .append(caseInfo.getCustomerNo()).append(",")
                        .append(caseInfo.getUid()).append(",")
                        .append(caseInfo.getContId()).append(",")
                        .append(caseInfo.getPhone()).append(",")
                        .append(caseInfo.getContactType()).append(",")
                        .append(" ").append(",")
                        .append(ContactTypeEnum.getInstance(caseInfo.getContactType()).getSort()).append(",")
                        .append(caseInfo.getBizSerial()).append(",")
                        .append(caseInfo.getStrategyName()).append(",")
                        .append(caseInfo.getRoundNumber()).append(",")
                        .append(caseInfo.getSortNumber()).append(",")
                        .append(caseInfo.getCity()).append(",")
                        .append(caseInfo.getActiveFlag()).append(",")
                        .append("\t\n");
                writer.write(builder.toString());
                writer.flush();
                pushCaseIds.add(caseInfo.getId());
            }
        } catch (IOException e) {
            log.error("预测外呼推送案件写文件异常");
            return null;
        }
        // 更新案件状态为推送中
        if(!CollectionUtils.isEmpty(pushCaseIds)){
            predictCallPushCaseInfoBoRepository.update(pushCaseIds, PUSHING.name(), "");
        }
        return file;
    }
    /**
     * 推送文件
     * @param file
     * @return
     */
    public PredictCallPushCase2YiXunResp pushCase(File file){
        // 调用亿讯接口推送文件
        PredictCallPushCase2YiXunResp resp = null;
        try {
            resp = JSON.parseObject(egressgatewayFeignClient.pushPredictCallCase2YiXun(FileUtil.fileToMultipartFile(file)), PredictCallPushCase2YiXunResp.class);
        } catch (Exception e) {
            log.error("预测外呼推送案件至亿讯异常", e);
        }
        return resp;
    }


    /**
     * 推送完文件的后置处理
     *
     * @param predictCallPushCaseContext
     * @param resp
     * @param file
     */
    public void postPushCase(PredictCallPushCaseContext predictCallPushCaseContext, PredictCallPushCase2YiXunResp resp, File file) {
        String status = PUSH_FAIL.name();
        String failMsg = "";
        if (resp == null) {
            failMsg = "预测外呼推送案件推送亿讯异常";
        } else if (!"0".equals(resp.getResult())) {
            failMsg = resp.getMessage();
        } else {
            status = PUSH_SUCCESS.name();
        }
        List<Long> pushCaseIds = predictCallPushCaseContext.getPushCaseIds();
        if (!CollectionUtils.isEmpty(pushCaseIds)) {
            predictCallPushCaseInfoBoRepository.update(pushCaseIds, status, failMsg);
        }
        if (file.exists()) {
            Path path = Paths.get(file.getAbsolutePath());
            try {
                Files.delete(path);
            } catch (IOException e) {
                log.error("预测外呼文件删除异常");
            }
        }
    }
}
