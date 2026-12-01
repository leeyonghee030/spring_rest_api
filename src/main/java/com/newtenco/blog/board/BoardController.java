package com.newtenco.blog.board;

import com.newtenco.blog.core.util.Resp;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
public class BoardController {

    private final BoardService boardService;

    @GetMapping("/api/boards")
    public ResponseEntity<Resp<List<BoardResponse.ListDTO>>> list() {
        return Resp.ok(boardService.글목록());
    }

    @GetMapping("/api/boards/{id}")
    public ResponseEntity<Resp<BoardResponse.DetailDTO>> detail(@PathVariable("id") Integer id) {
        return Resp.ok(boardService.글상세(id));
    }
}