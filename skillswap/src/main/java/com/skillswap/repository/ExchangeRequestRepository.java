package com.skillswap.repository;

import com.skillswap.entity.ExchangeRequest;
import com.skillswap.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ExchangeRequestRepository extends JpaRepository<ExchangeRequest, Long> {

    @Query("SELECT r FROM ExchangeRequest r " +
           "JOIN FETCH r.sender " +
           "JOIN FETCH r.receiver " +
           "JOIN FETCH r.offeredSkill os JOIN FETCH os.skill " +
           "JOIN FETCH r.requestedSkill rs JOIN FETCH rs.skill " +
           "WHERE r.id = :id")
    Optional<ExchangeRequest> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT r FROM ExchangeRequest r " +
           "JOIN FETCH r.sender " +
           "JOIN FETCH r.receiver " +
           "JOIN FETCH r.offeredSkill os JOIN FETCH os.skill " +
           "JOIN FETCH r.requestedSkill rs JOIN FETCH rs.skill " +
           "WHERE r.receiver.id = :receiverId ORDER BY r.createdAt DESC")
    List<ExchangeRequest> findReceivedByUserId(@Param("receiverId") Long receiverId);

    @Query("SELECT r FROM ExchangeRequest r " +
           "JOIN FETCH r.sender " +
           "JOIN FETCH r.receiver " +
           "JOIN FETCH r.offeredSkill os JOIN FETCH os.skill " +
           "JOIN FETCH r.requestedSkill rs JOIN FETCH rs.skill " +
           "WHERE r.sender.id = :senderId ORDER BY r.createdAt DESC")
    List<ExchangeRequest> findSentByUserId(@Param("senderId") Long senderId);

    @Query("SELECT r FROM ExchangeRequest r " +
           "JOIN FETCH r.sender " +
           "JOIN FETCH r.receiver " +
           "JOIN FETCH r.offeredSkill os JOIN FETCH os.skill " +
           "JOIN FETCH r.requestedSkill rs JOIN FETCH rs.skill " +
           "WHERE (r.sender.id = :userId OR r.receiver.id = :userId) AND r.status = :status " +
           "ORDER BY r.createdAt DESC")
    List<ExchangeRequest> findByParticipantAndStatus(@Param("userId") Long userId, @Param("status") RequestStatus status);

    @Query("SELECT COUNT(r) FROM ExchangeRequest r WHERE (r.sender.id = :userId OR r.receiver.id = :userId) AND r.status = :status")
    long countByParticipantAndStatus(@Param("userId") Long userId, @Param("status") RequestStatus status);

    boolean existsBySenderIdAndReceiverIdAndOfferedSkillIdAndRequestedSkillIdAndStatus(
            Long senderId, Long receiverId, Long offeredSkillId, Long requestedSkillId, RequestStatus status);

    @Query("SELECT r FROM ExchangeRequest r " +
           "JOIN FETCH r.sender " +
           "JOIN FETCH r.receiver " +
           "JOIN FETCH r.offeredSkill os JOIN FETCH os.skill " +
           "JOIN FETCH r.requestedSkill rs JOIN FETCH rs.skill " +
           "ORDER BY r.createdAt DESC")
    List<ExchangeRequest> findAllWithDetails();

    @Query("SELECT r FROM ExchangeRequest r " +
           "JOIN FETCH r.sender " +
           "JOIN FETCH r.receiver " +
           "JOIN FETCH r.offeredSkill os JOIN FETCH os.skill " +
           "JOIN FETCH r.requestedSkill rs JOIN FETCH rs.skill " +
           "WHERE r.status = :status ORDER BY r.createdAt DESC")
    List<ExchangeRequest> findAllByStatusWithDetails(@Param("status") RequestStatus status);

    @Query("SELECT r.requestedSkill.skill.name, COUNT(r) FROM ExchangeRequest r GROUP BY r.requestedSkill.skill.name ORDER BY COUNT(r) DESC")
    List<Object[]> findMostRequestedSkills();
}
