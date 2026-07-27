package cn.caijiajia.collectioncore.common.resp.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/25
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContactInfoVo {

    //联系人姓名
    private String contName;

}
