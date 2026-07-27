package cn.caijiajia.themis.job.law;

import cn.caijiajia.themis.ThemisApplication;
import cn.caijiajia.themis.application.utils.JobUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import javax.annotation.Resource;

@Slf4j
@ActiveProfiles(value = "local")
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = ThemisApplication.class)
class LawEvidenceInfoImportJobTest {

    @Resource
    private LawEvidenceInfoImportJob job;

    @Test
    void execute() {
        assert null != job.execute("{\"batchNo\":\"20230905001\"}");
    }

    @Test
    void testExecute() {
        assert null != job.execute(JobUtil.assembleSingleSharding(), "{\"batchNo\":\"20230905001\"}");
    }
}