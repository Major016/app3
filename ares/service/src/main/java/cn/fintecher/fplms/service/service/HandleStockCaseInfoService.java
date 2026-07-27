package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.HandleStockCaseInfo;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import cn.fintecher.fplms.service.repository.HandleStockCaseInfoRepository;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

/**
 * @Author: chenyuhu
 * @Date: 2021/7/14 11:38
 * @Description:
 */
@Service
public class HandleStockCaseInfoService {

    private final Logger logger = LoggerFactory.getLogger(HandleStockCaseInfoService.class);

    @Autowired
    private JPAQueryFactory jpaQueryFactory;

    @Autowired
    private HandleStockCaseInfoRepository handleStockCaseInfoRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String INSERT_SQL= "INSERT INTO plc_handle_stock_case_info (user_id,stock_over_due_money,created_at,updated_at) " +
            "VALUES (?,?,now(),now())";

    public void truncateHandleStockInfo(){
        logger.info("清除经办名下存量案件信息，开始时间：{}", LocalDateUtils.getDateStr());
        handleStockCaseInfoRepository.trunCateHandleStockInfo();
        logger.info("已完成清除经办名下存量案件信息，结束时间：{}", LocalDateUtils.getDateStr());
    }

    public List<HandleStockCaseInfo> backUpStockInfo(){
        QCaseInfoRecord caseInfoRecord = QCaseInfoRecord.caseInfoRecord;
        return jpaQueryFactory.select(
                        Projections.bean(
                                HandleStockCaseInfo.class,
                                caseInfoRecord.currentCollectorId.as("userId"),
                                caseInfoRecord.caseInfo.totalOverdueAmount.sum().as("stockOverdueMoney")
                        )
                ).from(caseInfoRecord)
                .groupBy(caseInfoRecord.currentCollectorId)
                .fetchResults().getResults();
    }

    public void insertHandleStockInfo(){
        logger.info("进行经办名下存量案件信息备份，开始时间：{}", LocalDateUtils.getDateStr());
        List<HandleStockCaseInfo> handleStockCaseInfos = backUpStockInfo();
        if (handleStockCaseInfos.size()<=0){
            return;
        }
        saveStockInfoBackUp(handleStockCaseInfos);
        logger.info("已完成经办名下存量案件信息备份，结束时间：{}", LocalDateUtils.getDateStr());
    }

    public void saveStockInfoBackUp(List<HandleStockCaseInfo> handleStockCaseInfos){
        if (handleStockCaseInfos.size() <= 0){
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        int start = 0;
        int size = batchSize;
        do {
            if(handleStockCaseInfos.size() - start < size){
                //不足500数量，重新计算size
                size = handleStockCaseInfos.size()-start;
            }
            try {
                batchInsert(handleStockCaseInfos, start, size,INSERT_SQL);
            }catch (Exception e){
                logger.error("批量保存失败，开始单个保存");
                insertOne(size,start,INSERT_SQL,handleStockCaseInfos);
            }
            start += size;
        } while (start < handleStockCaseInfos.size());

    }
    private  void batchInsert(final List<HandleStockCaseInfo> datas, final int start, final int size,String sql){
        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                HandleStockCaseInfo data = datas.get(start+i);
                //设置具体的参数
                ps.setObject(1, data.getUserId());
                ps.setObject(2, data.getStockOverdueMoney());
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
     * @param handleStockCaseInfos
     */
    private void insertOne(int size,int start,String sql,List<HandleStockCaseInfo> handleStockCaseInfos){
        for (int i = 0; i < size; i++) {
            try {
                batchInsert(handleStockCaseInfos, start+i, 1,sql);
            }catch (Exception e){
                logger.error("handleStockCaseInfoInsert,userId:{},error信息{}:",handleStockCaseInfos.get(start+i).getUserId(), e.getMessage());
            }
        }
    }

}
