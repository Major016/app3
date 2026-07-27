package cn.caijiajia.collectioncore.config.structmap;


import cn.caijiajia.collectioncore.common.req.WorkPhoneCallBackReq;
import cn.caijiajia.collectioncore.common.req.WorkPhoneCallReq;
import cn.caijiajia.collectioncore.common.req.WorkPhoneMsgReq;
import cn.caijiajia.collectioncore.common.resp.WorkPhoneCallRecordResp;
import cn.caijiajia.collectioncore.common.vo.WorkPhoneCallRecordVo;
import cn.caijiajia.collectioncore.common.vo.WorkPhoneMsgRecordVo;
import cn.caijiajia.collectioncore.domain.bo.WorkPhoneCallRecordResultMsg;
import cn.caijiajia.collectioncore.domain.bo.WorkPhoneMsgRecordResultMsg;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneMsgRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class WorkPhoneCallRecordStructMapper {


    @Mapping(source = "phone", target = "dnis")
    public abstract WorkPhoneCallRecord mapCallRecord(WorkPhoneCallReq workPhoneCallReq);

    public abstract WorkPhoneCallRecord mapCallRecord(WorkPhoneCallBackReq workPhoneCallBackReq);

    public abstract WorkPhoneCallRecord mapCallRecord(WorkPhoneCallRecordVo workPhoneCallRecordVo);

    public abstract WorkPhoneCallRecordResultMsg mapCallRecordResultMsg(WorkPhoneCallRecord callRecord);

    public abstract WorkPhoneMsgRecord mapMsgRecord(WorkPhoneMsgRecordVo phoneMsgRecordVo);

    public abstract WorkPhoneMsgRecordResultMsg mapMsgRecordResultMsg(WorkPhoneMsgRecord workPhoneMsgRecord);

    public abstract WorkPhoneCallRecordResp mapWorkPhoneCallRecordResp(WorkPhoneCallRecord workPhoneCallRecord);
}
