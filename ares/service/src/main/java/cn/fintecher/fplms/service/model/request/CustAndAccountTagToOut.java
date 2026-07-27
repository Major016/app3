package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.entity.domain.UserTag;
import lombok.Data;

import java.io.Serializable;
import java.util.Set;

@Data
public class CustAndAccountTagToOut implements Serializable {
    private static final long serialVersionUID = -515804355706453689L;
    //0:客户标签调整，1：账户标签调整
    private Integer flag;
    //客户号
    private String personalNo;
    //账户号
    private String caseNumber;
    //需要新增的标签
    private Set<UserTag> addUserTagSet;
    //需要删除的标签
    private Set<UserTag> delUserTagSet;
}
