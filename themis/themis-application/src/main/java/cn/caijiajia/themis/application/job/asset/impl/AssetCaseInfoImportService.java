package cn.caijiajia.themis.application.job.asset.impl;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.themis.application.converter.asset.AssetCaseInfoConverter;
import cn.caijiajia.themis.application.job.AbstractDpOssHandler;
import cn.caijiajia.themis.application.job.context.DpOssContext;
import cn.caijiajia.themis.application.service.asset.AssetCaseImportCommonService;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.domain.asset.AssetCaseCheckBo;
import cn.caijiajia.themis.domain.asset.AssetCaseExtraInfoBO;
import cn.caijiajia.themis.domain.asset.AssetCaseInfoBO;
import cn.caijiajia.themis.domain.config.DpOssConfig;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetCaseExtraInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCase;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseExtraInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 资处案件信息导入Job
 *
 * @author qiumingli3368
 */
@Slf4j
@Service
public class AssetCaseInfoImportService extends AbstractDpOssHandler<DpOssContext, AssetCase> {
    @Resource
    private AssetCaseInfoConverter assetCaseInfoConverter;
    @Resource
    private AssetCaseInfoDAO assetCaseInfoDAO;
    @Resource
    private AssetCaseExtraInfoDAO assetCaseExtraInfoDAO;
    @Resource
    private AssetCaseImportCommonService assetCaseImportCommonService;

    /**
     * 预处理
     * @param context context
     */
    @Override
    public void prepareContext(DpOssContext context) {
        //构建需要的job信息
        context.setJobType(JobType.ASSET_CASE_INFO_IMPORT_JOB);
        context.setRedisLockKey(RedisLockKey.ASSET_CASE_INFO_IMPORT_JOB);
        // dp
        final DpOssConfig dpOssConfig = super.configs.getDpOssConfig();
        context.setFlagTable(dpOssConfig.getLawPushResultDf());
        context.setDataTable(dpOssConfig.getAssetCaseInfoMonthDi());
        // ds and batchNo
        super.prepareDsAndBatchNo(context);
    }

    /**
     * 保存数据
     * @param context  context
     * @param dataList 数据
     */
    @Override
    protected void saveSingleFileContent(DpOssContext context, List<AssetCase> dataList) {
        //插入和修改的list
        List<AssetCaseInfo> assetCaseInfoInsertList = new ArrayList<>();
        List<AssetCaseInfo> assetCaseInfoUpdateList = new ArrayList<>();
        List<AssetCaseExtraInfo> assetCaseExtraInfoInsertList = new ArrayList<>();
        List<AssetCaseExtraInfo> assetCaseExtraInfoUpdateList = new ArrayList<>();
        //遍历数据
        dataList.forEach(item -> {
            AssetCaseInfo assetCaseInfo = item.getAssetCaseInfo();
            //判断是否新增
            if (assetCaseInfo.getId() == null) {
                assetCaseInfoInsertList.add(assetCaseInfo);
            } else {
                assetCaseInfoUpdateList.add(assetCaseInfo);
            }
            AssetCaseExtraInfo assetCaseExtraInfo = item.getAssetCaseExtraInfo();
            //判断是否新增
            if (assetCaseExtraInfo.getId() == null) {
                assetCaseExtraInfoInsertList.add(assetCaseExtraInfo);
            } else {
                assetCaseExtraInfoUpdateList.add(assetCaseExtraInfo);
            }
        });
        //插入assetCaseInfo
        if (CollectionUtils.isNotEmpty(assetCaseInfoInsertList)) {
            assetCaseInfoDAO.batchInsertSelective(assetCaseInfoInsertList);
        }
        //更新assetCaseInfo
        if (CollectionUtils.isNotEmpty(assetCaseInfoUpdateList)) {
            assetCaseInfoDAO.batchUpdateSelective(assetCaseInfoUpdateList);
        }
        //插入assetCaseExtraInfo
        if (CollectionUtils.isNotEmpty(assetCaseExtraInfoInsertList)) {
            assetCaseExtraInfoDAO.batchInsertSelective(assetCaseExtraInfoInsertList);
        }
        //更新assetCaseExtraInfo
        if (CollectionUtils.isNotEmpty(assetCaseExtraInfoUpdateList)) {
            assetCaseExtraInfoDAO.batchUpdateSelective(assetCaseExtraInfoUpdateList);
        }
        //把今天的资处案件号写入缓存
        Set<String> dpBatchNos = dataList.stream().map(AssetCase::getAssetCaseInfo).map(AssetCaseInfo::getDpBatchNo).filter(StringUtils::isNotEmpty).collect(Collectors.toSet());
        // 保存今日存在的dpBatchNo
        assetCaseImportCommonService.saveTodayDpBatchNo(dpBatchNos);
    }

    /**
     * 解析行数据
     *
     * @param dpTableConfig dpTableConfig
     * @param lineContent   lineContent
     * @return AssetCase
     */
    @SuppressWarnings("Duplicates")
    @Override
    protected AssetCase parseLineContent(DpOssConfig.DpTableConfig dpTableConfig, String lineContent) {
        //解析行数据
        String[] fields = lineContent.split(Constants.COMMA_EN);
        Integer columnNum = dpTableConfig.getColumnNum();
        //数据的长度小于columnNum，抛异常
        if (fields.length < columnNum) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "column mismatch,length:" + fields.length + ",columnNum:" + +columnNum);
        }
        //解析字段
        Map<String, String> fieldMap = super.parseLineContentFields(dpTableConfig, fields);
        String orderNo = fieldMap.get(AssetBeanFieldKey.ORDER_NO.getCode());
        String uid = fieldMap.get(AssetBeanFieldKey.UID.getCode());
        String dpBatchNo = fieldMap.get(AssetBeanFieldKey.DP_BATCH_NO.getCode());
        //判断orderNo是否为空
        if (StringUtils.isBlank(orderNo)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "orderNo isBlank,fieldMap:" + JsonUtil.writeValueAsString(fieldMap));
        }
        AssetCaseInfo assetCaseInfoDb = assetCaseInfoDAO.selectIdAndCaseStatusByOrderNo(orderNo);
        //判断orderNo是否在DB中存在
        Long assetCaseInfoId = assetCaseInfoDb == null ? null : assetCaseInfoDb.getId();
        if (assetCaseInfoId != null) {
            //说明DP和DB有相同数据，要再判断uid是否相同
            String dbUid = assetCaseInfoDb.getUid();
            AssetCaseCheckBo assetCaseCheckBo = new AssetCaseCheckBo();
            assetCaseCheckBo.setOrderNo(orderNo);
            assetCaseCheckBo.setDpUid(uid);
            assetCaseCheckBo.setDbUid(dbUid);
            assetCaseCheckBo.setDpBatchNo(dpBatchNo);
            assetCaseCheckBo.setDbBatchNo(assetCaseInfoDb.getBatchNo());
            assetCaseCheckBo.setCaseStatus(assetCaseInfoDb.getCaseStatus());
            assetCaseCheckBo.setImportCode(AssetImportType.ASSET_CASE_INFO_IMPORT.getCode());
            assetCaseCheckBo.setFieldMap(fieldMap);
            //判断
            assetCaseImportCommonService.checkAssetCaseStatus(assetCaseCheckBo);
            //移除不需要更新的字段
            super.removeNoNeedUpdateFieldWhenUpdate(dpTableConfig, fieldMap);
        }
        //解析成对应pojo
        String fieldMapJson = JsonUtil.writeValueAsString(fieldMap);
        AssetCaseInfoBO assetCaseInfoBO = JsonUtil.readValue(fieldMapJson, AssetCaseInfoBO.class);
        AssetCaseExtraInfoBO assetCaseExtraInfoBO = JsonUtil.readValue(fieldMapJson, AssetCaseExtraInfoBO.class);
        //判断是否为空
        if (assetCaseInfoBO == null || assetCaseExtraInfoBO == null) {
            throw new CjjServerException(ResponseCode.COMMON_ERROR.getCode(), "json error,fieldMapJson:" + fieldMapJson);
        }
        //赋值
        AssetCaseInfo assetCaseInfo = assetCaseInfoConverter.assetCaseInfoBO2AssetCaseInfo(assetCaseInfoBO);
        //判断是否为空
        if (assetCaseInfoId != null) {
            assetCaseInfo.setId(assetCaseInfoId);
            //判断是否为剔除
            if (AssetCaseStatus.ELIMINATE.getCode().equals(assetCaseInfoDb.getCaseStatus())) {
                assetCaseInfo.setCaseStatus(AssetCaseStatus.INIT.getCode());
                assetCaseInfo.setUid(uid);
            }
            assetCaseInfo.setUpdatedBy(Constants.SYSTEM);
            //判断是否为已打包
            if(AssetCaseStatus.PACKET.getCode().equals(assetCaseInfoDb.getCaseStatus())){
                assetCaseInfo.setDpBatchNo(null);
            }
        } else {
            //初始化
            assetCaseInfo.setCaseStatus(AssetCaseStatus.INIT.getCode());
            assetCaseInfo.setCreatedBy(Constants.SYSTEM);
        }
        //赋值
        AssetCaseExtraInfo assetCaseExtraInfo = assetCaseInfoConverter.assetCaseInfoBO2AssetCaseExtraInfo(assetCaseExtraInfoBO);
        //判断是否存在
        Long assetCaseExtraInfoId = assetCaseExtraInfoDAO.selectIdByOrderNo(orderNo);
        //判断是否为空，是修改还是新增
        if (assetCaseExtraInfoId != null) {
            assetCaseExtraInfo.setId(assetCaseExtraInfoId);
            assetCaseExtraInfo.setUpdatedBy(Constants.SYSTEM);
        } else {
            assetCaseExtraInfo.setCreatedBy(Constants.SYSTEM);
        }
        //构建
        AssetCase assetCase = new AssetCase();
        assetCase.setAssetCaseInfo(assetCaseInfo);
        assetCase.setAssetCaseExtraInfo(assetCaseExtraInfo);
        //返回
        return assetCase;
    }
}
