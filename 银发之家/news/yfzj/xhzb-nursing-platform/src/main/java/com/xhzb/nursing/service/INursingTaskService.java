package com.xhzb.nursing.service;

import java.util.List;
import com.xhzb.nursing.domain.dto.NursingTaskCancelDto;
import com.xhzb.nursing.domain.dto.NursingTaskDoDto;
import com.xhzb.nursing.domain.dto.NursingTaskQueryDto;
import com.xhzb.nursing.domain.dto.NursingTaskUpdateTimeDto;
import com.xhzb.nursing.domain.vo.NursingTaskDetailVo;
import com.xhzb.nursing.domain.vo.NursingTaskVo;

/**
 * 护理任务Service接口
 *
 * @author ruoyi
 * @date 2026-11-13
 */
public interface INursingTaskService
{
    /**
     * 查询护理任务列表
     *
     * @param query 查询参数
     * @return 护理任务集合
     */
    List<NursingTaskVo> selectNursingTaskList(NursingTaskQueryDto query);

    /**
     * 查询护理任务详情
     *
     * @param id 护理任务ID
     * @return 护理任务详情
     */
    NursingTaskDetailVo selectNursingTaskDetailById(Long id);

    /**
     * 取消任务
     *
     * @param dto 取消参数
     * @return 结果
     */
    boolean cancelTask(NursingTaskCancelDto dto);

    /**
     * 任务执行
     *
     * @param dto 执行参数
     * @return 结果
     */
    boolean doTask(NursingTaskDoDto dto);

    /**
     * 任务改期
     *
     * @param dto 改期参数
     * @return 结果
     */
    boolean updateTaskTime(NursingTaskUpdateTimeDto dto);
}
