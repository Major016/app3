package cn.caijiajia.collectioncore.service.predictcall;

import cn.caijiajia.collectioncore.common.req.PredictCallNotifyYiXunCancelPhoneReq;
import cn.caijiajia.collectioncore.common.req.PredictStopCallReq;
import cn.caijiajia.collectioncore.common.resp.PredictCallNotifyYiXunCancelPhoneResp;
import cn.caijiajia.collectioncore.common.resp.PredictStopCallResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallPushCaseInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallStopRecord;
import cn.caijiajia.collectioncore.repository.PredictCallPushCaseInfoBoRepository;
import cn.caijiajia.collectioncore.repository.PredictCallStopRecordBoRepository;
import cn.caijiajia.collectioncore.service.feign.EgressgatewayFeignClient;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.caijiajia.collectioncore.domain.enums.StopCallTypeEnum.STOP_BY_PHONE;
import static cn.caijiajia.collectioncore.domain.enums.StopCallTypeEnum.STOP_BY_PROMISE;

@Service
@Slf4j
public class PredictCallStopService {

    @Resource
    private EgressgatewayFeignClient egressgatewayFeignClient;

    @Autowired
    private PredictCallStopRecordBoRepository predictCallStopRecordBoRepository;

    @Autowired
    private PredictCallPushCaseInfoBoRepository predictCallPushCaseInfoBoRepository;


    /**
     * 预测外呼停催
     *
     * @param predictStopCallReqs
     * @return
     */
    public PredictStopCallResp stopCall(List<PredictStopCallReq> predictStopCallReqs) {
        // 对请求参数根据停呼类型进行分组
        Map<String, List<PredictStopCallReq>> predictStopCallMap = predictStopCallReqs.stream().collect(Collectors.groupingBy(PredictStopCallReq::getType));
        for (Map.Entry<String, List<PredictStopCallReq>> entry : predictStopCallMap.entrySet()) {
            String stopType = entry.getKey();
            List<PredictStopCallReq> predictStopCallList = entry.getValue();
            PredictStopCallResp predictStopCallResp = null;
            if (StringUtils.equalsAny(stopType, STOP_BY_PHONE.name(), STOP_BY_PROMISE.name())) {
                // 停催电话
                predictStopCallResp = stopPhone(stopType, predictStopCallList);
            } else {
                //停催客户
                predictStopCallResp = stopCustomer(stopType, predictStopCallList);
            }
            if (!predictStopCallResp.isSuccess()) {
                return predictStopCallResp;
            }
        }
        return PredictStopCallResp.success();
    }


    /**
     * 停催电话
     *
     * @param stopType
     * @param predictStopCallReqs
     */
    public PredictStopCallResp stopPhone(String stopType, List<PredictStopCallReq> predictStopCallReqs) {
        // 获取当天日期
        LocalDate localDate = LocalDate.now();
        Date currentDate = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        // 根据手机号和uid及推送状态查询推送记录
        List<PredictCallPushCaseInfo> pushCaseInfos = predictStopCallReqs.stream()
                .flatMap(e -> predictCallPushCaseInfoBoRepository.select(e.getUid(), e.getPhone(),currentDate,e.getContId()).stream())
                .collect(Collectors.toList());
        // 判断是否存在查不到客户号的uid
        List<String> uids = predictStopCallReqs.stream().map(PredictStopCallReq::getUid).distinct().collect(Collectors.toList());
        List<String> existUids = pushCaseInfos.stream().map(PredictCallPushCaseInfo::getUid).collect(Collectors.toList());
        uids.removeAll(existUids);
        if (CollectionUtils.isNotEmpty(uids)) {
            log.warn("停催电话无法查到客户号,uids:{}", uids);
            return PredictStopCallResp.error(422, "停催电话无法查到客户号");
        }
        return invokeYiXunStopCall(stopType, pushCaseInfos);
    }

    /**
     * 停催客户
     *
     * @param stopType
     * @param predictStopCallReqs
     */
    public PredictStopCallResp stopCustomer(String stopType, List<PredictStopCallReq> predictStopCallReqs) {
        // 获取当天日期
        LocalDate localDate = LocalDate.now();
        Date currentDate = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        // 通过uids查询客户号
        List<String> uids = predictStopCallReqs.stream().map(PredictStopCallReq::getUid).distinct().collect(Collectors.toList());
        List<PredictCallPushCaseInfo> pushCaseInfos = predictCallPushCaseInfoBoRepository.select(uids, currentDate);
        // 相同uid过滤掉
        pushCaseInfos = pushCaseInfos.stream()
                .collect(Collectors.groupingBy(PredictCallPushCaseInfo::getUid,
                        Collectors.collectingAndThen(Collectors.toList(), value -> value.get(0))))
                .values().stream().collect(Collectors.toList());
        // 判断是否存在查不到客户号的uid
        List<String> existUids = pushCaseInfos.stream().map(PredictCallPushCaseInfo::getUid).collect(Collectors.toList());
        uids.removeAll(existUids);
        if (CollectionUtils.isNotEmpty(uids)) {
            log.warn("停催客户无法查到客户号,uids:{}", uids);
        }
        return invokeYiXunStopCall(stopType, pushCaseInfos);
    }


    /**
     * 调用亿讯停催接口
     *
     * @param stopType
     * @param pushCaseInfos
     */
    private PredictStopCallResp invokeYiXunStopCall(String stopType, List<PredictCallPushCaseInfo> pushCaseInfos) {
        if (CollectionUtils.isEmpty(pushCaseInfos)) {
            return PredictStopCallResp.error(422, "停催数据缺失无法停催");
        }
        // 构建停催请求参数
        PredictCallNotifyYiXunCancelPhoneReq cancelPhoneReq = null;
        if (StringUtils.equalsAny(stopType, STOP_BY_PHONE.name(), STOP_BY_PROMISE.name())) {
            // 停催电话
            List<String> bizSerials = pushCaseInfos.stream().map(PredictCallPushCaseInfo::getBizSerial).collect(Collectors.toList());
            cancelPhoneReq = PredictCallNotifyYiXunCancelPhoneReq.builder()
                    .cancelPhoneType("uuid")
                    .cancelPhoneList(bizSerials)
                    .build();
        } else {
            //停催客户
            List<String> caseNumbers = pushCaseInfos.stream().map(PredictCallPushCaseInfo::getCustomerNo).distinct().collect(Collectors.toList());
            cancelPhoneReq = PredictCallNotifyYiXunCancelPhoneReq.builder()
                    .cancelPhoneType("caseNumber")
                    .cancelPhoneList(caseNumbers)
                    .build();
        }
        PredictCallNotifyYiXunCancelPhoneResp resp = null;
        try {
            resp = JSON.parseObject(egressgatewayFeignClient.notifyYiXunCancelPhone(cancelPhoneReq), PredictCallNotifyYiXunCancelPhoneResp.class);
        } catch (Exception e) {
            log.error("调用亿讯停催异常", e);
        }
        if (resp == null || !"0".equals(resp.getResultCode())) {
            return PredictStopCallResp.error(500, resp == null ? "调用亿讯停催异常" : resp.getMessage());
        }
        Date now = new Date();
        List<PredictCallStopRecord> stopRecords = pushCaseInfos.stream().map(e -> {
            PredictCallStopRecord stopRecord = new PredictCallStopRecord();
            stopRecord.setUid(e.getUid());
            stopRecord.setPhone(StringUtils.equalsAny(stopType, STOP_BY_PHONE.name(), STOP_BY_PROMISE.name()) ? e.getPhone() : "");
            stopRecord.setStopCallType(stopType);
            stopRecord.setCreatedAt(now);
            stopRecord.setUpdatedAt(now);
            return stopRecord;
        }).collect(Collectors.toList());
        predictCallStopRecordBoRepository.saveAll(stopRecords);
        return PredictStopCallResp.success();
    }
}
