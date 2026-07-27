package cn.caijiajia.aresplus.application.service.workbench;

import cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum;
import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.utils.PriceFormatUtils;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.application.utils.INameConvertEnumUtils;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.DictDTO;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.AdjustLimitType;
import cn.caijiajia.aresplus.dto.enums.CommonResult;
import cn.caijiajia.aresplus.dto.req.workbech.RiskAdjustAmountRequest;
import cn.caijiajia.aresplus.dto.resp.workbech.RiskAdjustAmountFieldConfigResponse;
import cn.caijiajia.aresplus.dto.resp.workbech.RiskAdjustAmountListResponse;
import cn.caijiajia.riskdealcenter.common.req.AdjustLimitQueryReq;
import cn.caijiajia.riskdealcenter.common.resp.AdjustLimitRecordResp;
import cn.caijiajia.riskdealcenter.common.resp.RiskDealPage;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 风险调额
 *
 * @author shijianpeng
 */
@Service
public class RiskAdjustAmountService {
    @Resource
    private Configs configs;
    @Resource
    private RiskDealFeignClientProxy riskDealFeignClientProxy;

    /**
     * 获取风险调额信息搜索项数据
     *
     * @return RiskAdjustAmountFieldConfigResponse
     */
    public RiskAdjustAmountFieldConfigResponse getRiskAdjustmentFieldConfig() {
        RiskAdjustAmountFieldConfigResponse response = new RiskAdjustAmountFieldConfigResponse();
        response.setBusinessTypes(DictDTO.preDealDict(configs.getRiskAdjustmentAmountBusinessType()));
        response.setScenes(DictDTO.preDealDict(configs.getRiskAdjustmentAmountScene()));
        response.setAdjustLimitTypes(DictDTO.preDealDict(configs.getRiskAdjustmentAmountAdjustLimitType()));
        return response;
    }

    /**
     * 风险调额信息数据获取
     *
     * @param request request
     * @return PageDataResponse<RiskAdjustAmountListResponse>
     */
    public PageResponse<RiskAdjustAmountListResponse> getRiskAdjustmentList(RiskAdjustAmountRequest request) {
        AdjustLimitQueryReq req = new AdjustLimitQueryReq();
        req.setUid(request.getUid());
        req.setBusinessTypes(this.assembleOtherSearch(request.getBusinessTypes(), DictDTO.preDealDict(configs.getRiskAdjustmentAmountBusinessType())));
        req.setScenes(this.assembleOtherSearch(request.getScenes(), DictDTO.preDealDict(configs.getRiskAdjustmentAmountScene())));
        req.setTypes(this.assembleAdjustAmountType(request.getTypes()));
        req.setStatus(CommonResult.SUCCESS.name());
        req.setBeginTime(request.getBeginTime());
        req.setEndTime(request.getEndTime());
        req.setPageNum(request.getPage());
        req.setPageSize(request.getSize());
        RiskDealPage<AdjustLimitRecordResp> adjustLimitRecordRespPage = riskDealFeignClientProxy.queryAdjustLimitRecords(req);
        if (adjustLimitRecordRespPage == null) {
            return PageResponse.empty();
        }
        return PageResponse.ofPageSize(this.assembleRiskAdjustAmountResponse(adjustLimitRecordRespPage.getContent()), adjustLimitRecordRespPage.getCount(), request.getSize());
    }

    /**
     * 组装包含其他的搜索项
     *
     * @param dictInputList dictInputList
     * @param allDictList   allDictList
     * @return List<String>
     */
    private List<String> assembleOtherSearch(List<String> dictInputList, List<DictDTO> allDictList) {
        if (CollectionUtils.isEmpty(dictInputList)) {
            return dictInputList;
        }
        if (dictInputList.contains(Constants.OTHER)) {
            if (dictInputList.size() == allDictList.size()) {
                return null;
            }
            dictInputList.remove(Constants.OTHER);
            return allDictList
                    .stream()
                    .map(DictDTO::getCode)
                    .filter(code -> !dictInputList.contains(code))
                    .collect(Collectors.toList());
        }
        return dictInputList;
    }

    /**
     * 组装调整类型
     *
     * @param types types
     * @return List<String>
     */
    private List<String> assembleAdjustAmountType(List<String> types) {
        if (CollectionUtils.isEmpty(types)) {
            return types;
        }
        List<String> adjustAmountTypeList = new ArrayList<>();
        types.forEach(type -> adjustAmountTypeList.addAll(Arrays.asList(type.split(Constants.SEMICOLON_EN))));
        return adjustAmountTypeList;
    }

    /**
     * 组装风险调额信息
     *
     * @param adjustLimitRecordRespList adjustLimitRecordRespList
     * @return List<RiskAdjustAmountListResponse>
     */
    private List<RiskAdjustAmountListResponse> assembleRiskAdjustAmountResponse(List<AdjustLimitRecordResp> adjustLimitRecordRespList) {
        if (CollectionUtils.isEmpty(adjustLimitRecordRespList)) {
            return Collections.emptyList();
        }
        final Map<String, String> sceneMap = DictDTO.toMap(configs.getRiskAdjustmentAmountScene());
        final Map<String, String> adjustLimitTypeMap = DictDTO.toMap(configs.getRiskAdjustmentAmountAdjustLimitType());
        final Map<String, String> changeTypeMap = DictDTO.toMap(configs.getRiskAdjustmentAmountChangeType());
        return adjustLimitRecordRespList.stream().map(adjustLimitRecordResp -> {
            RiskAdjustAmountListResponse riskAdjustAmountResponse = new RiskAdjustAmountListResponse();
            riskAdjustAmountResponse.setCreatedAt(adjustLimitRecordResp.getCreatedAt());
            Optional.ofNullable(adjustLimitRecordResp.getBusinessType())
                    .ifPresent(value -> {
                        BusinessTypeEnum businessTypeEnum = INameConvertEnumUtils.convertToEnum(BusinessTypeEnum.class, value);
                        riskAdjustAmountResponse.setBusinessType(businessTypeEnum == null ? value : businessTypeEnum.getDesc());
                    });
            Optional.ofNullable(adjustLimitRecordResp.getChangeType())
                    .ifPresent(value -> riskAdjustAmountResponse.setChangeType(changeTypeMap.getOrDefault(value, value)));
            Optional.ofNullable(adjustLimitRecordResp.getLimit())
                    .ifPresent(value -> riskAdjustAmountResponse.setLimit(PriceFormatUtils.transformRmbByBigDecimal(new BigDecimal(value))));
            Optional.ofNullable(adjustLimitRecordResp.getScene())
                    .ifPresent(value -> riskAdjustAmountResponse.setScene(sceneMap.getOrDefault(value, value)));
            String adjustLimitType = adjustLimitRecordResp.getAdjustLimitType();
            Optional.ofNullable(adjustLimitType)
                    .ifPresent(value -> riskAdjustAmountResponse.setAdjustLimitType(adjustLimitTypeMap.getOrDefault(value, value)));
            boolean isTemporaryType = AdjustLimitType.TEMP_LIMIT_ADD.name().equals(adjustLimitType)
                    || AdjustLimitType.TEMP_LIMIT_UPDATE.name().equals(adjustLimitType)
                    || AdjustLimitType.TEMP_LIMIT_DEL.name().equals(adjustLimitType);
            if (isTemporaryType) {
                riskAdjustAmountResponse.setDueDate(adjustLimitRecordResp.getTemporaryExpiredAt());
            }
            boolean isMarketingType = AdjustLimitType.MARKETING.name().equals(adjustLimitType)
                    || AdjustLimitType.MARKETING_OPERATION.name().equals(adjustLimitType);
            if (isMarketingType) {
                Optional.ofNullable(adjustLimitRecordResp.getExpireDate())
                        .ifPresent(expireDate -> riskAdjustAmountResponse.setDueDate(DateUtils.format(expireDate)));
            }
            return riskAdjustAmountResponse;
        }).collect(Collectors.toList());
    }

}
