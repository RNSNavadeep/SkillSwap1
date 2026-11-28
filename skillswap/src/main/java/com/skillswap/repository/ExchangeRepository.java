package com.skillswap.repository;

import com.skillswap.entity.Exchange;
import com.skillswap.enums.ExchangeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ExchangeRepository extends JpaRepository<Exchange, Long> {

    @Query("SELECT e FROM Exchange e " +
           "JOIN FETCH e.initiator " +
           "JOIN FETCH e.partner " +
           "JOIN FETCH e.exchangeRequest " +
           "WHERE e.id = :id")
    Optional<Exchange> findByIdWithParticipants(@Param("id") Long id);

    @Query("SELECT e FROM Exchange e " +
           "JOIN FETCH e.initiator " +
           "JOIN FETCH e.partner " +
           "WHERE e.initiator.id = :userId OR e.partner.id = :userId " +
           "ORDER BY e.createdAt DESC")
    List<Exchange> findByParticipantId(@Param("userId") Long userId);

    @Query("SELECT e FROM Exchange e " +
           "JOIN FETCH e.initiator " +
           "JOIN FETCH e.partner " +
           "WHERE (e.initiator.id = :userId OR e.partner.id = :userId) AND e.status IN :statuses " +
           "ORDER BY e.createdAt DESC")
    List<Exchange> findByParticipantIdAndStatuses(@Param("userId") Long userId, @Param("statuses") List<ExchangeStatus> statuses);

    @Query("SELECT COUNT(e) FROM Exchange e WHERE (e.initiator.id = :userId OR e.partner.id = :userId) AND e.status IN :statuses")
    long countByParticipantIdAndStatuses(@Param("userId") Long userId, @Param("statuses") List<ExchangeStatus> statuses);

    @Query("SELECT COUNT(e) FROM Exchange e " +
           "WHERE (e.initiator.id = :userId OR e.partner.id = :userId) " +
           "AND e.status NOT IN (com.skillswap.enums.ExchangeStatus.COMPLETED, com.skillswap.enums.ExchangeStatus.CANCELLED) " +
           "AND ((e.initiatorConfirmed = true AND e.partnerConfirmed = false) OR (e.initiatorConfirmed = false AND e.partnerConfirmed = true))")
    long countAwaitingConfirmationByParticipantId(@Param("userId") Long userId);

    long countByStatusIn(List<ExchangeStatus> statuses);

    long countByStatus(ExchangeStatus status);

    @Query("SELECT e FROM Exchange e JOIN FETCH e.initiator JOIN FETCH e.partner ORDER BY e.createdAt DESC")
    List<Exchange> findAllWithParticipants();
}
