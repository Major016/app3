package cn.caijiajia.collection.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmqueCuiJiHistoryResp {

    private Integer pages;

    private Integer pageNo;

    private long totalPageSizes ;

    private List<AmqueCuiJiHistoryDto> data;



}
