package cn.caijiajia.aresplus.application.service;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseInfoRecordMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfoRecord;
import cn.caijiajia.collectionbase.enums.RuleCategory;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * The type Horizontal ultra vires auth.
 */
@Service
@Slf4j
public class HorizontalUltraViresAuth {

    @Autowired
    private Configs configs;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;

    private static final int HORIZONTAL_AUTH_OPEN_CHAR = 1;

    private static final String CACHE_CASE_PREFIX = "ares.hor.auth.case-";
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
     * Update case list auth.
     *
     * @param updateAuthCaseNumberList the update auth case number list
     */
    public void updateCaseListAuth(List<String> updateAuthCaseNumberList) {
        // 0.查询开关是否开启,1开启其他为关闭
        if (queryAuthIsOpen()) return;

        if (CollectionUtils.isEmpty(updateAuthCaseNumberList)) {
            return;
        }
        for (String caseNumber : updateAuthCaseNumberList) {
            redisTemplate.delete(caseNumber);
        }
    }

    /**
     * Create case list auth.
     *
     * @param updateAuthCaseNumberList the update auth case number list
     */
    public void createCaseListAuth(List<CaseInfoRecord> updateAuthCaseNumberList) {
        // 0.查询开关是否开启,1开启其他为关闭
        if (queryAuthIsOpen()) return;
        if (CollectionUtils.isEmpty(updateAuthCaseNumberList)) {
            return;
        }
        for (CaseInfoRecord caseInfoRecord : updateAuthCaseNumberList) {
            initRecordAuthDetail(caseInfoRecord);
        }
    }


    private boolean queryAuthIsOpen() {
        Integer horizontalAuthSwitch = configs.getHorizontalAuthSwitch();
        if (null == horizontalAuthSwitch || horizontalAuthSwitch == 0) {
            log.info("水平越权校验-未开启:{}", horizontalAuthSwitch);
            return true;
        }
        if (horizontalAuthSwitch != HORIZONTAL_AUTH_OPEN_CHAR) {
            log.info("水平越权校验-开关不等于1:{}", horizontalAuthSwitch);
            return true;
        }
        return false;
    }

    /**
     * Init record auth detail.
     *
     * @param caseInfoRecord the case info record
     */
    public void initRecordAuthDetail(CaseInfoRecord caseInfoRecord) {
        if (null == caseInfoRecord) {
            return;
        }
        String ruleCategory = caseInfoRecord.getRuleCategory();
        if (RuleCategory.OUTER.name().equals(ruleCategory)) {
            // 委外案件
            initOutRecordAuthDetail(caseInfoRecord);
        }
        if (RuleCategory.TEL.name().equals(ruleCategory) || RuleCategory.FORECAST.name().equals(ruleCategory)) {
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
        String key = CACHE_CASE_PREFIX + caseInfoRecord.getCaseNumber();
        List<String> majorList = new ArrayList<>();
        if (null != caseInfoRecord.getCurrentCollectorId() && 1 != caseInfoRecord.getCurrentCollectorId()) {
            // 分配到人，获取主催的部门信息
            majorList.add(caseInfoRecord.getCurrentCollectorId() + "");
        }
        Map<String, Object> value = createValueList(caseInfoRecord, majorList);
        // 当天过期
        setDataToRedis(key, value);
    }

    private Map<String, Object> createValueList(CaseInfoRecord caseInfoRecord, List<String> majorList) {
        Map<String, Object> value = new HashMap<>();
        value.put(MAJOR_KEY, majorList);
        if (null != caseInfoRecord.getCurrentDeptId()) {
            value.put(MAJOR_DEPT_KEY, caseInfoRecord.getCurrentDeptId());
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
     * Init self record auth detail.
     *
     * @param caseInfoRecord the case info record
     */
    public void initSelfRecordAuthDetail(CaseInfoRecord caseInfoRecord) {
        String key = CACHE_CASE_PREFIX + caseInfoRecord.getCaseNumber();
        List<String> majorList = new ArrayList<>();
        if (null != caseInfoRecord.getCurrentCollectorId() && 1 != caseInfoRecord.getCurrentCollectorId()) {
            // 获取主催的部门信息
            majorList.add(caseInfoRecord.getCurrentCollectorId() + "");
        }
        Map<String, Object> value = createValueList(caseInfoRecord, majorList);
        // 当天过期
        setDataToRedis(key, value);
    }

    /**
     * Sets data to redis.
     *
     * @param key   the key
     * @param value the value
     */
    public void setDataToRedis(String key, Map<String, Object> value) {
        DateTime dateTime = DateUtil.endOfDay(new Date());
        long expiredTime = DateUtil.between(new Date(), dateTime, DateUnit.SECOND);
        log.info("case-redis,key:{},value:{}", key, value);
        redisTemplate.opsForValue().set(key, value, expiredTime, TimeUnit.SECONDS);
    }

}
