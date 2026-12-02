package com.example.SupportDesk.ticket.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentRequest (
    @NotBlank (message = "the author is required")
    @Size (max = 100 , message = "the author must not exceed 100 character")
    String author,

    @NotBlank (message = "the text is required")
    @Size(max=2000, message= "the text must not exceed 2000 character")
    String body
){}
