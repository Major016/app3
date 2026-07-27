package cn.caijiajia.collectionchannel.dto.constant.file;

import cn.caijiajia.collectionchannel.dto.resp.BaseResp;

/**
 * Bpo文件业务错误码
 *
 * @author shijianpeng
 * @see BaseResp.ResponseCode
 */
public enum BpoFileResponseCode {
    /**
     * UPLOAD_WINDOW_ERROR
     */
    UPLOAD_WINDOW_ERROR(500001, "非案件导入时间，请在规定时间内操作。"),
    FILE_PARSE_ERROR(500002, "文件解析失败，请重新上传文件！"),
    FILE_EMPTY_ERROR(500003, "文件数据为空，请重新上传文件！"),
    FILE_CHECK_ERROR(500004, "文件校验失败，请重新上传文件！"),
    OUT_DATE_ERROR(500005, "计划出催日期必须大于等于当前日期！"),
    EXCEL_FILED_MAP_CONFIG_ERROR(500007, "当前租户缺少Excel字段映射关系配置，请联系系统管理员配置！"),
    ;

    /**
     * 业务错误码，贷后统一按照以下格式定义：应用码（2位）+功能码（3位）+业务错误码（3位）
     */
    private final Integer code;
    private final String msg;

    BpoFileResponseCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
