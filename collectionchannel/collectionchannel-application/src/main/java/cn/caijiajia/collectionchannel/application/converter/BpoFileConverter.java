package cn.caijiajia.collectionchannel.application.converter;

import cn.caijiajia.collectionchannel.domain.bpo.BpoFileList;
import cn.caijiajia.collectionchannel.dto.req.file.BpoFileListReq;
import cn.caijiajia.collectionchannel.dto.vo.file.BpoFileVO;
import cn.caijiajia.collectionchannel.infrastructure.po.BpoFileUploadLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * BpoFileConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BpoFileConverter {

    /**
     * 转化
     *
     * @param bpoFileListReq bpoFileListReq
     * @return BpoFileList BpoFileList
     */
    @Mapping(source = "tenantCode", target = "tenantCode")
    BpoFileList as(BpoFileListReq bpoFileListReq);

    /**
     * 转化
     *
     * @param bpoFileUploadLog bpoFileUploadLog
     * @return List<BpoFileVO>
     */
    List<BpoFileVO> of(List<BpoFileUploadLog> bpoFileUploadLog);
}
