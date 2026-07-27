package cn.caijiajia.collection.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 *
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AoChuangContactBO {

    private String customerCode;//客户号

    private String name;//c姓名

    private String relationship;//关系

    private String uid;

    private String phoneNumber;//手机号


}
