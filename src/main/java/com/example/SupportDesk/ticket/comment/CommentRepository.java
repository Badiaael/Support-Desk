package com.example.SupportDesk.ticket.comment;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long>{
    List<Comment> findByTicketIdOrderByCreatedAtAscIdAsc(Long ticketId);
}
