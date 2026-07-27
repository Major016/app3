package cn.caijiajia.collectioncore.domain.enums;

import lombok.Getter;

import java.util.stream.Stream;

@Getter
public enum WorkPhoneOperateTypeEnum {
    DAIL("dial","电话"),
    SMS("sendSms","短信"),
    SHUTDOWN("shutdown","关机"),
    REBOOT("reboot","重启");
    private String name;
    private String desc;

    WorkPhoneOperateTypeEnum(String name,String desc){
        this.name=name;
        this.desc=desc;
    }

}
