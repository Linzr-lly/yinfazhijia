package com.xhzb.nursing.service;

import java.util.List;
import com.xhzb.nursing.domain.dto.NursingElderSetDto;

/**
 * 护理员老人关联Service接口
 *
 * @author ruoyi
 * @date 2026-11-13
 */
public interface INursingElderService
{
    /**
     * 设置负责老人的护理员
     *
     * @param list 老人与护理员关联参数
     * @return 结果
     */
    boolean setNursing(List<NursingElderSetDto> list);
}
