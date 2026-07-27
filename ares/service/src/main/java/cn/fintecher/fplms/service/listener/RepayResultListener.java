package cn.fintecher.fplms.service.listener;

import cn.caijiajia.aresplus.dto.req.caseinfo.CaseInfoReq;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.enums.NoticeMsgType;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.entity.domain.RepayResultRecord;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.constant.DayBatchImportConstant;
import cn.fintecher.fplms.service.constant.RedisKeyConstant;
import cn.fintecher.fplms.service.dto.RepayEnhanceDetailDTO;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.CaseRecommendService;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import cn.fintecher.fplms.service.service.NotaryInfoService;
import cn.fintecher.fplms.service.utils.BatchUtil;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.ObjectUtils;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 还款消息
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class RepayResultListener implements MessageListener {
    @Resource
    private RepayResultRecordRepository repayResultRecordRepository;
    @Resource
    private CaseInfoRepository caseInfoRepository;
    @Resource
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Resource
    private MsgNoticeService msgNoticeService;
    @Resource
    private CaseRecommendService caseRecommendService;
    @Resource
    private NotaryInfoService notaryInfoService;
    @Resource
    private CaseInfoFeignClient caseInfoFeignClient;
    @Resource
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Resource
    private DistributedLock distributedLock;

    @Resource
    private BatchJobStatusRepository batchJobStatusRepository;

    @Resource
    private UserRepository userRepository;

    /**
     * On message.
     *
     * @param message the message
     */
    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.debug("监听到实时还款消息{}", messageBody);
        JSONObject jsonObject = JSONObject.parseObject(messageBody, JSONObject.class);
        String bizSerial = jsonObject.getString("bizSerial");
        // 根据唯一流水号加锁
        String lockKey = DistributedLockConstant.REPAY_RESULT_LOCK + bizSerial;
        boolean isLock = distributedLock.tryLock(lockKey);
        if (isLock) {
            try {
                // 幂等校验
                String key = RedisKeyConstant.REPAY_RESULT_KEY + bizSerial;
                Object obj = jacksonObjectRedisTemplate.opsForValue().get(key);
                if (obj != null) {
                    log.debug("实时还款消息重复，message:{}", messageBody);
                    return;
                }
                // 处理业务逻辑
                this.execute(jsonObject);
                // 如果处理成功，则设置标识
                jacksonObjectRedisTemplate.opsForValue().set(key, bizSerial, 30, TimeUnit.MINUTES);
            } catch (Exception e) {
                log.error("error,bizSerial:{}", bizSerial, e);
                throw e;
            } finally {
                distributedLock.unlock(lockKey);
            }
        }
    }

    /**
     * execute
     *
     * @param jsonObject jsonObject
     */
    private void execute(JSONObject jsonObject) {
        // 赋强公证结清处理
        this.notaryPaidOff(jsonObject);
        // 还款明细
        JSONArray detailList = jsonObject.getJSONArray("repayDetailList");
        if (CollectionUtils.isEmpty(detailList)) {
            return;
        }
        JSONArray enhanceDetailList = jsonObject.getJSONArray("repayEnhanceDetailList");
        String customerNo = "";
        BigDecimal repayAmountCount = new BigDecimal(0);
        ArrayList<RepayResultRecord> list = new ArrayList<>();
        for (int i = 0; i < detailList.size(); i++) {
            RepayResultRecord record = new RepayResultRecord();
            BigDecimal repayAmount;
            try {
                customerNo = detailList.getJSONObject(i).getString("customerNo");
                if (StringUtils.isBlank(customerNo)) {
                    log.info("customerNo为空");
                    continue;
                }
                repayAmount = detailList.getJSONObject(i).getBigDecimal("repayAmount");
                if (repayAmount == null) {
                    log.info("repayAmount值为空");
                    continue;
                }
                String stagePlanNo = detailList.getJSONObject(i).getString("stagePlanNo");
                record.setOrderNo(detailList.getJSONObject(i).getString("orderNo"));
                record.setCaseNumber(customerNo);
                record.setUid(detailList.getJSONObject(i).getString("uid"));
                record.setDeductBillNo(detailList.getJSONObject(i).getString("deductBillNo"));
                record.setRepayAmount(repayAmount.movePointLeft(2));
                record.setRecordEndedAt(new Date(detailList.getJSONObject(i).getLong("recordEndedAt")));
                record.setRepayOverdueAmount(this.calculateOverdueAmount(enhanceDetailList, stagePlanNo, repayAmount).movePointLeft(2));
                // 还款时间在23:30:00 ~ 23:59:59不计入当日累计还款金额，状态为“1”
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String beginTime = "2011-01-01 23:30:00";
                String endTime = "2011-01-01 23:59:59";
                Date date1 = sdf.parse(beginTime);
                Date date2 = sdf.parse(endTime);
                record.setStatus(DateUtils.isBetween(date1, date2, record.getRecordEndedAt()) ? "1" : "0");
            } catch (Exception e) {
                log.error("实时还款格式转换错误", e);
                continue;
            }
            repayAmountCount = repayAmountCount.add(repayAmount);
            list.add(record);
        }
        log.debug("监听到实时还款消息集合:{}", list);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        repayResultRecordRepository.saveAll(list);
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(customerNo);
        if (Objects.isNull(caseInfo)) {
            return;
        }
        caseRecommendService.tryUpdateRecommendCasePaidOff(caseInfo);
        Date recordEndedAt = list.get(0).getRecordEndedAt();
        this.sendMsg(caseInfo, recordEndedAt, repayAmountCount);
        // 计算实时逾期金额
        this.tryCalculateRealTimeTotalOverdueAmount(caseInfo.getCaseNumber());
        //新增更新催收达成
        this.tryCalculateCollectionAchieve(caseInfo.getCaseNumber());
    }

    /**
     * Calculate ovrdue amount big decimal.
     *
     * @param enhanceDetailList the enhance detail list
     * @param stagePlanNo       the stage plan no
     * @param repayAmount       the repay amount
     * @return the big decimal
     */
    public BigDecimal calculateOverdueAmount(JSONArray enhanceDetailList,String stagePlanNo,BigDecimal repayAmount) {
        BigDecimal overdueAmount = new BigDecimal(0);
        try{
            if(CollectionUtils.isEmpty(enhanceDetailList)){
                return overdueAmount;
            }
            if(StringUtils.isBlank(stagePlanNo)){
                return overdueAmount;
            }
            boolean ifOverdue = false;
            for (int i = 0; i < enhanceDetailList.size(); i++) {
                if(stagePlanNo.equals(enhanceDetailList.getJSONObject(i).getString("stagePlanNo"))&&!"M0".equals(enhanceDetailList.getJSONObject(i).getString("planExceedStatus"))){
                    ifOverdue=true;
                    break;
                }
            }
            if (ifOverdue){
                return repayAmount;
            }
            return overdueAmount;
        }catch (Exception e){
            log.error("计算逾期金额错误:{}",enhanceDetailList,e);
            return overdueAmount;
        }

    }

    /**
     * 新增更新催收达成
     *
     * @param caseNumber caseNumber
     */
    private void tryCalculateCollectionAchieve(String caseNumber) {
        //先监听链路job中shuhe订单job是否完成
        String jobStatus = batchJobStatusRepository.findStatus(BatchUtil.getBatchNo(), DayBatchImportConstant.CASE_DISTRIBUTE_JOB);
        if(!DayBatchImportConstant.DONE.equals(jobStatus)){
            return;
        }
        try {
            caseInfoFeignClient.calculateCollectionAchieve(caseNumber);
        } catch (Exception e) {
            log.warn("tryCalculateCollectionAchieve fail，caseNumber：{}", caseNumber, e);
        }

    }

    /**
     * 赋强公证结清处理
     *
     * @param jsonObject jsonObject
     */
    private void notaryPaidOff(JSONObject jsonObject) {
        // 赋强公证
        String repayEnhanceDetailJson = jsonObject.getString("repayEnhanceDetailList");
        try {
            List<RepayEnhanceDetailDTO> repayEnhanceDetailList = JSONObject.parseArray(repayEnhanceDetailJson, RepayEnhanceDetailDTO.class);
            List<String> orderNoList = repayEnhanceDetailList.stream()
                    .filter(v -> StringUtils.equals(v.getOrderStatus(), Constant.PAY_OFF))
                    .map(RepayEnhanceDetailDTO::getOrderNo)
                    .collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(orderNoList)) {
                notaryInfoService.caseClose(orderNoList);
            }
        } catch (Exception e) {
            log.error("赋强公证--还款消息交易订单信息转换异常：{}", repayEnhanceDetailJson, e);
        }
    }

    /**
     * 计算实时逾期金额
     *
     * @param caseNumber caseNumber
     */
    private void tryCalculateRealTimeTotalOverdueAmount(String caseNumber) {
        // 计算实时逾期金额
        CaseInfoReq caseInfoReq = new CaseInfoReq();
        caseInfoReq.setCaseNumber(caseNumber);
        try {
            caseInfoFeignClient.calculateRealTimeTotalOverdueAmount(caseInfoReq);
        } catch (Exception e) {
            log.error("caseNumber:{}", caseNumber, e);
        }
    }

    /**
     * 发送消息
     *
     * @param caseInfo         caseInfo
     * @param recordEndedAt    recordEndedAt
     * @param repayAmountCount repayAmountCount
     */
    private void sendMsg(CaseInfo caseInfo, Date recordEndedAt, BigDecimal repayAmountCount) {
        // 添加用户还款消息提醒
        log.debug("保存用户还款的消息");
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setUid(caseInfo.getUid());
        msgNotice.setCaseNumber(caseInfo.getCaseNumber());
        // 还款消息里面未传客户姓名，需要根据客户号查询客户姓名
        msgNotice.setCustomerName(caseInfo.getCustomerName());
        msgNotice.setMsgName(NoticeMsgName.REAL_TIME_REPAYMENT);
        msgNotice.setMsgType(NoticeMsgType.REAL_TIME_REPAYMENT);
        msgNotice.setMsgContent("客户" + "\"" + caseInfo.getCustomerName() + "\"" + String.format(Constant.MSG_FORMAT, caseInfo.getCaseNumber())
                + ",实时还款时间:" + DateUtil.format(recordEndedAt, "yyyy-MM-dd HH:mm:ss") + "，还款金额:" + repayAmountCount.movePointLeft(2) + ",请跟进！");
        msgNotice.setNoticeType(MsgNoticeType.BUSINESS);
        CaseInfoRecord caseInfoRecord = caseInfoRecordRepository.queryByCaseNumber(caseInfo.getCaseNumber());
        if (caseInfoRecord == null) {
            return;
        }
        Long currentCollectorId = caseInfoRecord.getCurrentCollectorId();
        if (currentCollectorId == null) {
            return;
        }
        // 不给superAdmin用户发消息
        if (Objects.equals(currentCollectorId, 1L)) {
            return;
        }
        List<MsgNotice> msgNoticeList = new ArrayList<>(2);
        msgNotice.setUserId(currentCollectorId);
        msgNotice.setNoticeTime(new Date());
        msgNoticeList.add(msgNotice);
        Long assistCollectorId = caseInfoRecord.getAssistCollectorId();
        if (assistCollectorId != null) {
            MsgNotice assistMsgNotice = new MsgNotice();
            BeanUtils.copyProperties(msgNotice, assistMsgNotice);
            assistMsgNotice.setUserId(assistCollectorId);
            msgNoticeList.add(assistMsgNotice);

            //给协催主任发送消息
            Long deptByUser = userRepository.findDeptByUser(assistCollectorId);
            if (Objects.nonNull(deptByUser)) {
                //还有主任
                List<MsgNotice> adminMsg = msgNoticeService.getAdminMsg(msgNotice, deptByUser);
                if (org.apache.commons.collections.CollectionUtils.isNotEmpty(adminMsg)) {
                    msgNoticeList.addAll(adminMsg);
                }
            }
        }
        //给主任发送消息
        //根据主催ID查上级
        Long deptByUser = userRepository.findDeptByUser(currentCollectorId);
        if (Objects.nonNull(deptByUser)) {
            //还有主任
            List<MsgNotice> adminMsg = msgNoticeService.getAdminMsg(msgNotice, deptByUser);
            if (org.apache.commons.collections.CollectionUtils.isNotEmpty(adminMsg)) {
                msgNoticeList.addAll(adminMsg);
            }
        }
        msgNoticeService.sendAsyncMsg(ObjectUtils.distinctByUid(msgNoticeList));
        log.debug("展示用户还款提醒消息,主催&协催：{}", JSONObject.toJSON(msgNoticeList));
    }

}


