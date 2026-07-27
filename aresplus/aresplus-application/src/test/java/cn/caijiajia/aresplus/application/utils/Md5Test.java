package cn.caijiajia.aresplus.application.utils;

import org.junit.jupiter.api.Test;

class Md5Test {

    @Test
    void getMd5() {
        assert "f2a39bf16563aaec867e854aa015044f".equals(Md5.encrypt("a9458fd04ec8ac55582b8a1135e0e9d4"));
    }
}