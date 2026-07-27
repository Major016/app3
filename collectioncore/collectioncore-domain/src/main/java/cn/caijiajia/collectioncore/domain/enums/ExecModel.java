package cn.caijiajia.collectioncore.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/18 18:05
 */

@AllArgsConstructor
@Getter
public enum ExecModel {

    NORMAL("正常外呼流程"),
    QUERY("外呼查询流程");

    private String desc;
}
