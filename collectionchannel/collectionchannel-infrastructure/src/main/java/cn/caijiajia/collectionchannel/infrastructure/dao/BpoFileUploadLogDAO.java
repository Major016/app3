package cn.caijiajia.collectionchannel.infrastructure.dao;

import cn.caijiajia.collectionchannel.domain.bpo.BpoFileList;
import cn.caijiajia.collectionchannel.infrastructure.mapper.BpoFileUploadLogMapper;
import cn.caijiajia.collectionchannel.infrastructure.po.BpoFileUploadLog;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * The interface Bpo file upload log dao.
 */
@Repository
public interface BpoFileUploadLogDAO extends BpoFileUploadLogMapper {

    /**
     * 文件列表查询
     *
     * @param bpoFileList bpoFileList
     * @return List<BpoFileUploadLog> list
     */
    List<BpoFileUploadLog> selectBpoFileList(@Param("bpoFileList") BpoFileList bpoFileList);

    /**
     * 文件列表统计
     *
     * @param bpoFileList bpoFileList
     * @return Long long
     */
    Long countBpoFileList(@Param("bpoFileList") BpoFileList bpoFileList);

}
