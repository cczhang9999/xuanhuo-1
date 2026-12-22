package com.yabo.process.listener;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.activiti.engine.ActivitiException;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.Expression;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.yabo.process.entity.GroupEntity;
import com.yabo.process.service.GroupService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.LocalDemoSupport;

/**
 * 根据模型，任务节点及审批人变更条件进行审批人自动切换
 * @author garrett
 *
 */
public class AssigneeByConditionListener implements TaskListener {
	Logger logger = LoggerFactory.getLogger(getClass());
	
	private Expression label;
	
	/**
	 * 给未分配的任务节点分配审批组
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateTask delegateTask) {
        TaskEntity localTask = (TaskEntity) delegateTask;
        ExecutionEntity localExecution = localTask.getExecution();
        if (LocalDemoSupport.isDemoProcess(localExecution.getProcessDefinitionKey())) {
            localTask.setAssignee("local-demo");
            logger.info("Local demo approval assigned to local-demo for process {}", localExecution.getProcessDefinitionKey());
            return;
        }
		//把lab对应的value值按逗号切割成集合 --project
		List<String> expresses = Optional.ofNullable(label).map(lab->Arrays.asList(String.valueOf(label.getValue(delegateTask)).split(",")))
		.orElseThrow(()->new ActivitiException("该任务结点未设置动态审批用户分配条件！"));
		//获取groupservice类
		GroupService groupService = ApplicationContextUtil.getObject(GroupService.class);
		
		TaskEntity task = (TaskEntity)delegateTask;
		//获取执行对象
		ExecutionEntity execution = task.getExecution();
		//从value集合获取变量
		List<String> expList = expresses.stream().map(exrpess->Optional.ofNullable(delegateTask.getVariable(exrpess))
				.map(exp->String.valueOf(exp)).orElseThrow(()->new ActivitiException("该任务结点未设置动态审批用户分配条件！"))).collect(Collectors.toList());
		String condition = StringUtils.join(expList, "-");
		//如果存在Y1、Y2等多选情况下使用
		String[] conditionList=condition.split("、");
		for(String str:conditionList) {
			if(StringUtils.isNotEmpty(str)) {
				String modelKey = execution.getProcessDefinitionKey();
				Set<String> groupIds = Optional.ofNullable(groupService.findByModelKeyAndNodeIdAndLabel(modelKey, task.getTaskDefinitionKey(), str))
						.map(groups->{
							return groups.stream().map(GroupEntity::getId).collect(Collectors.toSet());
						})
						.orElseThrow(()->new ActivitiException("该任务结点未设置审批用户！"));
				task.addCandidateGroups(groupIds);
			}
		}
	}
}
