package cn.caijiajia.aresjob.ares.mapper;

import cn.caijiajia.aresjob.ares.domain.PlcCustSnapshotTags;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface PlcCustSnapshotTagsExtMapper {
    @Select({"SELECT * FROM `plc_cust_snapshot_tags` where uid=#{uid} and created_at >= #{createdTime} ORDER BY created_at DESC LIMIT 1"})
    List<PlcCustSnapshotTags> findByUidAndTime(@Param("uid") String uid, @Param("createdTime") Date createdTime);
}