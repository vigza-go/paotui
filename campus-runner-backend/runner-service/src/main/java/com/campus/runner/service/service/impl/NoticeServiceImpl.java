package com.campus.runner.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.runner.common.exception.BusinessException;
import com.campus.runner.service.entity.SystemNotice;
import com.campus.runner.service.mapper.SystemNoticeMapper;
import com.campus.runner.service.service.NoticeService;
import com.campus.runner.service.vo.NoticeVO;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NoticeServiceImpl extends ServiceImpl<SystemNoticeMapper, SystemNotice> implements NoticeService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Override
    public Page<NoticeVO> getPublishedNotices(Integer pageNum, Integer pageSize) {
        Page<SystemNotice> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SystemNotice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemNotice::getStatus, 1)
                .orderByDesc(SystemNotice::getIsTop)
                .orderByDesc(SystemNotice::getPublishTime);

        Page<SystemNotice> noticePage = page(page, wrapper);

        Page<NoticeVO> resultPage = new Page<>();
        BeanUtil.copyProperties(noticePage, resultPage);

        List<NoticeVO> voList = noticePage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        resultPage.setRecords(voList);

        return resultPage;
    }

    @Override
    public NoticeVO getNoticeDetail(Long noticeId) {
        SystemNotice notice = getById(noticeId);
        if (notice == null) {
            throw new BusinessException("公告不存在");
        }
        return convertToVO(notice);
    }

    private NoticeVO convertToVO(SystemNotice notice) {
        NoticeVO vo = new NoticeVO();
        BeanUtil.copyProperties(notice, vo);
        vo.setTypeDesc(getTypeDesc(notice.getType()));
        if (notice.getPublishTime() != null) {
            vo.setPublishTime(notice.getPublishTime().format(FORMATTER));
        }
        return vo;
    }

    private String getTypeDesc(Integer type) {
        if (type == null) return "未知";
        return switch (type) {
            case 1 -> "系统公告";
            case 2 -> "活动通知";
            case 3 -> "维护通知";
            default -> "其他";
        };
    }
}
