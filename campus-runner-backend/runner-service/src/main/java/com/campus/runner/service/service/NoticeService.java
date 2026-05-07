package com.campus.runner.service.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.runner.service.entity.SystemNotice;
import com.campus.runner.service.vo.NoticeVO;

public interface NoticeService extends IService<SystemNotice> {

    Page<NoticeVO> getPublishedNotices(Integer pageNum, Integer pageSize);

    NoticeVO getNoticeDetail(Long noticeId);
}
