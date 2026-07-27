package cn.caijiajia.aresjob.converter;


import cn.caijiajia.aresjob.ares.domain.PlcCaseResultInfo;
import cn.caijiajia.aresjob.collectionengine.domain.CollectionCaseInfo;
import cn.caijiajia.aresjob.model.MtCaseResultInfoBo;
import cn.caijiajia.collectionbase.enums.Tenant;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import org.mapstruct.*;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * CaseResultInfoConverter
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CaseResultInfoConverter {


    /**
     * mtCaseResultInfoBoList转PlcCaseResultInfo
     * @param mtCaseResultInfoBoList mtCaseResultInfoBoList
     * @return List<PlcCaseResultInfo>
     */
    List<PlcCaseResultInfo> MtCaseResultInfoToPlcCaseResultInfo(List<MtCaseResultInfoBo> mtCaseResultInfoBoList);

    /**
     * collectionCaseInfoList转PlcCaseResultInfo
     * @param collectionCaseInfoList collectionCaseInfoList
     * @return List<PlcCaseResultInfo>
     */
    List<PlcCaseResultInfo> collectionCaseInfoToPlcCaseResultInfo(List<CollectionCaseInfo> collectionCaseInfoList);

    /**
     * collectionCaseInfo转PlcCaseResultInfo
     * @param collectionCaseInfo collectionCaseInfo
     * @param plcCaseResultInfo plcCaseResultInfo
     */
    @AfterMapping
    default void collectionCaseInfoToPlcCaseResultInfoAfter(CollectionCaseInfo collectionCaseInfo, @MappingTarget PlcCaseResultInfo plcCaseResultInfo) {
        plcCaseResultInfo.setStrategyCode(collectionCaseInfo.getExecActionCode());
        plcCaseResultInfo.setTenantCode(Tenant.SHUHE.getCode());
        Map<String, Object> outs = JSON.parseObject(collectionCaseInfo.getExtendInfo(), new TypeReference<Map<String, Object>>() {
        });
        if (Objects.nonNull(outs)) {
            plcCaseResultInfo.setSmsTemplate(outs.get("sms_tpl") != null ? outs.get("sms_tpl").toString() : "");
            plcCaseResultInfo.setLawTemplate(outs.get("law_tpl") != null ? outs.get("law_tpl").toString() : "");
        }
    }

}
