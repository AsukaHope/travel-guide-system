package com.travelguide.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travelguide.common.BusinessException;
import com.travelguide.common.PageResult;
import com.travelguide.dto.CommentRequest;
import com.travelguide.entity.Comment;
import com.travelguide.entity.Guide;
import com.travelguide.entity.User;
import com.travelguide.mapper.CommentMapper;
import com.travelguide.mapper.GuideMapper;
import com.travelguide.mapper.UserMapper;
import com.travelguide.security.LoginUser;
import com.travelguide.security.SecurityUtils;
import com.travelguide.vo.CommentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentMapper commentMapper;
    private final GuideMapper guideMapper;
    private final UserMapper userMapper;

    @Transactional
    public CommentVO add(Long guideId, CommentRequest request) {
        Long userId = SecurityUtils.requireLogin().getId();
        Guide guide = guideMapper.selectById(guideId);
        if (guide == null) {
            throw new BusinessException(404, "攻略不存在");
        }
        if (request.getParentId() != null) {
            Comment parent = commentMapper.selectById(request.getParentId());
            // 只允许回复同一攻略下的、正常状态的一级评论
            if (parent == null || !Objects.equals(parent.getGuideId(), guideId)
                    || parent.getParentId() != null
                    || parent.getStatus() == null || parent.getStatus() != 1) {
                throw new BusinessException(400, "回复的评论不存在或不可回复");
            }
        }
        Comment comment = new Comment();
        comment.setGuideId(guideId);
        comment.setUserId(userId);
        comment.setParentId(request.getParentId());
        comment.setContent(request.getContent().trim());
        comment.setStatus(1);
        commentMapper.insert(comment);
        refreshCommentCount(guideId);
        return toVOList(List.of(comment)).get(0);
    }

    public PageResult<CommentVO> page(Long guideId, long page, long size) {
        Page<Comment> pageParam = new Page<>(normalizePage(page), normalizeSize(size));
        Page<Comment> result = commentMapper.selectPage(pageParam,
                new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getGuideId, guideId)
                        .eq(Comment::getStatus, 1)
                        .orderByDesc(Comment::getCreatedAt)
                        .orderByDesc(Comment::getId));
        return PageResult.of(toVOList(result.getRecords()),
                result.getTotal(), result.getCurrent(), result.getSize());
    }

    public PageResult<CommentVO> adminPage(long page, long size) {
        Page<Comment> pageParam = new Page<>(normalizePage(page), normalizeSize(size));
        Page<Comment> result = commentMapper.selectPage(pageParam,
                new LambdaQueryWrapper<Comment>()
                        .orderByDesc(Comment::getCreatedAt)
                        .orderByDesc(Comment::getId));
        return PageResult.of(toVOList(result.getRecords()),
                result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Transactional
    public void changeStatus(Long id, Integer status) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException(404, "评论不存在");
        }
        int newStatus = status != null && status == 0 ? 0 : 1;
        comment.setStatus(newStatus);
        commentMapper.updateById(comment);
        if (newStatus == 0) {
            // 隐藏父评论时，其回复也一并隐藏，避免公开列表出现“悬空回复”
            List<Comment> replies = commentMapper.selectList(
                    new LambdaQueryWrapper<Comment>().eq(Comment::getParentId, id));
            for (Comment reply : replies) {
                reply.setStatus(0);
                commentMapper.updateById(reply);
            }
        }
        refreshCommentCount(comment.getGuideId());
    }

    @Transactional
    public void delete(Long id) {
        LoginUser loginUser = SecurityUtils.requireLogin();
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException(404, "评论不存在");
        }
        if (!Objects.equals(loginUser.getId(), comment.getUserId()) && !"ADMIN".equals(loginUser.getRole())) {
            throw new BusinessException(403, "无权删除该评论");
        }
        commentMapper.deleteById(id);
        refreshCommentCount(comment.getGuideId());
    }

    private void refreshCommentCount(Long guideId) {
        Guide guide = guideMapper.selectById(guideId);
        if (guide == null) {
            return;
        }
        long count = commentMapper.selectCount(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getGuideId, guideId)
                .eq(Comment::getStatus, 1));
        guide.setCommentCount((int) count);
        guideMapper.updateById(guide);
    }

    private List<CommentVO> toVOList(List<Comment> comments) {
        if (comments == null || comments.isEmpty()) {
            return List.of();
        }
        Set<Long> userIds = comments.stream().map(Comment::getUserId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, User> userMap = userIds.isEmpty() ? Map.of()
                : userMapper.selectBatchIds(userIds).stream()
                        .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));
        return comments.stream().map(comment -> toVO(comment, userMap.get(comment.getUserId()))).toList();
    }

    private CommentVO toVO(Comment comment, User user) {
        CommentVO vo = new CommentVO();
        vo.setId(comment.getId());
        vo.setGuideId(comment.getGuideId());
        vo.setUserId(comment.getUserId());
        vo.setParentId(comment.getParentId());
        vo.setContent(comment.getContent());
        vo.setCreatedAt(comment.getCreatedAt());
        if (user != null) {
            vo.setNickname(user.getNickname() != null ? user.getNickname() : user.getUsername());
            vo.setAvatar(user.getAvatar());
        }
        return vo;
    }

    private static long normalizePage(long page) {
        return page < 1 ? 1 : page;
    }

    private static long normalizeSize(long size) {
        if (size < 1) {
            return 10;
        }
        return Math.min(size, 100);
    }
}
