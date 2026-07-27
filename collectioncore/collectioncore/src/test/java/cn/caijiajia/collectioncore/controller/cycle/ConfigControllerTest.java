package cn.caijiajia.collectioncore.controller.cycle;

import cn.caijiajia.collectioncore.Application;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.HashMap;
import java.util.Map;

@SpringBootTest(classes = Application.class)
@RunWith(SpringJUnit4ClassRunner.class)
@Slf4j
@Ignore
public class ConfigControllerTest {

    @Before
    public void setUp() throws Exception {
    }

    @Test
    public void getConfig() {
        Map<String, String> objMap = new HashMap<>();
        // Assert
        Assert.assertNotNull(objMap);

    }
}