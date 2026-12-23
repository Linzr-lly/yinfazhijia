package com.xhzb.nursing.service;

import java.util.List;
import com.xhzb.nursing.domain.AlertData;
import com.xhzb.nursing.domain.dto.AlertDataQueryDto;
import com.xhzb.nursing.domain.dto.HandleAlertDataDto;

/**
 * 报警数据Service接口
 *
 * @author ruoyi
 * @date 2026-11-13
 */
public interface IAlertDataService
{
    /**
     * 查询报警数据列表
     *
     * @param query 查询参数
     * @return 报警数据集合
     */
    List<AlertData> selectAlertDataList(AlertDataQueryDto query);

    /**
     * 处理设备报警数据
     *
     * @param dto 处理参数
     * @return 结果
     */
    boolean handleAlertData(HandleAlertDataDto dto);

    /**
     * 批量保存报警数据（告警触发时按用户生成多条记录）
     *
     * @param list 报警数据集合
     * @return 是否全部保存成功
     */
    boolean saveBatch(List<AlertData> list);
}
