package cn.caijiajia.collectioncore.domain.enums.aisms;

/**
 * 发送与接收
 * @author liuxiang2640
 * @date 2024/5/13
 * description: 交互式短信发送角色（交互方向）枚举
 */
public enum SendRoleEnum {

    SEND( "发送"),
    RECEIVE( "接收");

    private final String desc;

    SendRoleEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }


}
