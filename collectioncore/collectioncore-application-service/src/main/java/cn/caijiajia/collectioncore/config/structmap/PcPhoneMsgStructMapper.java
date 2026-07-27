package cn.caijiajia.collectioncore.config.structmap;

import cn.caijiajia.collectioncore.common.req.WorkPhoneTaskInfoReq;
import cn.caijiajia.collectioncore.common.resp.PcPhoneMsgResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcPhoneMsg;
import cn.caijiajia.contactinfrastructure.common.req.DeviceCustomOperateResultEventReq;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * @author pengfeng
 * @version 1.0
 * @date 2024/6/14 10:36
 */
@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class PcPhoneMsgStructMapper {
    public abstract PcPhoneMsgResp mapToResp(PcPhoneMsg source);
    public abstract DeviceCustomOperateResultEventReq mapDeviceCustomOperateResultEventReq(WorkPhoneTaskInfoReq workPhoneTaskInfoReq);

}
