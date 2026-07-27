package cn.caijiajia.themis.application.job.law.impl;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.themis.application.converter.law.LawRepayInfoConverter;
import cn.caijiajia.themis.application.job.AbstractDpOssHandler;
import cn.caijiajia.themis.application.job.context.DpOssContext;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.domain.law.LawRepayInfoBO;
import cn.caijiajia.themis.domain.config.DpOssConfig;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawRepayInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawRepayInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The type Law repay info import service.
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class LawRepayInfoImportService extends AbstractDpOssHandler<DpOssContext, LawRepayInfo> {
    @Resource
    private LawCaseInfoDAO lawCaseInfoDAO;
    @Resource
    private LawRepayInfoDAO lawRepayInfoDAO;
    @Resource
    private LawRepayInfoConverter lawRepayInfoConverter;

    /**
     * 初始化上下文
     *
     * @param context context
     */
    @Override
    public void prepareContext(DpOssContext context) {
        context.setJobType(JobType.LAW_REPAY_INFO_IMPORT_JOB);
        context.setRedisLockKey(RedisLockKey.LAW_REPAY_INFO_IMPORT_JOB);
        // dp
        final DpOssConfig dpOssConfig = super.configs.getDpOssConfig();
        context.setFlagTable(dpOssConfig.getLawPushResultDf());
        context.setDataTable(dpOssConfig.getLawRepayInfoMonthDi());
        // ds and batchNo
        super.prepareDsAndBatchNo(context);
    }

    /**
     * 解析行数据
     *
     * @param dpTableConfig dpTableConfig
     * @param lineContent   lineContent
     * @return LawRepayInfo
     */
    @SuppressWarnings("Duplicates")
    @Override
    protected LawRepayInfo parseLineContent(DpOssConfig.DpTableConfig dpTableConfig, String lineContent) {
        String[] fields = lineContent.split(Constants.COMMA_EN);
        Integer columnNum = dpTableConfig.getColumnNum();
        if (fields.length < columnNum) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "column mismatch,length:" + fields.length + ",columnNum:" + +columnNum);
        }
        Map<String, String> fieldMap = super.parseLineContentFields(dpTableConfig, fields);
        String orderNo = fieldMap.get(LawBeanFieldKey.ORDER_NO.getCode());
        String stgPlnNo = fieldMap.get(LawBeanFieldKey.STG_PLN_NO.getCode());
        if (StringUtils.isBlank(orderNo) || StringUtils.isBlank(stgPlnNo)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "orderNo or stgPlnNo isBlank,fieldMap:" + JsonUtil.writeValueAsString(fieldMap));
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
        Long id = lawRepayInfoDAO.selectIdByOrderNoAndStgPlnNo(orderNo, stgPlnNo);
        if (id != null) {
            super.removeNoNeedUpdateFieldWhenUpdate(dpTableConfig, fieldMap);
        }
        String fieldMapJson = JsonUtil.writeValueAsString(fieldMap);
        LawRepayInfoBO lawRepayInfoBO = JsonUtil.readValue(fieldMapJson, LawRepayInfoBO.class);
        if (lawRepayInfoBO == null) {
            throw new CjjServerException(ResponseCode.COMMON_ERROR.getCode(), "json error,fieldMapJson:" + fieldMapJson);
        }
        LawRepayInfo lawRepayInfo = lawRepayInfoConverter.lawRepayInfoBo2LawRepayInfo(lawRepayInfoBO);
        if (id != null) {
            lawRepayInfo.setId(id);
            lawRepayInfo.setUpdatedBy(Constants.SYSTEM);
        } else {
            lawRepayInfo.setCreatedBy(Constants.SYSTEM);
        }
        return lawRepayInfo;
    }

    /**
     * 保存单文件内容
     * @param context  context
     * @param parseSucList 数据
     */
    @Override
    protected void saveSingleFileContent(DpOssContext context, List<LawRepayInfo> parseSucList) {
        List<LawRepayInfo> insertList = new ArrayList<>();
        List<LawRepayInfo> updateList = new ArrayList<>();
        parseSucList.forEach(item -> {
            if (item.getId() == null) {
                insertList.add(item);
            } else {
                updateList.add(item);
            }
        });
        if (CollectionUtils.isNotEmpty(insertList)) {
            lawRepayInfoDAO.batchInsertSelective(insertList);
        }
        if (CollectionUtils.isNotEmpty(updateList)) {
            lawRepayInfoDAO.batchUpdateSelective(updateList);
        }
    }
}
