package cn.caijiajia.collection.bo.colcrm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Auther: changyong
 * @Date: 2020/12/25 15:55
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustPropByKeyBo {
    String uid;
    String username;
    String clientip;
    List<String> keys;
}
