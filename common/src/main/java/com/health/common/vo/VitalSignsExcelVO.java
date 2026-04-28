package com.health.common.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.io.Serializable;

@Data
@ColumnWidth(18)
public class VitalSignsExcelVO implements Serializable {

    @ExcelProperty("记录时间")
    private String recordTime;

    @ExcelProperty("收缩压(mmHg)")
    private Integer systolicPressure;

    @ExcelProperty("舒张压(mmHg)")
    private Integer diastolicPressure;

    @ExcelProperty("心率(次/分)")
    private Integer heartRate;

    @ExcelProperty("体温(°C)")
    private Double temperature;

    @ExcelProperty("血氧饱和度(%)")
    private Integer oxygenSaturation;

    @ExcelProperty("血糖(mmol/L)")
    private Double bloodGlucose;

    @ExcelProperty("体重(kg)")
    private Double weight;

    @ExcelProperty("备注")
    private String remarks;
}
