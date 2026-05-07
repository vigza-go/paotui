package com.campus.runner.service.vo;

import lombok.Data;

@Data
public class NotificationVO {

    private Long id;

    private Integer type;

    private String typeDesc;

    private String title;

    private String content;

    private String extraData;

    private Integer isRead;

    private String createTime;
}
