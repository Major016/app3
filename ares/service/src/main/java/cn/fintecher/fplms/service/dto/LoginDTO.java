package cn.fintecher.fplms.service.dto;

import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.service.enums.RemarkTypeEnum;
import lombok.Data;

import java.io.Serializable;

/**
 * LoginDTO
 *
 * @author shijianpeng
 */
@Data
public class LoginDTO implements Serializable {
    private static final long serialVersionUID = -6324556066747132363L;
    /**
     * 登录方式:FACE-人脸、FACE_OR_PASSWORD-人脸及密码
     */
    private String loginWay = "FACE_OR_PASSWORD";
    /**
     * 当前用户
     */
    private User user;
    /**
     * 稽核类型
     */
    private RemarkTypeEnum remarkTypeEnum;
    /**
     * 人脸识别Id（如果是人脸登录）
     */
    private Long faceRecognizeResultId;
    /**
     * IP
     */
    private String ipAddr;
}
