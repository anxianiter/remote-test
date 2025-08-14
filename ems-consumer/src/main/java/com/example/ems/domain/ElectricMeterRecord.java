package com.example.ems.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("dv_electric_meter_records")
public class ElectricMeterRecord {
	@TableId(type = IdType.AUTO)
	private Long id;

	private String ecId;

	private Long deviceId;

	private Integer typeId;

	private BigDecimal value;

	private Integer isErr;

	private LocalDateTime requestAt;
}