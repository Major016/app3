package cn.caijiajia.aresplus.infrastructure.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsersByDistributeQuery {
    private String realName;

    private String employeeNumber;

    private List<Long> deptIds;

    private String userStatus;

    private String businessType;
}
