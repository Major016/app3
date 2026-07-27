package cn.caijiajia.aresplus.application.converter;

import cn.caijiajia.aresplus.application.utils.INameConvertEnumUtils;
import cn.caijiajia.aresplus.dto.enums.CallAssistType;
import cn.caijiajia.aresplus.dto.enums.CommonState;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.resp.sms.QuerySmsRecordResp;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcSmsRecord;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcSmsRecordHistory;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.caijiajia.collectionbase.model.CallAssistInfo;
import org.mapstruct.*;

import java.util.List;
import java.util.Objects;

/**
 * SmsRecordConverter
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SmsRecordConverter {

    /**
     * 转换
     * @param list  plcSmsRecord
     * @return QuerySmsRecordResp
     */
    List<QuerySmsRecordResp> listToQuerySmsRecordRespFromPlcSmsRecord(List<PlcSmsRecord> list);

    /**
     * 批量转换
     * @param list PlcSmsRecordHistory
     * @return QuerySmsRecordResp
     */
    List<QuerySmsRecordResp> listToQuerySmsRecordRespFromPlcSmsRecordHistory(List<PlcSmsRecordHistory> list);
}
