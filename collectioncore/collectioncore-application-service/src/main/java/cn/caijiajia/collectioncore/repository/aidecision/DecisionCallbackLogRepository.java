package cn.caijiajia.collectioncore.repository.aidecision;

import cn.caijiajia.collectioncore.config.structmap.aidecision.DecisionCallbackLogStructMapper;
import cn.caijiajia.collectioncore.domain.bo.aidecision.DecisionCallbackLogBo;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision.DecisionCallbackLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.DecisionCallbackLog;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 模型决策异步回调流水仓储层
 * <p>
 * 封装 decision_callback_log 表的所有业务操作，包括：
 * <ul>
 *   <li>回调写入：小脑异步回调时写入响应内容</li>
 *   <li>幂等判断：根据 action_serial 去重</li>
 *   <li>降级查询：根据 case_id 查最近一条回调日志，复用决策结果</li>
 *   <li>监控统计：回调次数等指标</li>
 * </ul>
 * </p>
 *
 * @author claude
 * @date 2026/05/09
 */
@Slf4j
@Repository
public class DecisionCallbackLogRepository {

    @Autowired
    private DecisionCallbackLogMapper decisionCallbackLogMapper;

    @Autowired
    private DecisionCallbackLogStructMapper decisionCallbackLogStructMapper;

    // ==================== 回调写入 ====================

    /**
     * 写入回调日志（小脑异步回调时调用）
     * <p>
     * action_serial 关联决策侧返回的唯一流水号，用于将 Kafka 异步结果
     * 与同步请求关联。幂等需在调用方通过
     * {@link #existsByActionSerial} 判断，或在 Service 层做去重。
     * </p>
     *
     * @param bo 回调日志 BO（至少包含 caseId、actionSerial）
     * @return 写入后的 BO（含自增主键 id）
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public DecisionCallbackLogBo insert(DecisionCallbackLogBo bo) {
        if (bo == null) {
            return null;
        }
        if (StringUtils.isBlank(bo.getCaseId()) || StringUtils.isBlank(bo.getActionSerial())) {
            log.warn("insert: caseId 或 actionSerial 为空");
            return null;
        }

        DecisionCallbackLog pojo = decisionCallbackLogStructMapper.toPojo(bo);
        decisionCallbackLogMapper.save(pojo);
        bo.setId(pojo.getId());
        log.info("写入回调日志: caseId={}, actionSerial={}", bo.getCaseId(), bo.getActionSerial());
        return bo;
    }

    // ==================== 幂等判断 ====================

    /**
     * 根据 action_serial 判断回调日志是否已存在（幂等去重）
     *
     * @param actionSerial 模型实时响应唯一流水号
     * @return true=已存在（跳过处理），false=不存在（需处理）
     */
    public boolean existsByActionSerial(String actionSerial) {
        if (StringUtils.isBlank(actionSerial)) {
            return false;
        }
        return decisionCallbackLogMapper.selectByActionSerial(actionSerial) != null;
    }

    // ==================== 降级查询 ====================

    /**
     * 查询指定案件最近一条回调日志（降级时复用最近的决策结果）
     * <p>
     * 小脑 API 不可用或超时时，复用该案件最近一次回调的响应内容。
     * </p>
     *
     * @param caseId 案件号
     * @return 最近一条回调日志的 BO，不存在返回 null
     */
    public DecisionCallbackLogBo findLatestByCaseId(String caseId) {
        if (StringUtils.isBlank(caseId)) {
            return null;
        }
        DecisionCallbackLog pojo = decisionCallbackLogMapper.selectLatestByCaseId(caseId);
        return pojo != null ? decisionCallbackLogStructMapper.toBo(pojo) : null;
    }

    // ==================== 查询方法 ====================

    /**
     * 根据 action_serial 查询回调日志
     *
     * @param actionSerial 模型实时响应唯一流水号
     * @return 回调日志 BO，不存在返回 null
     */
    public DecisionCallbackLogBo findByActionSerial(String actionSerial) {
        if (StringUtils.isBlank(actionSerial)) {
            return null;
        }
        DecisionCallbackLog pojo = decisionCallbackLogMapper.selectByActionSerial(actionSerial);
        return pojo != null ? decisionCallbackLogStructMapper.toBo(pojo) : null;
    }

    /**
     * 查询指定案件在指定时间范围内的回调日志
     *
     * @param caseId    案件号
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 回调日志 BO 列表（按 created_at DESC）
     */
    public List<DecisionCallbackLogBo> findByCaseIdAndTimeRange(String caseId, Date startTime, Date endTime) {
        List<DecisionCallbackLog> pojoList = decisionCallbackLogMapper.selectByCaseIdAndTimeRange(caseId, startTime, endTime);
        return decisionCallbackLogStructMapper.toBoList(pojoList);
    }

    /**
     * 分页查询回调日志（通用查询）
     *
     * @param caseId       案件号（可选）
     * @param actionSerial 模型实时响应唯一流水号（可选）
     * @param startTime    创建时间起始（可选）
     * @param endTime      创建时间结束（可选）
     * @param pageNum      页码
     * @param pageSize     每页大小
     * @return 分页结果
     */
    public PageInfo<DecisionCallbackLogBo> queryByPage(String caseId, String actionSerial,
                                                        Date startTime, Date endTime,
                                                        int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<DecisionCallbackLog> pojoList = decisionCallbackLogMapper.selectByCondition(
                caseId, actionSerial, startTime, endTime);
        PageInfo<DecisionCallbackLog> pojoPageInfo = new PageInfo<>(pojoList);

        PageInfo<DecisionCallbackLogBo> boPageInfo = new PageInfo<>();
        boPageInfo.setTotal(pojoPageInfo.getTotal());
        boPageInfo.setPageNum(pojoPageInfo.getPageNum());
        boPageInfo.setPageSize(pojoPageInfo.getPageSize());
        boPageInfo.setPages(pojoPageInfo.getPages());
        boPageInfo.setList(decisionCallbackLogStructMapper.toBoList(pojoList));
        return boPageInfo;
    }

    // ==================== 监控统计 ====================

    /**
     * 统计指定案件在指定时间范围内的回调次数
     *
     * @param caseId    案件号
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 回调次数
     */
    public int countByCaseIdAndTimeRange(String caseId, Date startTime, Date endTime) {
        return decisionCallbackLogMapper.countByCaseIdAndTimeRange(caseId, startTime, endTime);
    }
}
