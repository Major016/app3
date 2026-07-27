package cn.fintecher.fplms.service.service;


import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.TurnGoal;
import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.entity.domain.CaseTurnRecord;
import cn.fintecher.fplms.service.repository.CaseTurnRecordRepository;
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
import java.util.Objects;

/**
 * @author: qijigui
 * @Date: 2018-11-01 14:39
 * @Description:
 */
@Service("caesTurnRecordService")
public class CaseTurnRecordService {

    private final Logger logger = LoggerFactory.getLogger(CaseTurnRecordService.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private CaseTurnRecordRepository caseTurnRecordRepository;


    private static final String INSERT_SQL = "INSERT INTO plc_case_turn_record (case_number," +
            " current_collector_id, current_collector_name, dept_id, dept_name, turn_goal, turn_type,turn_property," +
            "leave_due_date,rule_code,operator_real_name,operator_id,case_turn_time,created_at,updated_at,case_turn_in_time)" +
            "VALUES ( ?, ?, ?, ?, ?, ?, ? , ?, ?, ?, ?, ?, ?, ?, ?,?)";

    public void saveAllCaseTurnRecord(List<CaseTurnRecord> caseTurnRecords) {
        if (caseTurnRecords.size() <= 0) {
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        int start = 0;
        int size = batchSize;
        do {
            if (caseTurnRecords.size() - start < size) {
                //不足500数量，重新计算size
                size = caseTurnRecords.size() - start;
            }
            try {
                batchInsert(caseTurnRecords, start, size, INSERT_SQL);
            } catch (Exception e) {
                logger.error("批量保存失败，开始单个保存:saveAllCaseTurnRecord",e);
                // insertOne(size, start, INSERT_SQL, caseTurnRecords);
                throw new CjjServerException(ErrorResponseConstant.BATCH_SAVE_EXCEPTION_CODE, ErrorResponseConstant.BATCH_SAVE_EXCEPTION_MSG);
            }
            start += size;
        } while (start < caseTurnRecords.size());
    }


    private void batchInsert(final List<CaseTurnRecord> datas, final int start, final int size, String sql) {
        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                CaseTurnRecord data = datas.get(start + i);
                //设置具体的参数
                ps.setObject(1, data.getCaseNumber());
                ps.setObject(2, data.getCurrentCollectorId());
                ps.setObject(3, data.getCurrentCollectorName());
                ps.setObject(4, data.getDeptId());
                ps.setObject(5, data.getDeptName());
                ps.setObject(6, data.getTurnGoal().toString());
                ps.setObject(7, data.getTurnType().toString());
                ps.setObject(8, data.getTurnProperty().toString());
                ps.setObject(9, data.getLeaveDueDate());
                ps.setObject(10, data.getRuleCode());
                ps.setObject(11, data.getOperatorRealName());
                ps.setObject(12, data.getOperatorId());
                ps.setObject(13, data.getCaseTurnTime());
                ps.setObject(14, data.getCreatedAt());
                ps.setObject(15, data.getUpdatedAt());
                ps.setObject(16, data.getCaseTurnInTime());
            }

            @Override
            public int getBatchSize() {
                return size;
            }
        });
    }

    /**
     * 单个保存
     *
     * @param size
     * @param start
     * @param caseTurnRecords
     */
    private void insertOne(int size, int start, String sql, List<CaseTurnRecord> caseTurnRecords) {
        for (int i = 0; i < size; i++) {
            try {
                batchInsert(caseTurnRecords, start + i, 1, sql);
            } catch (Exception e) {
                logger.error("casePersonalContactsInsert,case_number:{},error信息{}:", caseTurnRecords.get(start + i).getCaseNumber(), e.getMessage());
            }
        }
    }


    /**
     * 转入/转出案件流转设置转入时间
     *
     * @param caseTurnRecord
     */
    public void setCaseTurnInTime(CaseTurnRecord caseTurnRecord) {
        Date now = new Date();
        caseTurnRecord.setCreatedAt(now);
        caseTurnRecord.setUpdatedAt(now);
        caseTurnRecord.setCaseTurnTime(now);
        TurnGoal turnGoal = caseTurnRecord.getTurnGoal();
        switch (turnGoal) {
            case SHIFT_TO:
                caseTurnRecord.setCaseTurnInTime(caseTurnRecord.getCreatedAt()!=null?caseTurnRecord.getCreatedAt():new Date());
                break;
            case SHIFT_OUT:
                String caseNumber = caseTurnRecord.getCaseNumber();
                TurnProperty turnProperty = caseTurnRecord.getTurnProperty();
                String ruleCode = caseTurnRecord.getRuleCode();
                Long currentCollectorId = caseTurnRecord.getCurrentCollectorId();
                //经办转出
                if (Objects.nonNull(caseTurnRecord.getCurrentCollectorId())) {
                    Date date = caseTurnRecordRepository.queryLatestCreatedTimeByCollector(caseNumber, ruleCode, currentCollectorId, turnProperty.name());
                    caseTurnRecord.setCaseTurnInTime(date);
                }else {
                    //委外机构转出
                    CaseTurnRecord record = caseTurnRecordRepository.findTurnInCompanyRecord(caseNumber, ruleCode, turnProperty.name());
                    if (Objects.nonNull(record)) {
                        caseTurnRecord.setCaseTurnInTime(record.getCaseTurnInTime());
                        caseTurnRecord.setDeptId(record.getDeptId());
                        caseTurnRecord.setDeptName(record.getDeptName());
                        logger.info("案件[{}]转出设置转入时间:{}", caseTurnRecord.getCaseNumber(), record.getCaseTurnInTime());
                    }else {
                        logger.info("案件[{}]未查到转入流水", caseTurnRecord.getCaseNumber());
                    }
                }
                break;
            default:
                break;
        }
    }

}
