package cn.caijiajia.collectioncore.config.structmap;

import cn.caijiajia.collectioncore.common.req.cycle.AiBatchSmsCallbackDetail;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiSmsCallbackLog;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2023/12/06
 */
@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AiSmsCallbackLogStructMapper {

    List<AiSmsCallbackLog> mapAiSmsCallbackLogs(List<AiBatchSmsCallbackDetail> smsCallbackDetails);

}
