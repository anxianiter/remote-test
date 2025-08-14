package com.example.ems.dto;

import lombok.Data;

import java.util.List;

@Data
public class QueuePayload {
	private List<PointDTO> data;
}