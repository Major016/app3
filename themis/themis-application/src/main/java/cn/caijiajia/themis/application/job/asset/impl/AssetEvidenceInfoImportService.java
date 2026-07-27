package cn.caijiajia.themis.application.job.asset.impl;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.themis.application.converter.asset.AssetEvidenceInfoConverter;
import cn.caijiajia.themis.application.job.AbstractDpOssHandler;
import cn.caijiajia.themis.application.job.context.DpOssContext;
import cn.caijiajia.themis.application.service.asset.AssetCaseImportCommonService;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.domain.asset.AssetCaseCheckBo;
import cn.caijiajia.themis.domain.asset.AssetEvidenceInfoBO;
import cn.caijiajia.themis.domain.config.DpOssConfig;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetEvidenceInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetEvidenceInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * 法诉证据导入Job
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class AssetEvidenceInfoImportService extends AbstractDpOssHandler<DpOssContext, AssetEvidenceInfo> {
    @Resource
    private AssetEvidenceInfoDAO assetEvidenceInfoDAO;
    @Resource
    private AssetEvidenceInfoConverter assetEvidenceInfoConverter;
    @Resource
    private AssetCaseInfoDAO assetCaseInfoDAO;
    @Resource
    private AssetCaseImportCommonService assetCaseImportCommonService;

    /**
     * 预处理上下文
     *
     * @param context context
     */
    @Override
    public void prepareContext(DpOssContext context) {
        //构建job基础信息
        context.setJobType(JobType.ASSET_EVIDENCE_INFO_IMPORT_JOB);
        context.setRedisLockKey(RedisLockKey.ASSET_EVIDENCE_INFO_IMPORT_JOB);
        // dp
        final DpOssConfig dpOssConfig = super.configs.getDpOssConfig();
        context.setFlagTable(dpOssConfig.getLawPushResultDf());
        context.setDataTable(dpOssConfig.getAssetEvidenceMonthDi());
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
    protected AssetEvidenceInfo parseLineContent(DpOssConfig.DpTableConfig dpTableConfig, String lineContent) {
        // 解析每行数据
        Integer columnNum = dpTableConfig.getColumnNum();
        String[] fields = lineContent.split(Constants.COMMA_EN);
        // 判断字段数量是否匹配
        if (fields.length < columnNum) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "column mismatch,length:" + fields.length + ",columnNum:" + +columnNum);
        }
        //解析字段
        Map<String, String> fieldMap = super.parseLineContentFields(dpTableConfig, fields);
        String orderNo = fieldMap.get(AssetBeanFieldKey.ORDER_NO.getCode());
        String ossUrl = fieldMap.get(AssetBeanFieldKey.OSS_URL.getCode());
        String uid = fieldMap.get(AssetBeanFieldKey.UID.getCode());
        //判断orderNo是否为空，判断ossUrl是否为空
        if (StringUtils.isBlank(orderNo) || StringUtils.isBlank(ossUrl)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "orderNo or ossUrl isBlank,fieldMap:" + JsonUtil.writeValueAsString(fieldMap));
        }
        //获取orderNo对应的案件数据，获取案件的案件状态
        AssetCaseInfo assetCaseInfo = assetCaseInfoDAO.selectIdAndCaseStatusByOrderNo(orderNo);
        //是否是只能新增
        boolean onlyAdd = false;

        if(Objects.nonNull(assetCaseInfo)){
            //说明DP和DB有相同数据，要再判断uid是否相同
            String dbUid = assetCaseInfo.getUid();
            String caseStatus = assetCaseInfo.getCaseStatus();
            //构建pojo
            AssetCaseCheckBo assetCaseCheckBo = new AssetCaseCheckBo();
            assetCaseCheckBo.setOrderNo(orderNo);
            assetCaseCheckBo.setDpUid(uid);
            assetCaseCheckBo.setDbUid(dbUid);
            assetCaseCheckBo.setCaseStatus(caseStatus);
            assetCaseCheckBo.setImportCode(AssetImportType.ASSET_EVIDENCE_INFO_IMPORT.getCode());
            //判断
            assetCaseImportCommonService.checkAssetCaseStatus(assetCaseCheckBo);
            //只能新增的状态
            ArrayList<String> list = Lists.newArrayList(AssetCaseStatus.SOLD.getCode(), AssetCaseStatus.TO_SEND_TRANSFER_MSG.getCode(), AssetCaseStatus.PACKET.getCode());
            onlyAdd = list.contains(caseStatus);
        }
        //修改为根据ossUrl判断
        Long id = assetEvidenceInfoDAO.selectIdByOrderNoAndOssUrl(orderNo, ossUrl);
        //状态为list中的状态时，只能新增，不能修改
        if (onlyAdd && id != null) {
            String warnMsg = String.format("onlyAdd,but id is not null,id:%s, fieldMap:%s", id, fieldMap);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), warnMsg);
        }
        //存在id时，去除不需要更新的字段W
        if (id != null) {
            super.removeNoNeedUpdateFieldWhenUpdate(dpTableConfig, fieldMap);
        }
        //转换为pojo
        String fieldMapJson = JsonUtil.writeValueAsString(fieldMap);
        AssetEvidenceInfoBO assetEvidenceInfoBO = JsonUtil.readValue(fieldMapJson, AssetEvidenceInfoBO.class);
        //判断是否为空
        if (assetEvidenceInfoBO == null) {
            throw new CjjServerException(ResponseCode.COMMON_ERROR.getCode(), "json error,fieldMapJson:" + fieldMapJson);
        }
        //转换
        AssetEvidenceInfo assetEvidenceInfo = assetEvidenceInfoConverter.assetEvidenceInfoBo2LawEvidenceInfo(assetEvidenceInfoBO);
        if (id != null) {
            //id不为空时设置id和修改人
            assetEvidenceInfo.setId(id);
            assetEvidenceInfo.setUpdatedBy(Constants.SYSTEM);
            assetEvidenceInfo.setUpdatedAt(new Date());
            //判断案件状态是否为已剔除，如果是，则设置uid为当前uid
            if (AssetCaseStatus.ELIMINATE.getCode().equals(assetCaseInfo.getCaseStatus())) {
                assetEvidenceInfo.setUid(uid);
            }
        } else {
            assetEvidenceInfo.setCreatedBy(Constants.SYSTEM);
        }
        //返回
        return assetEvidenceInfo;
    }

    /**
     * 保存数据
     * @param context       context
     * @param parseSucList  parseSucList
     */
    @Override
    protected void saveSingleFileContent(DpOssContext context, List<AssetEvidenceInfo> parseSucList) {
        // 新增
        List<AssetEvidenceInfo> insertList = new ArrayList<>();
        // 更新
        List<AssetEvidenceInfo> updateList = new ArrayList<>();
        // dpBatchNo
        Set<String> dpBatchNoSet = new HashSet<>();
        // 遍历
        parseSucList.forEach(item -> {
            // 新增或更新
            if (item.getId() == null) {
                insertList.add(item);
            } else {
                updateList.add(item);
            }
            // dpBatchNo
            String dpBatchNo = item.getDpBatchNo();
            if (StringUtils.isNotBlank(dpBatchNo)) {
                dpBatchNoSet.add(dpBatchNo);
            }
        });
        // 保存
        if (CollectionUtils.isNotEmpty(insertList)) {
            assetEvidenceInfoDAO.batchInsertSelective(insertList);
        }
        // 更新
        if (CollectionUtils.isNotEmpty(updateList)) {
            assetEvidenceInfoDAO.batchUpdateSelective(updateList);
        }
        // 保存今日存在的dpBatchNo
        assetCaseImportCommonService.saveTodayDpBatchNo(dpBatchNoSet);
    }
}
