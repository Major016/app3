package cn.caijiajia.themis.application.job.law.impl;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.themis.application.converter.law.LawEvidenceInfoConverter;
import cn.caijiajia.themis.application.job.AbstractDpOssHandler;
import cn.caijiajia.themis.application.job.context.DpOssContext;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.domain.law.LawEvidenceInfoBO;
import cn.caijiajia.themis.domain.config.DpOssConfig;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawEvidenceInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawEvidenceInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 法诉证据导入Job
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class LawEvidenceInfoImportService extends AbstractDpOssHandler<DpOssContext, LawEvidenceInfo> {
    @Resource
    private LawCaseInfoDAO lawCaseInfoDAO;
    @Resource
    private LawEvidenceInfoDAO lawEvidenceInfoDAO;
    @Resource
    private LawEvidenceInfoConverter lawEvidenceInfoConverter;

    /**
     * 上下文准备
     *
     * @param context context
     */
    @Override
    public void prepareContext(DpOssContext context) {
        context.setJobType(JobType.LAW_EVIDENCE_INFO_IMPORT_JOB);
        context.setRedisLockKey(RedisLockKey.LAW_EVIDENCE_INFO_IMPORT_JOB);
        // dp
        final DpOssConfig dpOssConfig = super.configs.getDpOssConfig();
        context.setFlagTable(dpOssConfig.getLawPushResultDf());
        context.setDataTable(dpOssConfig.getLawEvidenceMonthDi());
        // ds and batchNo
        super.prepareDsAndBatchNo(context);
    }
    /**
     * 解析行数据
     *
     * @param dpTableConfig dpTableConfig
     * @param lineContent   lineContent
     * @return LawEvidenceInfo
     */
    @SuppressWarnings("Duplicates")
    @Override
    protected LawEvidenceInfo parseLineContent(DpOssConfig.DpTableConfig dpTableConfig, String lineContent) {
        Integer columnNum = dpTableConfig.getColumnNum();
        String[] fields = lineContent.split(Constants.COMMA_EN);
        if (fields.length < columnNum) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "column mismatch,length:" + fields.length + ",columnNum:" + +columnNum);
        }
        Map<String, String> fieldMap = super.parseLineContentFields(dpTableConfig, fields);
        String orderNo = fieldMap.get(LawBeanFieldKey.ORDER_NO.getCode());
        String ossUrl = fieldMap.get(LawBeanFieldKey.OSS_URL.getCode());
        if (StringUtils.isBlank(orderNo) || StringUtils.isBlank(ossUrl)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "orderNo or ossUrl isBlank,fieldMap:" + JsonUtil.writeValueAsString(fieldMap));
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
        // 根据订单号、文件地址查询
        Long id = lawEvidenceInfoDAO.selectIdByOrderNoAndOssUrl(orderNo, ossUrl);
        if (id != null) {
            super.removeNoNeedUpdateFieldWhenUpdate(dpTableConfig, fieldMap);
        }
        String fieldMapJson = JsonUtil.writeValueAsString(fieldMap);
        LawEvidenceInfoBO lawEvidenceInfoBO = JsonUtil.readValue(fieldMapJson, LawEvidenceInfoBO.class);
        if (lawEvidenceInfoBO == null) {
            throw new CjjServerException(ResponseCode.COMMON_ERROR.getCode(), "json error,fieldMapJson:" + fieldMapJson);
        }
        LawEvidenceInfo lawEvidenceInfo = lawEvidenceInfoConverter.lawEvidenceInfoBo2LawEvidenceInfo(lawEvidenceInfoBO);
        if (id != null) {
            lawEvidenceInfo.setId(id);
            lawEvidenceInfo.setUpdatedBy(Constants.SYSTEM);
        } else {
            lawEvidenceInfo.setCreatedBy(Constants.SYSTEM);
        }
        return lawEvidenceInfo;
    }

    /**
     * 保存数据
     * @param context       context
     * @param parseSucList  parseSucList
     */
    @Override
    protected void saveSingleFileContent(DpOssContext context, List<LawEvidenceInfo> parseSucList) {
        List<LawEvidenceInfo> insertList = new ArrayList<>();
        List<LawEvidenceInfo> updateList = new ArrayList<>();
        parseSucList.forEach(item -> {
            if (item.getId() == null) {
                insertList.add(item);
            } else {
                updateList.add(item);
            }
        });
        if (CollectionUtils.isNotEmpty(insertList)) {
            lawEvidenceInfoDAO.batchInsertSelective(insertList);
        }
        if (CollectionUtils.isNotEmpty(updateList)) {
            lawEvidenceInfoDAO.batchUpdateSelective(updateList);
        }
    }
}
