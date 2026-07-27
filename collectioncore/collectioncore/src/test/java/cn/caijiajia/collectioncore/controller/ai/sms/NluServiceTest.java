package cn.caijiajia.collectioncore.controller.ai.sms;

import cn.caijiajia.collectioncore.Application;
import cn.caijiajia.collectioncore.domain.bo.NluResultBo;
import cn.caijiajia.collectioncore.domain.bo.NluStandardQuestion;
import cn.caijiajia.collectioncore.service.aisms.NluService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import javax.annotation.Resource;
import java.util.Arrays;

/**
 * @author liuxiang2640
 * @date 2024/5/6
 * description: AI交互式短信NLU单元测试
 */
@SpringBootTest(classes = Application.class)
@RunWith(SpringJUnit4ClassRunner.class)
@Slf4j
@ActiveProfiles("local")
@Ignore
public class NluServiceTest {

    @Resource
    private NluService nluService;


    /**
     * 获取标准问单元测试
     */
    @Test
    @Ignore
    public void test1() {
        NluResultBo nluResultBo = new NluResultBo();
        nluResultBo.setLastHitConditions(Arrays.asList("我知道我再想办法，我也很着急"));
        nluResultBo.setLastHitIds(Arrays.asList("MTAwMDAxOYEKZqHAS9snPFVWayQh7I_1731365139"));
        NluStandardQuestion standardQuestion = nluService.getStandardQuestion(nluResultBo);
        Assert.assertNotNull(standardQuestion);
    }



}
