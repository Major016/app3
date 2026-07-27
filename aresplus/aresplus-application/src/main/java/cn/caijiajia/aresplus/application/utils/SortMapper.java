package cn.caijiajia.aresplus.application.utils;

import java.util.List;
import java.util.stream.Collectors;

public class SortMapper {

    /**
     * 委外催收排序条件的转换
     * @param sorts
     * @return
     */
    public static List<String> convertOutsourceSortParam(List<String> sorts){
        return sorts.stream().map(sort->{
            if(sort.contains("total_unpaid_amount")){
                return "oc.".concat(sort);
            }
            if(sort.contains("overdue_days")){
                return "oc.".concat(sort);
            }
            if(sort.contains("hand_level")){
                return "oc.".concat(sort);
            }
            if(sort.contains("entrust_end_date")){
                return "oc.".concat(sort);
            }
            return  sort;
        }).collect(Collectors.toList());
    }
}
