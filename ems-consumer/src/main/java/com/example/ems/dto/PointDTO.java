package com.example.ems.dto;

import lombok.Data;

@Data
public class PointDTO {
	private String client_id;
	private String device_type;
	private String device_id;
	private Integer point_table_id;
	private Integer value;
	private String ec_id;
}