package cn.caijiajia.collectioncore.controller;

import lombok.Getter;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.Map;


/**
 * 测试基础类
 * @author pengfeng
 * @date 2024/5/22
 * @description 测试base
 */
@RunWith(MockitoJUnitRunner.class)
@Getter
public class BaseTest {


    @Before
    public void setUp() throws Exception {

    }

    @Test
    public void test(){
        Map<String, String> objMap = new HashMap<>();
        // Assert
        Assert.assertNotNull(objMap);    }


}
