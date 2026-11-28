package com.skillswap.repository;

import com.skillswap.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT m FROM Message m JOIN FETCH m.sender JOIN FETCH m.receiver WHERE m.exchange.id = :exchangeId ORDER BY m.sentAt ASC")
    List<Message> findByExchangeIdWithUsers(@Param("exchangeId") Long exchangeId);

    long countByReceiverIdAndIsReadFalse(Long receiverId);

    long countByExchangeIdAndReceiverIdAndIsReadFalse(Long exchangeId, Long receiverId);

    @Modifying
    @Query("UPDATE Message m SET m.isRead = true WHERE m.exchange.id = :exchangeId AND m.receiver.id = :receiverId AND m.isRead = false")
    int markExchangeMessagesAsRead(@Param("exchangeId") Long exchangeId, @Param("receiverId") Long receiverId);
}
