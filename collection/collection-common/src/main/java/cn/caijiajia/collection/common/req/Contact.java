package cn.caijiajia.collection.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class Contact {

    private List<PhoneNumber> phoneNumbers;

    /**
     * 联系人姓名
     */
    private String name;

    /**
     * 联系人公司
     */
    private String company;

    /**
     * 联系人备注
     */
    private String note;
}
