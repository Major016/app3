package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.SftpPushRecordMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.SftpPushRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * The interface Sftp push record dao.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/5
 */
public interface SftpPushRecordDAO extends SftpPushRecordMapper {

    /**
     * 根据批次号查询，查询最新一条
     *
     * @param batchNo 批次号
     * @return SftpPushRecord sftp push record
     */
    SftpPushRecord selectLatestByBatchNo(@Param("batchNo") String batchNo);

    /**
     * 根据批次号和生成方式查询
     *
     * @param batchNoList 批次号
     * @param generateWay 生成方式
     * @return List<String>
     */
    List<String> selectBatchNoByBatchNoAndGenerateWay(@Param("batchNoList") List<String> batchNoList, @Param("generateWay") String generateWay);

    /**
     * 根据Id查询密码
     *
     * @param id id
     * @return SftpPushRecord
     */
    SftpPushRecord selectSimpleById(@Param("id") Long id);
}
