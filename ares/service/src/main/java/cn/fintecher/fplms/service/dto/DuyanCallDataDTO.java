package cn.fintecher.fplms.service.dto;

import lombok.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DuyanCallDataDTO {
    private String vars;

    private String call_uuid;

    private String account_id;

    private String outcome;

    private String call_time;

    private String answered_time;

    private String hangup_time;

    private String ring_time;

    private String duration;

    private String type;

    private String caller;

    private String callee;

    private String team;

    private String agent;

    private String hang_up_by;

    private String sub_type;

    private String campaign_id;

    private String code;

    private String note;

    private String team_id;
}
