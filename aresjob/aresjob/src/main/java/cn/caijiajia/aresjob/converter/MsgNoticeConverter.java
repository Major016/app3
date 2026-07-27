package cn.caijiajia.aresjob.converter;

import cn.caijiajia.aresjob.ares.domain.PlcMsgNotice;
import cn.caijiajia.aresjob.ares.domain.PlcMsgNoticePush;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * MsgNoticeConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MsgNoticeConverter {

    /**
     * toMsgNotice
     *
     * @param plcMsgNotice plcMsgNotice
     * @return PlcMsgNotice
     */
    PlcMsgNotice toMsgNotice(PlcMsgNotice plcMsgNotice);

    /**
     * toPlcMsgNoticePush
     *
     * @param plcMsgNotice plcMsgNotice
     * @return PlcMsgNoticePush
     */
    @Mapping(target = "msgId", source = "id")
    PlcMsgNoticePush toPlcMsgNoticePush(PlcMsgNotice plcMsgNotice);
}
