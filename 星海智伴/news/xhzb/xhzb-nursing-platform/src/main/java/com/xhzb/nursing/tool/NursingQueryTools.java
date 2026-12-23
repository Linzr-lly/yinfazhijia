package com.xhzb.nursing.tool;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.xhzb.nursing.domain.Bed;
import com.xhzb.nursing.domain.CheckIn;
import com.xhzb.nursing.domain.Elder;
import com.xhzb.nursing.domain.Floor;
import com.xhzb.nursing.domain.NursingLevel;
import com.xhzb.nursing.domain.NursingPlan;
import com.xhzb.nursing.domain.NursingProject;
import com.xhzb.nursing.domain.Room;
import com.xhzb.nursing.domain.vo.NursingPlanVo;
import com.xhzb.nursing.domain.vo.NursingProjectPlanVo;
import com.xhzb.nursing.service.IBedService;
import com.xhzb.nursing.service.ICheckInService;
import com.xhzb.nursing.service.IElderService;
import com.xhzb.nursing.service.IFloorService;
import com.xhzb.nursing.service.INursingLevelService;
import com.xhzb.nursing.service.INursingPlanService;
import com.xhzb.nursing.service.INursingProjectService;
import com.xhzb.nursing.service.IRoomService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 养老业务查询工具（Function Calling）
 * <p>
 * 让模型能够查询真实业务数据，而不仅仅依赖知识库文档：
 * 1. query_elder_tool：老人档案 + 当前护理等级 + 床位；
 * 2. query_bed_tool：当前空闲床位数量与位置；
 * 3. query_nursing_plan_tool：按护理等级/计划名称查询护理计划及包含项目。
 * <p>
 * 所有工具只做只读查询，返回值使用简洁中文文本，便于模型直接组织回答。
 *
 * @author xhzb
 */
@Component
public class NursingQueryTools {

    private static final int MAX_ELDER_RESULTS = 3;
    private static final int MAX_BED_LIST = 10;
    private static final int MAX_PLAN_RESULTS = 3;

    @Autowired
    private IElderService elderService;

    @Autowired
    private ICheckInService checkInService;

    @Autowired
    private IBedService bedService;

    @Autowired
    private IRoomService roomService;

    @Autowired
    private IFloorService floorService;

    @Autowired
    private INursingLevelService nursingLevelService;

    @Autowired
    private INursingPlanService nursingPlanService;

    @Autowired
    private INursingProjectService nursingProjectService;

    /**
     * 根据老人姓名或 ID 查询老人档案
     */
    @Tool(name = "query_elder_tool", description = "根据老人姓名或ID查询老人档案，返回性别、入住状态、床位、当前护理等级、入住日期等信息")
    public String queryElder(@ToolParam(description = "老人姓名（支持模糊匹配）或老人ID，例如：张阿姨") String keyword) {
        if (StrUtil.isBlank(keyword)) {
            return "请提供老人姓名或ID。";
        }
        String kw = keyword.trim();

        List<Elder> elders;
        if (kw.matches("\\d+")) {
            Long id = Long.valueOf(kw);
            elders = elderService.lambdaQuery()
                    .and(w -> w.eq(Elder::getId, id).or().like(Elder::getName, kw))
                    .last("limit " + MAX_ELDER_RESULTS)
                    .list();
        } else {
            elders = elderService.lambdaQuery()
                    .like(Elder::getName, kw)
                    .last("limit " + MAX_ELDER_RESULTS)
                    .list();
        }

        if (CollUtil.isEmpty(elders)) {
            return "未找到姓名或ID包含“" + kw + "”的老人档案，请确认姓名是否正确。";
        }

        StringBuilder builder = new StringBuilder("查询到 " + elders.size() + " 位老人档案：\n");
        for (Elder elder : elders) {
            CheckIn checkIn = checkInService.lambdaQuery()
                    .eq(CheckIn::getElderId, elder.getId())
                    .eq(CheckIn::getStatus, 0)
                    .orderByDesc(CheckIn::getStartDate)
                    .last("limit 1")
                    .one();

            builder.append("- 姓名：").append(elder.getName())
                    .append("（ID：").append(elder.getId()).append("）")
                    .append("，性别：").append(sexText(elder.getSex()))
                    .append("，状态：").append(elderStatusText(elder.getStatus()));
            if (StrUtil.isNotBlank(elder.getBirthday())) {
                builder.append("，出生日期：").append(elder.getBirthday());
            }
            if (checkIn != null) {
                builder.append("，当前护理等级：").append(checkIn.getNursingLevelName());
                if (checkIn.getStartDate() != null) {
                    builder.append("，入住日期：").append(checkIn.getStartDate().toLocalDate());
                }
                if (StrUtil.isNotBlank(checkIn.getBedNumber())) {
                    builder.append("，入住床位：").append(checkIn.getBedNumber());
                }
            } else {
                if (StrUtil.isNotBlank(elder.getBedNumber())) {
                    builder.append("，床位：").append(elder.getBedNumber());
                }
                builder.append("，暂无在住记录");
            }
            builder.append("。\n");
        }
        return builder.toString().trim();
    }

    /**
     * 查询当前空闲床位
     */
    @Tool(name = "query_bed_tool", description = "查询养老机构当前空闲床位的数量与位置（楼层、房间、床位编号）")
    public String queryFreeBeds() {
        List<Bed> freeBeds = bedService.lambdaQuery()
                .eq(Bed::getBedStatus, 0)
                .orderByAsc(Bed::getRoomId, Bed::getSort, Bed::getId)
                .list();
        if (CollUtil.isEmpty(freeBeds)) {
            return "当前没有空闲床位。";
        }

        List<Bed> showBeds = freeBeds.size() > MAX_BED_LIST ? freeBeds.subList(0, MAX_BED_LIST) : freeBeds;

        Set<Long> roomIds = freeBeds.stream().map(Bed::getRoomId).filter(java.util.Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        Map<Long, Room> roomMap = roomIds.isEmpty() ? new HashMap<>()
                : roomService.listByIds(roomIds).stream().collect(Collectors.toMap(Room::getId, Function.identity(), (a, b) -> a));

        Set<Long> floorIds = roomMap.values().stream().map(Room::getFloorId).filter(java.util.Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        Map<Long, Floor> floorMap = floorIds.isEmpty() ? new HashMap<>()
                : floorService.listByIds(floorIds).stream().collect(Collectors.toMap(Floor::getId, Function.identity(), (a, b) -> a));

        StringBuilder builder = new StringBuilder("当前空闲床位共 " + freeBeds.size() + " 张");
        if (freeBeds.size() > MAX_BED_LIST) {
            builder.append("（仅列出前 ").append(MAX_BED_LIST).append(" 张）");
        }
        builder.append("：\n");
        for (Bed bed : showBeds) {
            Room room = bed.getRoomId() == null ? null : roomMap.get(bed.getRoomId());
            Floor floor = room == null || room.getFloorId() == null ? null : floorMap.get(room.getFloorId());
            builder.append("- ");
            if (floor != null && StrUtil.isNotBlank(floor.getName())) {
                builder.append(floor.getName()).append(" ");
            }
            if (room != null && StrUtil.isNotBlank(room.getCode())) {
                builder.append(room.getCode()).append("房 ");
            }
            builder.append(bed.getBedNumber()).append("号床\n");
        }
        return builder.toString().trim();
    }

    /**
     * 按护理等级或护理计划名称查询护理计划
     */
    @Tool(name = "query_nursing_plan_tool", description = "按护理等级名称或护理计划名称查询对应的护理计划，返回等级费用、计划名称以及包含的护理项目、执行时间、周期和频次")
    public String queryNursingPlan(@ToolParam(description = "护理等级名称或护理计划名称，例如：二级护理等级、二级护理、特级护理计划") String levelOrPlanName) {
        if (StrUtil.isBlank(levelOrPlanName)) {
            return "请提供护理等级名称或护理计划名称。";
        }
        String kw = levelOrPlanName.trim();

        List<NursingLevel> levels = nursingLevelService.lambdaQuery()
                .eq(NursingLevel::getStatus, 1)
                .and(w -> w.like(NursingLevel::getName, kw).or().like(NursingLevel::getDescription, kw))
                .last("limit " + MAX_PLAN_RESULTS)
                .list();

        if (CollUtil.isNotEmpty(levels)) {
            StringBuilder builder = new StringBuilder();
            for (NursingLevel level : levels) {
                builder.append("- 护理等级：").append(level.getName());
                if (level.getFee() != null) {
                    builder.append("，护理费用：").append(level.getFee()).append("元");
                }
                if (StrUtil.isNotBlank(level.getDescription())) {
                    builder.append("，等级说明：").append(level.getDescription());
                }
                builder.append("。\n");
                appendPlanDetail(builder, level.getLplanId(), true);
            }
            return builder.toString().trim();
        }

        // 未匹配到护理等级时，尝试按护理计划名称匹配
        List<NursingPlan> plans = nursingPlanService.lambdaQuery()
                .eq(NursingPlan::getStatus, 1)
                .like(NursingPlan::getPlanName, kw)
                .last("limit " + MAX_PLAN_RESULTS)
                .list();
        if (CollUtil.isEmpty(plans)) {
            return "未找到与“" + kw + "”匹配的护理等级或护理计划，请确认名称是否正确。";
        }

        StringBuilder builder = new StringBuilder();
        for (NursingPlan plan : plans) {
            builder.append("- ");
            appendPlanDetail(builder, plan.getId(), true);
        }
        return builder.toString().trim();
    }

    /**
     * 拼接护理计划及其项目明细
     *
     * @param showPlanName 是否输出“护理计划：xxx”这一行
     */
    private void appendPlanDetail(StringBuilder builder, Long planId, boolean showPlanName) {
        if (planId == null) {
            builder.append("  暂未关联护理计划。\n");
            return;
        }
        NursingPlanVo planVo = nursingPlanService.selectNursingPlanById(planId);
        if (planVo == null) {
            builder.append("  未找到关联的护理计划。\n");
            return;
        }
        if (showPlanName) {
            builder.append("  护理计划：").append(planVo.getPlanName()).append("\n");
        }
        List<NursingProjectPlanVo> projectPlans = planVo.getProjectPlans();
        if (CollUtil.isEmpty(projectPlans)) {
            builder.append("  该护理计划暂未配置护理项目。\n");
            return;
        }

        Set<Long> projectIds = new LinkedHashSet<>();
        for (NursingProjectPlanVo projectPlan : projectPlans) {
            Long projectId = parseLong(projectPlan.getProjectId());
            if (projectId != null) {
                projectIds.add(projectId);
            }
        }
        Map<Long, String> projectNames = projectIds.isEmpty() ? new HashMap<>()
                : nursingProjectService.listByIds(projectIds).stream()
                .collect(Collectors.toMap(NursingProject::getId, NursingProject::getName, (a, b) -> a));

        List<String> items = new ArrayList<>();
        for (NursingProjectPlanVo projectPlan : projectPlans) {
            Long projectId = parseLong(projectPlan.getProjectId());
            String name = projectId == null ? null : projectNames.get(projectId);
            if (StrUtil.isBlank(name)) {
                continue;
            }
            StringBuilder item = new StringBuilder(name);
            List<String> extras = new ArrayList<>();
            if (StrUtil.isNotBlank(projectPlan.getExecuteTime())) {
                extras.add("时间 " + projectPlan.getExecuteTime());
            }
            if (projectPlan.getExecuteCycle() != null && projectPlan.getExecuteFrequency() != null) {
                extras.add("每" + projectPlan.getExecuteFrequency() + cycleText(projectPlan.getExecuteCycle()) + projectPlan.getExecuteFrequency() + "次");
            }
            if (!extras.isEmpty()) {
                item.append("（").append(String.join("，", extras)).append("）");
            }
            items.add(item.toString());
        }
        builder.append("  包含项目（共 ").append(items.size()).append(" 项）：")
                .append(items.isEmpty() ? "暂无" : String.join("、", items)).append("\n");
    }

    private Long parseLong(String value) {
        if (StrUtil.isBlank(value)) {
            return null;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String sexText(Long sex) {
        if (sex == null) {
            return "未知";
        }
        return sex == 1 ? "男" : "女";
    }

    private String elderStatusText(Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case 0 -> "禁用";
            case 1 -> "已入住";
            case 2 -> "请假";
            case 3 -> "已退住";
            default -> "未知";
        };
    }

    private String cycleText(Integer cycle) {
        if (cycle == null) {
            return "";
        }
        return switch (cycle) {
            case 0 -> "天";
            case 1 -> "周";
            case 2 -> "月";
            default -> "";
        };
    }
}
