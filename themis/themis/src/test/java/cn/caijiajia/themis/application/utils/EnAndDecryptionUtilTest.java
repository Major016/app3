package cn.caijiajia.themis.application.utils;


import cn.caijiajia.themis.application.manager.system.EnAndDecryptionManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class EnAndDecryptionUtilTest {

    @Test
    void md5Encrypt() {
        String input = "input";
        String expectedOutput = "a43c1b0aa53a0c908810c06ab1ff3967";
        String result = EnAndDecryptionManager.md5Encrypt(input);
        Assertions.assertEquals(expectedOutput, result);
    }

}