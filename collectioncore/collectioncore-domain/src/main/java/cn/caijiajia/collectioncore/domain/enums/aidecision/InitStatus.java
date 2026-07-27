package cn.caijiajia.collectioncore.domain.enums.aidecision;

/**
 * 案件调度初始化状态枚举
 * <p>
 * 对应 biz_case 表的 init_status 字段，表示案件当日大脑调度初始化的进度状态。
 * </p>
 *
 * <ul>
 *   PENDING_INIT - 待初始化，案件已从 OSS 导入但尚未拉取大脑 Schedule
 *   INITIALIZED  - 已完成初始化，大脑 Schedule 已写入 case_schedule
 * </ul>
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
public enum InitStatus {

    PENDING_INIT("PENDING_INIT", "待初始化"),
    INITIALIZED("INITIALIZED", "已完成初始化");

    private final String code;
    private final String desc;

    InitStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
