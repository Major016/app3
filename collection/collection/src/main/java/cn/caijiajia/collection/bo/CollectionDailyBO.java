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
public class CollectionDailyBO {

    private Date runDate;

    private String batchNo;

    private Boolean testFlag=true;

    private Integer pageSize=5000;

}
