package cn.fintecher.fplms.service.auth;

import cn.caijiajia.collectionbase.config.CollectionRedisKey;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.service.auth.CaseAuthService;
import cn.hutool.core.util.ArrayUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The type Case auth component.
 */
@Slf4j
@Component
public class CaseAuthComponent {

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private AuthRedisComponent authRedisComponent;
    @Autowired
    private DeptAuthComponent deptAuthComponent;

    @Autowired
    private CaseAuthService caseAuthService;

    @Resource(name = "checkCaseAcceptTaskExecutor")
    private ThreadPoolTaskExecutor checkCaseAcceptTaskExecutor;

    /**
     * 主催
     */
    private static final String MAJOR_KEY = "major";
    /**
     * 协催
     */
    private static final String ASSIST_KEY = "assist";
    /**
     * 主催部门信息
     */
    private static final String MAJOR_DEPT_KEY = "majorDept";
    /**
     * 协催部门信息
     */
    private static final String ASSIST_DEPT_KEY = "assistDept";

    /**
     * Del case auth.
     *
     * @param caseNumber the case number
     */
    public void delCaseAuth(String caseNumber) {
        // 删除当前案件key
        String key = CollectionRedisKey.Auth.CACHE_CASE_PREFIX + caseNumber;
        authRedisComponent.deleteKey(key);
    }

    /**
     * Create auth detail.
     *
     * @param caseNumber the case number
     */
    public void createAuthDetail(String caseNumber) {
        Iterable<CaseInfoRecord> all = caseInfoRecordRepository.findAll(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseNumber));

        if (!IterableUtils.isEmpty(all)) {
            all.forEach(this::initRecordAuthDetail);
        }
    }

    /**
     * Init record auth detail.
     *
     * @param caseInfoRecord the case info record
     */
    public void initRecordAuthDetail(CaseInfoRecord caseInfoRecord) {
        if (null == caseInfoRecord || null == caseInfoRecord.getCaseInfo()) {
            return;
        }

        RuleCategory ruleCategory = caseInfoRecord.getCaseInfo().getRuleCategory();
        if (RuleCategory.OUTER.equals(ruleCategory)) {
            // 委外案件
            initOutRecordAuthDetail(caseInfoRecord);
        }

        if (RuleCategory.TEL.equals(ruleCategory) || RuleCategory.FORECAST.equals(ruleCategory) || RuleCategory.MEDIATION.equals(ruleCategory)) {
            // 电催或预测外呼案件
            initSelfRecordAuthDetail(caseInfoRecord);
        }
    }

    /**
     * Init out record auth detail.
     *
     * @param caseInfoRecord the case info record
     */
    public void initOutRecordAuthDetail(CaseInfoRecord caseInfoRecord) {
        String key = CollectionRedisKey.Auth.CACHE_CASE_PREFIX + caseInfoRecord.getCaseInfo().getCaseNumber();
        List<String> majorList = new ArrayList<>();
        if (null != caseInfoRecord.getCurrentCollectorId() && 1 != caseInfoRecord.getCurrentCollectorId()) {
            // 分配到人，获取主催的部门信息
            majorList.add(caseInfoRecord.getCurrentCollectorId() + "");
        }

        Map<String, Object> value = createValueList(caseInfoRecord, majorList);

        // 当天过期
        authRedisComponent.setDataToRedis(key, value);
    }

    /**
     * Init self record auth detail.
     *
     * @param caseInfoRecord the case info record
     */
    public void initSelfRecordAuthDetail(CaseInfoRecord caseInfoRecord) {
        String key = CollectionRedisKey.Auth.CACHE_CASE_PREFIX + caseInfoRecord.getCaseInfo().getCaseNumber();

        List<String> majorList = new ArrayList<>();
        if (null != caseInfoRecord.getCurrentCollectorId() && 1 != caseInfoRecord.getCurrentCollectorId()) {
            // 获取主催的部门信息
            majorList.add(caseInfoRecord.getCurrentCollectorId() + "");
        }

        Map<String, Object> value = createValueList(caseInfoRecord, majorList);

        // 当天过期
        authRedisComponent.setDataToRedis(key, value);
    }

    private Map<String, Object> createValueList(CaseInfoRecord caseInfoRecord, List<String> majorList) {
        Map<String, Object> value = new HashMap<>();
        value.put(MAJOR_KEY, majorList);
        if (null != caseInfoRecord.getDeptId()) {
            value.put(MAJOR_DEPT_KEY, caseInfoRecord.getDeptId());
        }

        List<String> assistList = new ArrayList<>();
        if (null != caseInfoRecord.getAssistCollectorId()) {
            String assistId = caseInfoRecord.getAssistCollectorId() + "";
            assistList.add(assistId);
            value.put(ASSIST_DEPT_KEY, caseInfoRecord.getAssistDeptId());
        }

        value.put(ASSIST_KEY, assistList);
        return value;
    }


    /**
     * Find person key boolean.
     *
     * @param caseNumber the case number
     * @param userId     the user id
     * @return the boolean
     */
    public boolean findPersonKey(String caseNumber, String userId) {
        String key = CollectionRedisKey.Auth.CACHE_CASE_PREFIX + caseNumber;
        Object obj = authRedisComponent.getObjValue(key);
        if (null != obj) {
            AtomicBoolean flag = new AtomicBoolean(false);

            String valueStr = JSON.toJSONString(obj);
            JSONObject jsonObject = JSON.parseObject(valueStr);
            JSONArray majorArray = jsonObject.getJSONArray(MAJOR_KEY);
            if (!majorArray.isEmpty()) {
                majorArray.forEach(v -> {
                    if (v.equals(userId)) {
                        flag.set(true);
                    }
                });
            }

            if (flag.get()) {
                return true;
            }

            // 主催不存在，查询协催是否存在
            JSONArray assistArray = jsonObject.getJSONArray(ASSIST_KEY);
            if (!assistArray.isEmpty()) {
                assistArray.forEach(v -> {
                    if (v.equals(userId)) {
                        flag.set(true);
                    }
                });
            }

            return flag.get();
        }

        log.info("水平越权未查找到当前key:{}", key);
        return false;
    }

    /**
     * Find person key by db case info record.
     *
     * @param caseNumber the case number
     * @return the case info record
     */
    public CaseInfoRecord findPersonKeyByDb(String caseNumber) {
        Optional<CaseInfoRecord> optional = caseInfoRecordRepository.findOne(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseNumber));
        if (optional.isPresent()) {
//            for (CaseInfoRecord record : all) {
                // 只会存在一条
                return optional.get();
//            }
        }

        return null;
    }


    /**
     * Find team key boolean.
     *
     * @param caseNumber the case number
     * @param deptMsg    the dept msg
     * @return the boolean
     */
    public boolean findTeamKey(String caseNumber, String deptMsg) {
        String key = CollectionRedisKey.Auth.CACHE_CASE_PREFIX + caseNumber;
        Object obj = authRedisComponent.getObjValue(key);
        if (null != obj) {
            String valueStr = JSON.toJSONString(obj);
            JSONObject jsonObject = JSON.parseObject(valueStr);

            Long majorDeptObj = jsonObject.getLong(MAJOR_DEPT_KEY);
            if (null != majorDeptObj) {
                // 查询当前案件主催部门的父子结构
                String majorCaseDeptStr = deptAuthComponent.findDeptMsgById(majorDeptObj);
                if (deptContains(deptMsg, majorCaseDeptStr)) {
                    return true;
                }
            }

            Long assistDeptObj = jsonObject.getLong(ASSIST_DEPT_KEY);
            if (null != assistDeptObj) {
                // 查询当前案件协催部门的父子结构
                String assistCaseDeptStr = deptAuthComponent.findDeptMsgById(assistDeptObj);
                if (deptContains(deptMsg, assistCaseDeptStr)) {
                    return true;
                }
            }
        }

        log.info("水平越权未查找到当前key:{}", key);
        return false;
    }


    /**
     * Dept contains boolean.
     *
     * @param first the first
     * @param last  the last
     * @return the boolean
     */
    public boolean deptContains(String first, String last) {
        String[] firstArray = first.split("-");
        String[] lastArray = last.split("-");

        if (firstArray.length > lastArray.length) {
            // 用户所属部门父子节点数大于案件部门父子节点数
            return false;
        }

        if (firstArray.length == lastArray.length) {
            return first.equals(last);
        }

        String[] compareArray = new String[firstArray.length];
        System.arraycopy(lastArray, 0, compareArray, 0, firstArray.length);

        String compareStr = ArrayUtil.join(compareArray, "-");
        return first.equals(compareStr);
    }

    /**
     * 租户Code是否匹配
     *
     * @param caseNumber       客户号
     * @param selectTenantCode 当前用户选中的租户Code
     * @return boolean true 是 false 否
     */
    public boolean isTenantCodeMatch(String caseNumber, String selectTenantCode) {
        String tenantCode = caseInfoRepository.findTenantCodeByCaseNumber(caseNumber);
        if (StringUtils.isBlank(tenantCode)) {
            log.info("tenantCode is blank,caseNumber:{},tenantCode:{},selectTenantCode:{}", caseNumber, tenantCode,
                    selectTenantCode);
            return true;
        }
        if (selectTenantCode.equals(tenantCode)) {
            return true;
        }
        log.info("caseNumber:{},tenantCode:{},selectTenantCode:{}", caseNumber, tenantCode, selectTenantCode);
        return false;
    }

    /**
     * 检查案件是否有访问权限
     *
     * @param caseNumber 案件号
     * @param dataAuth 数据权限标识
     * @return 结果码
     */
    public String checkCaseAccess(String caseNumber, String dataAuth) {
        // 检查案件黑名单
        CompletableFuture<String> checkBlackAsync = CompletableFuture.supplyAsync(
                () -> caseAuthService.checkBlackCase(caseNumber) ? CommonFlag.YES.getCodeStringValue() : CommonFlag.NO.getCodeStringValue(),
                checkCaseAcceptTaskExecutor
        );

        // 检查案件停催状态
        CompletableFuture<String> stopCollectionAsync = CompletableFuture.supplyAsync(
                () -> caseAuthService.checkStopCollectionCaseCache(caseNumber, dataAuth),
                checkCaseAcceptTaskExecutor
        );

        // 等待所有异步任务完成, 超时时间1秒
        try {
            CompletableFuture.allOf(checkBlackAsync, stopCollectionAsync).get(1, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException e) {
            throw new CjjClientException(500, "获取案件拦截权限时异常，请稍后重试!", e);
        } catch (TimeoutException e) {
            log.error("获取案件{}的拦截权限时超时，超过1秒!", caseNumber, e);
        }

        String blackCaseFlag = null;
        String stopCollectionFlag = null;
        try {
            blackCaseFlag = checkBlackAsync.get(1, TimeUnit.SECONDS);
            log.debug("黑名单及停催拦截校验，blackCaseFlag:{}", blackCaseFlag);
            stopCollectionFlag = stopCollectionAsync.get(1, TimeUnit.SECONDS);
            log.debug("黑名单及停催拦截校验，stopCollectionFlag:{}", stopCollectionFlag);
        } catch (Exception e) {
            log.error("获取案件{}的拦截权限结果时异常!", caseNumber, e);
        }

        // 检查案件黑名单状态，若为是则直接返回
        if (CommonFlag.YES.getCodeStringValue().equals(blackCaseFlag)) {
            return CommonFlag.YES.getCodeStringValue();
        }
        // 继续检查案件停催状态，若为null则直接返回放行
        if (stopCollectionFlag == null) {
            return "NT";
        }
        return stopCollectionFlag;
    }

}
