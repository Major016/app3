package cn.caijiajia.collectioncore.infrastructure.repository.aicc;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicc.KnowledgeExtends;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 捷通扩展问表
 * @author liuxiang2640
 * @date 2024/6/18
 * description: 捷通扩展问表
 */
public interface KnowledgeExtendsMapper extends BaseMapper<KnowledgeExtends> {

    @Select("<script>" +
            "select t_uid as tUid,org_code as orgCode,know_uid as knowUid,question,question_md5 as questionMd5,version,created_at as createdAt,creator_uid as creatorUid,updated_at as updatedAt,updator_uid as updatorUid,deleted,id from oc_knowledge_extends " +
            "<where> " +
            "question in " +
            "<foreach collection='questions' item='item' open='(' separator=',' close=')'>" +
            "#{item}  " +
            "</foreach>" +
            "and know_uid in " +
            "<foreach collection='knowUidList' item='item' open='(' separator=',' close=')'>" +
            "#{item}  " +
            "</foreach>" +
            "and org_code = #{orgCode} and deleted = 0" +
            "</where>" +
            "</script>"
    )
    List<KnowledgeExtends> listKnowledgeExtends(@Param("orgCode") String orgCode,@Param("questions") List<String> questions, @Param("knowUidList") List<String> knowUidList);
}
