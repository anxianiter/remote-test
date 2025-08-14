CREATE DATABASE IF NOT EXISTS `ems` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `ems`;

CREATE TABLE IF NOT EXISTS `dv_electric_meter_records` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `ec_id` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '电表设备唯一编号',
  `device_id` bigint NOT NULL DEFAULT '0' COMMENT '关联设备ID',
  `type_id` int NOT NULL DEFAULT '0' COMMENT '数据类型ID(1-电压/2-电流/3-功率...)',
  `value` decimal(20,6) NOT NULL DEFAULT '0.000000' COMMENT '计量值',
  `is_err` tinyint NOT NULL DEFAULT '0' COMMENT '是否异常(0-正常,1-异常)',
  `request_at` timestamp NULL DEFAULT NULL COMMENT '数据采集时间',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_ec_id` (`ec_id`),
  KEY `idx_device_id` (`device_id`),
  KEY `idx_type_id` (`type_id`),
  KEY `idx_request_at` (`request_at`) COMMENT '按采集时间查询'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='电表计量数据表';