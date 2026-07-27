package cn.caijiajia.collection.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author Fcb
 * @date 2019-07-30
 * @description 提供给其他系统查询绑卡和解绑卡记录bo
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardBindDateBo {

    private String cardNo;
    private Date bindAt;
    private Date unbindAt;
}
