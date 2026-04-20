package com.campus.runner.service.vo;

import lombok.Data;

@Data
public class NoticeVO {

    private Long id;

    private String title;

    private String content;

    private Integer type;

    private String typeDesc;

    private Integer status;

    private Integer isTop;

    private String publishTime;
}
