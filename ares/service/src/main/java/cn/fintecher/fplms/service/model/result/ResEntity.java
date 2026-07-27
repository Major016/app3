package cn.fintecher.fplms.service.model.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ResEntity<T> {

    private Integer code = 200;

    private Boolean success = true;

    private String msg;

    private T data;

    public ResEntity setData(T data) {
        this.data = data;
        return this;
    }

}
