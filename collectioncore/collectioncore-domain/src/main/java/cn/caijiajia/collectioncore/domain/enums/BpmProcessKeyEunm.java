package cn.caijiajia.collectioncore.domain.enums;

import lombok.Getter;

/**
 * @author wdy
 * @date 2022-03-08
 */
@Getter
public enum BpmProcessKeyEunm{
    bpm_qc_voice("bpm_qc_voice","BO_EU_OS_YY_WGGXJL"),
    bpm_qc_behavior("bpm_qc_behavior","BO_EU_XW_WGGXJL"),
    bpm_qc_tcomplaint("bpm_qc_tcomplaint","BO_EU_OS_TS_WGGXJL"),
    bpm_qc_electricPin("bpm_qc_electricPin","BO_EU_OS_DX_WGGXJL"),
    bpm_qc_complain_V2("bpm_qc_complain_V2","BO_EU_OS_TS_WGGXJL");
    private String code;
    private String value;

    BpmProcessKeyEunm(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public String getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }
}
