package cn.caijiajia.themis.application.converter.mediate;

import cn.caijiajia.collectionbase.algorithm.model.CaseInfoModel;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseInfo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MedCaseResultInfoConverter {


    /**
     * caseInfoList 转换为 CaseInfoModel
     * @param caseInfoList caseInfoList
     * @return return
     */
    List<CaseInfoModel> toCaseInfoModelList(List<MedCaseInfo> caseInfoList);

    /**
     * CaseInfoModel 转换为 caseInfoList
     * @param caseInfo caseInfo
     * @return return
     */
    List<MedCaseInfo> toCaseInfoList(List<CaseInfoModel> caseInfo);

}