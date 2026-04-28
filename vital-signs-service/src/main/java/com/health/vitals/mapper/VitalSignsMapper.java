package com.health.vitals.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.common.entity.VitalSigns;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface VitalSignsMapper extends BaseMapper<VitalSigns> {
}
