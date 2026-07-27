package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.AllotResultDetail;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author: chenyuhu
 * @Date: 2021/6/15 17:17
 * @Description:
 */
@Service
public class AllotResultDetailService {

    private static final Logger logger = LoggerFactory.getLogger(AllotResultDetailService.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String INSERT_SQL= "INSERT INTO plc_allot_result_detail (case_number," +
            " current_collector_id, current_collector_code,current_collector_real_name, dept_id, dept_code,dept_name," +
            "leave_due_date,rule_code,rule_category,created_at,updated_at)" +
            "VALUES ( ?, ?, ?, ?, ?, ?, ?, ?, ? ,?,now(),now())";

    public void saveAllotResultDetail(List<AllotResultDetail> allotResultDetails){
        if (allotResultDetails.size() <= 0){
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        int start = 0;
        int size = batchSize;
        do {
            if(allotResultDetails.size() - start < size){
                //不足500数量，重新计算size
                size = allotResultDetails.size()-start;
            }
            try {
                batchInsert(allotResultDetails, start, size,INSERT_SQL);
            }catch (Exception e){
                logger.error("批量保存失败，开始单个保存");
                insertOne(size,start,INSERT_SQL,allotResultDetails);
            }
            start += size;
        } while (start < allotResultDetails.size());
    }


    private  void batchInsert(final List<AllotResultDetail> datas, final int start, final int size,String sql){
        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                AllotResultDetail data = datas.get(start+i);
                //设置具体的参数
                ps.setObject(1, data.getCaseNumber());
                ps.setObject(2, data.getCurrentCollectorId());
                ps.setObject(3, data.getCurrentCollectorCode());
                ps.setObject(4, data.getCurrentCollectorRealName());
                ps.setObject(5, data.getDeptId());
                ps.setObject(6, data.getDeptCode());
                ps.setObject(7, data.getDeptName());
                ps.setObject(8, data.getLeaveDueDate());
                ps.setObject(9, data.getRuleCode());
                ps.setObject(10, data.getRuleCategory().toString());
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
     * @param allotResultDetails
     */
    private void insertOne(int size,int start,String sql,List<AllotResultDetail> allotResultDetails){
        for (int i = 0; i < size; i++) {
            try {
                batchInsert(allotResultDetails, start+i, 1,sql);
            }catch (Exception e){
                logger.error("分案结果明细,id:{},error信息{}:",allotResultDetails.get(start+i).getCaseNumber(), e.getMessage());
            }
        }
    }


    @Async
    public void saveAllotResultDetails(List<CaseInfoRecord> caseInfoRecordList){
         List<AllotResultDetail> allotResultDetails = new ArrayList<>();
        caseInfoRecordList.forEach(caseInfoRecord -> {
            AllotResultDetail allotResultDetail = new AllotResultDetail();
            allotResultDetail.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
            allotResultDetail.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
            allotResultDetail.setCurrentCollectorRealName(caseInfoRecord.getCurrentCollectorRealName());
            allotResultDetail.setDeptId(caseInfoRecord.getDeptId());
            allotResultDetail.setDeptCode(caseInfoRecord.getDeptCode());
            allotResultDetail.setDeptName(caseInfoRecord.getDeptName());
            allotResultDetail.setCurrentCollectorCode(caseInfoRecord.getCurrentCollectorCode());
            allotResultDetail.setRuleCode(caseInfoRecord.getRuleCode());
            allotResultDetail.setLeaveDueDate(caseInfoRecord.getCaseExpireDate());
            allotResultDetail.setRuleCategory(caseInfoRecord.getRuleCategory());
            allotResultDetails.add(allotResultDetail);
        });
        saveAllotResultDetail(allotResultDetails);
    }



}
