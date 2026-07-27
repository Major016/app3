package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.PlcNegotiateRepayment;
import cn.caijiajia.aresjob.ares.domain.PlcNegotiateRepaymentExample;
import cn.caijiajia.aresjob.ares.mapper.PlcNegotiateRepaymentMapper;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.JobContext;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.aresplus.dto.enums.negotiate.NegotiateRepaymentStatus;
import cn.caijiajia.aresplus.dto.req.negotiate.NegotiateRepaymentCancelReq;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.NegotiateRepaymentFeignClient;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.annotation.Resource;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


/**
 * @author shijianpeng
 */
@Slf4j
@Service
public class NegotiateRepaymentExpireService extends CollectionAbstractService<JobContext, String> {
    @Resource
    private PlcNegotiateRepaymentMapper plcNegotiateRepaymentMapper;
    @Resource
    private NegotiateRepaymentFeignClient negotiateRepaymentFeignClient;

    @Override
    public boolean isExecute(JobContext jobContext) {
        return true;
    }

    @Override
    public String getBatchNo(JobContext context) {
        String batchNo = BatchNoUtil.getSimpleBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;
    }

    @Override
    public List<String> getData(String batchNo, JobContext context) {
        return plcNegotiateRepaymentMapper.selectNegotiateNoByStatus(Arrays.asList(NegotiateRepaymentStatus.INIT.getCode(),
                NegotiateRepaymentStatus.ARES_APPLY.getCode(),
                NegotiateRepaymentStatus.ARES_APPLY_SUCCESS.getCode(),
                NegotiateRepaymentStatus.BPM.getCode(),
                NegotiateRepaymentStatus.BPM_SUCCESS.getCode(),
                NegotiateRepaymentStatus.SMS_PUSH.getCode(),
                NegotiateRepaymentStatus.CONTRACT_SIGN.getCode(),
                NegotiateRepaymentStatus.NOTARY_APPLY.getCode(),
                NegotiateRepaymentStatus.NOTARY_SUCCESS.getCode(),
                NegotiateRepaymentStatus.NOTARY_EXCEPTION.getCode(),
                NegotiateRepaymentStatus.NEGOTIATE_APPLY.getCode()
        ));
    }

    @Override
    public void dealData(JobContext context, List<String> list) {
        // update data
        PlcNegotiateRepayment plcNegotiateRepayment = new PlcNegotiateRepayment();
        plcNegotiateRepayment.setStatus(NegotiateRepaymentStatus.OVERTIME.getCode());
        PlcNegotiateRepaymentExample plcNegotiateRepaymentExample = new PlcNegotiateRepaymentExample();
        plcNegotiateRepaymentExample.createCriteria().andNegotiateNoIn(list);
        int row = plcNegotiateRepaymentMapper.updateByExampleSelective(plcNegotiateRepayment, plcNegotiateRepaymentExample);
        log.info("negotiateNo:{},row:{}", list, row);
        // call
        try {
            NegotiateRepaymentCancelReq req = new NegotiateRepaymentCancelReq();
            req.setNegotiateNoList(list);
            negotiateRepaymentFeignClient.batchCancelAndSendSms(req);
        } catch (Exception e) {
            log.error("error,list:{}", list, e);
        }

    }

    @Override
    public void postExecute(JobContext jobContext) {
    }

    @Override
    public int dataSplitQuantity() {
        return 0;
    }
}
