package cn.caijiajia.collectioncore.infrastructure.repository.mapper;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualitySelfParamDefine;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface QualitySelfParamDefineMapper extends BaseMapper<QualitySelfParamDefine> {

    /**
     * 根据业务场景等条件查询列表
     * @return
     */
    @Select("<script>" +
            "SELECT t.id as id,t.self_param_code as selfParamCode,t.self_param_name as selfParamName,t.self_param_type as selfParamType," +
            "t.enabled_status as enabledStatus,t.created_at as createdAt,t.updated_at as updatedAt,t.updated_by as updatedBy,t.created_by as createdBy " +
            " FROM (" +
            "SELECT DISTINCT spd.id,spd.self_param_code,spd.self_param_name,spd.self_param_type,spd.enabled_status,spd.created_at,spd.updated_at,spd.updated_by,spd.created_by " +
            "  FROM quality_self_param_define spd INNER JOIN quality_biz_scene_auth_record sar " +
            "  ON spd.self_param_code = sar.auth_union_code AND sar.auth_type = 'PARAM'" +
            "<where> 1 = 1" +
            " <if test='sceneCodes!= null and sceneCodes.size() > 0'> and sar.tenant in " +
            " <foreach collection='sceneCodes' item='item' open='(' separator=',' close=')'>" +
            " #{item}" +
            " </foreach></if>" +
            " <if test='paramDef.selfParamCode!= null'> and spd.self_param_code like CONCAT('%',#{paramDef.selfParamCode},'%') </if>" +
            " <if test='paramDef.selfParamName!= null'> and spd.self_param_name like CONCAT('%',#{paramDef.selfParamName},'%') </if>" +
            " <if test='paramDef.selfParamType!= null'> and spd.self_param_type = #{paramDef.selfParamType} </if>" +
            " <if test='paramDef.enabledStatus!= null'> and spd.enabled_status = #{paramDef.enabledStatus} </if>" +
            "</where> ) t ORDER BY t.updated_at DESC,t.id DESC " +
            "</script>")
    List<QualitySelfParamDefine> selectListByConditions(@Param("sceneCodes") List<String> sceneCodes, @Param("paramDef") QualitySelfParamDefine paramDef);

}