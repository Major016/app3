package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

/** 委外团队案件池-取消分配
 * @Author: chenyuhu
 * @Date: 2021/9/15 17:14
 * @Description:
 */
@Service
public class OutSourceRecoveredCaseService {

    private static final Logger logger = LoggerFactory.getLogger(OutSourceRecoveredCaseService.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String RECOVERED_CASE = "update plc_case_info set allocated_status = ?,outsource_id =?,outsource_name=?," +
            "out_source_code=?,pre_out_source_id=?,entrust_end_date =?,entrust_date=?,outer_sign=?,pre_out_source_name =?,updated_at =now() where case_number =?";


    /**
     *  取消分配
     * @param caseInfos
     */
    @Transactional(rollbackFor = Exception.class)
    public void recoveredCase(List<CaseInfo> caseInfos){
        if (caseInfos.isEmpty()){
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        int start = 0;
        int size = batchSize;
        do {
            if(caseInfos.size() - start < size){
                //不足500数量，重新计算size
                size = caseInfos.size()-start;
            }
            try {
                batchUpdatedCaseInfo(caseInfos, start, size,RECOVERED_CASE);
            }catch (Exception e){
                logger.error("批量保存失败，开始单个保存");
                recoveredOneCaseInfo(size,start,RECOVERED_CASE,caseInfos);
            }
            start += size;
        } while (start < caseInfos.size());
    }


    private  void batchUpdatedCaseInfo(final List<CaseInfo> datas, final int start, final int size,String sql){
        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                CaseInfo data = datas.get(start+i);
                //设置具体的参数
                ps.setObject(1,data.getAllocatedStatus().toString());
                ps.setObject(2,data.getOutsourceId());
                ps.setObject(3,data.getOutsourceName());
                ps.setObject(4,data.getOutSourceCode());
                ps.setObject(5,data.getPreOutSourceId());
                ps.setObject(6,data.getEntrustEndDate());
                ps.setObject(7,data.getEntrustDate());
                ps.setObject(8,data.getOuterSign());
                ps.setObject(9,data.getPreOutSourceName());
                ps.setObject(10,data.getCaseNumber());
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
     * @param caseInfos
     */
    private void recoveredOneCaseInfo(int size,int start,String sql,List<CaseInfo> caseInfos){
        for (int i = 0; i < size; i++) {
            try {
                batchUpdatedCaseInfo(caseInfos, start+i, 1,sql);
            }catch (Exception e){
                logger.error("updatedOneCaseInfo,case_number:{},error信息{}:",
                        caseInfos.get(start+i).getCaseNumber(), e.getMessage());
            }
        }
    }

}

