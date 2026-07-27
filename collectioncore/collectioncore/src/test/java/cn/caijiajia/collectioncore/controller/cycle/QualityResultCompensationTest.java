package cn.caijiajia.collectioncore.controller.cycle;

import cn.caijiajia.collectioncore.Application;
import cn.caijiajia.collectioncore.common.req.cycle.CompensationQualityResultRequest;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@SpringBootTest(classes = Application.class)
@RunWith(SpringJUnit4ClassRunner.class)
@Slf4j
@Ignore
public class QualityResultCompensationTest {

    @Autowired
    private QualityResultController qualityResultController;

    @Test
    public void getQualityResultTest() {
        String sourceIds = "7046";
        Assert.assertNotNull(sourceIds);
        qualityResultController.compensationQualityResult(CompensationQualityResultRequest.builder().sourceIds(sourceIds).build());
    }
}