package cn.caijiajia.collectioncore.infrastructure.repository.aicc;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicc.KnowledgeInfos;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 捷通标准问表
 *
 * @author liuxiang2640
 * @date 2024/6/18
 * description: 捷通扩展问表
 */
public interface KnowledgeInfosMapper extends BaseMapper<KnowledgeInfos> {

    @Select("<script>" +
            "select id,t_uid as tUid,org_code as orgCode,question,status,classify_uid as classifyUid,task_uid as taskUid,detail_uid as detailUid,version,created_at as createdAt,creator_uid as creatorUid,updated_at as updatedAt,updator_uid as updatorUid,deleted,approve_status as approveStatus from oc_knowledge_infos " +
            "<where> " +
            "question in " +
            "<foreach collection='nluExtendedAnswer' item='item' open='(' separator=',' close=')'>" +
            "#{item}  " +
            "</foreach>" +
            "and t_uid in " +
            "<foreach collection='knowUidList' item='item' open='(' separator=',' close=')'>" +
            "#{item}  " +
            "</foreach>" +
            "and org_code = #{orgCode} and deleted = 0 and approve_status = 2" +
            "</where>" +
            "</script>"
    )
    List<KnowledgeInfos> listKnowledgeInfos(@Param("orgCode") String orgCode, @Param("nluExtendedAnswer") List<String> nluExtendedAnswer, @Param("knowUidList") List<String> knowUidList);

    @Select("<script>" +
            "select id,t_uid as tUid,org_code as orgCode,question,status,classify_uid as classifyUid,task_uid as taskUid,detail_uid as detailUid,version,created_at as createdAt,creator_uid as creatorUid,updated_at as updatedAt,updator_uid as updatorUid,deleted,approve_status as approveStatus from oc_knowledge_infos " +
            "<where> " +
            "t_uid in " +
            "<foreach collection='knowUidList' item='item' open='(' separator=',' close=')'>" +
            "#{item}  " +
            "</foreach>" +
            "</where>" +
            "</script>"
    )
    List<KnowledgeInfos> listByKnowUidList(@Param("knowUidList") List<String> knowUidList);
}
