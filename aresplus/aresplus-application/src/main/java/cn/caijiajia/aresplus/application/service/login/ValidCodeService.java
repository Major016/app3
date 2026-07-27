package cn.caijiajia.aresplus.application.service.login;

import cn.caijiajia.aresplus.dto.enums.RedisCacheKey;
import cn.caijiajia.aresplus.dto.resp.valid.ValidCodeGenerateResp;
import cn.hutool.core.util.IdUtil;
import com.google.code.kaptcha.impl.DefaultKaptcha;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;

/**
 * 验证码
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class ValidCodeService {
    @Resource
    private DefaultKaptcha defaultKaptcha;
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 生成验证码
     *
     * @return ValidCodeGenerateResponse
     * @throws IOException e
     */
    public ValidCodeGenerateResp generateValidCode() throws IOException {
        // 生成文字验证码
        String text = defaultKaptcha.createText();
        // 生成图片验证码
        BufferedImage bufferedImage = defaultKaptcha.createImage(text);
        log.debug("文字验证码为:{}", text);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(bufferedImage, "png", out);
        // 组装
        String codeId = IdUtil.fastSimpleUUID();
        String imgBase64 = Base64.getEncoder().encodeToString(out.toByteArray());
        ValidCodeGenerateResp validCodeResponse = new ValidCodeGenerateResp();
        validCodeResponse.setCodeId(codeId);
        validCodeResponse.setImgBase64(imgBase64);
        String key = RedisCacheKey.VALID_CODE.getCode() + codeId;
        stringRedisTemplate.opsForValue().set(key, text);
        stringRedisTemplate.expire(key, RedisCacheKey.VALID_CODE.getExpire(), RedisCacheKey.VALID_CODE.getTimeUnit());
        return validCodeResponse;
    }

    /**
     * 验证验证码有效性
     *
     * @param codeId 验证码Id
     * @param code   验证码
     * @return boolean true 有效 false 无效
     */
    public boolean validCode(String codeId, String code) {
        String key = RedisCacheKey.VALID_CODE.getCode() + codeId;
        String codeRedis = stringRedisTemplate.opsForValue().get(key);
        if (code.equalsIgnoreCase(codeRedis)) {
            stringRedisTemplate.delete(key);
            return true;
        }
        return false;
    }

}
