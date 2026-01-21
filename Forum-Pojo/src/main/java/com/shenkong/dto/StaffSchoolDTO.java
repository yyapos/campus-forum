package com.shenkong.dto;

import lombok.Data;
import java.util.List;

@Data
public class StaffSchoolDTO {
    private Integer outUserId;
    private List<Integer> ids;
}