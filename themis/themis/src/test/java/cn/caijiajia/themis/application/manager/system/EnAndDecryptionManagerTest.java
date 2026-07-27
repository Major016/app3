package cn.caijiajia.themis.application.manager.system;

import cn.caijiajia.themis.ThemisApplication;
import cn.caijiajia.themis.domain.system.SysTokenBO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import javax.annotation.Resource;

import static org.junit.jupiter.api.Assertions.*;

@Slf4j
@ActiveProfiles(value = "local")
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = ThemisApplication.class)
class EnAndDecryptionManagerTest {

    @Resource
    private EnAndDecryptionManager enAndDecryptionManager;

    @Test
    void encryptUserId() {
        SysTokenBO sysTokenBO = new SysTokenBO();
        sysTokenBO.setUserId(1L);
        sysTokenBO.setLoginTime(System.currentTimeMillis());
        String token = enAndDecryptionManager.encryptUserId(sysTokenBO);
        assert StringUtils.isNotBlank(token);
    }

}