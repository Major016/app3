package cn.caijiajia.collection.bo.stat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.sql.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CollectionTaskStatBo {
    private String batchNo;

    private Integer index1Count;

    private Integer index2Count;

    private BigDecimal indexAmount;

    private Long tCollectionTaskId;

    private String outsourceId;

    private Date createdAt;
}
