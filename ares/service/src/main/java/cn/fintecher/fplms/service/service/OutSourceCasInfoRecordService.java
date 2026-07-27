package cn.fintecher.fplms.service.service;

import cn.caijiajia.collectionbase.enums.Tenant;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;


/** 委外分配通过-将客户信息插入plc_case_info_record
 * @Author: chenyuhu
 * @Date: 2021/8/19 15:34
 * @Description:
 */
@Service
public class OutSourceCasInfoRecordService {

    private final Logger logger = LoggerFactory.getLogger(OutSourceCasInfoRecordService.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;


    private static final String INSERT_SQL= "INSERT INTO plc_case_info_record (case_number,current_dept_id, dept_name,dept_code,rule_code," +
            "rule_category,operator_id,operator_real_name,batch_no,order_count,hand_level,handwork_code ,case_expire_date ,tenant_code,distribute_time,created_at,updated_at)" +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ? , ?, ?, now(), now(), now())";


    public void saveOutCaseInfoRecord(List<CaseInfoRecord> caseInfoRecords){
        if (caseInfoRecords.isEmpty()){
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        int start = 0;
        int size = batchSize;
        do {
            if(caseInfoRecords.size() - start < size){
                //不足500数量，重新计算size
                size = caseInfoRecords.size()-start;
            }
            try {
                batchInsertCaseInfoRecords(caseInfoRecords, start, size,INSERT_SQL);
            }catch (Exception e){
                logger.error("批量保存失败，开始单个保存",e);
                insertOne(size,start,INSERT_SQL,caseInfoRecords);
            }
            start += size;
        } while (start < caseInfoRecords.size());
    }



    private  void batchInsertCaseInfoRecords(final List<CaseInfoRecord> datas, final int start, final int size,String sql){
        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                CaseInfoRecord data = datas.get(start+i);
                //设置具体的参数
                ps.setObject(1, data.getCaseInfo().getCaseNumber());
                ps.setObject(2, data.getDeptId());
                ps.setObject(3, data.getDeptName());
                ps.setObject(4, data.getDeptCode());
                ps.setObject(5, data.getRuleCode());
                ps.setObject(6, data.getRuleCategory().toString());
                ps.setObject(7, data.getOperatorId());
                ps.setObject(8, data.getOperatorRealName());
                ps.setObject(9, data.getBatchNo());
                ps.setObject(10,data.getOrderCount());
                ps.setObject(11,data.getHandLevel());
                ps.setObject(12,data.getHandworkCode());
                ps.setObject(13,data.getCaseExpireDate());
                ps.setObject(14,data.getTenantCode());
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
     * @param caseInfoRecords
     */
    private void insertOne(int size,int start,String sql,List<CaseInfoRecord> caseInfoRecords){
        for (int i = 0; i < size; i++) {
            try {
                batchInsertCaseInfoRecords(caseInfoRecords, start+i, 1,sql);
            }catch (Exception e){
                logger.error("batchInsertCaseInfoRecords,case_number:{},error信息:",caseInfoRecords.get(start+i).getCaseInfo().getCaseNumber(), e);
            }
        }
    }
}
