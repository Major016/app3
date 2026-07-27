package cn.caijiajia.collectioncore.infrastructure.repository.mapper;

import cn.caijiajia.collectioncore.common.vo.QualityIllegalClassifyVo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityIllegalClassifyDefine;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface QualityIllegalClassifyDefineMapper extends BaseMapper<QualityIllegalClassifyDefine> {

    /**
     * 根据业务场景查询分类列表
     * @return
     */
    @Select("<script>" +
            " SELECT tb.id as id,tb.tenant as bizSceneCode,tb.classify_code as classifyCode,tb.classify_name as classifyName, " +
            " tb.parent_classify_code as parentClassifyCode,tb.created_at as createdAt,tb.created_by as createdBy FROM " +
            " (select cld.id,tenant,cld.classify_code,cld.classify_name,cld.parent_classify_code,cld.created_at,cld.created_by " +
            "  FROM quality_biz_scene_auth_record sar INNER JOIN quality_illegal_classify_define cld " +
            "   ON sar.auth_union_code = cld.classify_code AND sar.auth_type = 'CLASSIFY' WHERE sar.tenant IN " +
            " <foreach collection='sceneCodes' item='sceneCode' open='(' separator=',' close=')'>" +
            " #{sceneCode}" +
            " </foreach>" +
            "  AND cld.del_flag = 0 ) tb ORDER BY tb.created_at ASC " +
            "</script>"
    )
    List<QualityIllegalClassifyVo> selectClassifyBySceneCodes(@Param("sceneCodes") List<String> sceneCodes);

    /**
     * 根据分类编码查询分类列表
     * @return
     */
    @Select("select cld.id as id,sar.tenant as bizSceneCode,cld.classify_code as classifyCode,cld.classify_name as classifyName, " +
            " cld.parent_classify_code as parentClassifyCode,cld.created_at as createdAt,cld.created_by as createdBy " +
            "  FROM quality_illegal_classify_define cld INNER JOIN quality_biz_scene_auth_record sar " +
            "   ON sar.auth_union_code = cld.classify_code AND sar.auth_type = 'CLASSIFY' " +
            "  WHERE cld.classify_code = #{classifyCode} AND cld.del_flag = 0 "
    )
    List<QualityIllegalClassifyVo> selectClassifyByClassifyCode(@Param("classifyCode") String classifyCode);

    /**
     * 获取当前最大ID
     * @return
     */
    @Select("select cld.id as id FROM quality_illegal_classify_define cld order by cld.id DESC limit 1 ")
    QualityIllegalClassifyDefine selectMaxClassifyDefineId();

    /**
     * 根据分类编码查询分类列表
     * @return
     */
    @Select("select cld.id as id,cld.classify_code as classifyCode,cld.classify_name as classifyName, " +
            " cld.parent_classify_code as parentClassifyCode,cld.created_at as createdAt " +
            "  FROM quality_illegal_classify_define cld WHERE cld.del_flag = 0 "
    )
    List<QualityIllegalClassifyVo> getAllIllegalClassifyVo();

    @Select("SELECT\n" +
            "\ttb.id AS id,\n" +
            "\ttb.tenant AS bizSceneCode,\n" +
            "\ttb.classify_code AS classifyCode,\n" +
            "\ttb.classify_name AS classifyName,\n" +
            "\ttb.parent_classify_code AS parentClassifyCode,\n" +
            "\ttb.created_at AS createdAt,\n" +
            "\ttb.created_by AS createdBy \n" +
            "FROM\n" +
            "\t (\n" +
            "\tSELECT\n" +
            "\t\tcld.id,\n" +
            "\t\tsar.tenant,\n" +
            "\t\tcld.classify_code,\n" +
            "\t\tcld.classify_name,\n" +
            "\t\tcld.parent_classify_code,\n" +
            "\t\tcld.created_at,\n" +
            "\t\tcld.created_by \n" +
            "\tFROM\n" +
            "\t\tquality_biz_scene_auth_record sar\n" +
            "\t\tINNER JOIN quality_illegal_classify_define cld\n" +
            "\t\t ON sar.auth_union_code = cld.classify_code \n" +
            "\t\tAND sar.auth_type = 'CLASSIFY' \n" +
            "\tWHERE\n" +
            "\t\t cld.del_flag = 0 ) tb ORDER BY tb.created_at ASC")
    List<QualityIllegalClassifyVo> getClassifyDefineList();
}