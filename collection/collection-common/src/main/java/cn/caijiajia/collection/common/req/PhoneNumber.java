package cn.caijiajia.collection.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public  class PhoneNumber {

    /**
     * 联系人号码别名
     */
    private String alias;

    /**
     * 手机号
     */
    private String number;

    /**
     * 联系人号码标签
     */
    private String label;

}
