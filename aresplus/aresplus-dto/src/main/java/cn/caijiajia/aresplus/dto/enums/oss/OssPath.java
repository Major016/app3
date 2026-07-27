package cn.caijiajia.aresplus.dto.enums.oss;

import cn.caijiajia.aresplus.dto.common.Constants;
import lombok.Getter;

/**
 * OssPath
 *
 * @author shijianpeng
 */
@Getter
public enum OssPath {
    /**
     * 通用文件上传路径
     */
    COMMON_FILE_PATH(Constants.ARESPLUS + "/file", "通用文件上传路径"),
    /**
     * 人脸照片地址
     */
    FACE_PHOTO_PATH(Constants.ARESPLUS + "/user/face/photo/", "人脸照片地址"),
    ;

    private final String path;
    private final String desc;

    OssPath(String path, String desc) {
        this.path = path;
        this.desc = desc;
    }
}