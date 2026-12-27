package com.meiocode.hihousing.conversation.service;
import com.meiocode.hihousing.conversation.dto.*;
import com.meiocode.hihousing.conversation.entity.Conversation;
import com.meiocode.hihousing.conversation.repository.ConversationRepository;
import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.web.server.ResponseStatusException; import java.util.List;
@Service @Transactional public class ConversationServiceImpl implements ConversationService {
 private final ConversationRepository repository;
 public ConversationServiceImpl(ConversationRepository repository){this.repository=repository;}
 public ConversationResponse create(Long userId,CreateConversationRequest request){return toResponse(repository.save(new Conversation(request.title().trim(),userId)));}
 @Transactional(readOnly=true) public List<ConversationResponse> findAll(Long userId){return repository.findAllByUserIdOrderByUpdatedAtDescIdDesc(userId).stream().map(this::toResponse).toList();}
 @Transactional(readOnly=true) public ConversationResponse findById(Long id,Long userId){return toResponse(getConversation(id,userId));}
 public ConversationResponse update(Long id,Long userId,UpdateConversationRequest request){Conversation c=getConversation(id,userId);c.updateTitle(request.title().trim());return toResponse(c);}
 public void delete(Long id,Long userId){repository.delete(getConversation(id,userId));}
 public void deleteAllForUser(Long userId){repository.deleteAll(repository.findAllByUserId(userId));}
 private Conversation getConversation(Long id,Long userId){return repository.findByIdAndUserId(id,userId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Conversation not found: "+id));}
 private ConversationResponse toResponse(Conversation c){return new ConversationResponse(c.getId(),c.getTitle(),c.getCreatedAt(),c.getUpdatedAt());}
}
