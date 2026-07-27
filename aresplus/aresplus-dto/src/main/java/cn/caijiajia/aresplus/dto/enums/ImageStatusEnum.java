package cn.caijiajia.aresplus.dto.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ImageStatusEnum implements EnumMessage {


    TEMP("临时"),
    INIT("初始化"),
    SUCCESS("校验通过"),
    FAIL("校验不通过")
    ;

    private String describe;




}
