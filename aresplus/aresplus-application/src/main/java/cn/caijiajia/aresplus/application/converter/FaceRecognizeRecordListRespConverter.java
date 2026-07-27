package cn.caijiajia.aresplus.application.converter;

import cn.caijiajia.aresplus.application.utils.INameConvertEnumUtils;
import cn.caijiajia.aresplus.dto.resp.face.FaceRecognizeRecordListResp;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcFaceRecognizeRecord;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionbase.enums.CommonTaskResult;
import cn.caijiajia.collectionbase.enums.ComparisonType;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

/**
 * FaceRecognizeRecordListRespConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface FaceRecognizeRecordListRespConverter {

    /**
     * toFaceRecognizeRecordListResp
     *
     * @param plcFaceRecognizeRecord plcFaceRecognizeRecord
     * @return FaceRecognizeRecordListResp
     */
    FaceRecognizeRecordListResp toFaceRecognizeRecordListResp(PlcFaceRecognizeRecord plcFaceRecognizeRecord);

    /**
     * toFaceRecognizeRecordListRespAfter
     *
     * @param plcFaceRecognizeRecord      plcFaceRecognizeRecord
     * @param faceRecognizeRecordListResp faceRecognizeRecordListResp
     */
    @AfterMapping
    default void toFaceRecognizeRecordListRespAfter(PlcFaceRecognizeRecord plcFaceRecognizeRecord,
                                                    @MappingTarget FaceRecognizeRecordListResp faceRecognizeRecordListResp) {

        // 比对类型描述
        ComparisonType comparisonType = INameConvertEnumUtils.convertToEnum(ComparisonType.class, plcFaceRecognizeRecord.getComparisonType());
        if (comparisonType != null) {
            faceRecognizeRecordListResp.setComparisonTypeDesc(comparisonType.getDesc());
        }
        // 结果描述
        CommonTaskResult commonTaskResult = INameConvertEnumUtils.convertToEnum(CommonTaskResult.class, plcFaceRecognizeRecord.getResult());
        if (commonTaskResult != null) {
            faceRecognizeRecordListResp.setResultDesc(commonTaskResult.getDesc());
        }
        // 是否有活体照片最佳帧
        String returnPhotoPath = plcFaceRecognizeRecord.getReturnPhotoPath();
        faceRecognizeRecordListResp.setShowPhoto(StringUtils.isBlank(returnPhotoPath) ? CommonFlag.NO.getCode() : CommonFlag.YES.getCode());
    }

}