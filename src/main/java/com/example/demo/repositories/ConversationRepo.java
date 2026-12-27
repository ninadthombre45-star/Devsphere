
package com.example.demo.repositories;

import com.example.demo.models.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConversationRepo
        extends JpaRepository<Conversation, Integer> {

    Optional<Conversation> findByUserOne_IdAndUserTwo_Id(
            Integer userOneId,
            Integer userTwoId
    );
}
