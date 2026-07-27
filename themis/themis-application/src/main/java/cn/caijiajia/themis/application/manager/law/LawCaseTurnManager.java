package cn.caijiajia.themis.application.manager.law;

import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.constant.ThreadPoolConstants;
import cn.caijiajia.themis.domain.enums.LawCaseStatus;
import cn.caijiajia.themis.domain.enums.LawCaseTurnAction;
import cn.caijiajia.themis.domain.enums.LawCaseTurnType;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCaseTurnRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseTurnRecord;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.ibatis.cursor.Cursor;
import org.apache.ibatis.session.SqlSession;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;

/**
 * The type Law case turn manager.
 *
 * @Author dengyuanshuai
 * @Description 案件流转管理
 * @Date 2023 /9/22
 */
@Service
@Slf4j
public class LawCaseTurnManager {
    @Resource
    private LawCaseTurnRecordDAO lawCaseTurnRecordDAO;
    @Resource
    private SqlSessionTemplate sqlSessionTemplate;
    @Resource(name = ThreadPoolConstants.THEMIS_TASK_EXECUTOR)
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Resource
    private Configs configs;

    /**
     * 生成打标成功、委案流水-同步
     *
     * @param batchNo           批次号
     * @param orderNoList       订单号
     * @param updateLawCaseInfo 更新信息
     * @param operator          操作人
     */
    @Transactional(transactionManager = "transactionManager0",propagation = Propagation.NOT_SUPPORTED)
    public void batchInsertEntrustAndTagCaseTurnRecordSync(String batchNo, List<String> orderNoList,
                                                           LawCaseInfo updateLawCaseInfo, String operator) {
        // 在案件的流水中生成一条动作为“委案”的流水，案件范围为：批次下案件状态“待委案”
        try (SqlSession sqlSession = sqlSessionTemplate.getSqlSessionFactory().openSession();
             Cursor<LawCaseInfo> lawCaseInfoCursor = sqlSession.getMapper(LawCaseInfoDAO.class)
                     .selectByOrderNoAndCaseStatus(orderNoList, Collections.singletonList(LawCaseStatus.TO_BE_ENTRUST.getCode()))) {
            // 批次大小
            int batchInsertSize = configs.getThemisCaseConfig().getBatchInsertSize();
            List<LawCaseTurnRecord> lawCaseTurnRecordList = new ArrayList<>(batchInsertSize);
            int caseCount = 0;
            for (LawCaseInfo lawCaseInfo : lawCaseInfoCursor) {
                // 案件最新数据
                lawCaseInfo.setCaseStatus(updateLawCaseInfo.getCaseStatus());
                lawCaseInfo.setEntrustEndDate(updateLawCaseInfo.getEntrustEndDate());
                lawCaseInfo.setUpdatedBy(updateLawCaseInfo.getUpdatedBy());
                // 委案打标流水
                LawCaseTurnRecord tagSucLawCaseTurnRecord = LawCaseTurnManager.getLawCaseTurnRecord(lawCaseInfo, LawCaseTurnType.TAG, LawCaseTurnAction.LITIGATION, operator);
                lawCaseTurnRecordList.add(tagSucLawCaseTurnRecord);
                // 委案流水
                LawCaseTurnRecord entrustLawCaseTurnRecord = LawCaseTurnManager.getLawCaseTurnRecord(lawCaseInfo, LawCaseTurnType.TURN_IN, LawCaseTurnAction.ENTRUST, operator);
                lawCaseTurnRecordList.add(entrustLawCaseTurnRecord);
                // 小批量入库
                if (lawCaseTurnRecordList.size() >= batchInsertSize) {
                    this.batchInsertCaseTurnRecordAsync(lawCaseTurnRecordList);
                    lawCaseTurnRecordList = new ArrayList<>(batchInsertSize);
                }
                caseCount++;
            }
            this.batchInsertCaseTurnRecordAsync(lawCaseTurnRecordList);
            log.info("batchNo:{},entrust caseSize:{}", batchNo, caseCount);
        } catch (Exception e) {
            log.error("委案流水插入异常,batchNo:{}", batchNo, e);
        }
    }

    /**
     * 生成回收流水-同步
     *
     * @param batchNo 批次号
     */
    @Transactional(transactionManager = "transactionManager0",propagation = Propagation.NOT_SUPPORTED)
    public void batchInsertAutoRecycleCaseTurnRecordSync(String batchNo) {
        try (SqlSession sqlSession = sqlSessionTemplate.getSqlSessionFactory().openSession();
             Cursor<LawCaseInfo> lawCaseInfoCursor = sqlSession.getMapper(LawCaseInfoDAO.class).selectByBatchNoAndCaseStatusAndEntrustEndDate(batchNo, LawCaseStatus.ENTRUSTED.getCode(), new Date())) {
            // 批次大小
            int batchInsertSize = configs.getThemisCaseConfig().getBatchInsertSize();
            // 批次数据
            List<LawCaseTurnRecord> lawCaseTurnRecordList = new ArrayList<>(batchInsertSize);
            int caseCount = 0;
            for (LawCaseInfo lawCaseInfo : lawCaseInfoCursor) {
                // 回收打标流水
                LawCaseTurnRecord lawCaseTurnRecord = LawCaseTurnManager.getLawCaseTurnRecord(lawCaseInfo, LawCaseTurnType.TURN_OUT, LawCaseTurnAction.AUTO_RECYCLE, Constants.SYSTEM);
                lawCaseTurnRecordList.add(lawCaseTurnRecord);
                if (lawCaseTurnRecordList.size() >= batchInsertSize) {
                    // 小批量入库
                    this.batchInsertCaseTurnRecordAsync(lawCaseTurnRecordList);
                    lawCaseTurnRecordList = new ArrayList<>(batchInsertSize);
                }
                caseCount++;
            }
            this.batchInsertCaseTurnRecordAsync(lawCaseTurnRecordList);
            log.info("batchNo:{},auto recycle caseSize:{}", batchNo, caseCount);
        } catch (Exception e) {
            log.error("系统回收流水插入异常,batchNo:{}", batchNo, e);
        }
    }

    /**
     * 生成回收打标流水-同步
     *
     * @param orderNoList 订单号
     */
    @Transactional(transactionManager = "transactionManager0",propagation = Propagation.NOT_SUPPORTED)
    public void batchInsertRecycleCaseTagTurnRecordSync(List<String> orderNoList) {
        try (SqlSession sqlSession = sqlSessionTemplate.getSqlSessionFactory().openSession();
             Cursor<LawCaseInfo> lawCaseInfoCursor = sqlSession.getMapper(LawCaseInfoDAO.class).selectByOrderNos(orderNoList)) {
            // 大小
            int batchInsertSize = configs.getThemisCaseConfig().getBatchInsertSize();
            List<LawCaseTurnRecord> lawCaseTurnRecordList = new ArrayList<>(batchInsertSize);
            int caseCount = 0;
            for (LawCaseInfo lawCaseInfo : lawCaseInfoCursor) {
                // 查询最新一条回收的流水，用于回填批次、公司信息
                LawCaseTurnRecord lawCaseTurnSimpleRecord = lawCaseTurnRecordDAO.selectByOrderNoAndCaseTurnAction(lawCaseInfo.getOrderNo(),
                        Arrays.asList(LawCaseTurnAction.AUTO_RECYCLE.getCode(), LawCaseTurnAction.MANUAL_RECYCLE.getCode()));
                // 生成回收打标流水
                LawCaseTurnRecord lawCaseTurnRecord = LawCaseTurnManager.getLawCaseTurnRecord(lawCaseInfo, LawCaseTurnType.TAG, LawCaseTurnAction.LITIGATION_REVERT, Constants.SYSTEM);
                // 使用回收的流水，回填批次、公司信息
                if (lawCaseTurnSimpleRecord != null) {
                    lawCaseTurnRecord.setBatchNo(lawCaseTurnSimpleRecord.getBatchNo());
                    lawCaseTurnRecord.setCompanyCode(lawCaseTurnSimpleRecord.getCompanyCode());
                    lawCaseTurnRecord.setCompanyShortName(lawCaseTurnSimpleRecord.getCompanyShortName());
                }
                lawCaseTurnRecordList.add(lawCaseTurnRecord);
                // 小批量入库
                if (lawCaseTurnRecordList.size() >= batchInsertSize) {
                    // 批量写入
                    this.batchInsertCaseTurnRecordAsync(lawCaseTurnRecordList);
                    lawCaseTurnRecordList = new ArrayList<>(batchInsertSize);
                }
                caseCount++;
            }
            // 批量写入
            this.batchInsertCaseTurnRecordAsync(lawCaseTurnRecordList);
            log.info("auto recycle tag,total:{},suc size:{}", orderNoList.size(), caseCount);
        } catch (Exception e) {
            log.error("系统回收打标流水插入异常,orderNoList:{}", orderNoList, e);
        }
    }

    /**
     * 生成剔除流水-异步
     *
     * @param lawCaseInfoList 订单
     * @param operator        操作人
     */
    public void batchInsertEliminateCaseTurnRecordAsync(List<LawCaseInfo> lawCaseInfoList, String operator) {
        // 异步执行
        threadPoolTaskExecutor.execute(() -> {
            try {
                this.batchInsertEliminateCaseTurnRecordSync(lawCaseInfoList, operator);
            } catch (Exception e) {
                log.error("生成剔除流水异常,operator:{}", operator, e);
            }
        });
    }

    /**
     * 生成剔除流水
     *
     * @param lawCaseInfoList 订单
     * @param realName        操作人
     */
    private void batchInsertEliminateCaseTurnRecordSync(List<LawCaseInfo> lawCaseInfoList, String realName) {
        // 在案件的流水中生成一条动作为“剔除”的流水
        List<LawCaseTurnRecord> lawCaseTurnRecordList = new ArrayList<>();
        int caseCount = 0;
        for (LawCaseInfo lawCaseInfo : lawCaseInfoList) {
            LawCaseTurnRecord lawCaseTurnRecord = LawCaseTurnManager.getLawCaseTurnRecord(lawCaseInfo, LawCaseTurnType.TURN_OUT, LawCaseTurnAction.ELIMINATE, realName);
            lawCaseTurnRecordList.add(lawCaseTurnRecord);
            if (lawCaseTurnRecordList.size() >= configs.getThemisCaseConfig().getBatchInsertSize()) {
                this.batchInsertCaseTurnRecordSync(lawCaseTurnRecordList);
                lawCaseTurnRecordList.clear();
            }
            caseCount++;
        }
        this.batchInsertCaseTurnRecordSync(lawCaseTurnRecordList);
        log.info("eliminate caseSize:{}", caseCount);
    }

    /**
     * 批量插入-异步
     *
     * @param list list
     */
    public void batchInsertCaseTurnRecordAsync(List<LawCaseTurnRecord> list) {
        // 异步执行
        threadPoolTaskExecutor.execute(() -> {
            try {
                this.batchInsertCaseTurnRecordSync(list);
            } catch (Exception e) {
                log.error("批量插入流水异常,list:{}", JsonUtil.writeValueAsString(list), e);
            }
        });
    }

    /**
     * 批量插入
     *
     * @param list list
     */
    private void batchInsertCaseTurnRecordSync(List<LawCaseTurnRecord> list) {
        try {
            if (CollectionUtils.isEmpty(list)) {
                return;
            }
            lawCaseTurnRecordDAO.batchInsert(list);
        } catch (Exception e) {
            log.error("流水插入异常,item:{}", JsonUtil.writeValueAsString(list), e);
        }
    }

    /**
     * 插入
     *
     * @param lawCaseTurnRecord lawCaseTurnRecord
     */
    public void insertCaseTurnRecordSync(LawCaseTurnRecord lawCaseTurnRecord) {
        lawCaseTurnRecordDAO.insertSelective(lawCaseTurnRecord);
    }

    /**
     * 组装流水
     *
     * @param lawCaseInfo       the law case info
     * @param lawCaseTurnType   the law case turn type
     * @param lawCaseTurnAction the law case turn action
     * @param operator          the operator
     * @return law case turn record
     */
    public static LawCaseTurnRecord getLawCaseTurnRecord(LawCaseInfo lawCaseInfo,
                                                         LawCaseTurnType lawCaseTurnType,
                                                         LawCaseTurnAction lawCaseTurnAction,
                                                         String operator) {
        LawCaseTurnRecord lawCaseTurnRecord = new LawCaseTurnRecord();
        lawCaseTurnRecord.setOrderNo(lawCaseInfo.getOrderNo());
        lawCaseTurnRecord.setCompanyShortName(lawCaseInfo.getCompanyShortName());
        lawCaseTurnRecord.setCompanyCode(lawCaseInfo.getCompanyCode());
        lawCaseTurnRecord.setTurnType(lawCaseTurnType.name());
        lawCaseTurnRecord.setAction(lawCaseTurnAction.name());
        lawCaseTurnRecord.setBatchNo(lawCaseInfo.getBatchNo());
        lawCaseTurnRecord.setEntrustEndDate(lawCaseInfo.getEntrustEndDate());
        lawCaseTurnRecord.setOperatorId(lawCaseInfo.getOperatorId());
        lawCaseTurnRecord.setOperatorName(lawCaseInfo.getOperatorName());
        lawCaseTurnRecord.setAllotDate(lawCaseInfo.getAllotDate());
        lawCaseTurnRecord.setCreatedBy(operator);
        lawCaseTurnRecord.setUpdatedBy(operator);
        return lawCaseTurnRecord;
    }
}
