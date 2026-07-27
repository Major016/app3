package cn.caijiajia.aresplus.infrastructure.pojo;

import lombok.Data;

import java.util.Date;

/**
 * 失联修复虚拟号结果对象，记录某条修复明细返回的虚拟Id及最近联系信息。
 */
@Data
public class PlcLostContactVirtualId {
    /**
     * 主键 ID。
     */
    private Long id;

    /**
     * 关联的失联修复明细 ID。
     */
    private Long detailId;

    /**
     * 上游返回的虚拟 Id，也是工作台联系人列表展示的号码值。
     */
    private String virtualId;

    /**
     * 最近拨打时间。
     */
    private Date latelyContactTime;

    /**
     * 最近接通时间。
     */
    private Date latelyAnswerTime;

    /**
     * 最近一次拨打对应的话务码。
     */
    private String latelyPhoneCode;
}
