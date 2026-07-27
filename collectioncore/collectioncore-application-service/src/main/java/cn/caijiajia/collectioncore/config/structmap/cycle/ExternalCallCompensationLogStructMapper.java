package cn.caijiajia.collectioncore.config.structmap.cycle;

import cn.caijiajia.collectioncore.common.req.cycle.ExternalCallCompensationLogRequest;
import cn.caijiajia.collectioncore.common.req.cycle.XunHuanCompensationJobExtra;
import cn.caijiajia.collectioncore.config.structmap.BaseStructMapper;
import cn.caijiajia.collectioncore.common.resp.cycle.ExternalCallCompensationLogResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.ExceptionCompensationSuccess;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.ExternalCallCompensationLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/02
 */
@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ExternalCallCompensationLogStructMapper {

    ExternalCallCompensationLogResp mapExternalCallCompensationLogResp(ExternalCallCompensationLog externalCallCompensationLog);

    ExternalCallCompensationLog mapExternalCallCompensationLog(ExternalCallCompensationLogResp externalCallCompensationLogResp);

    ExternalCallCompensationLogRequest mapExternalCallCompensationLogRequest(XunHuanCompensationJobExtra xunHuanCompensationJobExtra);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    ExceptionCompensationSuccess mapExceptionCompensationSuccess(ExternalCallCompensationLog externalCallCompensationLog);

}
