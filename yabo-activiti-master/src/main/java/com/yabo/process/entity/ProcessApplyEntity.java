package com.yabo.process.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yabo.base.entity.BaseEntity;
import com.yabo.constant.ProcessStatusConstant;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiParam;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "process_apply")
@ApiModel("流程申请表")
public class ProcessApplyEntity extends BaseEntity {
    @ApiParam(required = true)
    private String title;
    @ApiParam(required = true)
    private String type;
    @ApiParam(required = true)
    private String userId;
    @ApiParam(hidden = true)
    private String userName;
    @ApiParam(hidden = true)
    private String processInstanceId;
    @ApiParam(required = true)
    @Column(columnDefinition = "LONGTEXT")
    private String detail;
    @ApiParam(required = false)
    private String keyWord;
    
    private String category;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expectDate;
    /** 紧急度：高/中/低 */
    private String urgency;
    private String releaseType;
    private String environment;
    private String projectName;
    private String operationType;
    private Integer processScore;
    private String scoreBy;
    private String scoreBz;

    @Transient
    private String draftId;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime applyTime;

    private String endType = ProcessStatusConstant.FINISH_PROCESS_USER;
    
    private String processStatus = ProcessStatusConstant.PROCESS_STATUS;
    
    private String publishVersion = ProcessStatusConstant.PROCESS_STATUS;

	public String getScoreBy() {
		return scoreBy;
	}

	public void setScoreBy(String scoreBy) {
		this.scoreBy = scoreBy;
	}

	public String getScoreBz() {
		return scoreBz;
	}

	public void setScoreBz(String scoreBz) {
		this.scoreBz = scoreBz;
	}

	public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getProcessInstanceId() {
        return processInstanceId;
    }

    public void setProcessInstanceId(String processInstanceId) {
        this.processInstanceId = processInstanceId;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getDraftId() {
        return draftId;
    }

    public void setDraftId(String draftId) {
        this.draftId = draftId;
    }

    public LocalDateTime getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(LocalDateTime applyTime) {
        this.applyTime = applyTime;
    }

    public String getKeyWord() {
        return keyWord;
    }

    public void setKeyWord(String keyWord) {
        this.keyWord = keyWord;
    }

    public String getEndType() {
        return endType;
    }

    public void setEndType(String endType) {
        this.endType = endType;
    }
    

    public String getProcessStatus() {
		return processStatus;
	}

	public void setProcessStatus(String processStatus) {
		this.processStatus = processStatus;
	}

	public LocalDateTime getExpectDate() {
        return expectDate;
    }

    public void setExpectDate(LocalDateTime expectDate) {
        this.expectDate = expectDate;
    }

    public String getUrgency() {
        return urgency;
    }

    public void setUrgency(String urgency) {
        this.urgency = urgency;
    }

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public Integer getProcessScore() {
        return processScore;
    }

    public void setProcessScore(Integer processScore) {
        this.processScore = processScore;
    }

    public String getReleaseType() {
        return releaseType;
    }

    public void setReleaseType(String releaseType) {
        this.releaseType = releaseType;
    }

	public String getPublishVersion() {
		return publishVersion;
	}

	public void setPublishVersion(String publishVersion) {
		this.publishVersion = publishVersion;
	}

    public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}
}
