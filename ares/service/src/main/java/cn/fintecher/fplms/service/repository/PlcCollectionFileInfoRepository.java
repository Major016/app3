package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcCollectionFileInfo;
import cn.fintecher.fplms.entity.managentment.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

public interface PlcCollectionFileInfoRepository extends JpaRepository<PlcCollectionFileInfo, Long>, QuerydslPredicateExecutor<PlcCollectionFileInfo> {

    List<PlcCollectionFileInfo> findByUnionIdAndStatus(Long unionId, boolean status);

    /**
     * 根据unionId和分类查询文件
     * @param unionId   unionId
     * @param category category
     * @return
     */
    @Query(value = "select * from plc_collection_file_info where union = ?1 and category =?2 limit 1", nativeQuery = true)
    PlcCollectionFileInfo getFileDataByUnionIdAndCategory(String unionId, String category);

}
