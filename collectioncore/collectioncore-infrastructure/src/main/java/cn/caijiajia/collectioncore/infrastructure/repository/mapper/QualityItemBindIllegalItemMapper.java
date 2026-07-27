package cn.caijiajia.collectioncore.infrastructure.repository.mapper;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityIllegalItemDefine;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityItemBindIllegalItem;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface QualityItemBindIllegalItemMapper extends BaseMapper<QualityItemBindIllegalItem> {

    /**
     * 查询违规项列表
     * @return
     */
    @Select("select ite.illegal_item_code as illegalItemCode,ite.illegal_item_name as illegalItemName,ite.classify_code as classifyCode, " +
            " ite.biz_scene_code as bizSceneCode,tenant,ite.illegal_level as illegalLevel,ite.created_at as createdAt,ite.created_by as createdBy " +
            "  FROM quality_item_bind_illegal_item bii INNER join quality_illegal_item_define ite " +
            "ON bii.illegal_item_code = ite.illegal_item_code AND ite.del_flag = 0 " +
            "  WHERE bii.quality_item_code = #{qualityItemCode} ORDER BY bii.id ASC"
    )
    List<QualityIllegalItemDefine> selectByQualityItemCode(@Param("qualityItemCode") String qualityItemCode);
}