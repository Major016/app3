package cn.caijiajia.collection.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by roderickWang on 9/11/17.
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BScore {

    private String cusFlg;

    private String bscGrp;

    private String day ;

    private String bscDay;

    private String bscVar;


}
