package cn.caijiajia.collectioncore.domain.enums.aiaction;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

/**
 * StopTypeEnum
 */
@Getter
@AllArgsConstructor
public enum StopTypeEnum {

    CASE("CASE", "案件停催"),
    PHONE("PHONE", "号码停催"),
    SMS("SMS", "短信停催"),
    ;
    private final String type;

    private final String desc;


    /**
     * StopTypeEnum
     *
     * @param type type
     * @return StopTypeEnum
     */
    public static StopTypeEnum findByType(String type) {
        for (StopTypeEnum e : StopTypeEnum.values()) {
            if (Objects.equals(e.getType(), type)) {
                return e;
            }
        }
        return  null;
    }

}
