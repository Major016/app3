package cn.caijiajia.collectioncore.controller.job;

import cn.caijiajia.collectioncore.Application;
import cn.caijiajia.collectioncore.job.AoChuangRecordFileDownLoadJob;
import cn.caijiajia.collectioncore.job.AoChuangRecordSendMsgJob;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;

/**
 * 奥创录音同步单测
 * @author wudi
 */
@SpringBootTest(classes = Application.class)
@RunWith(SpringJUnit4ClassRunner.class)
@Ignore
public class AoChuangRecordSendTest {

    @Resource
    private AoChuangRecordSendMsgJob aoChuangRecordSendMsgJob;

    @Resource
    private AoChuangRecordFileDownLoadJob aoChuangRecordFileDownLoadJob;

    @Test
    public void testJobRun(){
        JobResult execute = aoChuangRecordSendMsgJob.execute("");
        Assert.assertNotNull(execute);
    }

    @Test
    public void testRecoedFileJobRun(){
        JobResult execute = aoChuangRecordFileDownLoadJob.execute("");
        Assert.assertNotNull(execute);
    }
}
