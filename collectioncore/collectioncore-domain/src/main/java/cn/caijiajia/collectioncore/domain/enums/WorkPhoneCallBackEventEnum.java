package cn.caijiajia.collectioncore.domain.enums;

import lombok.Getter;

/**
 * @author xiongzixuan.
 * @date 2022/3/18.
 */
@Getter
public enum WorkPhoneCallBackEventEnum {
    CallRecordingCreatedEvent("callRecordingCreatedEventImpl"),
    DeviceCustomOperateResultEvent("deviceCustomOperateResultEventImpl"),
    NewPhoneMsgEvent("newPhoneMsgEventImpl"),
    PhoneCallInEvent("phoneCallInEventImpl"),
    CallRecordingChangedEvent("callRecordingChangedEventImpl"),
    BootCompletedEvent("bootCompletedEventImpl");
    private String beanName;

    WorkPhoneCallBackEventEnum(String beanName) {
        this.beanName = beanName;
    }
}
