package cn.caijiajia.collectioncore.infrastructure.repository.mapper;

import cn.caijiajia.collectioncore.common.vo.QualityBindSelfParamVo;
import cn.caijiajia.collectioncore.common.vo.QualitySelfParamVo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityIllegalItemDefine;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityItemBindSelfParam;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualitySelfParamDefine;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface QualityItemBindSelfParamMapper extends BaseMapper<QualityItemBindSelfParam> {

    /**
     * 查询绑定的自定义参数列表
     * @return
     */
    @Select("select bii.quality_item_code as qualityItemCode,pra.self_param_code as selfParamCode,pra.self_param_name as selfParamName,pra.self_param_type as selfParamType," +
            "  pra.self_param_values as selfParamValues,pra.created_at as createdAt,pra.created_by as createdBy " +
            " FROM quality_item_bind_self_param bii INNER join quality_self_param_define pra " +
            "  ON bii.self_param_code = pra.self_param_code AND pra.enabled_status = 1 " +
            " WHERE bii.quality_item_code = #{qualityItemCode} ORDER BY bii.id Asc"
    )
    List<QualityBindSelfParamVo> selectByQualityItemCode(@Param("qualityItemCode") String qualityItemCode);

    @Select("select bii.quality_item_code as qualityItemCode,pra.self_param_code as selfParamCode,pra.self_param_name as selfParamName,pra.self_param_type as selfParamType," +
            "  pra.self_param_values as selfParamValues,pra.created_at as createdAt,pra.created_by as createdBy " +
            " FROM quality_item_bind_self_param bii INNER join quality_self_param_define pra " +
            "  ON bii.self_param_code = pra.self_param_code AND pra.enabled_status = 1 " +
            " WHERE bii.quality_item_code = #{qualityItemCode} ORDER BY bii.id Asc"
    )
    List<QualitySelfParamDefine> getQualityItemCode(@Param("qualityItemCode") String qualityItemCode);

}