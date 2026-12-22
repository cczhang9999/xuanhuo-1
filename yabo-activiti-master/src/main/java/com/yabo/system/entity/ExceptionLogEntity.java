package com.yabo.system.entity;

import java.util.Date;
import javax.persistence.Column;

import javax.persistence.Entity;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;

@Entity
@Table(name = "exception_log")
@ApiModel("操作异常日志表")
public class ExceptionLogEntity extends BaseEntity {
	private int pkId; //新增主键列
	public int getPkId() {
		return pkId;
	}

	public void setPkId(int pkId) {
		this.pkId = pkId;
	}
	private String operModul;// 操作模块
	private String operType;// 操作类型
	private String operDesc;// 操作描述
	private String operMethod;// 请求方法
	private String excRequParam;// 请求参数
	private String excName;//异常名称
	@Column(columnDefinition = "TEXT")
	private String excMessage;//  异常信息
	private String operUserId;// 操作人id
	private String operUserName;// 操作人
	private String operIp;// 请求IP
	private String operUri;// 请求url
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date operCreateTime;// 操作时间

	public String getOperModul() {
		return operModul;
	}

	public void setOperModul(String operModul) {
		this.operModul = operModul;
	}

	public String getOperType() {
		return operType;
	}

	public void setOperType(String operType) {
		this.operType = operType;
	}

	public String getOperDesc() {
		return operDesc;
	}

	public void setOperDesc(String operDesc) {
		this.operDesc = operDesc;
	}

	public String getOperMethod() {
		return operMethod;
	}

	public void setOperMethod(String operMethod) {
		this.operMethod = operMethod;
	}

	public String getExcRequParam() {
		return excRequParam;
	}

	public void setExcRequParam(String excRequParam) {
		this.excRequParam = excRequParam;
	}


	public String getExcName() {
		return excName;
	}

	public void setExcName(String excName) {
		this.excName = excName;
	}

	public String getExcMessage() {
		return excMessage;
	}

	public void setExcMessage(String excMessage) {
		this.excMessage = excMessage;
	}

	public String getOperUserId() {
		return operUserId;
	}

	public void setOperUserId(String operUserId) {
		this.operUserId = operUserId;
	}

	public String getOperUserName() {
		return operUserName;
	}

	public void setOperUserName(String operUserName) {
		this.operUserName = operUserName;
	}

	public String getOperIp() {
		return operIp;
	}

	public void setOperIp(String operIp) {
		this.operIp = operIp;
	}

	public String getOperUri() {
		return operUri;
	}

	public void setOperUri(String operUri) {
		this.operUri = operUri;
	}

	public Date getOperCreateTime() {
		return operCreateTime;
	}

	public void setOperCreateTime(Date operCreateTime) {
		this.operCreateTime = operCreateTime;
	}

}
