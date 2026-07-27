package cn.caijiajia.themis.application.job.mediate.impl;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.themis.application.job.context.MedContext;
import cn.caijiajia.themis.application.manager.general.MedCenterOperatingTenantManager;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.dto.bo.mediate.MedMqUidMsgBo;
import cn.caijiajia.themis.infrastructure.themis.dao.*;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * 调解批量操作
 */
@Service
@Slf4j
public class MedBatchService {

    /**
     * The Med case result info dao.
     */
    @Autowired
    MedCaseResultInfoDAO medCaseResultInfoDAO;
    @Autowired
    private MedCaseInfoDAO medCaseInfoDAO;
    @Autowired
    private MedCustInfoDAO medCustInfoDAO;
    @Autowired
    private MedOrderInfoDAO medOrderInfoDAO;
    @Autowired
    private MedContactInfoDAO medContactInfoDAO;
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;
    @Resource
    private MedCenterOperatingTenantManager medCenterOperatingTenantManager;

    /**
     * 策略分案批量插入
     *
     * @param medCaseList the med case list
     */
    @Transactional(transactionManager = "transactionManager0",propagation = Propagation.REQUIRED)
    public void medCaseResultBatchInsert(List<MedCaseResultInfo> medCaseList){

        List<List<MedCaseResultInfo>> medCaseResultInfoList = Lists.partition(medCaseList,2000);
        medCaseResultInfoList.forEach(medCaseResultInfos -> {
            medCaseResultInfoDAO.batchInsert(medCaseResultInfos);
        });
    }

    /**
     * 策略分案批量更新
     *
     * @param batchUpdate the batch update
     * @param context     the context
     */
    public void medCaseResultBatchUpdate(List<MedCaseResultInfo> batchUpdate, MedContext context){

        List<List<MedCaseResultInfo>> batchList = Lists.partition(batchUpdate,400);
        batchList.forEach(batch -> {
            int num = batch.size();
            try{
                medCaseResultInfoDAO.batchUpdateSelective(batch);
                context.getCompleteCount().addAndGet(num);
            }catch (Exception e){
                context.getErrorCount().addAndGet(num);
            }
        });
    }

    /**
     * 立案信息批量操作
     *
     * @param caseBatchUpdate the case batch update
     * @param caseBatchInsert the case batch insert
     * @param custBatchUpdate the cust batch update
     * @param custBatchInsert the cust batch insert
     * @param context         the context
     */
    @Transactional(transactionManager = "transactionManager0",propagation = Propagation.REQUIRED)
    public void medFilingBatchOption(List<MedCaseInfo> caseBatchUpdate,List<MedCaseInfo> caseBatchInsert,List<MedCustInfo> custBatchUpdate,List<MedCustInfo> custBatchInsert,MedContext context){
        int num = caseBatchUpdate.size()+caseBatchInsert.size();
        try{
            List<List<MedCaseInfo>> caseBatchList = Lists.partition(caseBatchInsert,400);
            List<List<MedCustInfo>> custBatchList = Lists.partition(custBatchInsert,400);
            List<List<MedCaseInfo>> caseBatchUpdateList = Lists.partition(caseBatchUpdate,400);
            List<List<MedCustInfo>> custBatchUpdateList = Lists.partition(custBatchUpdate,400);

            caseBatchList.forEach(batch -> medCaseInfoDAO.batchInsert(batch));
            caseBatchUpdateList.forEach(batch -> medCaseInfoDAO.batchUpdateSelective(batch));
            custBatchList.forEach(batch -> medCustInfoDAO.batchInsert(batch));
            custBatchUpdateList.forEach(batch-> medCustInfoDAO.batchUpdateSelective(batch));
            context.getCompleteCount().addAndGet(num);
            //发消息
            MedMqUidMsgBo uidMsg = null;
            for(MedCaseInfo medCaseInfo:caseBatchInsert){
                uidMsg = new MedMqUidMsgBo();
                uidMsg.setChannel(medCaseInfo.getChannel());
                uidMsg.setChannelCustNo(medCaseInfo.getChannelCustNo());
                // 调解中心
                String medCenterCode = medCaseInfo.getMedCenterCode();
                // 作业系统租户
                String tenantCode = medCenterOperatingTenantManager.getOperatingTenantByMedCenter(medCenterCode);
                uidMsg.setTenantCode(tenantCode);
                uidMsg.setBizSerial(medCaseInfo.getMedSerial());
                rabbitTemplate.convertAndSend(Constants.MED_GENERATE_UID_EXCHANGE,null, uidMsg);
            }
        }catch (Exception e){
            context.getErrorCount().addAndGet(num);
            log.error("立案信息更新异常",e);
            throw e;
        }
    }

    /**
     * 订单批量插入
     *
     * @param batchInsert the batch insert
     * @param batchUpdate the batch update
     * @param context     the context
     */
    public void medOrderInfoBatchImport(List<MedOrderInfo> batchInsert,List<MedOrderInfo> batchUpdate, MedContext context){
        List<List<MedOrderInfo> > batchInsertList = Lists.partition(batchInsert, 400);
        List<List<MedOrderInfo> > batchUpdateList = Lists.partition(batchUpdate, 400);
        batchInsertList.stream().forEach(batch -> {
            int num = batch.size();
            try{
                medOrderInfoDAO.batchInsert(batch);
                context.getCompleteCount().addAndGet(num);
            }catch (Exception e){
                context.getErrorCount().addAndGet(num);
            }

        });
        batchUpdateList.forEach(batch -> {
            int num = batch.size();
            try{
                medOrderInfoDAO.batchUpdateSelective(batch);
                context.getCompleteCount().addAndGet(num);
            }catch (Exception e){
                context.getErrorCount().addAndGet(num);
            }
        });
    }

    /**
     * 联系人批量插入
     *
     * @param batchInsert the batch insert
     * @param batchUpdate the batch update
     * @param context     the context
     */
    public void medContactInfoBatchImport(List<MedContactInfo> batchInsert,List<MedContactInfo> batchUpdate,MedContext context){
        List<List<MedContactInfo> > batchInsertList = Lists.partition(batchInsert, 400);
        List<List<MedContactInfo> > batchUpdateList = Lists.partition(batchUpdate, 400);
        batchInsertList.forEach(batch -> {
            int num = batch.size();
            try{
                medContactInfoDAO.batchInsert(batch);
                context.getCompleteCount().addAndGet(num);
            }catch (Exception e){
                context.getErrorCount().addAndGet(num);
            }
        });
        batchUpdateList.forEach(batch -> {
            int num = batch.size();
            try{
                medContactInfoDAO.batchUpdateSelective(batch);
                context.getCompleteCount().addAndGet(num);
            }catch (Exception e){
                context.getErrorCount().addAndGet(num);
            }
        });
    }

}
