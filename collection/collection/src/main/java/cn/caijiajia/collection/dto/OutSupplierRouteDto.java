package cn.caijiajia.collection.dto;


import cn.caijiajia.collection.common.constant.restruct.ActionTypeEnum;
import lombok.*;

import java.util.HashMap;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class OutSupplierRouteDto {
    private String supplierCode;
    private Integer entrustDay;
    private String timeType;
    private String actionType;
    private Map<String, String> gatewaryParam = new HashMap<String, String>();
}
