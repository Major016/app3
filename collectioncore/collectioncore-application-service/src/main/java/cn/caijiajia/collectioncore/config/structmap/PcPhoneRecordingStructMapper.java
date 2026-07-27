package cn.caijiajia.collectioncore.config.structmap;

import cn.caijiajia.collectioncore.common.resp.PcPhoneRecordingResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcPhoneRecording;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * @author pengfeng
 * @version 1.0
 * @date 2024/6/14 10:36
 */
@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class PcPhoneRecordingStructMapper {
    public abstract PcPhoneRecordingResp mapToResp(PcPhoneRecording source);

}
