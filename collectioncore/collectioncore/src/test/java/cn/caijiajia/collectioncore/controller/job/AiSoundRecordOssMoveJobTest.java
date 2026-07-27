package cn.caijiajia.collectioncore.controller.job;

import cn.caijiajia.collectioncore.Application;
import cn.caijiajia.collectioncore.job.AiSoundRecordOssMoveJob;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import javax.annotation.Resource;

/**
 * AI OSS录音迁移
 */
@SpringBootTest(classes = Application.class)
@RunWith(SpringJUnit4ClassRunner.class)
@ActiveProfiles("local")
@Ignore
public class AiSoundRecordOssMoveJobTest {

    @Resource
    private AiSoundRecordOssMoveJob aiSoundRecordOssMoveJob;

    @Test
    public void testJobRun(){
        JobResult execute = aiSoundRecordOssMoveJob.execute("{\"id\":10000}");
        Assert.assertNotNull(execute);
    }

}
