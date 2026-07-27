package cn.caijiajia.collection.bo.outsource;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ContractInfoBo {

    private Long contactId;

    private Long relationship;

    private String name;

    private String phoneNumber;
}
