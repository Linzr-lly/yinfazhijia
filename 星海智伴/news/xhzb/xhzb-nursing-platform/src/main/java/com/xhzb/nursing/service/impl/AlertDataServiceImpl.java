package com.xhzb.nursing.service.impl;

import java.util.List;
import com.xhzb.common.core.domain.model.LoginUser;
import com.xhzb.common.exception.ServiceException;
import com.xhzb.common.utils.DateUtils;
import com.xhzb.common.utils.SecurityUtils;
import com.xhzb.nursing.domain.AlertData;
import com.xhzb.nursing.domain.dto.AlertDataQueryDto;
import com.xhzb.nursing.domain.dto.HandleAlertDataDto;
import com.xhzb.nursing.mapper.AlertDataMapper;
import com.xhzb.nursing.service.IAlertDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 报警数据Service业务层处理
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Service
public class AlertDataServiceImpl implements IAlertDataService
{
    @Autowired
    private AlertDataMapper alertDataMapper;

    /**
     * 查询报警数据列表
     *
     * @param query 查询参数
     * @return 报警数据集合
     */
    @Override
    public List<AlertData> selectAlertDataList(AlertDataQueryDto query)
    {
        return alertDataMapper.selectAlertDataList(query);
    }

    /**
     * 处理设备报警数据
     *
     * @param dto 处理参数
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleAlertData(HandleAlertDataDto dto)
    {
        if (alertDataMapper.selectById(dto.getId()) == null)
        {
            throw new ServiceException("报警数据不存在");
        }

        AlertData update = new AlertData();
        update.setId(dto.getId());
        update.setProcessingResult(dto.getProcessingResult());
        update.setProcessingTime(dto.getProcessingTime() != null ? dto.getProcessingTime() : DateUtils.getNowDate());
        update.setStatus(1);

        // 设置处理人信息
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser != null)
        {
            update.setProcessorId(loginUser.getUserId());
            if (loginUser.getUser() != null)
            {
                update.setProcessorName(loginUser.getUser().getNickName());
            }
        }
        return alertDataMapper.updateById(update) > 0;
    }

    /**
     * 批量保存报警数据
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveBatch(List<AlertData> list)
    {
        if (list == null || list.isEmpty())
        {
            return false;
        }
        int rows = 0;
        for (AlertData item : list)
        {
            rows += alertDataMapper.insert(item);
        }
        return rows == list.size();
    }
}
