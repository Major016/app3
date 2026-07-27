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

/**
 * @Author: chenyuhu
 * @Date: 2021/8/18 19:40
 * @Description:
 */
@Service
public class OutSourceCaseInfoService {
    private static final Logger logger = LoggerFactory.getLogger(OutSourceCaseInfoService.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String UPATED_CASE_INFO = "update plc_case_info set outsource_id =?,outsource_name=?,entrust_date =?," +
            "entrust_end_date =?,pre_out_source_id=?,pre_out_source_name = ?,out_source_code=?,updated_at =now() where case_number =?";
    /**
     * 更新客户信息
     * @param caseInfos
     */
    public void updatedCaseInfo(List<CaseInfo> caseInfos){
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
                batchUpdatedCaseInfo(caseInfos, start, size,UPATED_CASE_INFO);
            }catch (Exception e){
                logger.error("批量保存失败，开始单个保存");
                updatedOneCaseInfo(size,start,UPATED_CASE_INFO,caseInfos);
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
                ps.setObject(1,data.getOutsourceId());
                ps.setObject(2,data.getOutsourceName());
                ps.setObject(3, data.getEntrustDate());
                ps.setObject(4, data.getEntrustEndDate());
                ps.setObject(5, data.getPreOutSourceId());
                ps.setObject(6, data.getPreOutSourceName());
                ps.setObject(7, data.getOutSourceCode());
                ps.setObject(8, data.getCaseNumber());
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
    private void updatedOneCaseInfo(int size,int start,String sql,List<CaseInfo> caseInfos){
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
