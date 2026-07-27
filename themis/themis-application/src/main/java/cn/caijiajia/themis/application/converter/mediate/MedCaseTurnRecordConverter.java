package cn.caijiajia.themis.application.converter.mediate;

import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseTurnRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MedCaseTurnRecordConverter {

    /**
     * 转换
     * @param medCaseInfo medCaseInfo
     * @return return
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    MedCaseTurnRecord MedCaseInfo2MedCaseTurnRecord(MedCaseInfo medCaseInfo);
}
