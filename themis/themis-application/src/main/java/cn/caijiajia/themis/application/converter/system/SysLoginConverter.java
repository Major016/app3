package cn.caijiajia.themis.application.converter.system;

import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeResultReq;
import cn.caijiajia.themis.dto.req.system.SysFaceLoginReq;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * SysLoginConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SysLoginConverter {

    /**
     * toFaceRecognizeResultReq
     *
     * @param sysFaceLoginReq sysFaceLoginReq
     * @return FaceRecognizeResultReq
     */
    FaceRecognizeResultReq toFaceRecognizeResultReq(SysFaceLoginReq sysFaceLoginReq);
}
