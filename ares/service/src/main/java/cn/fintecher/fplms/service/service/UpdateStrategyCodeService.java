package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.StrategyCodeInfoRepository;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.StringTemplate;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 更新plc_case_info的决策码
 *
 * @Author: chenyuhu
 * @Date: 2021/9/8 10:09
 * @Description:
 */
@Service
public class UpdateStrategyCodeService {

    private static final Logger logger = LoggerFactory.getLogger(UpdateStrategyCodeService.class);
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private StrategyCodeInfoRepository codeInfoRepository;

    /*
     *更新决策码
     */
    private static final String UPDATE_STRATEGY_CODES = " UPDATE plc_case_info SET strategy_code =?,new_flag=?, updated_at = now() WHERE case_number = ?";

    public void updatedStrategyCodes(List<CaseInfo> caseInfos){
        if (caseInfos.size() <= 0){
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        int start = 0;
        int size = batchSize;
        do {
            if (caseInfos.size() - start < size) {
                //不足500数量，重新计算size
                size = caseInfos.size() - start;
            }
            try {
                logger.info("批量添加决策码变更日志");
                saveStrategyCodeInfo(caseInfos,start,size);
                batchUpdatedStrategyCodes(caseInfos, start, size, UPDATE_STRATEGY_CODES);
            } catch (Exception e) {
                logger.info("添加决策码变更日志");
                saveStrategyCodeInfo(caseInfos,start,size);
                logger.error("批量更新失败，开始单个更新");
                updateOne(size, start, UPDATE_STRATEGY_CODES, caseInfos);
            }
            start += size;
        } while (start < caseInfos.size());
    }

    private void batchUpdatedStrategyCodes(final List<CaseInfo> datas, final int start, final int size, String sql) {
        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                CaseInfo data = datas.get(start + i);
                //设置具体的参数
                ps.setObject(1, data.getStrategyCode());
                ps.setObject(2, data.getNewFlag());
                ps.setObject(3, data.getCaseNumber());
            }

            @Override
            public int getBatchSize() {
                return size;
            }
        });
    }

    /**
     * 单个更新
     *
     * @param size
     * @param start
     * @param caseInfos
     */
    private void updateOne(int size, int start, String sql, List<CaseInfo> caseInfos) {
        for (int i = 0; i < size; i++) {
            try {
                batchUpdatedStrategyCodes(caseInfos, start + i, 1, sql);
            } catch (Exception e) {
                logger.error("分案-分案信息更新失败,id:{},error信息{}:", caseInfos.get(start + i).getCaseNumber(), e.getMessage());
            }
        }
    }

    /**
     * 保存决策码日志
     *
     * @param caseInfos
     */
    public void saveStrategyCodeInfo(List<CaseInfo> caseInfos, int start, final int size) {
        int end=start+size >caseInfos.size()?caseInfos.size():start+size;
        start=start>caseInfos.size()?caseInfos.size():start;
        logger.info("截取集合start:{},end:{}",start,end);
        List<CaseInfo> caseInfoList = caseInfos.subList(start, end);
        //前移决策码集合
        List<CaseInfo> beforeCaseInfoList = caseInfoRepository.findByCaseNumberIn(caseInfoList.stream().map(CaseInfo::getCaseNumber).collect(Collectors.toList()));
        Map<String, Object> beforeStrategyCodeMap = new HashMap<>(16);
        Map<String, Object> currentStrategyCodeMap = new HashMap<>(16);
        if (CollectionUtils.isNotEmpty(beforeCaseInfoList)) {
            for (CaseInfo caseInfo : beforeCaseInfoList) {
                beforeStrategyCodeMap.put(caseInfo.getCaseNumber(), caseInfo);
            }
        }
        if (CollectionUtils.isNotEmpty(caseInfos)) {
            for (CaseInfo caseInfo : caseInfos) {
                currentStrategyCodeMap.put(caseInfo.getCaseNumber(), caseInfo);
            }
        }
        if (!beforeStrategyCodeMap.isEmpty() && !currentStrategyCodeMap.isEmpty()) {
            for (Map.Entry<String, Object> beforeCode : beforeStrategyCodeMap.entrySet()) {
                CaseInfo beforeCaseInfo = (CaseInfo) beforeCode.getValue();
                CaseInfo currentCaseInfo = (CaseInfo) currentStrategyCodeMap.get(beforeCode.getKey());

                logger.info("客户号caseNumber:{}前一决策码 beforeCaseInfo:{}，当前决策码 currentCaseInfo:{}",beforeCaseInfo.getCaseNumber(), beforeCaseInfo.getStrategyCode(), currentCaseInfo.getStrategyCode());
                if (StringUtils.isNotEmpty(beforeCaseInfo.getStrategyCode())&&!beforeCaseInfo.getStrategyCode().equals(currentCaseInfo.getStrategyCode()) && StringUtils.isNotEmpty(currentCaseInfo.getStrategyCode()) && !"".equals(currentCaseInfo.getStrategyCode())) {
                    try {
                        Optional<StrategyCodeInfo> codeInfo = codeInfoRepository.findOne(QStrategyCodeInfo.strategyCodeInfo.caseNumber.eq(beforeCaseInfo.getCaseNumber())
                                .and(QStrategyCodeInfo.strategyCodeInfo.beforeStrategyCode.eq(beforeCaseInfo.getStrategyCode()))
                                .and(QStrategyCodeInfo.strategyCodeInfo.currentStrategyCode.eq(currentCaseInfo.getStrategyCode()))
                                .and(QStrategyCodeInfo.strategyCodeInfo.uid.eq(beforeCaseInfo.getUid()))
                        );
                        //没有记录时添加，防止重复添加
                        if (!codeInfo.isPresent()) {
                            Date date = new Date();
                            StrategyCodeInfo strategyCodeInfo = StrategyCodeInfo.builder()
                                    .uid(beforeCaseInfo.getUid())
                                    .caseNumber(currentCaseInfo.getCaseNumber())
                                    .beforeStrategyCode(beforeCaseInfo.getStrategyCode())
                                    .currentStrategyCode(currentCaseInfo.getStrategyCode()).createdAt(date).updatedAt(date).build();

                            logger.info("决策码变更日志添加开始 strategyCodeInfo:{}", strategyCodeInfo);
                            codeInfoRepository.saveAndFlush(strategyCodeInfo);
                        }
                    } catch (Exception e) {
                        logger.info("决策码变更日志添加失败 e:{}", e.getMessage());
                    }
                }
            }
        }
    }
}



