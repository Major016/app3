package cn.caijiajia.collection.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BehaviorScoreInfoResp {
    private Integer id;

    private String uid;

    private String level;

    private String scoreVar;

    private String scoreGroup;

    private String groupDesc;

    private Date day;

    private Date createdAt;

    private Date updatedAt;

}
