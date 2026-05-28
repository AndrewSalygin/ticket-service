package com.salygin.ticketservice.controller;

import com.salygin.ticketservice.controller.dto.AddCommentRequest;
import com.salygin.ticketservice.entity.Comment;
import com.salygin.ticketservice.security.CurrentUserId;
import com.salygin.ticketservice.service.CommentService;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@RestController
@RequestMapping("/tickets/{ticketId}/comments")
@RequiredArgsConstructor
@Validated
public class CommentController {

    private final CommentService commentService;

    @Resource(name = "controllerExecutor")
    private Executor controllerExecutor;

    @TimeLimiter(name = "http-controller")
    @PostMapping
    public CompletableFuture<Comment> add(
            @PathVariable UUID ticketId,
            @RequestBody @Valid AddCommentRequest req,
            @CurrentUserId UUID actorId
    ) {
        return CompletableFuture.supplyAsync(() ->
                        commentService.addComment(
                                ticketId,
                                req.getAuthorId(),
                                req.getText(),
                                actorId
                        ),
                controllerExecutor
        );
    }

    @TimeLimiter(name = "http-controller")
    @GetMapping
    public CompletableFuture<List<Comment>> list(
            @PathVariable UUID ticketId,
            @RequestParam(defaultValue = "20") Integer limit,
            @RequestParam(defaultValue = "0") Integer offset,
            @CurrentUserId UUID actorId
    ) {
        return CompletableFuture.supplyAsync(
                () -> commentService.getComments(ticketId, limit, offset, actorId),
                controllerExecutor
        );
    }

    @TimeLimiter(name = "http-controller")
    @PatchMapping("/{commentId}")
    public CompletableFuture<Comment> update(
            @PathVariable UUID ticketId,
            @PathVariable UUID commentId,
            @RequestBody String text,
            @CurrentUserId UUID actorId
    ) {
        return CompletableFuture.supplyAsync(() ->
                        commentService.updateComment(commentId, text, actorId),
                controllerExecutor
        );
    }

    @TimeLimiter(name = "http-controller")
    @DeleteMapping("/{commentId}")
    public CompletableFuture<Void> delete(
            @PathVariable UUID ticketId,
            @PathVariable UUID commentId,
            @CurrentUserId UUID actorId
    ) {
        return CompletableFuture.supplyAsync(() -> {
                    commentService.deleteComment(commentId, actorId);
                    return null;
                },
                controllerExecutor
        );
    }
}
