package cn.caijiajia.collectionengine.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xiongzixuan.
 * @date 2021/4/30.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaseMigrateConfigBo {

    private Integer threadNum=100;

    /**
     * 分页数
     */
    private Integer caseNum=1000;

}
