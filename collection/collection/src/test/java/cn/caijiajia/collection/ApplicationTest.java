package cn.caijiajia.collection;

import cn.caijiajia.collection.common.req.amque.QueryOutsourcingReq;
import cn.caijiajia.collection.job.outsource.auto.SftpCleanerJob;
import cn.caijiajia.collection.job.outsource.kunli.SyncSftpCollectionDataJob;
import cn.caijiajia.collection.job.restruct.GeneOutCollectionPushDataJob;
import cn.caijiajia.collection.job.stat.CollectionTaskStatJob;
import cn.caijiajia.collection.mapper.CollectionTaskBatchMapper;
import cn.caijiajia.collection.service.avaya.OutsourcingRecordsService;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

//@RunWith(SpringRunner.class)
//@SpringBootTest(classes = Application.class)
public class ApplicationTest {

    /*@Autowired
    private CollectionTaskStatJob statJob;

    @Autowired
    private GeneOutCollectionPushDataJob geneOutCollectionPushDataJob;

    @Test
    public void geneOutCollectionPushDataobTest() {
//        geneOutCollectionPushDataJob.execute("");
    }
    @Test
    @Ignore
    public void collectionTaskStatJobTest() {
//        statJob.execute("");
    }

    @Autowired
    private OutsourcingRecordsService recordsService;
    @Test
    @Ignore
    public void queryOutsourcingRecordsTest() {
//        System.out.println(recordsService.listOutsourcingRecord(QueryOutsourcingReq.builder().build()));
    }


    @Test
    @Ignore
    public void sqlTest() {
//        List<CollectionTaskDto> collectionTaskDtos = collectionTaskBatchMapper.getDistinctCusNoByCaseId(
//                Lists.newArrayList(310504l, 310516l));
//        System.out.println(collectionTaskDtos);
    }

    @Autowired
    private SyncSftpCollectionDataJob syncSftpCollectionDataJob;
    @Test
    @Ignore
    public void syncSftpCollectionDataJobTest() {
//        syncSftpCollectionDataJob.execute("2020-04-22");
    }

    @Autowired
    private SftpCleanerJob sftpCleanerJob;

    @Test
    @Ignore
    public void setSftpCleanerJobTest() {
//        sftpCleanerJob.execute("10");
    }*/
}
