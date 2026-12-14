
package com.clouddrive.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.clouddrive.entity.FileEntity;

public interface FileRepository extends JpaRepository<FileEntity, Long> {

    List<FileEntity> findByOwnerEmail(String ownerEmail);

    FileEntity findByIdAndOwnerEmail(Long id, String ownerEmail);

}
