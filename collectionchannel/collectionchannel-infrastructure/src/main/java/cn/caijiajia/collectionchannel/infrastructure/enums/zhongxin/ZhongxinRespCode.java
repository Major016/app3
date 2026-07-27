package cn.caijiajia.collectionchannel.infrastructure.enums.zhongxin;

/**
 * 中心扣款
 *
 * @author shijianpeng
 */
public enum ZhongxinRespCode {
    /**
     * 扣款流水不存在
     */
    DEDUCT_NOT_EXISTS(40001);

    private final Integer code;

    ZhongxinRespCode(Integer code) {
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}
