package com.newtenco.blog.board;

import com.newtenco.blog.core.handler.ApiException;
import com.newtenco.blog.core.util.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Transactional(readOnly = true)
@Service
public class BoardService {

    private final BoardRepository boardRepository;

    public BoardResponse.PageDTO 글목록(Integer page, String keyword) {
        if (page < 0) {
            throw new ApiException(ErrorCode.INVALID_INPUT);
        }
        Pageable pageable = PageRequest.of(page, 3, Sort.by(Sort.Direction.DESC, "id"));
        return new BoardResponse.PageDTO(boardRepository.findAllJoinUser(keyword, pageable));
    }

    public BoardResponse.DetailDTO 글상세(Integer id) {
        Board board = boardRepository.findByIdJoinUser(id)
                .orElseThrow(() -> new ApiException(ErrorCode.BOARD_NOT_FOUND));
        return new BoardResponse.DetailDTO(board);
    }
}