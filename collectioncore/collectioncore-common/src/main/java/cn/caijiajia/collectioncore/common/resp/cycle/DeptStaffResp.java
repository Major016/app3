package cn.caijiajia.collectioncore.common.resp.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/14
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DeptStaffResp {

    private String userName;

    private String realName;

    private String userEmail;

    private String employeeNumber;

    //ONTHEJOB在职，DIMISSION离职
    private String userStatus;

    private DeptResp department;

    private String callAssistType;

}
