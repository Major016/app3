package cn.caijiajia.aresplus.application.utils;

import cn.caijiajia.aresplus.domain.bo.file.Base64File;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;

/**
 * Base64Util
 *
 * @author shijianpeng
 */
@Slf4j
public class Base64Util {

    /**
     * 解析base64
     *
     * @param fileBase64 fileBase64
     * @return Base64File
     */
    public static Base64File parseBase64(String fileBase64) {
        // data:image/png;base64,xxxxx
        String[] parts = fileBase64.split(Constants.SEMICOLON_EN);
        if (parts.length == 1) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "Base64文件格式不正确！");
        }
        Base64File base64File;
        try {
            base64File = new Base64File();
            // data
            String data = parts[0];
            String[] dataArr = data.split(Constants.COLON_EN);
            base64File.setContentType(dataArr[1]);
            // base64
            String base64 = parts[1];
            String[] baseArr = base64.split(Constants.COMMA_EN);
            base64File.setFileBase64(baseArr[1]);
        } catch (Exception e) {
            log.error("parse base64 error,fileBase64:{}", fileBase64, e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "Base64文件格式不正确！");
        }
        return base64File;
    }
}
