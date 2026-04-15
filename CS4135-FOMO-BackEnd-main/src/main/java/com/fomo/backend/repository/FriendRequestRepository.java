package com.fomo.backend.repository;

import com.fomo.backend.entity.FriendRequest;
import com.fomo.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FriendRequestRepository extends JpaRepository<FriendRequest, UUID> {
    Optional<FriendRequest> findBySenderAndReceiver(User sender, User receiver);
    boolean existsBySenderAndReceiver(User sender, User receiver);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM FriendRequest fr WHERE (fr.sender.id = :id1 AND fr.receiver.id = :id2) OR (fr.sender.id = :id2 AND fr.receiver.id = :id1)")
    void deleteAllBetweenUserIds(@Param("id1") UUID id1, @Param("id2") UUID id2);

    /** Removes the row for this direction only; flushed before insert to avoid unique-constraint violations. */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM FriendRequest fr WHERE fr.sender.id = :senderId AND fr.receiver.id = :receiverId")
    void deleteFromSenderToReceiver(@Param("senderId") UUID senderId, @Param("receiverId") UUID receiverId);
    List<FriendRequest> findByReceiverAndStatus(User receiver, FriendRequest.Status status);
    List<FriendRequest> findBySenderAndStatus(User sender, FriendRequest.Status status);
}
