package cn.caijiajia.collectioncore.config.structmap.cycle;

import cn.caijiajia.collectioncore.common.req.cycle.AppealCallbackRequest;
import cn.caijiajia.collectioncore.common.req.cycle.AppealRequest;
import cn.caijiajia.collectioncore.config.structmap.BaseStructMapper;
import cn.caijiajia.collectioncore.domain.bo.AppealBo;
import cn.caijiajia.collectioncore.domain.bo.AppealCallbackBo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.XunhuanAppealLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2023/05/04
 */
@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AppealStructMapper {

    AppealBo mapAppealBo(AppealRequest appealRequest);

    @Mapping(target = "checklistId", source = "checklist_id")
    @Mapping(target = "staffSourceId", source = "staff_source_id")
    @Mapping(target = "typeApiKey", source = "type_api_key")
    @Mapping(target = "appealTopic", source = "appeal_topic")
    @Mapping(target = "appealDetails", source = "appeal_details")
    @Mapping(target = "attachmentUrl", ignore = true)
    XunhuanAppealLog mapXunhuanAppealLog(AppealBo appealBo);

    AppealCallbackBo mapAppealCallbackBo(AppealCallbackRequest appealCallbackRequest);

}
