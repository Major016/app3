package cn.caijiajia.themis.application.job.law.impl;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.themis.application.converter.law.LawCaseInfoConverter;
import cn.caijiajia.themis.application.job.AbstractDpOssHandler;
import cn.caijiajia.themis.application.job.context.DpOssContext;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.domain.law.LawCaseExtraInfoBO;
import cn.caijiajia.themis.domain.law.LawCaseInfoBO;
import cn.caijiajia.themis.domain.config.DpOssConfig;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCaseExtraInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCase;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseExtraInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 法诉案件信息导入Job
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class LawCaseInfoImportService extends AbstractDpOssHandler<DpOssContext, LawCase> {
    @Resource
    private LawCaseInfoConverter lawCaseInfoConverter;
    @Resource
    private LawCaseInfoDAO lawCaseInfoDAO;
    @Resource
    private LawCaseExtraInfoDAO lawCaseExtraInfoDAO;

    /**
     * 准备上下文
     *
     * @param context context
     */
    @Override
    public void prepareContext(DpOssContext context) {
        // jobType
        context.setJobType(JobType.LAW_CASE_INFO_IMPORT_JOB);
        // redisLockKey
        context.setRedisLockKey(RedisLockKey.LAW_CASE_INFO_IMPORT_JOB);
        // dp
        final DpOssConfig dpOssConfig = super.configs.getDpOssConfig();
        context.setFlagTable(dpOssConfig.getLawPushResultDf());
        context.setDataTable(dpOssConfig.getLawCaseInfoMonthDi());
        // ds and batchNo
        super.prepareDsAndBatchNo(context);
    }

    /**
     * 保存数据
     * @param context  context
     * @param dataList 数据
     */
    @Override
    protected void saveSingleFileContent(DpOssContext context, List<LawCase> dataList) {
        List<LawCaseInfo> lawCaseInfoInsertList = new ArrayList<>();
        List<LawCaseInfo> lawCaseInfoUpdateList = new ArrayList<>();
        List<LawCaseExtraInfo> lawCaseExtraInfoInsertList = new ArrayList<>();
        List<LawCaseExtraInfo> lawCaseExtraInfoUpdateList = new ArrayList<>();
        dataList.forEach(item -> {
            LawCaseInfo lawCaseInfo = item.getLawCaseInfo();
            if (lawCaseInfo.getId() == null) {
                lawCaseInfoInsertList.add(lawCaseInfo);
            } else {
                lawCaseInfoUpdateList.add(lawCaseInfo);
            }
            LawCaseExtraInfo lawCaseExtraInfo = item.getLawCaseExtraInfo();
            if (lawCaseExtraInfo.getId() == null) {
                lawCaseExtraInfoInsertList.add(lawCaseExtraInfo);
            } else {
                lawCaseExtraInfoUpdateList.add(lawCaseExtraInfo);
            }
        });
        // 批量插入
        if (CollectionUtils.isNotEmpty(lawCaseInfoInsertList)) {
            lawCaseInfoDAO.batchInsertSelective(lawCaseInfoInsertList);
        }
        // 批量更新
        if (CollectionUtils.isNotEmpty(lawCaseInfoUpdateList)) {
            lawCaseInfoDAO.batchUpdateSelective(lawCaseInfoUpdateList);
        }
        // 批量插入
        if (CollectionUtils.isNotEmpty(lawCaseExtraInfoInsertList)) {
            lawCaseExtraInfoDAO.batchInsertSelective(lawCaseExtraInfoInsertList);
        }
        // 批量更新
        if (CollectionUtils.isNotEmpty(lawCaseExtraInfoUpdateList)) {
            lawCaseExtraInfoDAO.batchUpdateSelective(lawCaseExtraInfoUpdateList);
        }
    }

    /**
     * 解析行数据
     *
     * @param dpTableConfig dpTableConfig
     * @param lineContent   lineContent
     * @return LawCase
     */
    @SuppressWarnings("Duplicates")
    @Override
    protected LawCase parseLineContent(DpOssConfig.DpTableConfig dpTableConfig, String lineContent) {
        String[] fields = lineContent.split(Constants.COMMA_EN);
        Integer columnNum = dpTableConfig.getColumnNum();
        if (fields.length < columnNum) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "column mismatch,length:" + fields.length + ",columnNum:" + +columnNum);
        }
        Map<String, String> fieldMap = super.parseLineContentFields(dpTableConfig, fields);
        String orderNo = fieldMap.get(LawBeanFieldKey.ORDER_NO.getCode());
        if (StringUtils.isBlank(orderNo)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "orderNo isBlank,fieldMap:" + JsonUtil.writeValueAsString(fieldMap));
        }
        LawCaseInfo lawCaseInfoDb = lawCaseInfoDAO.selectIdAndCaseStatusByOrderNo(orderNo);
        // 限制部分状态可更新案件
        boolean isNeedSkip = lawCaseInfoDb != null && !LawCaseStatus.INIT.getCode().equals(lawCaseInfoDb.getCaseStatus())
                && !LawCaseStatus.TO_BE_ENTRUST.getCode().equals(lawCaseInfoDb.getCaseStatus())
                && !LawCaseStatus.RECYCLE.getCode().equals(lawCaseInfoDb.getCaseStatus())
                && !LawCaseStatus.ELIMINATE.getCode().equals(lawCaseInfoDb.getCaseStatus());
        if (isNeedSkip) {
            log.info("skip,fieldMap:{}", fieldMap);
            return null;
        }
        Long lawCaseInfoId = lawCaseInfoDb == null ? null : lawCaseInfoDb.getId();
        if (lawCaseInfoId != null) {
            super.removeNoNeedUpdateFieldWhenUpdate(dpTableConfig, fieldMap);
        }
        // 解析数据
        String fieldMapJson = JsonUtil.writeValueAsString(fieldMap);
        LawCaseInfoBO lawCaseInfoBO = JsonUtil.readValue(fieldMapJson, LawCaseInfoBO.class);
        LawCaseExtraInfoBO lawCaseExtraInfoBO = JsonUtil.readValue(fieldMapJson, LawCaseExtraInfoBO.class);
        if (lawCaseInfoBO == null || lawCaseExtraInfoBO == null) {
            throw new CjjServerException(ResponseCode.COMMON_ERROR.getCode(), "json error,fieldMapJson:" + fieldMapJson);
        }
        LawCaseInfo lawCaseInfo = lawCaseInfoConverter.lawCaseInfoBo2LawCaseInfo(lawCaseInfoBO);
        if (lawCaseInfoId != null) {
            lawCaseInfo.setId(lawCaseInfoId);
            if (LawCaseStatus.ELIMINATE.getCode().equals(lawCaseInfoDb.getCaseStatus())) {
                lawCaseInfo.setCaseStatus(LawCaseStatus.INIT.getCode());
            }
            lawCaseInfo.setUpdatedBy(Constants.SYSTEM);
        } else {
            lawCaseInfo.setCaseStatus(LawCaseStatus.INIT.getCode());
            lawCaseInfo.setCreatedBy(Constants.SYSTEM);
        }
        LawCaseExtraInfo lawCaseExtraInfo = lawCaseInfoConverter.lawCaseExtraInfoBo2LawCaseExtraInfo(lawCaseExtraInfoBO);
        Long lawCaseExtraInfoId = lawCaseExtraInfoDAO.selectIdByOrderNo(orderNo);
        if (lawCaseExtraInfoId != null) {
            lawCaseExtraInfo.setId(lawCaseExtraInfoId);
            lawCaseExtraInfo.setUpdatedBy(Constants.SYSTEM);
        } else {
            lawCaseExtraInfo.setCreatedBy(Constants.SYSTEM);
        }
        LawCase lawCase = new LawCase();
        lawCase.setLawCaseInfo(lawCaseInfo);
        lawCase.setLawCaseExtraInfo(lawCaseExtraInfo);
        return lawCase;
    }
}
