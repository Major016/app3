package cn.caijiajia.collectioncore.infrastructure.repository.mapper;

import cn.caijiajia.collectioncore.common.req.QualityIllegalItemReq;
import cn.caijiajia.collectioncore.common.vo.QualityItemDefineInfoVo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityIllegalItemDefine;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface QualityIllegalItemDefineMapper extends BaseMapper<QualityIllegalItemDefine> {

    /**
     * 查询违规项列表
     * @return
     */
    @Select("select ite.illegal_item_code as illegalItemCode,ite.illegal_item_name as illegalItemName,ite.classify_code as classifyCode, " +
            " ite.biz_scene_code as bizSceneCode,tenant,ite.illegal_level as illegalLevel,ite.created_at as createdAt,ite.created_by as createdBy " +
            "  FROM quality_illegal_item_define ite " +
            "  WHERE (ite.illegal_item_code = #{itemCode} OR ite.illegal_item_name = #{itemName}) AND ite.del_flag = 0 "
    )
    List<QualityIllegalItemDefine> selectByCodeOrName(@Param("itemCode") String itemCode, @Param("itemName") String itemName);

}