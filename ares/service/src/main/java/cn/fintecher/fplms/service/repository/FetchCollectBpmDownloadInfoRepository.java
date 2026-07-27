package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseTurnRecord;
import cn.fintecher.fplms.entity.domain.FetchCollectBpmDownloadInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;


/**
 * The interface Fetch collect bpm download info repository.
 */
@Repository
public interface FetchCollectBpmDownloadInfoRepository extends JpaRepository<FetchCollectBpmDownloadInfo, Long>, QuerydslPredicateExecutor<FetchCollectBpmDownloadInfo> {


    /**
     * Gets down load info by id.
     *
     * @param downloadId the download id
     * @return the down load info by id
     */
    @Query(value = "select * from plc_fetch_collect_bpm_download_info where download_id =:downloadId  limit 1 ", nativeQuery = true)
    FetchCollectBpmDownloadInfo getDownLoadInfoById(@Param("downloadId") String downloadId);
}
