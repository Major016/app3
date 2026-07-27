package cn.fintecher.fplms.common.bo;

import lombok.Data;

/**
 * 话务录音结果bo
 *
 * @ClassName HeccCallAudioReturnBo
 * @Author liuyafei
 * @Date 2025/7/7 20:22
 * @Version 1.0
 */
@Data
public class HeccCallAudioReturnBo {
    /**
     * call uuid
     */
    private String callUuid;
    /**
     * 录音类型 0:未知 1:包含振铃 2:不包含振铃
     */
    private Integer recordType;
    /**
     * 录音文件名
     */
    private String fileName;
    /**
     * 录音oss完整路径
     */
    private String ossPath;
    /**
     * oss账户
     */
    private String ossAccount;
    /**
     * oss bucket名称
     */
    private String ossBucketName;
}
