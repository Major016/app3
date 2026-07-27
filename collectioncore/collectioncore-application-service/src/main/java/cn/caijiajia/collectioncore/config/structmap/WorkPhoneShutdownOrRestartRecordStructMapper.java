package cn.caijiajia.collectioncore.config.structmap;

import cn.caijiajia.collectioncore.common.req.WorkPhoneShutdownOrRestartBackReq;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneShutdownOrRestartRecord;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * @author admin
 */
@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class WorkPhoneShutdownOrRestartRecordStructMapper {

    public abstract WorkPhoneShutdownOrRestartRecord mapShutdownOrRestartRecord(WorkPhoneShutdownOrRestartBackReq shutdownOrRestartBackReq);

}
