package cn.fintecher.fplms.service.converter;

import cn.caijiajia.cdr.domain.audio.AudioRecordBo;
import cn.caijiajia.cdr.dto.resp.audio.AudioRecordQueryResponse;
import cn.fintecher.fplms.common.bo.HeccCallAudioReturnBo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
/**
 * 话务录音转换
 *
 * @ClassName HeccCallAudioReturnConverter
 * @Author liuyafei
 * @Date 2025/7/7 20:29
 * @Version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface HeccCallAudioReturnConverter {

    /**
     * 话务录音消息-转换bo
     *
     * @param audioRecordBo audioRecordBo
     * @return HeccCallAudioReturnBo
     */
    HeccCallAudioReturnBo audioRecordBo2ResultBo(AudioRecordBo audioRecordBo);

    /**
     * 话务录音接口-转换bo
     *
     * @param audioRecordQueryResponse audioRecordQueryResponse
     * @return HeccCallAudioReturnBo
     */
    HeccCallAudioReturnBo audioRecordQueryResponse2ResultBo(AudioRecordQueryResponse audioRecordQueryResponse);
}
