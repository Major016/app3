package cn.caijiajia.aresplus.dto.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: gufeng
 * @Description: 委外文件状态
 * @Date 2022/01/07
 */
@Getter
@AllArgsConstructor
public enum OutSourceFileStatus implements EnumMessage{
    INIT(1, "INIT", "待生成"),
    BUILDING(2, "BUILDING", "正在生成"),
    SUCCESS(3, "SUCCESS", "已生成"),
    FAILURE(4, "FAILURE", "失败"),
    PREPARING(5, "PREPARING", "数据准备中");
    private int code;
    private String value;
    private String label;

}
