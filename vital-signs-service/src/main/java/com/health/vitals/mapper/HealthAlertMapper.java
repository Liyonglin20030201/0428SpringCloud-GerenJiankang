package com.health.vitals.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.common.entity.HealthAlert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HealthAlertMapper extends BaseMapper<HealthAlert> {
}
