package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * 下载方式
 *
 * @author shijianpeng
 */
@Getter
public enum DownLoadWay {
    /**
     * SFTP
     */
    SFTP("SFTP", false, "SFTP"),
    /**
     * OSS
     */
    OSS("OSS", true, "页面下载"),
    ;

    private final String code;
    private final boolean supportGenerateUrl;
    private final String desc;

    DownLoadWay(String code, boolean supportGenerateUrl, String desc) {
        this.code = code;
        this.supportGenerateUrl = supportGenerateUrl;
        this.desc = desc;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 下载方式
     * @return DownLoadWay
     */
    public static DownLoadWay getByCode(String code) {
        for (DownLoadWay downLoadWay : DownLoadWay.values()) {
            if (downLoadWay.getCode().equals(code)) {
                return downLoadWay;
            }
        }
        return null;
    }

    /**
     * 是否支持生成下载链接
     *
     * @param code code
     * @return boolean true-是,false-否
     */
    public static boolean isSupportGenerateUrl(String code) {
        for (DownLoadWay downLoadWay : DownLoadWay.values()) {
            if (downLoadWay.getCode().equals(code)) {
                return downLoadWay.isSupportGenerateUrl();
            }
        }
        return false;
    }
}
