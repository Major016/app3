package cn.caijiajia.aresplus.dto.enums.notary;

import lombok.Getter;

/**
 * @author admin
 */
@Getter
public enum NotaryCallBackEventEnum {
    SignStatusEvent("signStatusEventImpl"),
    ServiceStatusEvent("serviceStatusEventImpl");
    private String beanName;

    NotaryCallBackEventEnum(String beanName) {
        this.beanName = beanName;
    }
}
