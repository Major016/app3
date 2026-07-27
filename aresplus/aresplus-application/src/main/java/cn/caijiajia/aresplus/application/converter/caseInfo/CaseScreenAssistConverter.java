package cn.caijiajia.aresplus.application.converter.caseInfo;

import cn.caijiajia.aresplus.dto.resp.caseinfo.CaseScreenAssistRecordListResp;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcScreenAssistRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * CaseScreenAssistConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CaseScreenAssistConverter {

    /**
     * toCaseScreenAssistRecordListResp
     *
     * @param record record
     * @return CaseScreenAssistRecordListResp
     */
    @Mapping(target = "receiveName", source = "contName")
    CaseScreenAssistRecordListResp toCaseScreenAssistRecordListResp(PlcScreenAssistRecord record);

}