package com.travelguide.dto;

import lombok.Data;

@Data
public class RouteNodeRequest {
    private Integer seq;
    private String name;
    private String description;
    private String duration;
    private Integer cost;
    private String tips;
}
