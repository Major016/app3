package cn.caijiajia.aibotengine.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 核心插槽型号 DTO
 *
 * @author wangdayong
 * @date 2025/04/28
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CoreSlotModelDto {
    private String id;
    private String name;
    private String keyName;
    private String firstDictId;
    private String inquire;
    private String isEnum;
    private String regular;
}
