package com.example.ems.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.ems.domain.ElectricMeterRecord;
import com.example.ems.mapper.ElectricMeterRecordMapper;
import org.springframework.stereotype.Service;

@Service
public class ElectricMeterRecordService extends ServiceImpl<ElectricMeterRecordMapper, ElectricMeterRecord> {
}