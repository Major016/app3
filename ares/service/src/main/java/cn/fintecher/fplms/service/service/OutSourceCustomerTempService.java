package cn.fintecher.fplms.service.service;


import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.SplitIndexUtil;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.OutSourceCustomerTemp;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.job.asyncjob.AsyncProcessQueue;
import cn.fintecher.fplms.service.model.OutSourceAllotModel;
import cn.fintecher.fplms.service.model.request.OutSourceAllotRequest;
import cn.fintecher.fplms.service.model.response.OutSourceAllotCaseInfoResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.LoanInfoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/16 19:40
 * @Description:
 */
@Service
public class OutSourceCustomerTempService {
    private static final Logger logger = LoggerFactory.getLogger(OutSourceCustomerTempService.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private Configs configs;
    @Autowired
    private LoanInfoRepository loanInfoRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;

    private static final String INSERT_CUSTOMER_TEM_SQL = "insert into plc_out_source_customer_temp " +
            "(batch_no,case_number,order_count,customer_name,overdue_days,overdue_status,total_overdue_amount,total_unpaid_amount," +
            "rule_code,rule_name,rule_category,entrust_end_date,created_id,created_real_name,company_code,company_name,hand_level,uid,manual_flag,created_at,updated_at,dept_id,tenant_code) " +
            "VALUES(?, ?, ?, ?, ?, ?, ?,?, ?, ?, ?, ?, ?, ?, ?, ?, ? ,? ,? ,now(),now(),?,?)";

    /**
     * 委外客户临时信息入库
     * @param outSourceCustomerTempList
     */
    @Transactional(rollbackFor = Exception.class)
    public void insertCustomerTemp(List<OutSourceCustomerTemp> outSourceCustomerTempList){
        if (outSourceCustomerTempList.isEmpty()){
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        int start = 0;
        int size = batchSize;
        do {
            if(outSourceCustomerTempList.size() - start < size){
                //不足500数量，重新计算size
                size = outSourceCustomerTempList.size()-start;
            }
            try {
                batchInsertCustomerTemp(outSourceCustomerTempList, start, size,INSERT_CUSTOMER_TEM_SQL);
            }catch (Exception e){
                logger.error("批量保存失败，开始单个保存");
                insertOneForCustomerTemp(size,start,INSERT_CUSTOMER_TEM_SQL,outSourceCustomerTempList);
            }
            start += size;
        } while (start < outSourceCustomerTempList.size());
    }


    private  void batchInsertCustomerTemp(final List<OutSourceCustomerTemp> datas, final int start, final int size,String sql){
        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                OutSourceCustomerTemp data = datas.get(start+i);
                //设置具体的参数
                ps.setObject(1, data.getBatchNo());
                ps.setObject(2, data.getCaseNumber());
                ps.setObject(3, data.getOrderCount());
                ps.setObject(4, data.getCustomerName()!=null?data.getCustomerName():null);
                ps.setObject(5, data.getOverdueDays());
                ps.setObject(6, data.getOverdueStatus());
                ps.setObject(7, data.getTotalOverdueAmount());
                ps.setObject(8, data.getTotalUnpaidAmount());
                ps.setObject(9, data.getRuleCode());
                ps.setObject(10, data.getRuleName());
                ps.setObject(11, data.getRuleCategory().toString());
                ps.setObject(12, data.getEntrustEndDate());
                ps.setObject(13, data.getCreatedId());
                ps.setObject(14, data.getCreatedRealName());
                ps.setObject(15, data.getCompanyCode());
                ps.setObject(16, data.getCompanyName());
                ps.setObject(17, data.getHandLevel());
                ps.setObject(18, data.getUid());
                ps.setObject(19,data.getManualFlag());
                ps.setObject(20,data.getDeptId());
                ps.setObject(21,data.getTenantCode());
            }
            @Override
            public int getBatchSize() {
                return size;
            }
        });
    }

    /**
     * 单个保存
     * @param size
     * @param start
     * @param customerTemps
     */
    private void insertOneForCustomerTemp(int size,int start,String sql,List<OutSourceCustomerTemp> customerTemps){
        for (int i = 0; i < size; i++) {
            try {
                batchInsertCustomerTemp(customerTemps, start+i, 1,sql);
            }catch (Exception e){
                logger.error("batchInsertCustomerTemp,case_number:{},error信息{}:",customerTemps.get(start+i).getCaseNumber(), e.getMessage());
            }
        }
    }

    public void insertCustomerTempNew(List<OutSourceCustomerTemp> outSourceCustomerTempList){
        if (outSourceCustomerTempList.isEmpty()){
            //没有数据就跳出
            return;
        }
        //TODO，组装数据并落库
        //如果临时批次数量大于配置值，走多线程插入数据
        //如果小于特定值正常
        int batchSize = configs.getOutsourceCustomerTempSize();
        int start = 0;
        int size = batchSize;
        do {
            if(outSourceCustomerTempList.size() - start < size){
                //不足500数量，重新计算size
                size = outSourceCustomerTempList.size()-start;
            }
            try {
                batchInsertCustomerTemp(outSourceCustomerTempList, start, size,INSERT_CUSTOMER_TEM_SQL);
            }catch (Exception e){
                logger.error("批量保存失败，开始单个保存");
                insertOneForCustomerTemp(size,start,INSERT_CUSTOMER_TEM_SQL,outSourceCustomerTempList);
            }
            start += size;
        } while (start < outSourceCustomerTempList.size());
    }

    public void insertCustomerTempBatch(OutSourceAllotRequest outSourceAllotRequest, OutSourceAllotModel outSourceAllotModel, List<OutSourceAllotCaseInfoResponse> caseInfos, String batchNo, UserModel userModel) {
        if (caseInfos.isEmpty()){
            //没有数据就跳出
            return;
        }
        int batchSize = configs.getOutsourceCustomerTempSize();
        List<List<OutSourceAllotCaseInfoResponse>> lists = SplitIndexUtil.groupListByQuantity(caseInfos, batchSize);
        if(CollectionUtils.isEmpty(lists)){
            logger.error("拆分id后为空");
            return;
        }
        CountDownLatch countDownLatch = new CountDownLatch(lists.size());
        lists.forEach(outSourceAllotCaseInfoResponseList ->{
            AsyncProcessQueue.execute(()->{
                try {
                    logger.info("当前插入委外临时客户数据线程:{}",Thread.currentThread().getName());
//                    importResourceByIds(listId);
                    saveCustomerTempsNew( outSourceAllotRequest,  outSourceAllotModel,  outSourceAllotCaseInfoResponseList,  batchNo,  userModel);
                }catch (Exception e){
                    logger.error("插入委外临时客户数据异常",e);
                }finally {
                    countDownLatch.countDown();
                }
            });
        });
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            logger.error("委外批次插入客户临时数据异常", e);
        }
    }

    private void saveCustomerTempsNew(OutSourceAllotRequest outSourceAllotRequest, OutSourceAllotModel outSourceAllotModel, List<OutSourceAllotCaseInfoResponse> caseInfos, String batchNo, UserModel userModel) {
        List<OutSourceCustomerTemp> customerTemps = new ArrayList<>();
        // 当前委外公司分配的案件信息
        caseInfos.forEach(caseInfo -> {
            OutSourceCustomerTemp customerTemp = new OutSourceCustomerTemp();
            customerTemp.setUid(caseInfo.getUid());
            customerTemp.setCaseNumber(caseInfo.getCaseNumber());
            customerTemp.setCustomerName(caseInfo.getCustomerName());
            customerTemp.setOverdueDays(caseInfo.getOverdueDays());
            customerTemp.setOverdueStatus(caseInfo.getOverdueStatus());
            customerTemp.setTotalOverdueAmount(caseInfo.getTotalOverdueAmount());
            customerTemp.setTotalUnpaidAmount(caseInfo.getTotalUnpaidAmount());
            customerTemp.setEntrustEndDate(outSourceAllotRequest.getEntrustEndDate());
            customerTemp.setBatchNo(batchNo);
            customerTemp.setOrderCount(loanInfoRepository.loanCount(caseInfo.getCaseNumber()));
            customerTemp.setRuleCode(caseInfo.getRuleCode());
            customerTemp.setRuleName(caseInfo.getRuleName());
            customerTemp.setRuleCategory(caseInfo.getRuleCategory());
            customerTemp.setCompanyCode(outSourceAllotModel.getCompanyCode());
            customerTemp.setCompanyName(outSourceAllotModel.getCompanyName());
            customerTemp.setCreatedId(userModel.getUserId());
            customerTemp.setCreatedRealName(userModel.getRealName());
            customerTemp.setHandLevel(outSourceAllotRequest.getHandLevel());
            customerTemp.setManualFlag(outSourceAllotRequest.getManualFlag());
            customerTemp.setDeptId(outSourceAllotModel.getDeptId());
            CaseInfo caseNumber = caseInfoRepository.findByCaseNumber(caseInfo.getCaseNumber());
            customerTemp.setTenantCode(caseNumber.getTenantCode());
            customerTemps.add(customerTemp);
        });
        try {
            batchInsertCustomerTemp(customerTemps, 0, caseInfos.size(), INSERT_CUSTOMER_TEM_SQL);
        } catch (Exception e) {
            logger.error("批量保存失败，开始单个保存");
            insertOneForCustomerTemp(caseInfos.size(), 0, INSERT_CUSTOMER_TEM_SQL, customerTemps);
        }
    }
}
