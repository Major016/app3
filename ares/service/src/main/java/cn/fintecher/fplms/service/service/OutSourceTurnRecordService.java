package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.CaseTurnRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 *  @author: qijigui
 * @Date: 2018-11-01 14:39
 * @Description:
 */
@Service
public class OutSourceTurnRecordService {

    private final Logger logger = LoggerFactory.getLogger(OutSourceTurnRecordService.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String INSERT_SQL= "INSERT INTO plc_case_turn_record (case_number,dept_id, dept_name, turn_goal, turn_type," +
            "leave_due_date,rule_code,operator_id,operator_real_name,case_turn_time,created_at,updated_at,case_turn_in_time,turn_property,current_collector_id,current_collector_name)" +
            "VALUES ( ?, ?, ?, ?, ?, ?, ? , ?, ? , ?, ?, ?,?,?,?,?)";


    public void saveOutCaseTurnRecord(List<CaseTurnRecord> caseTurnRecords){
        if (caseTurnRecords.isEmpty()){
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        int start = 0;
        int size = batchSize;
        do {
            if(caseTurnRecords.size() - start < size){
                //不足500数量，重新计算size
                size = caseTurnRecords.size()-start;
            }
            try {
                batchInsert(caseTurnRecords, start, size,INSERT_SQL);
            }catch (Exception e){
                logger.error("批量保存失败，开始单个保存");
                insertOne(size,start,INSERT_SQL,caseTurnRecords);
            }
            start += size;
        } while (start < caseTurnRecords.size());
    }


    private  void batchInsert(final List<CaseTurnRecord> datas, final int start, final int size,String sql){
        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                CaseTurnRecord data = datas.get(start+i);
                //设置具体的参数
                ps.setObject(1, data.getCaseNumber());
                ps.setObject(2, data.getDeptId());
                ps.setObject(3, data.getDeptName());
                ps.setObject(4, data.getTurnGoal().toString());
                ps.setObject(5, data.getTurnType().toString());
                ps.setObject(6,data.getLeaveDueDate());
                ps.setObject(7,data.getRuleCode());
                ps.setObject(8,data.getOperatorId());
                ps.setObject(9,data.getOperatorRealName());
                ps.setObject(10,data.getCaseTurnTime());
                ps.setObject(11,data.getCreatedAt());
                ps.setObject(12,data.getUpdatedAt());
                ps.setObject(13,data.getCaseTurnInTime());
                ps.setObject(14,data.getTurnProperty().toString());
                ps.setObject(15,data.getCurrentCollectorId());
                ps.setObject(16,data.getCurrentCollectorName());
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
     * @param caseTurnRecords
     */
    private void insertOne(int size,int start,String sql,List<CaseTurnRecord> caseTurnRecords){
        for (int i = 0; i < size; i++) {
            try {
                batchInsert(caseTurnRecords, start+i, 1,sql);
            }catch (Exception e){
                logger.error("outerCaseTurnRecord,case_number:{},error信息{}:",caseTurnRecords.get(start+i).getCaseNumber(), e);
            }
        }
    }
}
