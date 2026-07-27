package cn.caijiajia.themis.application.job.asset.impl;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.themis.application.converter.asset.AssetRepayInfoConverter;
import cn.caijiajia.themis.application.job.AbstractDpOssHandler;
import cn.caijiajia.themis.application.job.context.DpOssContext;
import cn.caijiajia.themis.application.service.asset.AssetCaseImportCommonService;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.domain.asset.AssetCaseCheckBo;
import cn.caijiajia.themis.domain.asset.AssetRepayInfoBO;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetCaseInfoDAO;
import cn.caijiajia.themis.domain.config.DpOssConfig;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetRepayInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetRepayInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author qiumingli3368
 */
@Slf4j
@Service
public class AssetRepayInfoImportService extends AbstractDpOssHandler<DpOssContext, AssetRepayInfo> {
    @Resource
    private AssetRepayInfoDAO assetRepayInfoDAO;
    @Resource
    private AssetRepayInfoConverter assetRepayInfoConverter;

    @Resource
    private AssetCaseInfoDAO assetCaseInfoDAO;

    @Resource
    private AssetCaseImportCommonService assetCaseImportCommonService;

    /**
     * 初始化上下文
     *
     * @param context context
     */
    @Override
    public void prepareContext(DpOssContext context) {
        //构建job基础信息
        context.setJobType(JobType.ASSET_REPAY_INFO_IMPORT_JOB);
        context.setRedisLockKey(RedisLockKey.ASSET_REPAY_INFO_IMPORT_JOB);
        // dp
        final DpOssConfig dpOssConfig = super.configs.getDpOssConfig();
        context.setFlagTable(dpOssConfig.getLawPushResultDf());
        context.setDataTable(dpOssConfig.getAssetRepayInfoMonthDi());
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
    protected AssetRepayInfo parseLineContent(DpOssConfig.DpTableConfig dpTableConfig, String lineContent) {
        //解析每行数据
        String[] fields = lineContent.split(Constants.COMMA_EN);
        Integer columnNum = dpTableConfig.getColumnNum();
        // 判断字段数量是否匹配
        if (fields.length < columnNum) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "column mismatch,length:" + fields.length + ",columnNum:" + +columnNum);
        }
        //解析字段
        Map<String, String> fieldMap = super.parseLineContentFields(dpTableConfig, fields);
        String orderNo = fieldMap.get(LawBeanFieldKey.ORDER_NO.getCode());
        String uid = fieldMap.get(AssetBeanFieldKey.UID.getCode());
        String stgPlnNo = fieldMap.get(LawBeanFieldKey.STG_PLN_NO.getCode());
        String dpBatchNo = fieldMap.get(AssetBeanFieldKey.DP_BATCH_NO.getCode());
        //判断orderNo是否为空
        if (StringUtils.isBlank(orderNo) || StringUtils.isBlank(stgPlnNo)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "orderNo or stgPlnNo isBlank,fieldMap:" + JsonUtil.writeValueAsString(fieldMap));
        }

        //获取orderNo对应的案件数据，获取案件的案件状态
        AssetCaseInfo assetCaseInfo = assetCaseInfoDAO.selectIdAndCaseStatusByOrderNo(orderNo);
        if(Objects.nonNull(assetCaseInfo)){
            //说明DP和DB有相同数据，要再判断uid是否相同
            String dbUid = assetCaseInfo.getUid();
            //构建pojo
            AssetCaseCheckBo assetCaseCheckBo = new AssetCaseCheckBo();
            assetCaseCheckBo.setOrderNo(orderNo);
            assetCaseCheckBo.setDpUid(uid);
            assetCaseCheckBo.setDbUid(dbUid);
            assetCaseCheckBo.setDpBatchNo(dpBatchNo);
            assetCaseCheckBo.setDbBatchNo(assetCaseInfo.getBatchNo());
            assetCaseCheckBo.setCaseStatus(assetCaseInfo.getCaseStatus());
            assetCaseCheckBo.setImportCode(AssetImportType.ASSET_REPAY_INFO_IMPORT.getCode());
            //判断
            assetCaseImportCommonService.checkAssetCaseStatus(assetCaseCheckBo);
        }
        //判断是否为更新
        Long id = assetRepayInfoDAO.selectIdByOrderNoAndStgPlnNo(orderNo, stgPlnNo);
        if (id != null) {
            //移除不需要更新的字段
            super.removeNoNeedUpdateFieldWhenUpdate(dpTableConfig, fieldMap);
        }
        //转换为pojo
        String fieldMapJson = JsonUtil.writeValueAsString(fieldMap);
        AssetRepayInfoBO assetRepayInfoBO = JsonUtil.readValue(fieldMapJson, AssetRepayInfoBO.class);
        //判断是否为空
        if (assetRepayInfoBO == null) {
            throw new CjjServerException(ResponseCode.COMMON_ERROR.getCode(), "json error,fieldMapJson:" + fieldMapJson);
        }
        //转换
        AssetRepayInfo assetRepayInfo = assetRepayInfoConverter.assetRepayInfoBo2AssetRepayInfo(assetRepayInfoBO);
        if (id != null) {
            //id不为空时设置id和修改人
            assetRepayInfo.setId(id);
            assetRepayInfo.setUpdatedBy(Constants.SYSTEM);
            assetRepayInfo.setUpdatedAt(new Date());
            //判断案件状态是否为已剔除，如果是，则设置uid为当前uid
            if (StringUtils.isNotEmpty(assetCaseInfo.getCaseStatus()) && AssetCaseStatus.ELIMINATE.getCode().equals(assetCaseInfo.getCaseStatus())) {
                assetRepayInfo.setUid(uid);
            }
        } else {
            assetRepayInfo.setCreatedBy(Constants.SYSTEM);
        }
        //返回
        return assetRepayInfo;
    }

    /**
     * 保存单文件内容
     * @param context  context
     * @param parseSucList 数据
     */
    @Override
    protected void saveSingleFileContent(DpOssContext context, List<AssetRepayInfo> parseSucList) {
        //新增或更新
        List<AssetRepayInfo> insertList = new ArrayList<>();
        List<AssetRepayInfo> updateList = new ArrayList<>();
        // 遍历
        parseSucList.forEach(item -> {
            if (item.getId() == null) {
                insertList.add(item);
            } else {
                updateList.add(item);
            }
        });
        // 保存
        if (CollectionUtils.isNotEmpty(insertList)) {
            assetRepayInfoDAO.batchInsertSelective(insertList);
        }
        // 更新
        if (CollectionUtils.isNotEmpty(updateList)) {
            assetRepayInfoDAO.batchUpdateSelective(updateList);
        }
    }
}
