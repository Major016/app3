package cn.caijiajia.themis.application.converter.law;

import cn.caijiajia.themis.dto.resp.law.FileUploadInfoResp;
import cn.caijiajia.themis.infrastructure.themis.pojo.FileUploadInfo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * The interface File upload info converter.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/23
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface FileUploadInfoConverter {

    /**
     * fileUploadInfo2FileUploadInfoResp
     *
     * @param fileUploadInfo the file upload info
     * @return FileUploadInfoResp file upload info resp
     */
    FileUploadInfoResp fileUploadInfo2FileUploadInfoResp(FileUploadInfo fileUploadInfo);
}
