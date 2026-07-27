package cn.caijiajia.collection.bo.outsource;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CustomerInfoBo {

    private String uid;

    private String customerNo;

    private String name;

    private String mobile;

}
