package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.FileUploadInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.FileUploadInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * The interface File upload info dao.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/5
 */
public interface FileUploadInfoDAO extends FileUploadInfoMapper {
    /**
     * 批量插入
     *
     * @param list the list
     */
    void batchInsert(@Param("list") List<FileUploadInfo> list);

    /**
     * 根据linkId和 linkType查询
     *
     * @param linkId   the link id
     * @param linkType the link type
     * @return List<FileUploadInfo> list
     */
    List<FileUploadInfo> selectByLinkIdAndLinkType(@Param("linkId") Long linkId,@Param("linkType") String linkType);

    /**
     * 根据linkId和 linkType查询 fileId
     *
     * @param linkId   the link id
     * @param linkType the link type
     * @return List<Long> list
     */
    List<Long> selectFileIdByLinkIdAndLinkType(@Param("linkId") Long linkId,@Param("linkType") String linkType);

    /**
     * 根据linkId和 linkType删除
     *
     * @param linkId   the link id
     * @param linkType the link type
     * @return int int
     */
    int deleteByLinkIdAndLinkType(@Param("linkId") Long linkId,@Param("linkType") String linkType);
}
