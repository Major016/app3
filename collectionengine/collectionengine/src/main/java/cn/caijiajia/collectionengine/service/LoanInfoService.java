package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.dto.ChannelInfoResponse;
import cn.caijiajia.collectionengine.dto.LoanInfoDto;
import cn.caijiajia.collectionengine.feign.ChannelCoreFeignClient;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

@Log4j2
@Service
public class LoanInfoService {

    @Autowired
    private TnqBillClientV2 tnqBillClientV2;
    @Autowired
    private ChannelCoreFeignClient channelCoreFeignClient;
    @Resource(name = "loanInfoThreadPool")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;


    public Map<String, List<Map<String, Object>>> getLoanCoreData(LoanInfoDto loanInfo) {
        TNQBillReqFeign billReq = new TNQBillReqFeign();
        BeanUtils.copyProperties(loanInfo, billReq);
        TnqBillRespFeignV2 tnqBillV2 = tnqBillClientV2.tnqBillV2(billReq);

        if (Objects.isNull(tnqBillV2) || !"S_000".equals(tnqBillV2.getRespCode())) {
            return null;
        }

        LinkedList<Map<String, Object>> result = new LinkedList<>();
        List<LoanInfoNewItemFeignV2> loanList = tnqBillV2.getLoanList();
        if(CollectionUtils.isEmpty(loanList)){
            return null;
        }
        CountDownLatch countDownLatch = new CountDownLatch(loanList.size());
        loanList.forEach(e -> {
            threadPoolTaskExecutor.execute(() -> setChannel(e, countDownLatch));
        });
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            log.error("输入项设置二级渠道异常", e);
        }

        //逾期天数 overDueDays
        Map<String, Integer> overDueDays = getOverDueDays(loanList);
        //逾期金额 overDueAmt
        Map<String, BigDecimal> overDueAmt = getOverDueAmt(loanList);
        //总贷款余额 unpaidAmt
        Map<String, BigDecimal> unpaidAmt = getUnpaidAmt(loanList);
        //逾期订单期数 termNo
        Map<String, Integer> termNo = getTermNo(loanList);

        Set<String> keySet = overDueDays.keySet();
        keySet.forEach( k -> {
            Map<String, Object> data = new HashMap<>();
            data.put("channelLv2", k);
            data.put("ovdDay", overDueDays.get(k));
            data.put("ovdAmt", overDueAmt.get(k).divide(new BigDecimal(100)));
            data.put("totLoanAmt", unpaidAmt.get(k).divide(new BigDecimal(100)));
            data.put("curInstlNum", termNo.get(k));
            result.add(data);
        });
        Map<String, List<Map<String, Object>>> map = new HashMap<>();
        map.put("data", result);
        return map;
    }


    //总贷款余额 unpaidAmt
    private Map<String, BigDecimal> getUnpaidAmt(List<LoanInfoNewItemFeignV2> loanList){
        Map<String, BigDecimal> unpaidAmtMap = loanList.stream()
                .collect(Collectors.toMap(LoanInfoNewItemFeignV2::getChannel
                        , v -> new BigDecimal(Optional.ofNullable(v.getUnpaidAmt()).orElse(0))
                        , (oldValue, newValue) -> {
                            return oldValue.add(newValue);
                        }));
        return unpaidAmtMap;
    }

    //逾期天数 overDueDays
    private Map<String, Integer> getOverDueDays(List<LoanInfoNewItemFeignV2> loanList){
        Map<String, Integer> overDueDaysMap = loanList.stream()
                .collect(Collectors.toMap(LoanInfoNewItemFeignV2::getChannel
                        , v -> Optional.ofNullable(v.getOverDueDays()).orElse(0)
                        , (oldValue, newValue) -> {
                            if (oldValue < newValue) return newValue;
                            return oldValue;
                        }));
        return overDueDaysMap;
    }

    //逾期金额 overDueAmt
    private Map<String, BigDecimal> getOverDueAmt(List<LoanInfoNewItemFeignV2> loanList){
        Map<String, BigDecimal> overDueAmtMap = loanList.stream()
                .collect(Collectors.toMap(LoanInfoNewItemFeignV2::getChannel
                        , v -> new BigDecimal(Optional.ofNullable(v.getOverDueAmt()).orElse(0))
                        , (oldValue, newValue) -> {
                            return oldValue.add(newValue);
                        }));
        return overDueAmtMap;
    }

    //逾期订单期数 termNo
    private static Map<String, Integer> getTermNo(List<LoanInfoNewItemFeignV2> loanList){
        HashMap<String, Integer> map = new HashMap<>();
        Date now = new Date();
        loanList.forEach( loan ->{
            List<LoanTermNewItemFeignV2> termList = loan.getTermList();
            Optional<Integer> first = termList.stream()
                    .filter(e -> now.after(e.getPmtDueDate()))
                    .filter(e -> TermStatus.O.equals(e.getTermStatus()))
                    .map(e -> Integer.parseInt(e.getTermNo()))
                    .sorted(Comparator.reverseOrder())
                    .findFirst();
            if(map.containsKey(loan.getChannel())){
                Integer termNo = map.get(loan.getChannel());
                if(termNo < (first.isPresent() ? first.get() : 0)){
                    map.put(loan.getChannel(), first.isPresent() ? first.get() : 0);
                }
            }else {
                map.put(loan.getChannel(), first.isPresent() ? first.get() : 0);
            }
        });
        return map;
    }

    private void setChannel(LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2, CountDownLatch latch) {
        try {
            ChannelInfoResponse res = channelCoreFeignClient.getChannelInfo(loanInfoNewItemFeignV2.getUid(), loanInfoNewItemFeignV2.getBillNo());
            if (Objects.equals(res.getReasonCode(), "200") && Objects.equals(res.getResult(), "S")) {
                loanInfoNewItemFeignV2.setChannel(res.getChannelLv2Name());
            }
        }catch (Exception e){
            log.error("输入项设置二级渠道异常", e);
        }finally {
            latch.countDown();
        }
    }
}
