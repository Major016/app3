package cn.caijiajia.themis.application.manager.asset;

import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.domain.constant.ThreadPoolConstants;
import cn.caijiajia.themis.domain.enums.AssetCaseTurnAction;
import cn.caijiajia.themis.domain.enums.AssetCaseTurnType;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetCaseTurnRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseTurnRecord;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.ibatis.cursor.Cursor;
import org.apache.ibatis.session.SqlSession;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * AssetCaseTurnManager
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class AssetCaseTurnManager {
    @Resource
    private AssetCaseTurnRecordDAO assetCaseTurnRecordDAO;
    @Resource
    private SqlSessionTemplate sqlSessionTemplate;
    @Resource(name = ThreadPoolConstants.THEMIS_ASSET_TASK_EXECUTOR)
    private ThreadPoolTaskExecutor threadPoolAssetTaskExecutor;
    @Resource
    private Configs configs;

    /**
     * 生成出让打标流水
     *
     * @param orderNoList     订单号
     * @param assignedSubject 受让主体
     * @param operator        操作人
     */
    public void batchInsertSoldCaseTagTurnRecord(List<String> orderNoList, String assignedSubject, String operator) {
        // 大小
        int batchInsertSize = configs.getThemisCaseConfig().getBatchInsertSize();
        try (SqlSession sqlSession = sqlSessionTemplate.getSqlSessionFactory().openSession();
             Cursor<AssetCaseInfo> assetCaseInfoCursor = sqlSession.getMapper(AssetCaseInfoDAO.class).selectByOrderNos(orderNoList)) {
            // 流水
            List<AssetCaseTurnRecord> assetCaseTurnRecordList = new ArrayList<>(batchInsertSize);
            int caseCount = 0;
            for (AssetCaseInfo assetCaseInfo : assetCaseInfoCursor) {
                // 生成出让审批通过打标流水
                AssetCaseTurnRecord lawCaseTurnRecord = AssetCaseTurnManager.getAssetCaseTurnRecord(assetCaseInfo,
                        AssetCaseTurnType.TAG, AssetCaseTurnAction.TAG_SOLD, operator);
                lawCaseTurnRecord.setAssignedSubject(assignedSubject);
                // 添加流水
                assetCaseTurnRecordList.add(lawCaseTurnRecord);
                // 小批量入库
                if (assetCaseTurnRecordList.size() >= batchInsertSize) {
                    // 批量写入
                    this.batchInsertCaseTurnRecordAsync(assetCaseTurnRecordList);
                    assetCaseTurnRecordList = new ArrayList<>(batchInsertSize);
                }
                caseCount++;
            }
            // 批量写入
            this.batchInsertCaseTurnRecordAsync(assetCaseTurnRecordList);
            log.info("batchInsertSoldCaseTagTurnRecord:auto recycle tag,total:{},suc size:{}", orderNoList.size(), caseCount);
        } catch (Exception e) {
            log.error("系统出让打标流水插入异常,orderNoList:{}", orderNoList, e);
        }
    }

    /**
     * 批量生成案件打标流水
     *
     * @param ids      案件
     * @param operator 操作人
     */
    public void batchInsertPacketTurnRecord(List<Long> ids, String operator) {
        //如果list为空就跳过
        if (CollectionUtils.isEmpty(ids)) {
            return;
        }
        // 大小
        int batchInsertSize = configs.getThemisCaseConfig().getBatchInsertSize();
        try (SqlSession sqlSession = sqlSessionTemplate.getSqlSessionFactory().openSession();
             Cursor<AssetCaseInfo> assetCaseInfoCursor = sqlSession.getMapper(AssetCaseInfoDAO.class).selectByIds(ids)) {
            // 流水
            List<AssetCaseTurnRecord> assetCaseTurnRecordList = new ArrayList<>(batchInsertSize);
            int caseCount = 0;
            for (AssetCaseInfo assetCaseInfo : assetCaseInfoCursor) {
                // 生成出让审批通过打标流水
                AssetCaseTurnRecord lawCaseTurnRecord = AssetCaseTurnManager.getAssetCaseTurnRecord(assetCaseInfo,
                        AssetCaseTurnType.TURN_IN, AssetCaseTurnAction.PACKET, operator);
                // 添加流水
                assetCaseTurnRecordList.add(lawCaseTurnRecord);
                // 小批量入库
                if (assetCaseTurnRecordList.size() >= batchInsertSize) {
                    // 批量写入
                    this.batchInsertCaseTurnRecordAsync(assetCaseTurnRecordList);
                    assetCaseTurnRecordList = new ArrayList<>(batchInsertSize);
                }
                caseCount++;
            }
            // 批量写入
            if(CollectionUtils.isNotEmpty(assetCaseTurnRecordList)){
                this.batchInsertCaseTurnRecordAsync(assetCaseTurnRecordList);
            }
            log.info("batchInsertPacketTurnRecord:auto recycle tag,total:{},suc size:{}", ids.size(), caseCount);
        } catch (Exception e) {
            log.error("系统出让打标流水插入异常,ids:{}", ids, e);
        }
    }

    /**
     * 生成待出让撤销打标流水
     *
     * @param orderNoList 订单号
     * @param operator    操作人
     */
    public void batchInsertSoldRevertCaseTagTurnRecord(List<String> orderNoList, String operator) {
        // 大小
        int batchInsertSize = configs.getThemisCaseConfig().getBatchInsertSize();
        try (SqlSession sqlSession = sqlSessionTemplate.getSqlSessionFactory().openSession();
             Cursor<AssetCaseInfo> assetCaseInfoCursor = sqlSession.getMapper(AssetCaseInfoDAO.class).selectByOrderNos(orderNoList)) {
            // 流水
            List<AssetCaseTurnRecord> assetCaseTurnRecordList = new ArrayList<>(batchInsertSize);
            int caseCount = 0;
            for (AssetCaseInfo assetCaseInfo : assetCaseInfoCursor) {
                //因为这时候assetCaseInfo没有batchNo等信息，所以需要先获取上一个流水数据(已剔除状态)
                AssetCaseTurnRecord lastAssetCaseTurnRecord = assetCaseTurnRecordDAO.getLastAssetCaseTurnRecord(assetCaseInfo.getOrderNo(), AssetCaseTurnAction.ELIMINATE.getCode());
                if(Objects.nonNull(lastAssetCaseTurnRecord)){
                    assetCaseInfo.setBatchNo(lastAssetCaseTurnRecord.getBatchNo());
                    assetCaseInfo.setCompanyCode(lastAssetCaseTurnRecord.getCompanyCode());
                    assetCaseInfo.setCompanyShortName(lastAssetCaseTurnRecord.getCompanyShortName());
                }
                // 生成出让审批通过打标流水
                AssetCaseTurnRecord assetCaseTurnRecord = AssetCaseTurnManager.getAssetCaseTurnRecord(assetCaseInfo,
                        AssetCaseTurnType.TAG, AssetCaseTurnAction.TAG_PRE_SOLD_REVERT, operator);
                // 添加流水
                assetCaseTurnRecordList.add(assetCaseTurnRecord);
                // 小批量入库
                if (assetCaseTurnRecordList.size() >= batchInsertSize) {
                    // 批量写入
                    this.batchInsertCaseTurnRecordAsync(assetCaseTurnRecordList);
                    assetCaseTurnRecordList = new ArrayList<>(batchInsertSize);
                }
                caseCount++;
            }
            // 批量写入
            this.batchInsertCaseTurnRecordAsync(assetCaseTurnRecordList);
            log.info("batchInsertSoldCaseTagTurnRecord:auto recycle tag,total:{},suc size:{}", orderNoList.size(), caseCount);
        } catch (Exception e) {
            log.error("系统出让打标流水插入异常,orderNoList:{}", orderNoList, e);
        }
    }

    /**
     * 生成案件待出让打标流水
     *
     * @param orderNoList 订单号
     * @param operator    操作人
     */
    public void batchInsertPreSoldCaseTagTurnRecord(List<String> orderNoList, String operator) {
        // 大小
        int batchInsertSize = configs.getThemisCaseConfig().getBatchInsertSize();
        try (SqlSession sqlSession = sqlSessionTemplate.getSqlSessionFactory().openSession();
             Cursor<AssetCaseInfo> assetCaseInfoCursor = sqlSession.getMapper(AssetCaseInfoDAO.class).selectByOrderNos(orderNoList)) {
            // 流水
            List<AssetCaseTurnRecord> assetCaseTurnRecordList = new ArrayList<>(batchInsertSize);
            int caseCount = 0;
            for (AssetCaseInfo assetCaseInfo : assetCaseInfoCursor) {
                // 生成待出让打标流水
                AssetCaseTurnRecord assetCaseTurnRecord = AssetCaseTurnManager.getAssetCaseTurnRecord(assetCaseInfo,
                        AssetCaseTurnType.TAG, AssetCaseTurnAction.TAG_PRE_SOLD, operator);
                // 添加流水
                assetCaseTurnRecordList.add(assetCaseTurnRecord);
                // 小批量入库
                if (assetCaseTurnRecordList.size() >= batchInsertSize) {
                    // 批量写入
                    this.batchInsertCaseTurnRecordAsync(assetCaseTurnRecordList);
                    assetCaseTurnRecordList = new ArrayList<>(batchInsertSize);
                }
                caseCount++;
            }
            // 批量写入
            this.batchInsertCaseTurnRecordAsync(assetCaseTurnRecordList);
            log.info("batchInsertPreSoldCaseTagTurnRecord:pre sold tag,total:{},suc size:{}", orderNoList.size(), caseCount);
        } catch (Exception e) {
            log.error("pre sold tag insert turn record error,orderNoList:{}", orderNoList, e);
        }
    }

    /**
     * 批量生成案件剔除打标流水
     *
     * @param orderNoList 订单号
     * @param operator    操作人
     */
    public void batchInsertEliminateTagTurnRecord(List<String> orderNoList, String operator) {
        // 大小
        int batchInsertSize = configs.getThemisCaseConfig().getBatchInsertSize();
        try (SqlSession sqlSession = sqlSessionTemplate.getSqlSessionFactory().openSession();
             Cursor<AssetCaseInfo> assetCaseInfoCursor = sqlSession.getMapper(AssetCaseInfoDAO.class).selectByOrderNos(orderNoList)) {
            // 流水
            List<AssetCaseTurnRecord> assetCaseTurnRecordList = new ArrayList<>(batchInsertSize);
            int caseCount = 0;
            for (AssetCaseInfo assetCaseInfo : assetCaseInfoCursor) {
                // 生成出让审批通过打标流水
                AssetCaseTurnRecord assetCaseTurnRecord = AssetCaseTurnManager.getAssetCaseTurnRecord(assetCaseInfo,
                        AssetCaseTurnType.TURN_OUT, AssetCaseTurnAction.ELIMINATE, operator);
                // 添加流水
                assetCaseTurnRecordList.add(assetCaseTurnRecord);
                // 小批量入库
                if (assetCaseTurnRecordList.size() >= batchInsertSize) {
                    // 批量写入
                    this.batchInsertCaseTurnRecordAsync(assetCaseTurnRecordList);
                    assetCaseTurnRecordList = new ArrayList<>(batchInsertSize);
                }
                caseCount++;
            }
            // 批量写入
            this.batchInsertCaseTurnRecordAsync(assetCaseTurnRecordList);
            log.info("batchInsertSoldCaseTagTurnRecord:auto recycle tag,total:{},suc size:{}", orderNoList.size(), caseCount);
        } catch (Exception e) {
            log.error("系统出让打标流水插入异常,orderNoList:{}", orderNoList, e);
        }
    }

    /**
     * 批量插入-异步
     *
     * @param list list
     */
    private void batchInsertCaseTurnRecordAsync(List<AssetCaseTurnRecord> list) {
        // 异步执行
        threadPoolAssetTaskExecutor.execute(() -> {
            try {
                this.batchInsertCaseTurnRecordSync(list);
            } catch (Exception e) {
                log.error("批量插入流水异常,list:{}", JsonUtil.writeValueAsString(list), e);
            }
        });
    }

    /**
     * 批量插入-同步
     *
     * @param list list
     */
    private void batchInsertCaseTurnRecordSync(List<AssetCaseTurnRecord> list) {
        try {
            if (CollectionUtils.isEmpty(list)) {
                return;
            }
            assetCaseTurnRecordDAO.batchInsertSelective(list);
        } catch (Exception e) {
            log.error("流水插入异常,item:{}", JsonUtil.writeValueAsString(list), e);
        }
    }

    /**
     * 组装流水
     *
     * @param assetCaseInfo       案件
     * @param assetCaseTurnType   类型
     * @param assetCaseTurnAction 动作
     * @param operator            操作人
     * @return AssetCaseTurnRecord
     */
    public static AssetCaseTurnRecord getAssetCaseTurnRecord(AssetCaseInfo assetCaseInfo,
                                                             AssetCaseTurnType assetCaseTurnType,
                                                             AssetCaseTurnAction assetCaseTurnAction,
                                                             String operator) {
        AssetCaseTurnRecord assetCaseTurnRecord = new AssetCaseTurnRecord();
        assetCaseTurnRecord.setOrderNo(assetCaseInfo.getOrderNo());
        assetCaseTurnRecord.setCompanyCode(assetCaseInfo.getCompanyCode());
        assetCaseTurnRecord.setCompanyShortName(assetCaseInfo.getCompanyShortName());
        assetCaseTurnRecord.setBatchNo(assetCaseInfo.getBatchNo());
        assetCaseTurnRecord.setTurnType(assetCaseTurnType.name());
        assetCaseTurnRecord.setAction(assetCaseTurnAction.name());
        assetCaseTurnRecord.setCreatedBy(operator);
        assetCaseTurnRecord.setUpdatedBy(operator);
        return assetCaseTurnRecord;
    }
}
