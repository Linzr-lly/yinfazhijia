package com.xhzb.nursing.service.impl;

import java.util.List;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xhzb.common.exception.ServiceException;
import com.xhzb.common.utils.DateUtils;
import com.xhzb.nursing.domain.NursingElder;
import com.xhzb.nursing.domain.dto.NursingElderSetDto;
import com.xhzb.nursing.mapper.NursingElderMapper;
import com.xhzb.nursing.service.INursingElderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 护理员老人关联Service业务层处理
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Service
public class NursingElderServiceImpl implements INursingElderService
{
    @Autowired
    private NursingElderMapper nursingElderMapper;

    /**
     * 设置负责老人的护理员：先删除老人原有护理员，再批量插入新的关联
     *
     * @param list 老人与护理员关联参数
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setNursing(List<NursingElderSetDto> list)
    {
        if (CollUtil.isEmpty(list))
        {
            throw new ServiceException("请选择需要设置的老人");
        }

        for (NursingElderSetDto dto : list)
        {
            if (dto.getElderId() == null)
            {
                throw new ServiceException("老人id不能为空");
            }

            // 1. 删除该老人原有的护理员关联
            nursingElderMapper.delete(new LambdaQueryWrapper<NursingElder>()
                    .eq(NursingElder::getElderId, dto.getElderId()));

            // 2. 重新插入本次设置的护理员关联
            if (CollUtil.isNotEmpty(dto.getNursingIds()))
            {
                for (Long nursingId : dto.getNursingIds())
                {
                    NursingElder nursingElder = new NursingElder();
                    nursingElder.setNursingId(nursingId);
                    nursingElder.setElderId(dto.getElderId());
                    nursingElder.setCreateTime(DateUtils.getNowDate());
                    nursingElderMapper.insert(nursingElder);
                }
            }
        }
        return true;
    }
}
